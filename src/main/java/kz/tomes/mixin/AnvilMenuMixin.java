package kz.tomes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import kz.tomes.AncientTomes;
import kz.tomes.Config;

@Mixin(AnvilMenu.class)
abstract class AnvilMenuMixin extends ItemCombinerMenu {
	@Shadow
	private int repairItemCountCost;
	@Shadow
	private String itemName;
	@Shadow
	@org.spongepowered.asm.mixin.Final
	private DataSlot cost;

	private AnvilMenuMixin(MenuType<?> type, int id, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition slots) {
		super(type, id, inventory, access, slots);
	}

	@Inject(method = "createResult", at = @At("RETURN"))
	private void ancienttomes$applyTome(CallbackInfo ci) {
		ItemStack left = this.inputSlots.getItem(0);
		ItemStack right = this.inputSlots.getItem(1);

		if (left.isEmpty() || !right.is(AncientTomes.ANCIENT_TOME)) {
			return;
		}

		// Для тома ванильный результат всегда заменяется: иначе он работал бы как обычная книга.
		ItemStack result = ItemStack.EMPTY;
		int price = 0;
		ItemEnchantments tome = right.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);

		if (left.getCount() == 1 && !left.is(AncientTomes.ANCIENT_TOME) && tome.size() == 1) {
			Holder<Enchantment> enchantment = tome.keySet().iterator().next();
			int level = EnchantmentHelper.getEnchantmentsForCrafting(left).getLevel(enchantment);
			int max = enchantment.value().getMaxLevel();

			if (level > 0 && level < max + Config.maxOverLevel) {
				int newLevel = level + 1;
				result = left.copy();
				EnchantmentHelper.updateEnchantments(result, stored -> stored.set(enchantment, newLevel));
				price = newLevel > max ? Config.overLevelCost : Config.normalCost;

				if (this.itemName != null && !this.itemName.isBlank() && !this.itemName.equals(left.getHoverName().getString())) {
					result.set(DataComponents.CUSTOM_NAME, Component.literal(this.itemName));
					price++;
				}
			}
		}

		this.repairItemCountCost = 0;
		this.cost.set(price);
		this.resultSlots.setItem(0, result);
		this.broadcastChanges();
	}
}
