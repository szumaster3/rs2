package core.game.node.entity.player.info

import core.game.world.map.Location

class ClientReports {
    var focused: Boolean? = null
    var cameraYaw: Int? = null
    var cameraPitch: Int? = null
    var lastClick: String? = null
    var hostPingMillis: Int? = null
    var brightness: Int? = null
    var effectsVolume: Int? = null
    var musicVolume: Int? = null
    var areaVolume: Int? = null
    var keyPresses = 0L
    var mouseMoves = 0L
    var completedMapBuilds = 0L
    var desktopMapLoads = 0L
    var lastMapSelection: Location? = null
}
