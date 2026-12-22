package com.example.custommenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class DonateGui {

    private record Donate(String name, Material material, double price, NamedTextColor color) {}

    private static final List<Donate> DONATES = List.of(
            new Donate("ИГРОК", Material.LEATHER_HELMET, 25, NamedTextColor.GRAY),
            new Donate("FENIX", Material.GOLDEN_HELMET, 25, NamedTextColor.GOLD),
            new Donate("KRONOS", Material.IRON_CHESTPLATE, 75, NamedTextColor.WHITE),
            new Donate("HRANITEL", Material.DIAMOND_CHESTPLATE, 150, NamedTextColor.AQUA),
            new Donate("ЦУНДЕРОЧКА", Material.RABBIT_FOOT, 250, NamedTextColor.LIGHT_PURPLE),
            new Donate("DEDMOROZ", Material.SNOWBALL, 290, NamedTextColor.AQUA),
            new Donate("DMODER", Material.NETHER_STAR, 350, NamedTextColor.DARK_PURPLE)
    );

    // Слоты с отступом 2 от стенок и 1 между донатами
    private static final int[] SLOTS = {10, 19, 28, 37, 15, 24, 33};
    private static final String[] MODELS = {"donate_player", "donate_fenix", "donate_kronos", "donate_hranitel", "donate_zunder", "donate_dedmoroz", "donate_dmoder"};

    public static void open(Player player) {
        DonateHolder holder = new DonateHolder();
        Inventory inv = Bukkit.createInventory(holder, 54,
                Component.text("ДОНАТ УСЛУГИ", NamedTextColor.DARK_GRAY, TextDecoration.BOLD));
        holder.setInventory(inv);

        for (int i = 0; i < DONATES.size() && i < SLOTS.length; i++) {
            inv.setItem(SLOTS[i], buildDonateItem(DONATES.get(i), MODELS[i]));
        }

        inv.setItem(45, createBackButton());
        player.openInventory(inv);
    }

    private static ItemStack buildDonateItem(Donate donate, String model) {
        ItemStack item = new ItemStack(donate.material());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(donate.name(), donate.color(), TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("➥ ", NamedTextColor.RED)
                    .append(Component.text("Нажмите, чтобы купить", NamedTextColor.WHITE)));
            lore.add(Component.text("──────────────────", NamedTextColor.DARK_RED));
            lore.add(Component.text("$ ", NamedTextColor.GREEN)
                    .append(Component.text("Цена: ", NamedTextColor.WHITE))
                    .append(Component.text(donate.price() + " руб.", NamedTextColor.GREEN)));
            lore.add(Component.text("✦ ", NamedTextColor.YELLOW)
                    .append(Component.text("Оплата переводом на стриме VENOR1S", NamedTextColor.YELLOW)));
            lore.add(Component.text("──────────────────", NamedTextColor.DARK_RED));

            meta.lore(lore);
            meta.setItemModel(new NamespacedKey("custommenu", model));
            item.setItemMeta(meta);
        }
        return item;
    }

    private static ItemStack createBackButton() {
        ItemStack item = new ItemStack(Material.ARROW);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("§c◀ Назад", NamedTextColor.RED)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(Component.text("§7Вернуться в главное меню", NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false)));
            item.setItemMeta(meta);
        }
        return item;
    }
}
