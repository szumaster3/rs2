package core.game.world

import content.global.bots.*
import core.api.StartupListener
import core.game.node.entity.combat.CombatStyle
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.game.bots.GeneralBotCreator
import core.game.bots.CombatBotAssembler
import core.game.bots.SkillingBotAssembler
import kotlin.random.Random
import core.game.system.task.Pulse
import core.game.world.repository.Repository
import core.ServerConstants
import core.api.log
import core.tools.Log

class ImmerseWorld : StartupListener {

    override fun startup() {
        if (GameWorld.settings?.enable_bots == true) {
            spawnBots()
        }
    }

    companion object {
        var assembler = CombatBotAssembler()
        var skillingBotAssembler = SkillingBotAssembler()

        private fun randomizeLocationInRanges(location: Location, xMin: Int, xMax: Int, yMin: Int, yMax: Int): Location {
            val newX = location.x + Random.nextInt(xMin, xMax)
            val newY = location.y + Random.nextInt(yMin, yMax)
            return Location(newX, newY, 0)
        }

        private var spawned = false

        fun spawnBots() {
            if (GameWorld.settings?.enable_bots != true || spawned) return
            spawned = true
            val groups = listOf<() -> Unit>(
                ::immerseSeersAndCatherby,
                ::immerseLumbridgeDraynor,
                ::immerseVarrock,
                ::immerseWilderness,
                ::immerseWildernessPvp,
                ::immerseFishingGuild,
                ::immerseAdventurer,
                ::immerseFalador,
                ::immerseGE
            )
            GameWorld.Pulser.submit(object : Pulse(1) {
                private var nextGroup = 0

                override fun pulse(): Boolean {
                    if (GameWorld.settings?.enable_bots != true) return true
                    groups[nextGroup++]()
                    return nextGroup == groups.size
                }
            })
        }

        fun immerseAdventurer() {
            repeat(GameWorld.settings?.max_adv_bots ?: 50) {
                GameWorld.Pulser.submit(object : Pulse(Random.nextInt(34, 667)) {
                    override fun pulse(): Boolean {
                        if (GameWorld.settings?.enable_bots == true && Repository.players.size < ServerConstants.MAX_PLAYERS - 1) {
                            spawn_adventurers()
                        }
                        return true
                    }
                })
            }
        }

        fun spawn_adventurers() {
            val lumbridge = Location.create(3221, 3219, 0)
            val tiers = listOf<CombatBotAssembler.Tier>(CombatBotAssembler.Tier.LOW, CombatBotAssembler.Tier.MED)
            if (Random.nextBoolean()) {
                GeneralBotCreator(
                    Adventurer(CombatStyle.MELEE),
                    assembler.meleeAdventurer(tiers.random(), randomizeLocationInRanges(lumbridge,-1,1,-1,1))
                )
            } else {
                GeneralBotCreator(
                    Adventurer(CombatStyle.RANGE),
                    assembler.rangeAdventurer(tiers.random(), randomizeLocationInRanges(lumbridge,-1,1,-1,1))
                )
            }
        }

        fun immerseFishingGuild() {
            val fishingGuild = Location.create(2604, 3421, 0)
            for (i in (0..4)) {
                GeneralBotCreator(SharkCatcher(), fishingGuild)
            }
        }

        fun immerseSeersAndCatherby() {
            GeneralBotCreator(
                SeersMagicTrees(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.AVERAGE, Location.create(2702, 3397, 0))
            )
            GeneralBotCreator(
                SeersFlax(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(2738, 3444, 0))
            )
            GeneralBotCreator(
                FletchingBankstander(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.AVERAGE, Location.create(2722, 3493, 0))
            )
            GeneralBotCreator(
                GlassBlowingBankstander(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.AVERAGE, Location.create(2807, 3441, 0))
            )
            GeneralBotCreator(LobsterCatcher(), Location.create(2805, 3435, 0))
        }

        fun immerseLumbridgeDraynor() {
            GeneralBotCreator(
                CowKiller(),
                assembler.produce(
                    CombatBotAssembler.Type.RANGE,
                    CombatBotAssembler.Tier.MED,
                    Location.create(3261, 3269, 0)
                )
            )
            GeneralBotCreator(
                CowKiller(),
                assembler.produce(
                    CombatBotAssembler.Type.MELEE,
                    CombatBotAssembler.Tier.LOW,
                    Location.create(3261, 3269, 0)
                )
            )
            GeneralBotCreator(
                CowKiller(),
                assembler.produce(
                    CombatBotAssembler.Type.MELEE,
                    CombatBotAssembler.Tier.MED,
                    Location.create(3257, 3267, 0)
                )
            )
            GeneralBotCreator(
                ManThiever(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(3235, 3213, 0))
            )
            GeneralBotCreator(
                FarmerThiever(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(3094, 3243, 0))
            )
            GeneralBotCreator(
                FarmerThiever(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(3094, 3243, 0))
            )
            GeneralBotCreator(
                DraynorWillows(),
                skillingBotAssembler.produce(
                    SkillingBotAssembler.Wealth.values().random(),
                    Location.create(3094, 3245, 0)
                )
            )
            GeneralBotCreator(
                DraynorWillows(),
                skillingBotAssembler.produce(
                    SkillingBotAssembler.Wealth.values().random(),
                    Location.create(3094, 3245, 0)
                )
            )
            GeneralBotCreator(
                DraynorWillows(),
                skillingBotAssembler.produce(
                    SkillingBotAssembler.Wealth.values().random(),
                    Location.create(3094, 3245, 0)
                )
            )
            GeneralBotCreator(
                DraynorFisher(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(3095, 3246, 0))
            )
            GeneralBotCreator(
                DraynorFisher(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(3095, 3246, 0))
            )
            GeneralBotCreator(
                DraynorFisher(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(3095, 3246, 0))
            )
        }

        fun immerseVarrock() {
            val WestBankIdlerBorders = ZoneBorders(3184, 3435, 3187, 3444)
            GeneralBotCreator(
                GlassBlowingBankstander(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.RICH, Location.create(3189, 3435, 0))
            )
            GeneralBotCreator(
                FletchingBankstander(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.AVERAGE, Location.create(3189, 3439, 0))
            )
            GeneralBotCreator(
                Idler(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.RICH, WestBankIdlerBorders.randomLoc)
            )
            GeneralBotCreator(
                GlassBlowingBankstander(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(3256, 3420, 0))
            )
            GeneralBotCreator(
                VarrockEssenceMiner(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(3253, 3420, 0))
            )
            GeneralBotCreator(
                VarrockSmither(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.RICH, Location.create(3189, 3436, 0))
            )
            GeneralBotCreator(
                NonBankingMiner(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(3182, 3374, 0))
            )
        }

        fun immerseWilderness() {
            val wilderness = Location.create(3092, 3493, 0)

            repeat(6) {
                GeneralBotCreator (
                    GreenDragonKiller(CombatStyle.MELEE),
                    assembler.assembleMeleeDragonBot(CombatBotAssembler.Tier.MED, wilderness)
                )
            }
        }

        fun immerseFalador() {
            GeneralBotCreator(
                CoalMiner(),
                skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, Location.create(3037, 9737, 0))
            )
			GeneralBotCreator(
				CannonballSmelter(),
				skillingBotAssembler.produce(SkillingBotAssembler.Wealth.AVERAGE, Location.create(3013, 3356, 0))
			)
        }

        private const val PVP_BOTS = 4
        private val pvpBots = mutableListOf<WildernessPvpBot>()

        fun immerseWildernessPvp() {
            if (GameWorld.settings?.wild_pvp_enabled != true || GameWorld.settings?.isMembers != true) return
            refillWildernessPvp()
            GameWorld.Pulser.submit(object : Pulse(50) {
                override fun pulse(): Boolean {
                    refillWildernessPvp()
                    return false
                }
            })
        }

        private fun refillWildernessPvp() {
            if (GameWorld.settings?.enable_bots != true || GameWorld.settings?.wild_pvp_enabled != true) return
            pvpBots.removeAll { !it.running || !it.bot.isActive }
            repeat(PVP_BOTS - pvpBots.size) {
                val spawn = WildernessPvpBot.findSpawnLocation(Location.create(3180, 3913, 0)) ?: return
                pvpBots += WildernessPvpBot.spawn(spawn, PvpVariant.values().random())
                log(this::class.java, Log.INFO, "PVP bot spawned at Location=[${spawn.x},${spawn.y},${spawn.z}]")
            }
        }

        private fun immerseGE() {
            spawnDoubleMoneyBot(false)
        }

        fun spawnDoubleMoneyBot(delay: Boolean) {
            if (GameWorld.settings?.enable_doubling_money_scammers != true) return
            if (GameWorld.settings?.enable_bots != true) return
            GameWorld.Pulser.submit(object : Pulse(if (delay) Random.nextInt(17, 12001) else 1) {
                override fun pulse(): Boolean {
                    if (GameWorld.settings?.enable_bots == true && GameWorld.settings?.enable_doubling_money_scammers == true) {
                        GeneralBotCreator(DoublingMoney(), skillingBotAssembler.produce(SkillingBotAssembler.Wealth.POOR, DoublingMoney.startingLocs.random()))
                    }
                    return true
                }
            })
        }
    }
}
