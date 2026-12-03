package ie.semyon.brewhouse;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// poitín left in a vanilla barrel turns into whiskey, and whiskey left longer turns into 12 year
public final class BarrelAging {
	// three in-game days, a nod to irish whiskey needing three years in the cask
	public static final int WHISKEY_AGE_TICKS = 3 * 24000;
	// counted from when it went in as poitín, like a real age statement
	public static final int TWELVE_YEAR_AGE_TICKS = 12 * 24000;
	private static final int CHECK_INTERVAL = 20;

	// ticks spent in a barrel, so age only counts while the bottle is actually in one
	public static final DataComponentType<Integer> BARREL_AGE = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		Brewhouse.id("barrel_age"),
		DataComponentType.<Integer>builder().persistent(Codec.INT).build());

	private BarrelAging() {
	}

	public static void tick(Level level, BlockPos pos, BlockState state, BarrelBlockEntity barrel) {
		if (level.getGameTime() % CHECK_INTERVAL != 0) {
			return;
		}

		boolean changed = false;
		for (int slot = 0; slot < barrel.getContainerSize(); slot++) {
			ItemStack stack = barrel.getItem(slot);
			Item next;
			int readyAt;
			if (stack.is(Drinks.POITIN)) {
				next = Drinks.WHISKEY;
				readyAt = WHISKEY_AGE_TICKS;
			} else if (stack.is(Drinks.WHISKEY)) {
				next = Drinks.TWELVE_YEAR_WHISKEY;
				readyAt = TWELVE_YEAR_AGE_TICKS;
			} else {
				continue;
			}

			int age = stack.getOrDefault(BARREL_AGE, 0) + CHECK_INTERVAL;
			if (age >= readyAt) {
				ItemStack aged = new ItemStack(next);
				aged.set(BARREL_AGE, age);
				barrel.setItem(slot, aged);
			} else {
				stack.set(BARREL_AGE, age);
			}
			changed = true;
		}

		if (changed) {
			barrel.setChanged();
		}
	}

	static void init() {
	}
}
