# AFTERLAW

*The world has rules. Teach it new ones.*

AFTERLAW is a Minecraft Java Edition 1.21.1 mod by GWSheridan. Use the Plumb Gauge to measure gravity and run the first Foundation field experiment.

## First experiment

Craft a Plumb Gauge from two copper ingots, one iron ingot, one amethyst shard and one stick. Collect amethyst to unlock the recipe in the recipe book. Face an open ledge, then use the gauge to release a test weight ahead of you. Record a drop from 4 to under 8 blocks and another from 8 blocks up to the world's survey range. Both drops need a dry landing.

The gauge shows each drop's distance and flight time above the hotbar. Use `/afterlaw survey` to review your recorded samples in the action bar. Completing both bands unlocks The Observer and shows an advancement toast. The server stores each player's readings in the world save.

For a field experiment, stand on an amethyst block next to an open ledge. Place a redstone block against one face of the amethyst, leaving the drop path clear. The resulting field slows a test weight released from that platform. Repeat from the same height with an iron block directly under the amethyst to compare the grounded drop. The platform is sampled at release.

Use `/afterlaw survey field` to review field readings. Complete The Observer and measure a field drop of at least four blocks to earn Field Calibration. Field readings are stored separately from the two baseline readings.

## Gravity columns

The powered amethyst field also halves gravity for players, mobs using normal gravity and dropped items. It fills the clear air in the same block column, up to eight blocks above the platform. Jump from the powered block or compare falling items over powered and grounded platforms. A block in the column cuts off the field above it, and removing the emitter or adding an iron block beneath the platform disperses the field.

Gravity columns use the built-in amethyst rule and the same material tags as the field survey. Player gravity is synced by the server and returns to normal when leaving the column.

Server operators can view limits with `/afterlaw settings`. The default range is 24 blocks and the default limit is 32 active probes. Use `/afterlaw settings range <blocks>` or `/afterlaw settings probes <count>` to adjust the limits for the current world.

## Time fields

Place a furnace, blast furnace, smoker or brewing stand directly on a waxed cut copper block. Put a redstone block against a horizontal face of the copper to double the machine's processing rate, or use a lapis block to halve it. Extra emitters of the same kind have no added effect. If both kinds touch the plate, the machine runs at its usual rate.

Swap or remove an emitter while a recipe is running to change its pace. The machine retains its progress and follows its usual fuel and recipe rules. Each field affects the machine directly above its plate. The server's tick rate stays the same.

## Thermodynamics

Light a campfire on top of a magma block to thaw a nearby powder snow cauldron into water. Place an extinguished, dry campfire on packed ice to turn a water cauldron into powder snow. Use a shovel to extinguish the campfire without waterlogging it. Either kind of campfire works in both setups.

Put the cauldron beside the campfire at the same height for direct transfer. To move the effect farther, bridge the gap with up to four solid copper or cut copper blocks in a straight line. Air and other materials break the connection. Heating and cooling cancel where they reach the same cauldron, and a conversion preserves its fill level.

## Matter press

Aim a dropper straight down at a smithing table directly below it. Load the ingredients into the dropper and pulse it with redstone. A successful pulse leaves one result in the dropper inventory.

| Inputs | Result |
| --- | --- |
| 1 sand and 4 clay balls | 1 terracotta |
| 9 cobblestone | 1 compressed cobblestone |
| 1 stone bricks block and 1 iron ingot | 1 reinforced stone bricks block |

The press tries the recipes in table order and keeps its contents when a result cannot fit. Use a crafting grid to unpack compressed cobblestone into nine cobblestone. Reinforced stone bricks take longer to mine and resist stronger explosions than ordinary stone bricks. Mine both new blocks with a pickaxe to collect them.

## Local energy

Craft an Energy Cell with four copper ingots in the corners, four redstone dust along the edges, and an amethyst shard in the centre. Sneak and place a normal daylight detector directly on top of a cell under open sky. Every 20 game ticks, the detector adds its current signal strength in charge. Each cell stores up to 256 charge.

The gold output face points the way you were looking when you placed the cell. Aim it at another cell facing the same direction, either next to it or across up to four waxed copper or waxed cut copper blocks in a straight line. A link moves up to eight charge per pulse. Right-click for an action-bar reading, or compare the cell's fill level with a redstone comparator.

## Life fields

Put a beehive or bee nest directly on a moss block. Bees supply honey as usual. Every 40 game ticks, the hive can spend one honey level to tend one target. It first reduces freezing on nearby livestock, then heals injured livestock, then advances one crop by one growth stage. The crop must be beside the hive at the same height, with sufficient light and moist farmland below it.

Wheat, carrots, potatoes and beetroot work with the field. Keep livestock within three blocks of the hive's centre. A hive keeps its honey until it finds a target it can help.

## Space links

Place two lodestones on crying obsidian within 32 blocks of each other in the same dimension. Right-click the destination with a compass to bind it. At the departure lodestone, hold the bound compass in your main hand and an ender pearl in your off hand, then sneak and right-click.

The link lands you on the destination lodestone and spends one pearl in survival. Keep two air blocks above the destination and leave room for the player to stand. Both anchors must be loaded. Ender pearls recover for 40 game ticks after a trip, and the action bar shows the travel result.

## Gravel assay

Place a downward-facing dropper directly on a calcite block. Load gravel and redstone dust, then pulse the dropper with redstone. A successful pulse consumes one of each input and leaves one result in the inventory. Flint has a 25% chance, and the other result is sand.

Place an amethyst block against a horizontal side of the calcite to raise the flint chance to 50%. Multiple amethyst blocks give the same 50% chance. The dropper needs room for either result after the inputs are removed. An incomplete or blocked press keeps its inventory.

## Resonance links

Place a note block on an amethyst block and a calibrated sculk sensor on a quartz block within 16 blocks. Play the note block by hand or with redstone. The first 15 pitches send channels 1 through 15. The remaining pitches repeat channels 1 through 10. A new note block starts at channel 1.

Feed the sensor's marked input face with a redstone signal matching the channel, or leave that face unpowered to receive every channel. Connect a lamp or machine to its output. The receiver listens for the prepared note blocks, and wool blocks the transmission.

## Photometer

Craft a Photometer from one daylight detector, one tinted glass block and one copper ingot in any crafting-grid arrangement. It reads the block light in the space directly above its top face once per second and outputs that value as redstone power. Lamps and torches count. Skylight is ignored, so it works indoors and in the Nether.

Right-click with an empty hand to switch between light mode (sun face) and darkness mode (crescent face). Darkness mode subtracts the reading from 15. Tinted glass blocks the light path, and clear glass lets light through. Mine the Photometer with a pickaxe to collect it.

## Copper treatment station

Put a sideways-facing dropper on polished deepslate and place a copper block directly in front of its opening. Load one kind of reagent and pulse the dropper. Rotten flesh advances the copper by one oxidation stage, an amethyst shard reverses one stage, and honeycomb waxes the current stage.

Each successful pulse consumes one reagent. The station keeps its contents if the load is mixed, the target is waxed or unsuitable, or the requested stage has already been reached. Supports include full copper blocks, stairs, slabs, doors, trapdoors, grates and bulbs.

## Causality links

Place two Matter, Probability or Entropy droppers at the same height, one block apart. Fill the gap with a waxed copper grate and put a copper bulb directly below it. Use a redstone pulse to light the bulb and enable that link.

Pulse one station to start a chain. After a successful operation, the linked stations try their own recipes with their own contents. A failed operation stops its branch. Each pulse checks up to eight droppers, including the first, and checks each dropper only once.

## Foundation Atlas

Run `/afterlaw atlas` to open your research journal and choose a chapter. In Gravity, select a discovery to see its requirements, and compare your short and long flight times under Baseline and Field. Use Search to find a discovery in the open chapter and Refresh to fetch your latest readings.

Record both drop bands without a field and both bands in an active amethyst field to earn The Researcher. Use the same heights for the baseline and field measurements if you want to compare their times directly. Saved readings from earlier AFTERLAW versions count when you open the Atlas or check a survey.

### Time chapter

In a cold furnace, put one raw iron in the input slot and leave the fuel and output slots empty. Look at the furnace and run `/afterlaw time`, then add fuel. Stay nearby and keep the field steady until it finishes. Choose **Time** in the Atlas to review the readings.

Record one normal, accelerated and slowed smelt to earn **Timekeeper**. Use a redstone block or a lapis block beside a waxed cut copper plate to set the furnace rate.

## Development builds

Use Java 21 to run Minecraft. The Gradle plugins require a Java 25 JDK for the build launcher and a Java 21 JDK for compilation and tests. Set `JAVA_HOME` to the Java 25 installation and make Java 21 discoverable by Gradle. Use `./gradlew build` on Linux or macOS and `gradlew.bat build` on Windows.

Each loader's development JAR is in its own `build/libs` directory. Install the same AFTERLAW version on the client and dedicated server. This milestone was built against NeoForge 21.1.268, Forge 52.1.21, and Fabric Loader 0.20.1 with Fabric API 0.116.18+1.21.1.

The loader-independent Developer API lives in `api` and builds binary, source and Javadoc JARs. Extension mods can register disciplines and declarative Plumb Gauge rules from common initialization on both physical sides. AFTERLAW closes registration when the first server starts. The Wiki documents rule bounds and the block tags that data packs can customise. [Developer API](https://github.com/GWSheridan/Afterlaw-1.21.1/wiki#developer-api)

AFTERLAW is licensed under the MIT License.
