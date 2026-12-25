package core.game.node.scenery;

import core.game.node.item.GroundItem;
import core.game.node.item.GroundItemManager;
import core.game.system.task.Pulse;
import core.game.world.GameWorld;
import core.game.world.map.Location;
import core.game.world.map.Region;
import core.game.world.map.RegionChunk;
import core.game.world.map.BuildRegionChunk;
import core.game.world.map.RegionManager;
import core.game.world.map.build.LandscapeParser;
import core.game.world.update.flag.chunk.ObjectUpdateFlag;
import core.tools.Log;

import static core.api.ContentAPIKt.log;

/**
 * An aiding class for object constructing/removing.
 *
 * @author Emperor
 */
public final class SceneryBuilder {

    /**
     * Timer validation must not create or load a region after its owner is detached.
     */
    private static boolean isCurrentChunk(RegionChunk owner, Location location) {
        Region region = RegionManager.peekRegion(location.getX() >> 6, location.getY() >> 6);
        if (region == null || !region.isLoaded() || region != owner.getPlane().getRegion()) return false;
        return region.getPlanes()[location.getZ()].getChunks()
                [location.getLocalX() >> 3][location.getLocalY() >> 3] == owner;
    }

    /**
	 * A timer may only act on the instance and chunk that scheduled it.
	 */
    private static boolean ownsSlot(RegionChunk owner, Scenery object) {
        Location l = object.getLocation();
        if (owner instanceof BuildRegionChunk && ((BuildRegionChunk) owner).ownsExternal(object)) {
            return ((BuildRegionChunk) owner).isInstalled();
        }
        if (!isCurrentChunk(owner, l)) return false;
        int x = l.getLocalX() & 7, y = l.getLocalY() & 7;
        if (owner instanceof BuildRegionChunk) {
            for (Scenery candidate : owner.getObjects(x, y)) {
                if (candidate == object) return true;
            }
            return false;
        }
        return owner.getLayer(x, y, RegionChunk.sceneryLayer(object.getType())) == object;
    }

    /**
	 * A replacement keeps the external owner only while it stays on the same anchor.
	 */
    private static BuildRegionChunk ownerFor(BuildRegionChunk owner, Scenery removed, Scenery added) {
        return owner != null && removed.getLocation().equals(added.getLocation()) ? owner : null;
    }

    /**
	 * If something visible has taken the layer of an external anchor awaiting respawn.
	 */
    private static boolean isLayerTaken(BuildRegionChunk owner, Location location, int layer) {
        if (owner.hasVisibleExternal(location, layer)) return true;
        Region region = RegionManager.peekRegion(location.getX() >> 6, location.getY() >> 6);
        if (region == null) return false;
        RegionChunk chunk = region.getPlanes()[location.getZ()].getChunks()
                [location.getLocalX() >> 3][location.getLocalY() >> 3];
        if (chunk == null) return false;
        for (Scenery candidate : chunk.getObjects(location.getLocalX() & 7, location.getLocalY() & 7)) {
            if (candidate != null && candidate.isRenderable()
                    && RegionChunk.sceneryLayer(candidate.getType()) == layer) return true;
        }
        return false;
    }

    private static void cancelRestore(Scenery object) {
        Pulse pulse = object.getRestorePulse();
        if (pulse != null) {
            pulse.stop();
            object.setRestorePulse(null);
        }
    }

	/**
	 * Replaces a scenery.
	 *
	 * @param remove    The object to remove.
	 * @param construct The object to add.
	 * @return {@code True} if successful.
	 */
	public static boolean replace(Scenery remove, Scenery construct) {
		return replace(remove, construct, true, false);
	}

	/**
	 * Replaces a scenery.
	 *
	 * @param remove    The object to remove.
	 * @param construct The object to add.
	 * @param clip      If clipping should be adjusted.
	 * @return {@code True} if successful.
	 */
	public static boolean replace(Scenery remove, Scenery construct, boolean clip, boolean permanent) {
		if (!clip) {
			return replaceClientSide(remove, construct, -1);
		}
		remove = remove.getWrapper();
        final BuildRegionChunk externalOwner = RegionManager.getRegionPlane(remove.getLocation()).resolveExternalOwner(remove);
		Scenery current = LandscapeParser.removeScenery(remove);
		if (current == null) {
			return false;
		}
		if (current.getRestorePulse() != null) {
			current.getRestorePulse().stop();
			current.setRestorePulse(null);
		}
		if (current instanceof Constructed) {
			Scenery previous = ((Constructed) current).getReplaced();
			if (previous != null && previous.equals(construct)) {
				LandscapeParser.addScenery(previous, ownerFor(externalOwner, current, previous));
				update(current, previous);
				return true;
			}
		}
		Constructed constructed = construct.asConstructed();
		if (!permanent) {
			constructed.setReplaced(current);
		}
		LandscapeParser.addScenery(constructed, ownerFor(externalOwner, current, constructed));
		update(current, constructed);
		return true;
	}

	/**
	 * Replaces the object client sided alone.
	 *
	 * @param remove       The object to remove.
	 * @param construct    The object to replace with.
	 * @param restoreTicks The restoration ticks.
	 * @return {@code True} if successful.
	 */
	private static boolean replaceClientSide(final Scenery remove, final Scenery construct, int restoreTicks) {
		final RegionChunk removeOwner = RegionManager.getRegionChunk(remove.getLocation());
        final RegionChunk constructOwner = RegionManager.getRegionChunk(construct.getLocation());
        removeOwner.flag(new ObjectUpdateFlag(remove, true, true));
        constructOwner.flag(new ObjectUpdateFlag(construct, false, true));
		if (restoreTicks > 0) {
			GameWorld.getPulser().submit(new Pulse(restoreTicks) {
				@Override
				public boolean pulse() {
					if (!isCurrentChunk(removeOwner, remove.getLocation())
                            || !isCurrentChunk(constructOwner, construct.getLocation())) return true;
                    constructOwner.flag(new ObjectUpdateFlag(construct, true, true));
                    removeOwner.flag(new ObjectUpdateFlag(remove, false, true));
                    return true;
				}
			});
		}
		return true;
	}

	/**
	 * Replaces a scenery temporarily.
	 *
	 * @param remove       The object to remove.
	 * @param construct    The object to add.
	 * @param restoreTicks The amount of ticks before the object gets restored.
	 * @return {@code True} if successful.
	 */
	public static boolean replace(Scenery remove, Scenery construct, int restoreTicks) {
		return replace(remove, construct, restoreTicks, true);
	}

	/**
	 * Replaces a scenery temporarily.
	 *
	 * @param remove       The object to remove.
	 * @param construct    The object to add.
	 * @param restoreTicks The amount of ticks before the object gets restored.
	 * @return {@code True} if successful.
	 */
	public static boolean replace(Scenery remove, Scenery construct, int restoreTicks, final boolean clip) {
		if (!clip) {
			return replaceClientSide(remove, construct, restoreTicks);
		}
		remove = remove.getWrapper();
        final BuildRegionChunk externalOwner = RegionManager.getRegionPlane(remove.getLocation()).resolveExternalOwner(remove);
		Scenery current = LandscapeParser.removeScenery(remove);
		if (current == null) {
			return false;
		}
		if (current.getRestorePulse() != null) {
			current.getRestorePulse().stop();
			current.setRestorePulse(null);
		}
		if (current instanceof Constructed) {
			Scenery previous = ((Constructed) current).getReplaced();
			if (previous != null && previous.equals(construct)) {
				// Shouldn't happen.
				throw new IllegalStateException("Can't temporarily replace an already temporary object!");
			}
		}
		final Constructed constructed = construct.asConstructed();
		constructed.setReplaced(current);
		LandscapeParser.addScenery(constructed, ownerFor(externalOwner, current, constructed));
		update(current, constructed);
		if (restoreTicks < 0) {
			return true;
		}
		final BuildRegionChunk retained = ownerFor(externalOwner, current, constructed);
		final RegionChunk owner = retained != null ? retained : RegionManager.getRegionChunk(constructed.getLocation());
		constructed.setRestorePulse(new Pulse(restoreTicks) {
			@Override
			public boolean pulse() {
				if (constructed.getRestorePulse() == this && ownsSlot(owner, constructed)) {
                    constructed.setRestorePulse(null);
                    replace(constructed, constructed.getReplaced());
                }
				return true;
			}
		});
		GameWorld.getPulser().submit(constructed.getRestorePulse());
		return true;
	}

	/**
	 * Replace with temp before new boolean.
	 *
	 * @param remove       the remove
	 * @param temporary    the temporary
	 * @param construct    the construct
	 * @param restoreTicks the restore ticks
	 * @param clip         the clip
	 * @return the boolean
	 */
	public static boolean replaceWithTempBeforeNew(Scenery remove, Scenery temporary, Scenery construct, int restoreTicks, final boolean clip) {
		if (!clip) {
			return replaceClientSide(remove, temporary, restoreTicks);
		}
		remove = remove.getWrapper();
        final BuildRegionChunk externalOwner = RegionManager.getRegionPlane(remove.getLocation()).resolveExternalOwner(remove);
		Scenery current = LandscapeParser.removeScenery(remove);
		if (current == null) {
			return false;
		}
		if (current.getRestorePulse() != null) {
			current.getRestorePulse().stop();
			current.setRestorePulse(null);
		}
		if (current instanceof Constructed) {
			Scenery previous = ((Constructed) current).getReplaced();
			if (previous != null && previous.equals(temporary)) {
				throw new IllegalStateException("Can't temporarily replace an already temporary object!");
			}
		}
		final Constructed constructed = temporary.asConstructed();
		constructed.setReplaced(current);
		LandscapeParser.addScenery(constructed, ownerFor(externalOwner, current, constructed));
		update(current, constructed);
		if (restoreTicks < 0) {
			return true;
		}
		final BuildRegionChunk retained = ownerFor(externalOwner, current, constructed);
		final RegionChunk owner = retained != null ? retained : RegionManager.getRegionChunk(constructed.getLocation());
		constructed.setRestorePulse(new Pulse(restoreTicks) {
			@Override
			public boolean pulse() {
				if (constructed.getRestorePulse() == this && ownsSlot(owner, constructed)) {
                    constructed.setRestorePulse(null);
                    replace(constructed, construct);
                }
				return true;
			}
		});
		GameWorld.getPulser().submit(constructed.getRestorePulse());
		return true;
	}

	/**
	 * Adds a scenery.
	 *
	 * @param object The object to add.
	 * @return {@code True} if successful.
	 */
	public static Constructed add(Scenery object) {
		return add(object, -1);
	}

	/**
	 * Adds a scenery.
	 *
	 * @param object The object to add.
	 * @param ticks  The amount of ticks this object should last for (-1 for
	 *               permanent).
	 * @return {@code True} if successful.
	 */
	public static Constructed add(Scenery object, int ticks, final GroundItem... items) {
		object = object.getWrapper();
		final Constructed constructed = object.asConstructed();
		LandscapeParser.addScenery(constructed);
		update(constructed);
		if (ticks > -1) {
			final RegionChunk owner = RegionManager.getRegionChunk(constructed.getLocation());
            constructed.setRestorePulse(new Pulse(ticks, object) {
				@Override
				public boolean pulse() {
					if (constructed.getRestorePulse() != this || !ownsSlot(owner, constructed)) return true;
                    constructed.setRestorePulse(null);
                    if (!remove(constructed)) return true;
					if (items != null) {
						for (int i = 0; i < items.length; i++) {
							GroundItemManager.create(items[i]);
						}
					}
					return true;
				}
			});
            GameWorld.getPulser().submit(constructed.getRestorePulse());
		}
		return constructed;
	}

	/**
	 * Adds a scenery with a custom callback after it expires.
	 *
	 * @param object  The scenery object to add.
	 * @param ticks   The lifetime in game ticks.
	 * @param onDecay The callback to run after the object expires.
	 * @return The constructed object.
	 */
	public static Constructed add(Scenery object, int ticks, Runnable onDecay) {
		final Scenery wrapped = object.getWrapper();
		final Constructed constructed = wrapped.asConstructed();
		LandscapeParser.addScenery(constructed);
		update(constructed);

		if (ticks > -1) {
			final RegionChunk owner = RegionManager.getRegionChunk(constructed.getLocation());
            constructed.setRestorePulse(new Pulse(ticks, wrapped) {
				@Override
				public boolean pulse() {
					if (constructed.getRestorePulse() != this || !ownsSlot(owner, constructed)) return true;
                    constructed.setRestorePulse(null);
                    if (!remove(constructed)) return true;
					if (onDecay != null) {
						try {
							onDecay.run();
						} catch (Exception e) {
							log(this.getClass(), Log.ERR, "Failed to run scenery decay callback for: " + wrapped);
						}
					}
					return true;
				}
			});
            GameWorld.getPulser().submit(constructed.getRestorePulse());
		}

		return constructed;
	}

	public static boolean removeAll(int objectId, Location southWest, Location northEast) {
		if (southWest.getX() > northEast.getX() || southWest.getY() > northEast.getY())
			return false;

		int differenceX = northEast.getX() - southWest.getX();
		int differenceY = northEast.getY() - southWest.getY();

		for (int x = 0; x <= differenceX; x++) {
			for (int y = 0; y <= differenceY; y++){
				Scenery object = new Scenery(objectId, Location.create(southWest.getX() + x, southWest.getY() + y, southWest.getZ()));
				remove(object);
			}
		}
		return true;
	}

	/**
	 * Removes a scenery.
	 *
	 * @param object The object to remove.
	 * @return {@code True} if successful.
	 */
	public static boolean remove(Scenery object) {
		if (object == null) {
			return false;
		}
		object = object.getWrapper();
		Scenery current = LandscapeParser.removeScenery(object);
		if (current == null) {
			return false;
		}
        cancelRestore(current);
		update(current);
		return true;
	}

	/**
	 * Removes a scenery.
	 *
	 * @param object       the object.
	 * @param respawnTicks the respawn ticks.
	 * @return {@code True}if removed.
	 */
	public static boolean remove(final Scenery object, int respawnTicks) {
        if (object == null) return false;
        final Scenery target = object.getWrapper();
        // Resolved before removal: a removed Constructed no longer has a discoverable owner.
        final BuildRegionChunk externalOwner = RegionManager.getRegionPlane(target.getLocation()).resolveExternalOwner(target);
        Scenery current = LandscapeParser.removeScenery(target);
        if (current == null) return false;
        cancelRestore(current);
        update(current);
        if (respawnTicks < 0) return true;
        final Location location = current.getLocation();
        final RegionChunk owner = externalOwner != null ? externalOwner : RegionManager.getRegionChunk(location);
        final int x = location.getLocalX() & 7, y = location.getLocalY() & 7;
        final int layer = RegionChunk.sceneryLayer(current.getType());
        final boolean dynamic = owner instanceof BuildRegionChunk;
        final Scenery marker = dynamic ? null : owner.getLayer(x, y, layer);
        Pulse respawn = new Pulse(respawnTicks) {
            @Override
            public boolean pulse() {
                if (dynamic) ((BuildRegionChunk) owner).untrackDetachedTimer(this);
                if (externalOwner != null) {
                    if (!externalOwner.isInstalled()) return true;
                    if (!(current instanceof Constructed)
                            && (!externalOwner.ownsExternal(current) || current.isRenderable())) return true;
                    if (isLayerTaken(externalOwner, location, layer)) return true;
                    LandscapeParser.addScenery(current, externalOwner);
                    SceneryBuilder.update(current);
                    return true;
                }
                if (!isCurrentChunk(owner, location)) return true;
                if (!dynamic) {
                    if (marker == null || marker.isRenderable() || owner.getLayer(x, y, layer) != marker) return true;
                } else {
                    for (Scenery candidate : owner.getObjects(x, y)) {
                        // Hidden originals stay in the chunk and must not block their own respawn.
                        if (candidate != null && candidate.isRenderable()
                                && RegionChunk.sceneryLayer(candidate.getType()) == layer) return true;
                    }
                }
                LandscapeParser.addScenery(current);
                SceneryBuilder.update(current);
                return true;
            }
        };
        if (dynamic) ((BuildRegionChunk) owner).trackDetachedTimer(respawn);
        GameWorld.getPulser().submit(respawn);
        return true;
	}

	/**
	 * Updates the scenery on all the player's screen.
	 *
	 * @param objects The scenerys.
	 */
	public static void update(Scenery... objects) {
		for (Scenery o : objects) {
			if (o == null) {
				continue;
			}
			Location location = o.getLocation();
            Region region = RegionManager.peekRegion(location.getX() >> 6, location.getY() >> 6);
            if (region == null || !region.isLoaded()) continue;
            RegionChunk destination = region.getPlanes()[location.getZ()].getChunks()
                    [location.getLocalX() >> 3][location.getLocalY() >> 3];
            if (destination != null) destination.flag(new ObjectUpdateFlag(o, !o.isActive()));
		}
	}
}
