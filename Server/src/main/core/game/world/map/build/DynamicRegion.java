package core.game.world.map.build;

import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.music.MusicZone;
import core.game.node.item.GroundItem;
import core.game.node.item.GroundItemManager;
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

        ZoneBorders border = findZoneBorders((copy.getNorthEastX() - copy.getSouthWestX()) >> 3, (copy.getNorthEastY() - copy.getSouthWestY()) >> 3);
        RESERVED_AREAS.add(border);
        Location l = Location.create(border.getSouthWestX(), border.getSouthWestY(), 0);
        List<DynamicRegion> regions = new ArrayList<>(20);
        for (int x = copy.getSouthWestX() >> 6; x < copy.getNorthEastX() >> 6; x++) {
            for (int y = copy.getSouthWestY() >> 6; y < copy.getNorthEastY() >> 6; y++) {
                int regionId = x << 8 | y;
                Location loc = l.transform((x - baseX) << 6, (y - baseY) << 6, 0);
                DynamicRegion region = new DynamicRegion(regionId, loc.getX() >> 6, loc.getY() >> 6);
                region.setBorders(border);
                Region r = RegionManager.forId(region.getId());
                if (r != null) {
                    for (int z = 0; z < 4; z++) {
                        region.getPlanes()[z].getPlayers().addAll(r.getPlanes()[z].getPlayers());
                        region.getPlanes()[z].getNpcs().addAll(r.getPlanes()[z].getNpcs());
                    }
                }
                RegionManager.addRegion(region.getId(), region);
                regions.add(region);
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
    }

    /**
     * Finds and reserves borders for a new dynamic region area.
     *
     * @param sizeX The x-size of the region (in chunks).
     * @param sizeY The y-size of the region (in chunks).
     * @return The zone borders.
     */
    public static ZoneBorders reserveArea(int sizeX, int sizeY) {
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
    public static ZoneBorders findZoneBorders(int sizeX, int sizeY) {
        int x = 0;
        int y = 0;
        int count = 0;
        if (sizeX <= 0 || sizeY <= 0) throw new IllegalArgumentException("Invalid dynamic area size");
        int width = ((sizeX + 7) >> 3) << 6;
        int height = ((sizeY + 7) >> 3) << 6;
        if (width < 64) {
            width = 64;
        }
        if (height < 64) {
            height = 64;
        }
        while (true) {
            int endX = x + width;
            int endY = y + height;
            boolean reserved = false;
            for (ZoneBorders b : RESERVED_AREAS) {
                if (x <= b.getNorthEastX() && endX >= b.getSouthWestX()
                        && y <= b.getNorthEastY() && endY >= b.getSouthWestY()) {
                    reserved = true;
                    break;
                }
            }
            if (!reserved) {
                return new ZoneBorders(x, y, endX, endY);
            }
            if (++count % 15 == 0) {
                y += 64;
                x = 0;
            } else {
                x += 64;
            }
        }
    }

    /**
     * Copies (but does not initialize) a region.
     *
     * @param regionId The id of the region to copy.
     * @param to       The location to copy the region to.
     * @return The {@code DynamicRegion} object.
     */
    public static DynamicRegion copy(int regionId, Location to) {
        DynamicRegion region = new DynamicRegion(regionId, to.getRegionX() >> 3, to.getRegionY() >> 3);
        region.initializeCopy();
        region.copyChunks();
        return region;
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
        Region.load(DynamicRegion.this);
        RegionPlane p = getPlanes()[z];
        RegionChunk previous = p.getChunks()[x][y];
        if (previous instanceof BuildRegionChunk) {
            ((BuildRegionChunk) previous).removeCopiedClipping();
        }
        for (int dx = 0; dx < RegionChunk.SIZE; dx++) {
            for (int dy = 0; dy < RegionChunk.SIZE; dy++) {
                if (previous != null) {
                    for (Scenery object : previous.getObjects(dx, dy)) {
                        if (object != null && object.isRenderable()) {
                            Location loc = object.getLocation();
                            LandscapeParser.removeClippingFlagsFor(p, loc.getLocalX(), loc.getLocalY(), object);
                        }
                    }
                }
                p.getObjects()[(x << 3) + dx][(y << 3) + dy] = null;
            }
        }
        setChunk(z, x, y, chunk);
        if (chunk == null) {
            for (int i = x << 3; i < (x + 1) << 3; i++) {
                for (int j = y << 3; j < (y + 1) << 3; j++) {
                    p.getFlags().invalidateFlag(i, j);
                    p.getProjectileFlags().invalidateFlag(i, j);
                    p.getFlags().getLandscape()[i][j] = false;
                }
            }
        } else {
            Region.load(fromRegion);
            Location l = chunk.getBase();
            RegionPlane rp = fromRegion.getPlanes()[l.getZ()];
            chunk.rebuildFlags(rp);
        }
    }

    @Override
    public boolean flagInactive(boolean force) {
        if (!permanent) {
            if (parentRegion != null && parentRegion.isActive()) {
                parentRegion.checkInactive();
                return false;
            }
            if (linked != null) {
                for (DynamicRegion r : linked) {
                    if (!r.isInactive(false)) {
                        return false;
                    }
                }
            }
            if (!super.flagInactive(force)) {
                return false;
            }
            for (RegionPlane plane : getPlanes()) {
                for (NPC npc : new ArrayList<>(plane.getNpcs())) {
                    npc.clear();
                }
                for (RegionChunk[] chunks : getChunks()[plane.getPlane()]) {
                    for (RegionChunk chunk : chunks) {
                        if (chunk != null) {
                            for (Iterator<GroundItem> it = chunk.getItems().iterator(); it.hasNext(); ) {
                                GroundItemManager.getItems().remove(it.next());
                            }
                        }
                    }
                }
            }
            RESERVED_AREAS.remove(borders);
            if (multicombat) {
                toggleMulticombat();
            }
            boolean allLinkedInactive = true;
            if (linked != null) {
                for (DynamicRegion r : linked) {
                    allLinkedInactive &= r.flagInactive(force);
                }
            }
            return allLinkedInactive;
        } else {
            return true;
        }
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
