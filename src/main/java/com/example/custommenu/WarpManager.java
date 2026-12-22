package com.example.custommenu;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class WarpManager {

    private final JavaPlugin plugin;
    private final File file;
    private FileConfiguration config;
    private final Map<String, Location> warps = new LinkedHashMap<>();

    public WarpManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "warps.yml");
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        config = YamlConfiguration.loadConfiguration(file);
        warps.clear();

        ConfigurationSection sec = config.getConfigurationSection("warps");
        if (sec == null) return;

        for (String name : sec.getKeys(false)) {
            String worldName = sec.getString(name + ".world");
            if (worldName == null) continue;
            World world = Bukkit.getWorld(worldName);
            if (world == null) continue;

            double x = sec.getDouble(name + ".x");
            double y = sec.getDouble(name + ".y");
            double z = sec.getDouble(name + ".z");
            float yaw = (float) sec.getDouble(name + ".yaw");
            float pitch = (float) sec.getDouble(name + ".pitch");

            warps.put(name.toLowerCase(), new Location(world, x, y, z, yaw, pitch));
        }
    }

    public void save() {
        config.set("warps", null);
        ConfigurationSection sec = config.createSection("warps");
        for (Map.Entry<String, Location> entry : warps.entrySet()) {
            Location loc = entry.getValue();
            if (loc.getWorld() == null) continue;
            String path = entry.getKey();
            sec.set(path + ".world", loc.getWorld().getName());
            sec.set(path + ".x", loc.getX());
            sec.set(path + ".y", loc.getY());
            sec.set(path + ".z", loc.getZ());
            sec.set(path + ".yaw", loc.getYaw());
            sec.set(path + ".pitch", loc.getPitch());
        }
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setWarp(String name, Location location) {
        warps.put(name.toLowerCase(), location.clone());
        save();
    }

    public Location getWarp(String name) {
        return warps.get(name.toLowerCase());
    }

    public boolean deleteWarp(String name) {
        if (warps.remove(name.toLowerCase()) != null) {
            save();
            return true;
        }
        return false;
    }

    public Map<String, Location> getWarps() {
        return warps;
    }
}
