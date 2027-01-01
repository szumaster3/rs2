package content.region.kandarin.witchaven.plugin

import core.api.MapArea
import core.game.world.map.zone.ZoneBorders

class WitchavenDungeon : MapArea {
    private val perfectGoldMineArea = ZoneBorders(2728, 9696, 2742, 9681)
    override fun defineAreaBorders(): Array<ZoneBorders> = arrayOf(perfectGoldMineArea)
}
