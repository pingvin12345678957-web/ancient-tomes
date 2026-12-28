package kz.tomes;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

public class AncientTomes implements ModInitializer {
	public static final String MOD_ID = "ancienttomes";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final ResourceKey<Item> TOME_KEY = ResourceKey.create(
			Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "ancient_tome"));

	public static final Item ANCIENT_TOME = new Item(new Item.Properties()
			.setId(TOME_KEY)
			.stacksTo(1)
			.rarity(Rarity.UNCOMMON)
			.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

	/** Шанс найти том в сундуке. */
	private static final Map<ResourceKey<LootTable>, Float> LOOT = Map.of(
			BuiltInLootTables.STRONGHOLD_LIBRARY, 0.25F,
			BuiltInLootTables.STRONGHOLD_CORRIDOR, 0.10F,
			BuiltInLootTables.SIMPLE_DUNGEON, 0.10F,
			BuiltInLootTables.BASTION_TREASURE, 0.25F,
			BuiltInLootTables.WOODLAND_MANSION, 0.15F,
			BuiltInLootTables.ANCIENT_CITY, 0.06F);

	@Override
	public void onInitialize() {
		Config.load();
		Registry.register(BuiltInRegistries.ITEM, TOME_KEY, ANCIENT_TOME);

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output ->
				tomeEnchantments(output.getContext().holders())
						.forEach(enchantment -> output.accept(createTome(enchantment))));

		LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
			Float chance = table.unwrapKey().map(LOOT::get).orElse(null);
			RandomSource random = context.getRandom();

			if (chance == null || random.nextFloat() >= chance) {
				return;
			}

			List<Holder.Reference<Enchantment>> choices = tomeEnchantments(context.getLevel().registryAccess());

			if (!choices.isEmpty()) {
				drops.add(createTome(choices.get(random.nextInt(choices.size()))));
			}
		});
	}

	/** Все зачарования с несколькими уровнями, кроме проклятий (включая из других модов). */
	private static List<Holder.Reference<Enchantment>> tomeEnchantments(HolderLookup.Provider registries) {
		return registries.lookupOrThrow(Registries.ENCHANTMENT).listElements()
				.filter(holder -> holder.value().getMaxLevel() > 1 && !holder.is(EnchantmentTags.CURSE))
				.toList();
	}

	public static ItemStack createTome(Holder<Enchantment> enchantment) {
		ItemStack stack = new ItemStack(ANCIENT_TOME);
		ItemEnchantments.Mutable stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
		stored.set(enchantment, 1);
		stack.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());
		stack.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable(
				"tooltip.ancienttomes.max", enchantment.value().getMaxLevel() + Config.maxOverLevel))));
		return stack;
	}
}
