package com.example.custommenu;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WarpCommand implements CommandExecutor {

    private final WarpManager warpManager;

    public WarpCommand(WarpManager warpManager) {
        this.warpManager = warpManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }

        if (args.length == 0) {
            WarpGui.open(player, warpManager);
            return true;
        }

        Location loc = warpManager.getWarp(args[0]);
        if (loc == null) {
            player.sendMessage("§cВарп §e" + args[0] + " §cне найден.");
            return true;
        }

        player.teleport(loc);
        player.sendMessage("§aВы телепортированы на варп §e" + args[0]);
        return true;
    }
}
