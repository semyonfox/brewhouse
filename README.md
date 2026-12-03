# Brewhouse

Irish brewing for Minecraft 26.3 (Fabric), built from vanilla pieces. The brewing stand is the still, the barrel is the cask, and every drink works like a potion you drink from a pint or a glass.

## How to brew

All brewing happens in a normal brewing stand. In game, the **Brewhouse** advancement tab (it appears once you have a brewing stand) works as the recipe guide: each drink's advancement tells you how to make it. Glowstone makes a drink stronger and sugar makes it smoother (no nausea), like the vanilla modifiers.

| Brewing stand | Result | Effects |
|---|---|---|
| Water Bottle + Wheat | Pint of Wash | none, it's a base |
| Wash + Cocoa Beans | Pint of Stout | Strength, a little Nausea |
| Stout + Glowstone Dust | Pint of Extra Stout | Strength II, more Nausea |
| Stout + Sugar | Pint of Milk Stout | Strength |
| Wash + Beetroot | Pint of Red Ale | Haste, a little Nausea |
| Water Bottle + Apple | Pint of Cider | Speed, a little Nausea |
| Water Bottle + Honeycomb | Pint of Mead | Absorption, a little Nausea |
| Wash + Copper Ingot | Glass of Poitín | Strength II, Nausea, a moment of Blindness |
| Whiskey + Glowstone Dust | Glass of Cask Strength Whiskey | Resistance II, Regeneration II, more Nausea |
| Whiskey + Sugar | Glass of Hot Whiskey | Fire Resistance, Regeneration |
| Whiskey + Cocoa Beans | Glass of Irish Coffee | Speed, Night Vision, a little Nausea |

**Whiskey** isn't brewed: leave Poitín in a barrel for 3 in-game days. Leave the whiskey in until it reaches 12 days in total and it becomes **12 Year Whiskey** (Resistance II, long Regeneration, barely any Nausea). Drinks only age while they're in a barrel in a loaded chunk. Taking one out pauses aging rather than resetting it, and the age carries over from poitín to whiskey, like a real age statement.

Drinking hands back a glass bottle, so you can refill it and brew again.

### Throwing drinks

Like potions, any drink brews into a throwable version:

- **Drink + Gunpowder → Splash** (e.g. Splash Pint of Stout): throw it and everyone nearby gets the drink's effects.
- **Splash + Dragon's Breath → Lingering**: leaves a puddle that applies the drink's effects plus **Slippery**, which makes the ground under you slide like ice while you're in it and for a moment after.

## Develop

Needs JDK 25+.

```sh
./gradlew runClient          # dev client with the mod loaded
./gradlew runGameTest        # headless game tests for brewing, drinking, throwing and aging
./gradlew runClientGameTest  # opens the real client, checks names, screenshots to build/run/clientGameTest/screenshots
./gradlew build              # jar lands in build/libs/
```

Adding a drink means an entry in `Drinks.java`, a recipe in `data/brewhouse/recipe/`, an advancement hint in `data/brewhouse/advancement/`, an item model in `assets/brewhouse/items/` (pint or glass) and names in `lang/en_us.json`. The game tests fail if the name or advancement is missing.

The art is drawn by scripts: `python3 tools/icon.py src/main/resources/assets/brewhouse/icon.png` and `python3 tools/textures.py src/main/resources/assets/brewhouse/textures/item`.

Versions live in `gradle.properties`; check https://fabricmc.net/develop when bumping Minecraft.
