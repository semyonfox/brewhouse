package ie.semyon.brewhouse.test;

import ie.semyon.brewhouse.BarrelAging;
import ie.semyon.brewhouse.Brewhouse;
import ie.semyon.brewhouse.Drinks;
import ie.semyon.brewhouse.Slippery;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;

import java.util.List;

public class BrewhouseGameTests {
	private static final BlockPos POS = new BlockPos(0, 1, 0);

	@GameTest(maxTicks = 600)
	public void wheatBrewsWash(GameTestHelper helper) {
		assertBrews(helper, water(), Items.WHEAT, Drinks.WASH);
	}

	@GameTest(maxTicks = 600)
	public void cocoaBrewsStout(GameTestHelper helper) {
		assertBrews(helper, new ItemStack(Drinks.WASH), Items.COCOA_BEANS, Drinks.STOUT);
	}

	@GameTest(maxTicks = 600)
	public void copperDistilsPoitin(GameTestHelper helper) {
		assertBrews(helper, new ItemStack(Drinks.WASH), Items.COPPER_INGOT, Drinks.POITIN);
	}

	@GameTest(maxTicks = 600)
	public void glowstoneBrewsExtraStout(GameTestHelper helper) {
		assertBrews(helper, new ItemStack(Drinks.STOUT), Items.GLOWSTONE_DUST, Drinks.EXTRA_STOUT);
	}

	@GameTest(maxTicks = 600)
	public void sugarBrewsMilkStout(GameTestHelper helper) {
		assertBrews(helper, new ItemStack(Drinks.STOUT), Items.SUGAR, Drinks.MILK_STOUT);
	}

	@GameTest(maxTicks = 600)
	public void beetrootBrewsRedAle(GameTestHelper helper) {
		assertBrews(helper, new ItemStack(Drinks.WASH), Items.BEETROOT, Drinks.RED_ALE);
	}

	@GameTest(maxTicks = 600)
	public void appleBrewsCider(GameTestHelper helper) {
		assertBrews(helper, water(), Items.APPLE, Drinks.CIDER);
	}

	@GameTest(maxTicks = 600)
	public void honeycombBrewsMead(GameTestHelper helper) {
		assertBrews(helper, water(), Items.HONEYCOMB, Drinks.MEAD);
	}

	@GameTest(maxTicks = 600)
	public void glowstoneBrewsCaskStrengthWhiskey(GameTestHelper helper) {
		assertBrews(helper, new ItemStack(Drinks.WHISKEY), Items.GLOWSTONE_DUST, Drinks.CASK_STRENGTH_WHISKEY);
	}

	@GameTest(maxTicks = 600)
	public void sugarBrewsHotWhiskey(GameTestHelper helper) {
		assertBrews(helper, new ItemStack(Drinks.WHISKEY), Items.SUGAR, Drinks.HOT_WHISKEY);
	}

	@GameTest(maxTicks = 600)
	public void cocoaBrewsIrishCoffee(GameTestHelper helper) {
		assertBrews(helper, new ItemStack(Drinks.WHISKEY), Items.COCOA_BEANS, Drinks.IRISH_COFFEE);
	}

	@GameTest(maxTicks = 200)
	public void agedPoitinBecomesWhiskey(GameTestHelper helper) {
		ItemStack nearlyAged = new ItemStack(Drinks.POITIN);
		nearlyAged.set(BarrelAging.BARREL_AGE, BarrelAging.WHISKEY_AGE_TICKS - 40);
		BarrelBlockEntity barrel = barrelWith(helper, nearlyAged, new ItemStack(Drinks.STOUT));

		helper.succeedWhen(() -> {
			helper.assertTrue(barrel.getItem(0).is(Drinks.WHISKEY), "aged poitín should turn into whiskey");
			helper.assertTrue(barrel.getItem(0).getOrDefault(BarrelAging.BARREL_AGE, 0) >= BarrelAging.WHISKEY_AGE_TICKS, "whiskey should keep its age from the poitín");
			helper.assertTrue(barrel.getItem(1).is(Drinks.STOUT), "other drinks should be left alone");
		});
	}

	@GameTest(maxTicks = 200)
	public void oldWhiskeyBecomesTwelveYear(GameTestHelper helper) {
		ItemStack nearlyTwelve = new ItemStack(Drinks.WHISKEY);
		nearlyTwelve.set(BarrelAging.BARREL_AGE, BarrelAging.TWELVE_YEAR_AGE_TICKS - 40);
		ItemStack young = new ItemStack(Drinks.WHISKEY);
		young.set(BarrelAging.BARREL_AGE, BarrelAging.WHISKEY_AGE_TICKS);
		BarrelBlockEntity barrel = barrelWith(helper, nearlyTwelve, young);

		helper.succeedWhen(() -> {
			helper.assertTrue(barrel.getItem(0).is(Drinks.TWELVE_YEAR_WHISKEY), "twelve day old whiskey should become 12 year");
			helper.assertTrue(barrel.getItem(1).is(Drinks.WHISKEY), "young whiskey should still be whiskey");
		});
	}

	@GameTest(maxTicks = 200)
	public void freshPoitinOnlyGainsAge(GameTestHelper helper) {
		BarrelBlockEntity barrel = barrelWith(helper, new ItemStack(Drinks.POITIN));

		helper.runAfterDelay(100, () -> {
			ItemStack stack = barrel.getItem(0);
			helper.assertTrue(stack.is(Drinks.POITIN), "fresh poitín should not be whiskey yet");
			helper.assertTrue(stack.getOrDefault(BarrelAging.BARREL_AGE, 0) > 0, "poitín in a barrel should be aging");
			helper.succeed();
		});
	}

	@GameTest
	public void drinkingStoutGivesEffectsAndBottle(GameTestHelper helper) {
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack left = new ItemStack(Drinks.STOUT).finishUsingItem(helper.getLevel(), player);

		helper.assertTrue(player.hasEffect(MobEffects.STRENGTH), "stout should give strength");
		helper.assertTrue(player.hasEffect(MobEffects.NAUSEA), "stout should give nausea");
		helper.assertTrue(left.is(Items.GLASS_BOTTLE), "drinking should leave a glass bottle");
		helper.succeed();
	}

	@GameTest
	public void everyDrinkHasAnAdvancementHint(GameTestHelper helper) {
		ServerAdvancementManager advancements = helper.getLevel().getServer().getAdvancements();
		List<Identifier> missing = Drinks.all().stream()
			.map(BuiltInRegistries.ITEM::getKey)
			.filter(id -> advancements.get(id) == null)
			.toList();

		helper.assertTrue(missing.isEmpty(), "drinks without an advancement: " + missing);
		helper.assertTrue(advancements.get(Brewhouse.id("every_drink")) != null, "every_drink advancement should load");
		helper.succeed();
	}

	@GameTest
	public void everyDrinkBrewsIntoSplashAndLingering(GameTestHelper helper) {
		for (Item drink : Drinks.all()) {
			Item splash = Drinks.splash(drink);
			Item lingering = Drinks.lingering(drink);
			helper.assertTrue(brewResult(helper, new ItemStack(drink), Items.GUNPOWDER).is(splash), "gunpowder should turn " + drink + " into " + splash);
			helper.assertTrue(brewResult(helper, new ItemStack(splash), Items.DRAGON_BREATH).is(lingering), "dragon's breath should turn " + splash + " into " + lingering);

			List<MobEffectInstance> drinkEffects = new ItemStack(drink).get(DataComponents.POTION_CONTENTS).customEffects();
			List<MobEffectInstance> splashEffects = new ItemStack(splash).get(DataComponents.POTION_CONTENTS).customEffects();
			List<MobEffectInstance> lingeringEffects = new ItemStack(lingering).get(DataComponents.POTION_CONTENTS).customEffects();
			helper.assertTrue(splashEffects.equals(drinkEffects), splash + " should have the same effects as " + drink);
			helper.assertTrue(lingeringEffects.containsAll(drinkEffects) && lingeringEffects.stream().anyMatch(e -> e.is(Slippery.EFFECT)), lingering + " should add Slippery to " + drink);
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void thrownSplashPintAffectsMobs(GameTestHelper helper) {
		Pig pig = pigOnPlatform(helper);
		throwAt(helper, new ThrownSplashPotion(helper.getLevel(), 0, 0, 0, new ItemStack(Drinks.splash(Drinks.STOUT))));

		helper.succeedWhen(() -> helper.assertTrue(pig.hasEffect(MobEffects.STRENGTH), "a splashed pig should get the stout's strength"));
	}

	@GameTest(maxTicks = 200)
	public void lingeringPintLeavesASlipperyPuddle(GameTestHelper helper) {
		Pig pig = pigOnPlatform(helper);
		throwAt(helper, new ThrownLingeringPotion(helper.getLevel(), 0, 0, 0, new ItemStack(Drinks.lingering(Drinks.STOUT))));

		helper.succeedWhen(() -> {
			helper.assertTrue(pig.hasEffect(Slippery.EFFECT), "a pig in the puddle should be slippery");
			helper.assertTrue(pig.getAttributeValue(Attributes.FRICTION_MODIFIER) < 0.1, "slippery should cut friction to ice levels");
		});
	}

	@GameTest
	public void slipperyRemovesFrictionAndWearsOff(GameTestHelper helper) {
		Pig pig = pigOnPlatform(helper);
		pig.addEffect(new MobEffectInstance(Slippery.EFFECT, 20));
		double slippery = pig.getAttributeValue(Attributes.FRICTION_MODIFIER);
		helper.assertTrue(Math.abs(slippery - 0.05) < 1.0E-6, "friction modifier while slippery should be 0.05, was " + slippery);
		pig.removeEffect(Slippery.EFFECT);
		double normal = pig.getAttributeValue(Attributes.FRICTION_MODIFIER);
		helper.assertTrue(Math.abs(normal - 1.0) < 1.0E-6, "friction modifier after slippery should be 1, was " + normal);
		helper.succeed();
	}

	private static ItemStack brewResult(GameTestHelper helper, ItemStack input, Item reagent) {
		BrewingInput brewing = new BrewingInput(input, new ItemStack(reagent));
		return helper.getLevel().recipeAccess().getRecipeFor(RecipeType.BREWING, brewing, helper.getLevel())
			.map(recipe -> recipe.value().assemble(brewing))
			.orElse(ItemStack.EMPTY);
	}

	private static Pig pigOnPlatform(GameTestHelper helper) {
		for (int x = 0; x < 3; x++) {
			for (int z = 0; z < 3; z++) {
				helper.setBlock(x, 1, z, Blocks.STONE);
			}
		}
		return helper.spawnWithNoFreeWill(EntityTypes.PIG, 1, 2, 1);
	}

	private static void throwAt(GameTestHelper helper, Projectile thrown) {
		Vec3 above = helper.absoluteVec(new Vec3(1.5, 5, 1.5));
		thrown.setPos(above);
		thrown.setDeltaMovement(0, -0.5, 0);
		helper.getLevel().addFreshEntity(thrown);
	}

	private static void assertBrews(GameTestHelper helper, ItemStack input, Item reagent, Item expected) {
		helper.setBlock(POS, Blocks.BREWING_STAND);
		BrewingStandBlockEntity stand = helper.getBlockEntity(POS, BrewingStandBlockEntity.class);
		stand.setItem(0, input);
		stand.setItem(3, new ItemStack(reagent));
		stand.setItem(4, new ItemStack(Items.BLAZE_POWDER));

		helper.succeedWhen(() -> helper.assertTrue(stand.getItem(0).is(expected), "expected " + expected));
	}

	private static BarrelBlockEntity barrelWith(GameTestHelper helper, ItemStack... stacks) {
		helper.setBlock(POS, Blocks.BARREL);
		BarrelBlockEntity barrel = helper.getBlockEntity(POS, BarrelBlockEntity.class);
		for (int i = 0; i < stacks.length; i++) {
			barrel.setItem(i, stacks[i]);
		}
		return barrel;
	}

	private static ItemStack water() {
		return PotionContents.createItemStack(Items.POTION, Potions.WATER);
	}
}
