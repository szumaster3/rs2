package core.game.system.command.sets

import core.api.sendMessage
import core.api.utils.PlayerCamera
import core.game.system.command.Privilege
import core.game.world.map.RegionManager
import core.plugin.Initializable

@Initializable
class CameraCommandSet : CommandSet(Privilege.ADMIN) {

    override fun defineCommands() {

        /*
         * Command for setting the camera
         * pitch and yaw angles.
         */
        define(
            name = "anglecam",
            privilege = Privilege.ADMIN,
            usage = "::anglecam <lt>Pitch<gt> <lt>Yaw<gt>",
            description = "Sets the camera pitch and yaw angles.",
        ) { player, args ->
            val pitch = args.getOrNull(1)?.toIntOrNull() ?: return@define
            val yaw   = args.getOrNull(2)?.toIntOrNull() ?: return@define

            if (pitch !in 128..384 || yaw !in 0..2047) {
                sendMessage(player, "Pitch must be 128-384 and yaw must be 0-2047.")
                return@define
            }

            sendMessage(
                player,
                "<col=8e7cc3><shad=000000>CAMERA ANGLE | settings:[pitch:$pitch, yaw:$yaw]</shad></col>",
            )
            PlayerCamera(player).forceAngle(pitch, yaw)
        }

        /*
         * Command for positioning the
         * camera to the given region-local coordinates.
         */

        define(
            name = "poscam",
            privilege = Privilege.ADMIN,
            usage = "::poscam <lt>Region X<gt> <lt>Region Y<gt> [<lt>Height<gt>]",
            description = "Positions the camera to the given region-local coordinates.",
        ) { player, args ->
            val regionX = args.getOrNull(1)?.toIntOrNull() ?: return@define
            val regionY = args.getOrNull(2)?.toIntOrNull() ?: return@define
            var height = 300

            if (args.size > 3) {
                height = args[3].toIntOrNull() ?: return@define
            }

            val region = RegionManager.forId(player.location.getRegionId())
            val base = region.baseLocation

            val globalLoc = base.transform(regionX, regionY, 0)
            sendMessage(
                player,
                "<col=8e7cc3><shad=000000>CAMERA POSITION | loc:[$regionX, $regionY] settings:[height:$height]</shad></col>",
            )
            PlayerCamera(player).setPosition(globalLoc.x, globalLoc.y, height)
        }

        /*
         * Command for moving the camera
         * smoothly to the given region-local coordinates.
         */

        define(
            name = "movcam",
            privilege = Privilege.ADMIN,
            usage = "::movcam <lt>Region X<gt> <lt>Region Y<gt> [<lt>Height<gt> <lt>Speed<gt>]",
            description = "Moves the camera to the given region-local coordinates.",
        ) { player, args ->
            val regionX = args.getOrNull(1)?.toIntOrNull() ?: return@define
            val regionY = args.getOrNull(2)?.toIntOrNull() ?: return@define
            var height = 300
            var speed = 100

            if (args.size > 3) {
                height = args[3].toIntOrNull() ?: return@define
            }

            if (args.size > 4) {
                speed = args[4].toIntOrNull() ?: return@define
            }

            val region = RegionManager.forId(player.location.getRegionId())
            val base = region.baseLocation

            val globalLoc = base.transform(regionX, regionY, 0)
            sendMessage(
                player,
                "<col=8e7cc3><shad=000000>CAMERA MOVE | loc:[$regionX, $regionY] settings:[height:$height, speed:$speed]</shad></col>",
            )
            PlayerCamera(player).panTo(globalLoc.x, globalLoc.y, height, speed)
        }

        /*
         * Command for rotating the camera
         * to face the given region-local coordinates.
         */

        define(
            name = "rotcam",
            privilege = Privilege.ADMIN,
            usage = "::rotcam <lt>Region X<gt> <lt>Region Y<gt> [<lt>Height<gt> <lt>Speed<gt>]",
            description = "Rotates the camera to face the given region-local coordinates.",
        ) { player, args ->
            val regionX = args.getOrNull(1)?.toIntOrNull() ?: return@define
            val regionY = args.getOrNull(2)?.toIntOrNull() ?: return@define
            var height = 300
            var speed = 100

            if (args.size > 3) {
                height = args[3].toIntOrNull() ?: return@define
            }

            if (args.size > 4) {
                speed = args[4].toIntOrNull() ?: return@define
            }

            val region = RegionManager.forId(player.location.getRegionId())
            val base = region.baseLocation

            val globalLoc = base.transform(regionX, regionY, 0)
            sendMessage(
                player,
                "<col=8e7cc3><shad=000000>CAMERA ROTATE | loc:[$regionX, $regionY] settings:[height:$height, speed:$speed]</shad></col>",
            )
            PlayerCamera(player).rotateTo(globalLoc.x, globalLoc.y, height, speed)
        }

        /*
         * Command for shaking the camera
         * with a given type and optional parameters.
         */

        define(
            name = "shakecam",
            privilege = Privilege.ADMIN,
            usage = "::shakecam <lt>Type (0-4)<gt> [<lt>Jitter<gt> <lt>Amplitude<gt> <lt>Frequency<gt> <lt>Speed<gt>]",
            description = "Type (0-4) Jitter, Amplitude, Frequency (0-255)",
        ) { player, args ->
            val cameraMovementType = args.getOrNull(1)?.toIntOrNull() ?: return@define
            if (cameraMovementType < 0 || cameraMovementType > 4) {
                return@define
            }
            // Type [0-4] Jit: 0 Amp: 0 Freq: 128 Speed: 2
            var jitter = 0
            var amplitude = 0
            var frequency = 128
            var speed = 2

            if (args.size > 2) {
                jitter = args[2].toIntOrNull() ?: return@define
            }

            if (args.size > 3) {
                amplitude = args[3].toIntOrNull() ?: return@define
            }

            if (args.size > 4) {
                frequency = args[4].toIntOrNull() ?: return@define
            }

            if (args.size > 5) {
                speed = args[5].toIntOrNull() ?: return@define
            }

            sendMessage(
                player,
                "<col=8e7cc3><shad=000000>CAMERA SHAKE | type:$cameraMovementType settings:[jit:$jitter, amp:$amplitude, freq:$frequency, speed:$speed]</shad></col>",
            )
            PlayerCamera(player).shake(cameraMovementType, jitter, amplitude, frequency, speed)
        }

        /*
         * Command for resetting the camera to its default position.
         */

        define(
            name = "resetcam",
            privilege = Privilege.ADMIN,
            usage = "::resetcam",
            description = "Resets the current camera position."
        ) { player, _ ->
            sendMessage(player, "<col=8e7cc3><shad=000000>CAMERA RESET</shad></col>")
            PlayerCamera(player).reset()
        }
    }
}
