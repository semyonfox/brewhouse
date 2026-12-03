package ie.semyon.brewhouse;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumables;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

// each drink is its own item carrying vanilla potion contents, so drinking, effects and tooltips
// all come from vanilla. the pint or glass texture is picked in assets/brewhouse/items
public final class Drinks {
	private static final Map<Item, Item> SPLASH = new LinkedHashMap<>();
	private static final Map<Item, Item> LINGERING = new LinkedHashMap<>();
	// lingering clouds quarter durations and keep reapplying while you stand in them
	private static final int SLIPPERY_TICKS = 400;

	public static final Item WASH = register("wash", 0xC4AE84);
	public static final Item STOUT = register("stout", 0x24140C,
		new MobEffectInstance(MobEffects.STRENGTH, 1800),
		new MobEffectInstance(MobEffects.NAUSEA, 200));
	public static final Item POITIN = register("poitin", 0xB9D8F0,
		new MobEffectInstance(MobEffects.STRENGTH, 600, 1),
		new MobEffectInstance(MobEffects.NAUSEA, 600),
		new MobEffectInstance(MobEffects.BLINDNESS, 100));
	public static final Item WHISKEY = register("whiskey", 0xC67A1E,
		new MobEffectInstance(MobEffects.RESISTANCE, 3600),
		new MobEffectInstance(MobEffects.REGENERATION, 400),
		new MobEffectInstance(MobEffects.NAUSEA, 200));

	// aged on from whiskey in the barrel: stronger and smoother rather than harsher
	public static final Item TWELVE_YEAR_WHISKEY = register("twelve_year_whiskey", 0x9A4E0E,
		new MobEffectInstance(MobEffects.RESISTANCE, 3600, 1),
		new MobEffectInstance(MobEffects.REGENERATION, 800),
		new MobEffectInstance(MobEffects.NAUSEA, 100));

	// glowstone makes a drink stronger, sugar makes it smoother (no nausea), like vanilla modifiers
	public static final Item EXTRA_STOUT = register("extra_stout", 0x140A05,
		new MobEffectInstance(MobEffects.STRENGTH, 900, 1),
		new MobEffectInstance(MobEffects.NAUSEA, 400));
	public static final Item MILK_STOUT = register("milk_stout", 0x7A5335,
		new MobEffectInstance(MobEffects.STRENGTH, 1800));
	public static final Item RED_ALE = register("red_ale", 0x9E3B1F,
		new MobEffectInstance(MobEffects.HASTE, 1800),
		new MobEffectInstance(MobEffects.NAUSEA, 200));
	public static final Item CIDER = register("cider", 0xD6D27A,
		new MobEffectInstance(MobEffects.SPEED, 1800),
		new MobEffectInstance(MobEffects.NAUSEA, 100));
	public static final Item MEAD = register("mead", 0xF0B232,
		new MobEffectInstance(MobEffects.ABSORPTION, 2400),
		new MobEffectInstance(MobEffects.NAUSEA, 100));
	public static final Item CASK_STRENGTH_WHISKEY = register("cask_strength_whiskey", 0xA85C12,
		new MobEffectInstance(MobEffects.RESISTANCE, 1800, 1),
		new MobEffectInstance(MobEffects.REGENERATION, 200, 1),
		new MobEffectInstance(MobEffects.NAUSEA, 400));
	public static final Item HOT_WHISKEY = register("hot_whiskey", 0xD9893A,
		new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600),
		new MobEffectInstance(MobEffects.REGENERATION, 400));
	public static final Item IRISH_COFFEE = register("irish_coffee", 0x3B2416,
		new MobEffectInstance(MobEffects.SPEED, 3600),
		new MobEffectInstance(MobEffects.NIGHT_VISION, 3600),
		new MobEffectInstance(MobEffects.NAUSEA, 100));

	private Drinks() {
	}

	public static Item splash(Item drink) {
		return variant(SPLASH, drink);
	}

	public static Item lingering(Item drink) {
		return variant(LINGERING, drink);
	}

	public static List<Item> all() {
		return List.copyOf(SPLASH.keySet());
	}

	private static Item variant(Map<Item, Item> variants, Item drink) {
		Item variant = variants.get(drink);
		if (variant == null) {
			throw new IllegalArgumentException(drink + " is not a brewhouse drink");
		}
		return variant;
	}

	private static Item register(String name, int color, MobEffectInstance... effects) {
		PotionContents contents = new PotionContents(Optional.empty(), Optional.of(color), List.of(effects), Optional.empty());
		Item drink = registerItem(name, Item::new, new Item.Properties()
			.stacksTo(1)
			.component(DataComponents.POTION_CONTENTS, contents)
			.component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK)
			.usingConvertsTo(Items.GLASS_BOTTLE));

		// throwable versions share the drink's effects, and the lingering puddle is slippery
		SPLASH.put(drink, registerItem("splash_" + name, ThrownDrinks.Splash::new, new Item.Properties()
			.stacksTo(1)
			.component(DataComponents.POTION_CONTENTS, contents)));
		LINGERING.put(drink, registerItem("lingering_" + name, ThrownDrinks.Lingering::new, new Item.Properties()
			.stacksTo(1)
			.component(DataComponents.POTION_CONTENTS, contents.withEffectAdded(new MobEffectInstance(Slippery.EFFECT, SLIPPERY_TICKS)))));
		return drink;
	}

	private static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Brewhouse.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
			.register(output -> {
				List<Item> all = new ArrayList<>(SPLASH.keySet());
				all.addAll(SPLASH.values());
				all.addAll(LINGERING.values());
				output.insertAfter(Items.HONEY_BOTTLE, all.toArray(Item[]::new));
			});
	}
}
