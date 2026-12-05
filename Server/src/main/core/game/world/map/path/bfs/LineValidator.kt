/*
 * Based on rsmod pathfinder (c) 2020 RS Mod, ISC License.
 * Permission to use, copy, modify, and/or distribute this software for any purpose
 * with or without fee is hereby granted, provided that the above copyright notice
 * and this permission notice appear in all copies.
 *//*
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
@file:Suppress("MemberVisibilityCanBePrivate", "DuplicatedCode")

package core.game.world.map.path.bfs

import core.game.node.Node
import core.game.world.map.Direction
import core.game.world.map.Point
import core.game.world.map.RegionManager
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.Path
import core.game.world.map.path.EntityCollision
import core.game.world.map.path.bfs.flag.CollisionFlag.OBJECT_PROJECTILE_BLOCKER
import core.game.world.map.path.bfs.flag.CollisionFlag.PROJECTILE_TRAVERSAL_EXTRA

internal object LineValidator {

    private val projectileFlags = ClipMaskSupplier { z, x, y ->
        // Walking clipping may load the region and populate its projectile flags.
        val clipping = RegionManager.getClippingFlag(z, x, y)
        RegionManager.getProjectileFlag(z, x, y) or (clipping and OBJECT_PROJECTILE_BLOCKER)
    }
    private val projectileSteps = StepValidator(projectileFlags)

    fun hasLineOfSight(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int,
        source: Node? = null, target: Node? = null
    ): Boolean {
        val steps = if (EntityCollision.hasProjectileBlockers()) {
            StepValidator(ClipMaskSupplier { level, x, y ->
                val flags = projectileFlags.getClippingFlag(level, x, y)
                if (EntityCollision.blocksProjectile(level, x, y, source, target)) {
                    flags or OBJECT_PROJECTILE_BLOCKER
                } else flags
            })
        } else projectileSteps
        return trace(srcX, srcY, z, destX, destY, steps, 1, PROJECTILE_TRAVERSAL_EXTRA, null)
    }

    /**
     * Traces a projectile-style movement route using map clipping only.
     */
    fun traceProjectilePath(srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int, path: Path): Boolean {
        return trace(srcX, srcY, z, destX, destY, projectileSteps, 1, PROJECTILE_TRAVERSAL_EXTRA, path)
    }

    fun hasLineOfWalk(
        srcX: Int, srcY: Int, z: Int, destX: Int, destY: Int, steps: StepValidator, size: Int, path: Path
    ): Boolean {
        return trace(srcX, srcY, z, destX, destY, steps, size, 0, path)
    }

    private fun trace(
        srcX: Int,
        srcY: Int,
        z: Int,
        destX: Int,
        destY: Int,
        steps: StepValidator,
        size: Int,
        extraFlag: Int,
        path: Path?
    ): Boolean {
        val deltaX = destX - srcX
        val deltaY = destY - srcY
        val travelEast = deltaX >= 0
        val travelNorth = deltaY >= 0
        val offsetX = if (travelEast) 1 else -1
        val offsetY = if (travelNorth) 1 else -1
        var currX = srcX
        var currY = srcY
        while (currX != destX || currY != destY) {
            val stepX = if (currX == destX) 0 else offsetX
            val stepY = if (currY == destY) 0 else offsetY
            if (!steps.canTravel(z, currX, currY, stepX, stepY, size, extraFlag)) {
                return false
            }
            currX += stepX
            currY += stepY
            path?.points?.add(Point(currX, currY, Direction.getDirection(stepX, stepY)))
        }
        return true
    }
}
