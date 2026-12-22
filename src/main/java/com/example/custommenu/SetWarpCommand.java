package com.example.custommenu;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetWarpCommand implements CommandExecutor {

    private final WarpManager warpManager;

    public SetWarpCommand(WarpManager warpManager) {
        this.warpManager = warpManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }

        if (!player.isOp() && !player.hasPermission("custommenu.setwarp")) {
            player.sendMessage("§cУ вас нет прав для этой команды.");
            return true;
        }

        if (args.length < 1) {
            player.sendMessage("§cИспользование: /setwarp <название>");
            return true;
        }

        String name = args[0].toLowerCase();
        Location loc = player.getLocation();

        warpManager.setWarp(name, loc);
        player.sendMessage("§aВарп §e" + name + " §aуспешно установлен.");
        return true;
    }
}
