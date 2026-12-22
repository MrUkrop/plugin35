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

public class AuctionGui {

    public static final int ITEMS_PER_PAGE = 45;

    public static void openMain(Player player, AuctionManager manager, int page) {
        // Перед открытием очищаем неактуальные лоты
        manager.purgeInactive();

        List<AuctionItem> active = new ArrayList<>();
        for (AuctionItem item : manager.getAllItems()) {
            if (item.getStatus() == AuctionItem.Status.ACTIVE && !item.isExpired()) {
                active.add(item);
            }
        }

        int totalPages = Math.max(1, (int) Math.ceil(active.size() / (double) ITEMS_PER_PAGE));
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        AuctionHolder holder = new AuctionHolder(AuctionHolder.Type.MAIN_AH, page);
        Inventory inv = Bukkit.createInventory(holder, 54,
                Component.text("АУКЦИОН", NamedTextColor.BLACK, TextDecoration.BOLD));
        holder.setInventory(inv);

        int start = (page - 1) * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, active.size());

        for (int i = start; i < end; i++) {
            AuctionItem listing = active.get(i);
            int slot = i - start;
            inv.setItem(slot, buildActiveItemTooltip(listing));
        }

        // Панель управления (слоты 45–51)
        inv.setItem(45, createButton(Material.PAPER, "§6Обновить", "§7Нажмите, чтобы обновить список", "auction_refresh"));
        inv.setItem(46, createButton(Material.CHEST, "§eВаши товары", "§7Нажмите, чтобы открыть ваши лоты", "auction_my"));
        inv.setItem(47, createButton(Material.ARROW, "§c◀ Назад", "§7Страница " + (page - 1), "auction_prev"));

        inv.setItem(48, createPane(Material.BLACK_STAINED_GLASS_PANE));
        inv.setItem(49, createButton(Material.PAPER, "§6" + page + "/" + totalPages, "§7Текущая страница", "auction_page"));
        inv.setItem(50, createPane(Material.BLACK_STAINED_GLASS_PANE));

        inv.setItem(51, createButton(Material.ARROW, "§aВперёд ▶", "§7Страница " + (page + 1), "auction_next"));

        inv.setItem(52, null);
        inv.setItem(53, null);

        player.openInventory(inv);
    }

    public static void openMyItems(Player player, AuctionManager manager) {
        manager.purgeInactive();

        List<AuctionItem> myItems = new ArrayList<>();
        for (AuctionItem item : manager.getAllItems()) {
            if (item.getSellerUuid().equals(player.getUniqueId())
                    && item.getStatus() == AuctionItem.Status.ACTIVE
                    && !item.isExpired()) {
                myItems.add(item);
            }
        }

        AuctionHolder holder = new AuctionHolder(AuctionHolder.Type.MY_AH, 1);
        Inventory inv = Bukkit.createInventory(holder, 54,
                Component.text("ВАШИ ТОВАРЫ", NamedTextColor.BLACK, TextDecoration.BOLD));
        holder.setInventory(inv);

        int slot = 0;
        for (AuctionItem item : myItems) {
            if (slot >= 45) break;
            inv.setItem(slot++, buildActiveItemTooltip(item));
        }

        inv.setItem(45, createButton(Material.ARROW, "§c◀ Назад в аукцион", "§7Вернуться к списку товаров", null));
        player.openInventory(inv);
    }

    private static ItemStack buildActiveItemTooltip(AuctionItem listing) {
        ItemStack original = listing.getItemStack();
        ItemStack display = original.clone();
        ItemMeta meta = display.getItemMeta();

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("➥ ", NamedTextColor.RED)
                .append(Component.text("Нажмите, чтобы купить", NamedTextColor.WHITE)));
        lore.add(Component.text("──────────────────", NamedTextColor.DARK_RED));
        lore.add(Component.text("$ ", NamedTextColor.GREEN)
                .append(Component.text("Цена: ", NamedTextColor.WHITE))
                .append(Component.text("$" + formatNumber(listing.getPrice()), NamedTextColor.GREEN)));
        lore.add(Component.text("★ ", NamedTextColor.YELLOW)
                .append(Component.text("Продавец: ", NamedTextColor.WHITE))
                .append(Component.text(listing.getSellerName(), NamedTextColor.YELLOW)));
        lore.add(Component.text("◌ ", NamedTextColor.LIGHT_PURPLE)
                .append(Component.text("Истекает: ", NamedTextColor.WHITE))
                .append(Component.text(getRemainingTime(listing), NamedTextColor.LIGHT_PURPLE)));
        lore.add(Component.text("──────────────────", NamedTextColor.DARK_RED));

        if (meta != null) {
            List<Component> existingLore = meta.lore();
            if (existingLore != null) {
                lore.addAll(existingLore);
            }
            meta.lore(lore);
            display.setItemMeta(meta);
        }
        return display;
    }

    private static String getRemainingTime(AuctionItem listing) {
        long diff = listing.getExpiresAt() - System.currentTimeMillis();
        if (diff <= 0) return "0 ч.";
        long hours = diff / (1000 * 60 * 60);
        if (hours >= 24) return "24 ч.";
        return Math.max(1, hours) + " ч.";
    }

    private static String formatNumber(double val) {
        return String.format("%,.0f", val);
    }

    private static ItemStack createButton(Material mat, String name, String loreText, String model) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(name).decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(Component.text(loreText).decoration(TextDecoration.ITALIC, false)));
            if (model != null) meta.setItemModel(new NamespacedKey("custommenu", model));
            item.setItemMeta(meta);
        }
        return item;
    }

    private static ItemStack createPane(Material mat) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.empty());
            item.setItemMeta(meta);
        }
        return item;
    }
}
