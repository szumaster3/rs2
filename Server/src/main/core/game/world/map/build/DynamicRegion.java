package core.game.world.map.build;

import core.cache.Cache;
import core.cache.CacheFileManager;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.music.MusicZone;
import core.game.node.scenery.Scenery;
import core.game.world.map.*;
import core.game.world.map.zone.RegionZone;
import core.game.world.map.zone.ZoneBorders;
import core.game.world.map.zone.impl.MultiwayCombatZone;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Represents a dynamically constructed region.
 *
 * @author Emperor
 */
public final class DynamicRegion extends Region {

    /**
     * World coordinate limits and instance partition.
     */
    public static final int WORLD_SIZE = 1 << 14;
    public static final int INSTANCE_START_X = 6400;

    /**
     * The reserved areas.
     */
    private static final List<ZoneBorders> RESERVED_AREAS = new ArrayList<>(20);

    /**
     * The region id of the copied region.
     */
    private final int regionId;

    /**
     * The region chunks.
     */
    private final RegionChunk[][][] chunks;

    /**
     * The zone borders.
     */
    private ZoneBorders borders;

    /**
     * If the dynamic region is a multiway combat zone.
     */
    private boolean multicombat;

    /**
     * If the region is permanent.
     */
    private boolean permanent;

    /**
     * True only after successful lifecycle cleanup.
     */
    private boolean retired;

    /**
     * An array of linked regions.
     */
    private DynamicRegion[] linked;

    /**
     * The parent region (used for linking regions).
     */
    private DynamicRegion parentRegion;

    public ArrayList<NPC> NPCs = new ArrayList<>(10);

    /**
     * Constructs a new {@code DynamicRegion} {@code Object}.
     *
     * @param regionId The region id of the region to copy.
     * @param x        The x-coordinate.
     * @param y        The y-coordinate.
     */
    public DynamicRegion(int regionId, int x, int y) {
        super(x, y);
        this.regionId = regionId;
        this.chunks = new RegionChunk[4][SIZE >> 3][SIZE >> 3];
        RegionManager.resetFlags(getId());
    }

    public DynamicRegion(@NotNull ZoneBorders borders) {
        this(-1, borders.getSouthWestX() >> 6, borders.getSouthWestY() >> 6);
        setBorders(borders);
        setUpdateAllPlanes(true);
        RegionManager.addRegion(getId(), this);
    }

    /**
     * Creates a dynamic region copy of the region id.
     *
     * @param regionId The region id.
     * @return The dynamic region.
     */
    public static DynamicRegion create(int regionId) {
        int x = (regionId >> 8) << 6;
        int y = (regionId & 0xFF) << 6;
        return create(new ZoneBorders(x, y, x + SIZE, y + SIZE))[0];
    }

    /**
     * Creates a dynamic region copy of two regions and everything in between.
     *
     * @param regionOne The first region.
     * @param regionTwo The second/last region.
     * @return The new region.
     */
    public static DynamicRegion create(int regionOne, int regionTwo) {
        int x = (regionOne >> 8) << 6;
        int y = (regionOne & 0xFF) << 6;
        int x1 = (regionTwo >> 8) << 6;
        int y1 = (regionTwo & 0xFF) << 6;
        return create(new ZoneBorders(x, y, x1 + SIZE, y1 + SIZE))[0];
    }

    /**
     * Copies the zone into a new dynamic region.
     *
     * @param copy The zone to copy.
     * @return The dynamic region.
     */
    public static DynamicRegion[] create(ZoneBorders copy) {
        int baseX = copy.getSouthWestX() >> 6;
        int baseY = copy.getSouthWestY() >> 6;

        ZoneBorders border = reserveArea((copy.getNorthEastX() - copy.getSouthWestX()) >> 3, (copy.getNorthEastY() - copy.getSouthWestY()) >> 3);
        Location l = Location.create(border.getSouthWestX(), border.getSouthWestY(), 0);
        List<DynamicRegion> regions = new ArrayList<>(20);
        List<Runnable> rollback = new ArrayList<>();
        RegionManager.getLock().lock();
        try {
        for (int x = copy.getSouthWestX() >> 6; x < copy.getNorthEastX() >> 6; x++) {
            for (int y = copy.getSouthWestY() >> 6; y < copy.getNorthEastY() >> 6; y++) {
                int regionId = x << 8 | y;
                Location loc = l.transform((x - baseX) << 6, (y - baseY) << 6, 0);
                int destinationId = loc.getRegionId();
                rollback.add(RegionManager.snapshotRegionSlot(destinationId));
                DynamicRegion region = new DynamicRegion(regionId, loc.getX() >> 6, loc.getY() >> 6);
                region.setBorders(border);
                Region r = RegionManager.forId(region.getId());
                if (r != null) {
                    for (int z = 0; z < 4; z++) {
                        region.getPlanes()[z].getPlayers().addAll(r.getPlanes()[z].getPlayers());
                        region.getPlanes()[z].getNpcs().addAll(r.getPlanes()[z].getNpcs());
                    }
                }
                regions.add(region);
                RegionManager.addRegion(region.getId(), region);
            }
        }
        // Initialize every destination before scenery can clip across region boundaries.
        for (DynamicRegion region : regions) {
            region.initializeCopy();
        }
        for (DynamicRegion region : regions) {
            region.copyChunks();
        }
        for (Region r : regions) {
            for (int z = 0; z < 4; z++) {
                for (Player p : r.getPlanes()[z].getPlayers()) {
                    p.updateSceneGraph(false);
                }
            }
        }
        return regions.toArray(new DynamicRegion[regions.size()]);
        } catch (RuntimeException | Error failure) {
            boolean cleaned = true;
            for (DynamicRegion region : regions) {
                try {
                    if (RegionManager.peekRegion(region.getId() >> 8, region.getId() & 255) == region) {
                        RegionManager.removeRegion(region.getId());
                        cleaned &= region.isRetired();
                    }
                } catch (RuntimeException | Error cleanupFailure) {
                    cleaned = false;
                    failure.addSuppressed(cleanupFailure);
                }
            }
            if (cleaned) {
                for (int i = rollback.size() - 1; i >= 0; i--) rollback.get(i).run();
                releaseReservation(border);
            }
            throw failure;
        } finally {
            RegionManager.getLock().unlock();
        }
    }

    /**
     * Finds and reserves borders for a new dynamic region area.
     *
     * @param sizeX The x-size of the region (in chunks).
     * @param sizeY The y-size of the region (in chunks).
     * @return The zone borders.
     */
    public static synchronized ZoneBorders reserveArea(int sizeX, int sizeY) {
        ZoneBorders borders = findZoneBorders(sizeX, sizeY);
        RESERVED_AREAS.add(borders);
        return borders;
    }

    /**
     * Finds free borders for a new dynamic region area.
     *
     * @param sizeX The x-size of the region (in chunks).
     * @param sizeY The y-size of the region (in chunks).
     * @return The zone borders.
     */
    public static synchronized ZoneBorders findZoneBorders(int sizeX, int sizeY) {
        if (sizeX <= 0 || sizeY <= 0 || sizeX > (WORLD_SIZE - INSTANCE_START_X) / 8
                || sizeY > WORLD_SIZE / 8) {
            throw new IllegalArgumentException("Invalid dynamic area size");
        }
        int width = ((sizeX + 7) >> 3) << 6;
        int height = ((sizeY + 7) >> 3) << 6;
        CacheFileManager maps = Cache.getIndexes()[5];
        if (maps == null) throw new IllegalStateException("Map cache index unavailable");
        for (int y = 0; y <= WORLD_SIZE - height; y += SIZE) {
            for (int x = INSTANCE_START_X; x <= WORLD_SIZE - width; x += SIZE) {
                int endX = x + width;
                int endY = y + height;
                boolean reserved = false;
                for (ZoneBorders b : RESERVED_AREAS) {
                    // Preserve the existing inclusive-border separation between instances.
                    if (x <= b.getNorthEastX() && endX >= b.getSouthWestX()
                            && y <= b.getNorthEastY() && endY >= b.getSouthWestY()) {
                        reserved = true;
                        break;
                    }
                }
                if (!reserved && !containsStaticMap(maps, x, y, endX, endY)) {
                    return new ZoneBorders(x, y, endX, endY);
                }
            }
        }
        throw new IllegalStateException("No free dynamic region area");
    }

    /**
     * Do not overwrite cache-backed map squares, even in the instance partition.
     */
    private static boolean containsStaticMap(CacheFileManager maps, int x, int y, int endX, int endY) {
        for (int rx = x >> 6; rx < endX >> 6; rx++) {
            for (int ry = y >> 6; ry < endY >> 6; ry++) {
                if (maps.getArchiveId("m" + rx + "_" + ry) >= 0
                        || maps.getArchiveId("l" + rx + "_" + ry) >= 0) return true;
            }
        }
        return false;
    }

    /**
     * Initializes a blank destination without loading its source landscape twice.
     * Terrain and scenery clipping are supplied by the copied chunks.
     */
    private void initializeCopy() {
        for (RegionPlane plane : getPlanes()) {
            plane.getFlags().setLandscape(new boolean[SIZE][SIZE]);
        }
        setHasFlags(true);
        setLoaded(true);
    }

    /**
     * Copies the source region's chunks into this destination.
     */
    private void copyChunks() {
        int regionX = ((regionId >> 8) & 0xFF) << 6;
        int regionY = (regionId & 0xFF) << 6;
        Region base = RegionManager.forId(regionId);
        Region.load(base);
        for (int offsetX = 0; offsetX < 8; offsetX++) {
            for (int offsetY = 0; offsetY < 8; offsetY++) {
                int x = regionX + (offsetX << 3);
                int y = regionY + (offsetY << 3);
                for (int plane = 0; plane < 4; plane++) {
                    RegionChunk c = base.getPlanes()[plane].getRegionChunk(offsetX, offsetY);
                    if (c == null) {
                        replaceChunk(plane, offsetX, offsetY, null, base);
                        continue;
                    } else {
                        c = c.copy(getPlanes()[plane]);
                        c.setRotation(0);
                        c.setBase(Location.create(x, y, plane));
                        replaceChunk(plane, offsetX, offsetY, c, base);
                    }
                }
            }
        }
    }

    /**
     * Links regions with this region as parent region.
     *
     * @param regions The regions to link.
     * @warning This region will be flagged as active!
     */
    public void link(DynamicRegion... regions) {
        for (DynamicRegion r : regions) {
            r.parentRegion = this;
        }
        this.linked = regions;
        flagActive();
    }

    /**
     * Toggles the multiway combat flag.
     */
    public void toggleMulticombat() {
        if (multicombat) {
            for (Iterator<RegionZone> it = getRegionZones().iterator(); it.hasNext(); ) {
                if (it.next().getZone() == MultiwayCombatZone.getInstance()) {
                    it.remove();
                }
            }
            multicombat = false;
            return;
        }
        getRegionZones().add(new RegionZone(MultiwayCombatZone.getInstance(), borders));
        multicombat = true;
    }

    /**
     * Sets the music id for this region.
     *
     * @param musicId The music id.
     */
    public void setMusicId(int musicId) {
        getMusicZones().add(new MusicZone(musicId, borders));
    }

    /**
     * Whole-region rotation is not implemented safely.
     * Detached chunk rotation is supported by BuildRegionChunk.
     */
    public void rotate() {
        // Whole-region rotation must also relocate entities, scenery and clipping.
        // Do not silently corrupt the installed scene with descriptor-only rotation.
        throw new UnsupportedOperationException("Whole-region rotation is not supported; rotate detached chunks before installation");
    }

    /**
     * Sets a region chunk (without setting objects/clipping flags).
     *
     * @param z     The plane.
     * @param x     The chunk x (0-8).
     * @param y     The chunk y (0-8).
     * @param chunk The chunk to set.
     */
    public void setChunk(int z, int x, int y, RegionChunk chunk) {
        chunks[z][x][y] = chunk;
        getPlanes()[z].getChunks()[x][y] = chunk;
        if (chunk != null) {
            chunk.setCurrentBase(getBaseLocation().transform(x << 3, y << 3, z));
        }
        Viewport.invalidateChunks();
    }

    /**
     * Replaces a region chunk.
     *
     * @param z          The plane.
     * @param x          The x-coordinate of the chunk. (0-7)
     * @param y          The y-coordinate of the chunk. (0-7)
     * @param chunk      The chunk to replace with.
     * @param fromRegion The region the chunk is copied from.
     */
    public void replaceChunk(int z, int x, int y, RegionChunk chunk, Region fromRegion) {
        if (z < 0 || z >= 4 || x < 0 || x >= 8 || y < 0 || y >= 8) {
            throw new IllegalArgumentException("Invalid destination chunk coordinates");
        }
        if (retired) throw new IllegalStateException("Cannot replace chunks in a retired region");
        Region.load(DynamicRegion.this);
        RegionPlane p = getPlanes()[z];
        RegionChunk previous = p.getChunks()[x][y];
        if (previous == chunk && chunk != null) return;
        // One instance cannot occupy two slots: moving it would strand the first slot's clipping.
        if (chunk != null) {
            for (RegionChunk[] column : p.getChunks()) {
                for (RegionChunk installed : column) {
                    if (installed == chunk) {
                        throw new IllegalArgumentException("Chunk is already installed");
                    }
                }
            }
        }

        // Resolve source terrain before removing any destination contributions.
        RegionPlane source = null;
        if (chunk != null) {
            if (chunk.getPlane() != p || fromRegion == null || chunk.getBase() == null) {
                throw new IllegalArgumentException("Invalid source or destination plane");
            }
            Location base = chunk.getBase();
            if (base.getZ() < 0 || base.getZ() >= 4
                    || (base.getX() & 7) != 0 || (base.getY() & 7) != 0) {
                throw new IllegalArgumentException("Invalid source chunk base");
            }
            Region terrainRegion = fromRegion;
            if (fromRegion instanceof DynamicRegion) {
                Location current = chunk.getCurrentBase();
                if (current == null || current.getRegionId() != fromRegion.getId()
                        || current.getZ() < 0 || current.getZ() >= 4
                        || (current.getX() & 7) != 0 || (current.getY() & 7) != 0) {
                    throw new IllegalArgumentException("Invalid current source chunk base");
                }
                // copyTerrain uses template coordinates and the accumulated rotation.
                // Reading the installed instance would apply that rotation a second time.
                terrainRegion = RegionManager.forId(base.getRegionId());
                if (terrainRegion instanceof DynamicRegion) {
                    throw new IllegalArgumentException("Invalid dynamic chunk template region");
                }
            } else if (base.getRegionId() != fromRegion.getId()) {
                throw new IllegalArgumentException("Invalid source chunk base");
            }
            Region.load(terrainRegion);
            source = terrainRegion.getPlanes()[base.getZ()];
            if (!terrainRegion.isLoaded() || p.getFlags().getLandscape() == null) {
                throw new IllegalStateException("Chunk terrain is not initialized");
            }
        }
        // Everything that can reject the request has run; the destination is modified from here on.
        if (previous instanceof BuildRegionChunk) {
            ((BuildRegionChunk) previous).flagExternalChanges(true);
            ((BuildRegionChunk) previous).removeOwnedClipping();
            ((BuildRegionChunk) previous).cancelSceneryTimers();
        }
        for (int dx = 0; dx < RegionChunk.SIZE; dx++) {
            for (int dy = 0; dy < RegionChunk.SIZE; dy++) {
                if (previous != null && !(previous instanceof BuildRegionChunk)) {
                    for (Scenery object : previous.getObjects(dx, dy)) {
                        if (object != null && object.isRenderable()) {
                            Location loc = object.getLocation();
                            LandscapeParser.removeClippingFlagsFor(p, loc.getLocalX(), loc.getLocalY(), object);
                        }
                    }
                }
                p.clearStaticObject((x << 3) + dx, (y << 3) + dy);
            }
        }
        setChunk(z, x, y, chunk);
        if (chunk == null) {
            for (int i = x << 3; i < (x + 1) << 3; i++) {
                for (int j = y << 3; j < (y + 1) << 3; j++) {
                    // Invalidate terrain, not the retained scenery contribution ledger.
                    p.getFlags().invalidateFlag(i, j);
                    p.getProjectileFlags().invalidateFlag(i, j);
                    p.getFlags().getLandscape()[i][j] = false;
                }
            }
        } else {
            chunk.rebuildFlags(source);
            if (chunk instanceof BuildRegionChunk) {
                ((BuildRegionChunk) chunk).flagExternalChanges(false);
            }
        }
    }

    @Override
    public boolean flagInactive(boolean force) {
        if (retired) return true;
        if (permanent) return true;
        if (parentRegion != null && !parentRegion.retired) {
            parentRegion.checkInactive();
            return false;
        }
        List<DynamicRegion> group = new ArrayList<>();
        if (!collectInactiveGroup(group, force)) return false;
        // Preflight the complete linked tree before unloading any member.
        RuntimeException failure = null;
        boolean complete = true;
        for (DynamicRegion region : group) {
            try {
                if (!region.retireSingle(force)) complete = false;
            } catch (RuntimeException exception) {
                complete = false;
                if (failure == null) failure = exception;
                else if (failure != exception) failure.addSuppressed(exception);
            }
        }
        for (DynamicRegion region : group) {
            // Failed members remain registered and keep their reservation for retry.
            if (region.parentRegion != null && region.parentRegion.retired) region.parentRegion = null;
            if (!region.retired) continue;
            RegionManager.releaseDynamicReservation(region);
            region.linked = null;
            region.parentRegion = null;
            region.NPCs.clear();
        }
        if (failure != null) throw failure;
        return complete;
    }

    private boolean collectInactiveGroup(List<DynamicRegion> group, boolean force) {
        if (retired) return true;
        for (DynamicRegion member : group) if (member == this) return true;
        if (permanent || RegionManager.peekRegion(getId() >> 8, getId() & 255) != this
                || (!force && !isInactive(false))) return false;
        group.add(this);
        if (linked != null) {
            for (DynamicRegion region : linked) {
                if (!region.collectInactiveGroup(group, false)) return false;
            }
        }
        return true;
    }

    private boolean retireSingle(boolean force) {
        if (!super.flagInactive(force)) return false;
        for (RegionPlane plane : getPlanes()) {
            for (NPC npc : new ArrayList<>(plane.getNpcs())) npc.clear();
        }
        if (multicombat) toggleMulticombat();
        retired = true;
        return true;
    }

    public boolean isRetired() {
        return retired;
    }

    public static synchronized void releaseReservation(ZoneBorders border) {
        if (border != null) {
            RESERVED_AREAS.removeIf(candidate -> candidate == border);
        }
    }

    @Override
    public void flagActive() {
        if (!retired) super.flagActive();
    }

    @Override
    public int getRegionId() {
        return regionId;
    }

    /**
     * Gets the chunks.
     *
     * @return The chunks.
     */
    public RegionChunk[][][] getChunks() {
        return chunks;
    }

    /**
     * Releases the secondary chunk index after the region planes have been cleared.
     * The chunks themselves must be cleared by Region.unload before this call.
     */
    public void clearChunkReferences() {
        for (RegionChunk[][] plane : chunks) {
            for (RegionChunk[] column : plane) {
                java.util.Arrays.fill(column, null);
            }
        }
    }

    /**
     * Gets the borders.
     *
     * @return The borders.
     */
    public ZoneBorders getBorders() {
        return borders;
    }

    /**
     * Sets the borders.
     *
     * @param borders The borders to set.
     */
    public void setBorders(ZoneBorders borders) {
        this.borders = borders;
    }

    /**
     * Gets the multicombat.
     *
     * @return The multicombat.
     */
    public boolean isMulticombat() {
        return multicombat;
    }

    /**
     * Sets the multicombat.
     *
     * @param multicombat The multicombat to set.
     */
    public void setMulticombat(boolean multicombat) {
        this.multicombat = multicombat;
    }

    /**
     * Gets the permanent value.
     *
     * @return The permanent.
     */
    public boolean isPermanent() {
        return permanent;
    }

    /**
     * Sets the permanent value.
     *
     * @param permanent The permanent to set.
     */
    public void setPermanent(boolean permanent) {
        this.permanent = permanent;
    }

    /**
     * Gets the parentRegion value.
     *
     * @return The parentRegion.
     */
    public DynamicRegion getParent() {
        return parentRegion;
    }

    public void clear() {
        for (NPC n : NPCs) {
            n.clear();
        }
        NPCs.clear();
    }
}
