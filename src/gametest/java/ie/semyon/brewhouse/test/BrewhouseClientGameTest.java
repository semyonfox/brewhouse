package ie.semyon.brewhouse.test;

import ie.semyon.brewhouse.Brewhouse;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class BrewhouseClientGameTest implements FabricClientGameTest {
	private static final List<String> HOTBAR = List.of("stout", "extra_stout", "milk_stout", "red_ale", "cider", "mead", "hot_whiskey", "irish_coffee", "cask_strength_whiskey");

	@Override
	public void runTest(ClientGameTestContext context) {
		// item components only exist once a world is loaded
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			List<String> untranslated = context.computeOnClient(mc -> BuiltInRegistries.ITEM.listElements()
				.filter(item -> item.key().identifier().getNamespace().equals(Brewhouse.MOD_ID))
				.map(item -> new ItemStack(item).getHoverName().getString())
				.filter(name -> name.startsWith("item." + Brewhouse.MOD_ID))
				.toList());
			if (!untranslated.isEmpty()) {
				throw new AssertionError("drinks missing a name in en_us.json: " + untranslated);
			}

			world.getServer().runCommand("gamemode survival @a");
			// hotbar drinks first so the tooltip screenshots line up, then the rest fill the inventory
			for (String drink : HOTBAR) {
				world.getServer().runCommand("give @a brewhouse:" + drink);
			}
			for (String drink : List.of("wash", "poitin", "whiskey", "twelve_year_whiskey", "splash_stout", "lingering_stout", "splash_whiskey", "lingering_whiskey")) {
				world.getServer().runCommand("give @a brewhouse:" + drink);
			}
			context.waitTicks(20);

			// drop a lingering pint at the player's feet, with toasts and chat cleared so the puddle and slippery icon show
			context.runOnClient(mc -> {
				mc.gui.toastManager().clear();
				mc.options.chatVisibility().set(ChatVisiblity.HIDDEN);
			});
			context.getInput().lookAt(0, 50);
			world.getServer().runCommand("execute at @p run summon minecraft:lingering_potion ^ ^2 ^2 {Item:{id:\"brewhouse:lingering_stout\",count:1}}");
			context.waitTicks(30);
			context.takeScreenshot("brewhouse-lingering");
			context.runOnClient(mc -> mc.options.chatVisibility().set(ChatVisiblity.FULL));

			context.setScreen(() -> {
				ClientAdvancements advancements = Minecraft.getInstance().player.connection.getAdvancements();
				advancements.setSelectedTab(advancements.get(Brewhouse.id("root")), false);
				return new AdvancementsScreen(advancements);
			});
			context.waitTicks(5);
			context.takeScreenshot("brewhouse-advancements");
			context.setScreen(() -> null);

			context.getInput().pressKey(options -> options.keyInventory);
			context.waitForScreen(InventoryScreen.class);
			context.takeScreenshot("brewhouse-inventory");

			for (int slot = 0; slot < HOTBAR.size(); slot++) {
				int index = slot;
				int[] cursor = context.computeOnClient(mc -> {
					double scale = mc.getWindow().getGuiScale();
					int left = (mc.getWindow().getGuiScaledWidth() - 176) / 2;
					int top = (mc.getWindow().getGuiScaledHeight() - 166) / 2;
					return new int[] {(int) ((left + 8 + index * 18 + 8) * scale), (int) ((top + 142 + 8) * scale)};
				});
				context.getInput().setCursorPos(cursor[0], cursor[1]);
				context.waitTicks(2);
				context.takeScreenshot("brewhouse-" + HOTBAR.get(slot));
			}
		}
	}
}
