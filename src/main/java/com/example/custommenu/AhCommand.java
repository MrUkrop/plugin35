package com.example.custommenu;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class AhCommand implements CommandExecutor {

    private final CustomMenuPlugin plugin;
    private final AuctionManager manager;

    public AhCommand(CustomMenuPlugin plugin, AuctionManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }

        if (args.length == 0) {
            AuctionGui.openMain(player, manager, 1);
            return true;
        }

        if (args[0].equalsIgnoreCase("sell")) {
            if (args.length < 2) {
                player.sendMessage("§cИспользование: /ah sell <цена>");
                return true;
            }
            double price;
            try {
                price = Double.parseDouble(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage("§cНекорректная цена.");
                return true;
            }
            if (price <= 0) {
                player.sendMessage("§cЦена должна быть больше 0.");
                return true;
            }
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (hand == null || hand.getType() == Material.AIR) {
                player.sendMessage("§cВозьмите предмет в руку.");
                return true;
            }

            ItemStack toSell = hand.clone();
            hand.setAmount(0);

            long expires = System.currentTimeMillis() + 24L * 60 * 60 * 1000;
            AuctionItem item = new AuctionItem(
                    UUID.randomUUID().toString(),
                    player.getUniqueId(),
                    player.getName(),
                    toSell,
                    price,
                    expires,
                    AuctionItem.Status.ACTIVE
            );
            manager.addItem(item);
            player.sendMessage("§aТовар выставлен на аукцион за $" + price);
            AuctionGui.openMain(player, manager, 1);
            return true;
        }

        if (args[0].equalsIgnoreCase("balance")) {
            player.sendMessage("§aВаш баланс: $" + manager.getBalance(player.getUniqueId()));
            return true;
        }

        player.sendMessage("§e/ah — открыть аукцион\n§e/ah sell <цена> — выставить предмет\n§e/ah balance — баланс");
        return true;
    }
}
