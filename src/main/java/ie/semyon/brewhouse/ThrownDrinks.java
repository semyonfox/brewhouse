package ie.semyon.brewhouse;

import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.SplashPotionItem;

// vanilla throwable potions name themselves after their potion type, ours have none so they use the item name
final class ThrownDrinks {
	private ThrownDrinks() {
	}

	static final class Splash extends SplashPotionItem {
		Splash(Properties properties) {
			super(properties);
		}

		@Override
		public Component getName(ItemStack itemStack) {
			return itemStack.getComponents().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY);
		}
	}

	static final class Lingering extends LingeringPotionItem {
		Lingering(Properties properties) {
			super(properties);
		}

		@Override
		public Component getName(ItemStack itemStack) {
			return itemStack.getComponents().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY);
		}
	}
}
