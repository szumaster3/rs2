package core.game.world.map.path

import core.game.node.Node
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.map.Point
import core.game.world.map.RegionManager
import org.rsmod.game.pathfinder.flag.CollisionFlag
import kotlin.math.abs
import kotlin.math.roundToInt

internal object ProjectileClipping {
    private val projectileFlags = ClipMaskSupplier { z, x, y ->
        val clipping = RegionManager.getClippingFlag(z, x, y)
        RegionManager.getProjectileFlag(z, x, y) or (clipping and PROJECTILE_MASK)
    }
    private val projectileSteps = LiveStepValidator(projectileFlags, CollisionStrategyProvider.Projectile)

    /**
     * Checks visibility between occupied tiles, optionally limiting the check to adjacent tiles.
     */
    @JvmStatic
    fun hasLineOfSight(source: Node, target: Node?, checkClose: Boolean = false): Boolean {
        if (target == null) return false
        val start = source.location ?: return false
        val end = target.location ?: return false
        val sourceWidth = if (source is Scenery) source.sizeX else source.size()
        val sourceHeight = if (source is Scenery) source.sizeY else sourceWidth
        val targetWidth = if (target is Scenery) target.sizeX else target.size()
        val targetHeight = if (target is Scenery) target.sizeY else targetWidth
        if (start.z != end.z || sourceWidth < 1 || sourceHeight < 1 || targetWidth < 1 || targetHeight < 1) return false
        val flags = sightFlags(source, target, start.z,
            minOf(start.x, end.x), minOf(start.y, end.y),
            maxOf(start.x + sourceWidth, end.x + targetWidth) - 1,
            maxOf(start.y + sourceHeight, end.y + targetHeight) - 1)
        for (srcX in start.x until start.x + sourceWidth) {
            for (srcY in start.y until start.y + sourceHeight) {
                for (destX in end.x until end.x + targetWidth) {
                    if (checkClose && abs(srcX - destX) > 1) continue
                    for (destY in end.y until end.y + targetHeight) {
                        if (checkClose && abs(srcY - destY) > 1) continue
                        if (hasLineOfSight(srcX, srcY, start.z, destX, destY, flags)) return true
                    }
                }
            }
        }
        return false
    }

    /**
     * Checks visibility between footprint tiles within the same approach distance.
     */
    fun hasLineOfSightWithin(source: Node, target: Node, width: Int, height: Int, range: Int): Boolean {
        val start = source.location ?: return false
        val end = target.location ?: return false
        val size = source.size()
        if (start.z != end.z || size < 1 || width < 1 || height < 1 || range < 0) return false
        val minX = maxOf(start.x, end.x - range)
        val maxX = minOf(start.x + size - 1, end.x + width - 1 + range)
        val minY = maxOf(start.y, end.y - range)
        val maxY = minOf(start.y + size - 1, end.y + height - 1 + range)
        if (minX > maxX || minY > maxY) return false
        val flags = sightFlags(source, target, start.z,
            minOf(minX, end.x), minOf(minY, end.y),
            maxOf(maxX, end.x + width - 1), maxOf(maxY, end.y + height - 1))
        for (x in minX..maxX) {
            for (y in minY..maxY) {
                for (tx in maxOf(end.x, x - range)..minOf(end.x + width - 1, x + range)) {
                    for (ty in maxOf(end.y, y - range)..minOf(end.y + height - 1, y + range)) {
                        if (hasLineOfSight(x, y, start.z, tx, ty, flags)) return true
                    }
                }
            }
        }
        return false
    }

    private fun sightFlags(
        source: Node?, target: Node?, plane: Int, minX: Int, minY: Int, maxX: Int, maxY: Int
    ): ClipMaskSupplier =
        if (EntityCollision.hasProjectileBlockers(source, target, plane, minX, minY, maxX, maxY)) {
            ClipMaskSupplier { level, x, y ->
                val tile = projectileFlags.getClippingFlag(level, x, y)
                if (EntityCollision.blocksProjectile(level, x, y, source, target)) {
                    tile or CollisionFlag.OBJECT_PROJECTILE_BLOCKER
                } else tile
            }
        } else projectileFlags

    /**
     * Checks visibility between two individual tiles using live world collision.
     */
    fun hasLineOfSight(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        source: Node? = null, target: Node? = null
    ): Boolean = hasLineOfSight(srcX, srcY, z, destX, destY, sightFlags(
        source, target, z, minOf(srcX, destX), minOf(srcY, destY), maxOf(srcX, destX), maxOf(srcY, destY)
    ))

    private const val PROJECTILE_MASK = 0x3FE00

    private fun hasLineOfSight(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int, flags: ClipMaskSupplier
    ): Boolean {
        val x = minOf(srcX, destX)
        val y = minOf(srcY, destY)
        val width = abs(srcX - destX) + 1
        val height = abs(srcY - destY) + 1
        return RegionClipping.query(flags, z, x, y, width, height, useWorld = flags === projectileFlags) {
                map, level, bx, by ->
            map.lines.hasLineOfSight(level, srcX - bx, srcY - by, destX - bx, destY - by, 1, 1, 1, 0)
        }
    }

    fun traceProjectilePath(srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int, size: Int, path: Path): Boolean =
        traceMovement(srcX, srcY, z, destX, destY, projectileSteps, size, CollisionFlag.OBJECT_PROJECTILE_BLOCKER or 0x1080000, path)

    /**
     * Builds adjacent, validated movement steps along the ray.
     */
    fun traceWalkingPath(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int, steps: LiveStepValidator, size: Int, path: Path
    ): Boolean = traceMovement(srcX, srcY, z, destX, destY, steps, size, 0, path)

    private fun traceMovement(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        steps: LiveStepValidator, size: Int, extraFlag: Int, path: Path
    ): Boolean {
        val dx = destX - srcX
        val dy = destY - srcY
        val count = maxOf(abs(dx), abs(dy))
        var x = srcX
        var y = srcY
        for (i in 1..count) {
            val nextX = srcX + (dx.toDouble() * i / count).roundToInt()
            val nextY = srcY + (dy.toDouble() * i / count).roundToInt()
            val sx = nextX - x
            val sy = nextY - y
            if (!steps.canTravel(z, x, y, sx, sy, size, extraFlag)) return false
            path.points.add(Point(nextX, nextY, Direction.getDirection(sx, sy)))
            x = nextX
            y = nextY
        }
        return true
    }
}
