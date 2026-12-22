package com.example.custommenu;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.Location;

public class HomeCommand implements CommandExecutor {

    private final HomeManager manager;

    public HomeCommand(HomeManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }

        switch (command.getName().toLowerCase()) {
            case "sethome" -> {
                String name = args.length > 0 ? args[0] : "home";
                if (manager.setHome(player.getUniqueId(), name, player.getLocation())) {
                    player.sendMessage("§aДом §e" + name + " §aустановлен. Ваш лимит: §e" + manager.getMaxHomes(player.getUniqueId()));
                } else {
                    player.sendMessage("§cДостигнут лимит домов (" + manager.getMaxHomes(player.getUniqueId()) + ").");
                }
                return true;
            }
            case "home" -> {
                if (args.length == 0) {
                    var homes = manager.getHomes(player.getUniqueId());
                    if (homes.isEmpty()) {
                        player.sendMessage("§cУ вас нет установленных домов.");
                        return true;
                    }
                    player.sendMessage("§aВаши дома: §e" + String.join(", ", homes.keySet()));
                    return true;
                }
                Location loc = manager.getHome(player.getUniqueId(), args[0]);
                if (loc == null) {
                    player.sendMessage("§cДом §e" + args[0] + " §cне найден.");
                    return true;
                }
                player.teleport(loc);
                player.sendMessage("§aВы телепортированы домой §e" + args[0]);
                return true;
            }
            case "delhome" -> {
                if (args.length == 0) {
                    player.sendMessage("§cИспользование: /delhome <название>");
                    return true;
                }
                if (manager.deleteHome(player.getUniqueId(), args[0])) {
                    player.sendMessage("§aДом §e" + args[0] + " §aудалён.");
                } else {
                    player.sendMessage("§cДом §e" + args[0] + " §cне найден.");
                }
                return true;
            }
            case "homes" -> {
                var homes = manager.getHomes(player.getUniqueId());
                if (homes.isEmpty()) {
                    player.sendMessage("§cУ вас нет установленных домов.");
                } else {
                    player.sendMessage("§aВаши дома: §e" + String.join(", ", homes.keySet()));
                }
                return true;
            }
        }
        return true;
    }
}
