package core.game.node.entity.combat.graves

import content.data.Quests
import core.cache.def.impl.DataMap

enum class GraveType(val text: String) {
    MemorialPlaque("In memory of @name,<br>who died here."),
    Flag(MemorialPlaque.text),
    SmallGravestone("In loving memory of our dear friend @name,<br>who died in this place @mins ago."),
    OrnateGravestone(SmallGravestone.text),
    FontofLife("In your travels, pause awhile to remember @name,<br>who passed away at this spot."),
    Stele(FontofLife.text),
    SymbolofSaradomin("@name,<br>an enlightened servant of Saradomin,<br>perished in this place."),
    SymbolofZamorak("@name,<br>a most bloodthirsty follower of Zamorak,<br>perished in this place."),
    SymbolofGuthix("@name,<br>who walked with the Balance of Guthix,<br>perished in this place."),
    SymbolofBandos("@name,<br>a vicious warrior dedicated to Bandos,<br>perished in this place."),
    SymbolofArmadyl("@name,<br>a follower of the Law of Armadyl,<br>perished in this place."),
    AncientZarosSymbol("@name,<br>servant of the Unknown Power,<br>perished in this place."),
    AngelofDeath("Ye frail mortals who gaze upon this sight, forget not<br>the fate of @name, once mighty, now<br>surrendered to the inescapable grasp of destiny.<br>Requiescat in pace.");

    val npcId: Int
        get() = npcMap.getInt(ordinal)

    val cost: Int
        get() = costMap.getInt(ordinal)

    val duration: Int
        get() = when (this)
        {
            MemorialPlaque, Flag -> 2
            SmallGravestone -> 2
            OrnateGravestone -> 3
            FontofLife, Stele -> 4
            SymbolofSaradomin, SymbolofZamorak, SymbolofGuthix,
            SymbolofBandos, SymbolofArmadyl, AncientZarosSymbol -> 4
            AngelofDeath -> 5
        }

    val isMembers: Boolean
        get() = this != MemorialPlaque &&
                this != Flag &&
                this != SmallGravestone &&
                this != OrnateGravestone

    val prerequisite: String?
        get() = when (this)
        {
            SymbolofBandos     -> Quests.LAND_OF_THE_GOBLINS.questName
            SymbolofArmadyl    -> Quests.TEMPLE_OF_IKOV.questName
            AncientZarosSymbol -> Quests.DESERT_TREASURE.questName
            else -> null
        }

    companion object {
        val npcMap: DataMap = DataMap.get(1098)
        val costMap: DataMap = DataMap.get(1101)

        val DEFAULT: GraveType = MemorialPlaque

        val ids: IntArray = values()
            .flatMap { listOf(it.npcId, it.npcId + 1, it.npcId + 2) }
            .distinct()
            .toIntArray()
    }
}