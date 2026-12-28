package kz.tomes.test;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import kz.tomes.AncientTomes;

public class AnvilTest {
	@GameTest
	public void tomeRaisesLevelUpToLimit(GameTestHelper helper) {
		Holder<Enchantment> sharpness = helper.getLevel().registryAccess()
				.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS);
		check(helper, sharpness, 5, 6);
		check(helper, sharpness, 7, 8);
		check(helper, sharpness, 8, 0);
		check(helper, sharpness, 0, 0);
		helper.succeed();
	}

	/** expected == 0 means the anvil must give no result. */
	private static void check(GameTestHelper helper, Holder<Enchantment> enchantment, int level, int expected) {
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		AnvilMenu menu = new AnvilMenu(0, player.getInventory());
		ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);

		if (level > 0) {
			EnchantmentHelper.updateEnchantments(sword, stored -> stored.set(enchantment, level));
		}

		menu.getSlot(0).set(sword);
		menu.getSlot(1).set(AncientTomes.createTome(enchantment));
		ItemStack result = menu.getSlot(2).getItem();
		int actual = result.isEmpty() ? 0 : EnchantmentHelper.getEnchantmentsForCrafting(result).getLevel(enchantment);

		if (actual != expected) {
			helper.fail(Component.literal("level " + level + ": expected " + expected + ", got " + actual));
		}
	}
}
