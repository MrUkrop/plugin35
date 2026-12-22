package com.example.custommenu;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DonateCommand implements CommandExecutor {

    private final HomeManager manager;

    public DonateCommand(HomeManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage("§cТолько для OP.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage("§cИспользование: /donate <игрок> <FENIX|KRONOS|HRANITEL|ЦУНДЕРОЧКА|DEDMOROZ|DADMIN>");
            return true;
        }
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage("§cИгрок не найден.");
            return true;
        }
        String donate = args[1].toUpperCase();
        manager.setDonate(target.getUniqueId(), donate);
        sender.sendMessage("§aИгроку §e" + target.getName() + " §aвыдан донат §e" + donate + " §a(лимит домов: " + manager.getMaxHomes(target.getUniqueId()) + ").");
        target.sendMessage("§aВам выдан донат §e" + donate + "§a! Ваш лимит домов: §e" + manager.getMaxHomes(target.getUniqueId()));
        return true;
    }
}
