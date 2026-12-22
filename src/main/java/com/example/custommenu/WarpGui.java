package com.example.custommenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;

public class WarpGui {

    public static void open(Player player, WarpManager manager) {
        WarpHolder holder = new WarpHolder();
        Inventory inv = Bukkit.createInventory(holder, 54,
                Component.text("ВАРПЫ", NamedTextColor.BLACK, TextDecoration.BOLD));
        holder.setInventory(inv);

        int slot = 0;
        for (Map.Entry<String, Location> entry : manager.getWarps().entrySet()) {
            if (slot >= 45) break;
            String name = entry.getKey();
            Location loc = entry.getValue();

            ItemStack item = new ItemStack(Material.ENDER_PEARL);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.text(name, NamedTextColor.AQUA, TextDecoration.BOLD)
                        .decoration(TextDecoration.ITALIC, false));
                meta.lore(List.of(
                        Component.text("➥ ", NamedTextColor.RED)
                                .append(Component.text("Нажмите, чтобы телепортироваться", NamedTextColor.WHITE)),
                        Component.text("Мир: " + (loc.getWorld() != null ? loc.getWorld().getName() : "?"), NamedTextColor.GRAY)
                ));
                if (slot < 9) {
                    meta.setItemModel(new NamespacedKey("custommenu", "main_warps_" + slot));
                }
                item.setItemMeta(meta);
            }
            inv.setItem(slot++, item);
        }

        if (slot == 0) {
            ItemStack empty = new ItemStack(Material.BARRIER);
            ItemMeta meta = empty.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.text("Варпов пока нет", NamedTextColor.RED));
                empty.setItemMeta(meta);
            }
            inv.setItem(22, empty);
        }

        // Кнопка назад
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta backMeta = back.getItemMeta();
        if (backMeta != null) {
            backMeta.displayName(Component.text("§c◀ Назад", NamedTextColor.RED));
            back.setItemMeta(backMeta);
        }
        inv.setItem(45, back);

        player.openInventory(inv);
    }
}
