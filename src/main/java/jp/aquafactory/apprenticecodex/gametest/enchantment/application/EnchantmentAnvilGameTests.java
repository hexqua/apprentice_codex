package jp.aquafactory.apprenticecodex.gametest.enchantment.application;

import jp.aquafactory.apprenticecodex.ApprenticeCodex;
import jp.aquafactory.apprenticecodex.registry.EnchantmentRegistry;
import jp.aquafactory.apprenticecodex.registry.ItemRegistry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.stream.IntStream;

import static jp.aquafactory.apprenticecodex.gametest.enchantment.support.EnchantmentApplicationGameTestSupport.createEnchantedBook;
import static jp.aquafactory.apprenticecodex.gametest.equipment.EquipmentTestBatches.TEMPLATE;
import static jp.aquafactory.apprenticecodex.gametest.support.ConnectedPlayerTestSupport.createPlayer;

@GameTestHolder(ApprenticeCodex.MODID)
@PrefixGameTestTemplate(false)
public final class EnchantmentAnvilGameTests {
    private EnchantmentAnvilGameTests() {}

    @GameTest(template = TEMPLATE)
    public static void anvilAppliesSupportedBookEnchantments(GameTestHelper helper) {
        try (var fixture = createPlayer(helper)) {
            var player = fixture.player();
            var blade = new ItemStack(ItemRegistry.MANA_FORCE_BLADE.get());
            var sharpness = new EnchantmentInstance(Enchantments.SHARPNESS, 4);
            var power = new EnchantmentInstance(Enchantments.POWER_ARROWS, 4);
            var mixed = book(sharpness, power);
            var menu = anvil(player, blade.copy(), mixed.copy());
            var result = menu.getSlot(2).getItem();
            helper.assertTrue(result.getEnchantmentLevel(Enchantments.SHARPNESS) == 4
                            && result.getEnchantmentLevel(Enchantments.POWER_ARROWS) == 0,
                    "Mana Force Blade must apply Sharpness IV and skip Power IV");
            helper.assertTrue(menu.getCost() == anvil(player, blade.copy(), book(sharpness)).getCost(),
                    "An unsupported non-conflicting enchantment must not increase the anvil cost");

            helper.assertTrue(anvil(player, blade.copy(), book(power)).getSlot(2).getItem().isEmpty(),
                    "A book with only unsupported enchantments must produce no result");
            var existing = blade.copy();
            existing.enchant(Enchantments.SHARPNESS, 4);
            var smite = createEnchantedBook(Enchantments.SMITE);
            helper.assertTrue(anvil(player, existing, smite.copy()).getSlot(2).getItem().isEmpty(),
                    "Smite must conflict with existing Sharpness");

            player.setGameMode(GameType.CREATIVE);
            result = anvil(player, blade, mixed).getSlot(2).getItem();
            helper.assertTrue(result.getEnchantmentLevel(Enchantments.SHARPNESS) == 4
                            && result.getEnchantmentLevel(Enchantments.POWER_ARROWS) == 4,
                    "Creative must bypass individual item applicability");
            helper.assertTrue(anvil(player, existing, smite).getSlot(2).getItem().isEmpty(),
                    "Creative must still enforce enchantment conflicts");
            var stabilizer = new ItemStack(ItemRegistry.STORAGE_STABILIZER.get());
            helper.assertTrue(anvil(player, stabilizer, book(sharpness)).getSlot(2).getItem().isEmpty(),
                    "Creative must still respect an item's refusal of enchanted books");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void armorAndScepterKeepForgeEnchantmentRules(GameTestHelper helper) {
        try (var fixture = createPlayer(helper)) {
            var player = fixture.player();
            var boots = new ItemStack(ItemRegistry.CHROMATIC_MAGIA_DRESS_BOOTS.get());
            var thorns = Enchantments.THORNS;
            var mixed = book(new EnchantmentInstance(thorns, 1), new EnchantmentInstance(Enchantments.POWER_ARROWS, 1));
            var result = anvil(player, boots.copy(), mixed).getSlot(2).getItem();
            helper.assertTrue(result.getEnchantmentLevel(thorns) == 1
                            && result.getEnchantmentLevel(Enchantments.POWER_ARROWS) == 0,
                    "Armor boots must accept Thorns from a mixed book");
            helper.assertFalse(isTableCandidate(boots, thorns), "Boots must not roll Thorns at the enchanting table");
            var protection = Enchantments.ALL_DAMAGE_PROTECTION;
            helper.assertTrue(isTableCandidate(boots, protection), "Boots must still roll Protection at the enchanting table");

            var scepter = new ItemStack(ItemRegistry.SMASHCAST_SCEPTER.get());
            var compress = EnchantmentRegistry.COMPRESS.get();
            var release = EnchantmentRegistry.RELEASE.get();
            for (var enchantment : List.of(compress, release)) {
                var book = createEnchantedBook(enchantment);
                helper.assertTrue(anvil(player, scepter.copy(), book.copy()).getSlot(2).getItem()
                                .getEnchantmentLevel(enchantment) == 1,
                        "The scepter must accept " + ForgeRegistries.ENCHANTMENTS.getKey(enchantment));
                var existing = scepter.copy();
                existing.enchant(enchantment == compress ? release : compress, 1);
                helper.assertTrue(anvil(player, existing, book).getSlot(2).getItem().isEmpty(),
                        "Compress and Release must conflict at the anvil");
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void optionalEnchantmentsFollowTheirForgeApplicability(GameTestHelper helper) {
        var bow = new ItemStack(ItemRegistry.ELEMENTAL_BOW.get());
        var potatoRecovery = ForgeRegistries.ENCHANTMENTS.getValue(EnchantmentApplicationGameTestScenarios.CREATE_POTATO_RECOVERY);
        if (potatoRecovery != null) {
            helper.assertFalse(isTableCandidate(bow, potatoRecovery),
                    "Elemental Bow must not roll Potato Recovery at the enchanting table");
        }
        if (ModList.get().isLoaded("spectrum")) {
            var id = ResourceLocation.fromNamespaceAndPath("spectrum", "inventory_insertion");
            var insertion = ForgeRegistries.ENCHANTMENTS.getValue(id);
            helper.assertTrue(insertion != null, "Spectrum Inventory Insertion must be registered");
            var blade = new ItemStack(ItemRegistry.MANA_FORCE_BLADE.get());
            try (var fixture = createPlayer(helper)) {
                for (var stack : List.of(bow, blade)) {
                    var result = anvil(fixture.player(), stack.copy(), createEnchantedBook(insertion)).getSlot(2).getItem();
                    helper.assertTrue(result.getEnchantmentLevel(insertion) == 1,
                            "The anvil must respect Spectrum Inventory Insertion applicability: " + stack);
                    helper.assertFalse(isTableCandidate(stack, insertion),
                            "Inventory Insertion must not roll at the enchanting table: " + stack);
                }
            }
        }
        helper.succeed();
    }

    private static AnvilMenu anvil(ServerPlayer player, ItemStack equipment, ItemStack book) {
        var menu = new AnvilMenu(0, player.getInventory());
        menu.getSlot(0).set(equipment);
        menu.getSlot(1).set(book);
        menu.createResult();
        return menu;
    }

    private static ItemStack book(EnchantmentInstance first, EnchantmentInstance... additional) {
        var book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantedBookItem.addEnchantment(book, first);
        for (var enchantment : additional) {
            EnchantedBookItem.addEnchantment(book, enchantment);
        }
        return book;
    }

    private static boolean isTableCandidate(ItemStack stack, Enchantment enchantment) {
        return IntStream.rangeClosed(1, 30).anyMatch(level ->
                EnchantmentHelper.getAvailableEnchantmentResults(level, stack, false).stream()
                        .anyMatch(candidate -> candidate.enchantment == enchantment));
    }
}
