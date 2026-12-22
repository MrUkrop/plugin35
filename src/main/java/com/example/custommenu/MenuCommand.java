package com.example.custommenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MenuCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эту команду может использовать только игрок.");
            return true;
        }

        MenuHolder holder = new MenuHolder();
        Inventory menu = Bukkit.createInventory(holder, 54,
                Component.text("ГЛАВНОЕ МЕНЮ", NamedTextColor.DARK_GRAY, TextDecoration.BOLD));
        holder.setInventory(menu);

        // Верхняя декоративная шапка: 9x2 фрагментов, чтобы рисунок
        // занимал широкую область интерфейса, а не один слот.
        placeHeader(menu);

        // Кнопки 3x3 расположены ниже шапки.
        placeButtonArtwork(menu, 20, "main_auction");
        placeButtonArtwork(menu, 23, "main_donate");
        placeButtonArtwork(menu, 26, "main_warps");

        player.openInventory(menu);
        return true;
    }

    private void placeHeader(Inventory inventory) {
        for (int tile = 0; tile < 18; tile++) {
            int row = tile / 9;
            int column = tile % 9;
            int slot = row * 9 + column;
            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.empty());
                meta.setItemModel(new NamespacedKey("custommenu", "header_" + tile));
                item.setItemMeta(meta);
            }
            inventory.setItem(slot, item);
        }
    }

    private void placeButtonArtwork(Inventory inventory, int firstSlot, String modelPrefix) {
        for (int tile = 0; tile < 9; tile++) {
            int row = tile / 3;
            int column = tile % 3;
            int slot = firstSlot + row * 9 + column;

            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.empty());
                meta.setItemModel(new NamespacedKey("custommenu", modelPrefix + "_" + tile));
                item.setItemMeta(meta);
            }
            inventory.setItem(slot, item);
        }
    }

}
