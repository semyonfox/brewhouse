# Brewhouse

attribution: on

- design rule: as vanilla as possible, fewest new mechanics. new blocks and items fail the `addsNoBlocksOrItems` game test. drinks are potions, brewing is data-driven `minecraft:brewing` recipes, aging reuses the vanilla barrel
- Minecraft sources are unobfuscated Mojang names. read them with `./gradlew genSources`, then the `-sources.jar` under `.gradle/loom-cache/minecraftMaven`
