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
import java.util.*;

public class HomeManager {

    private final JavaPlugin plugin;
    private final File file;
    private FileConfiguration config;

    private final Map<UUID, Map<String, Location>> homes = new HashMap<>();
    private final Map<UUID, String> donates = new HashMap<>();

    public HomeManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "homes.yml");
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        if (!file.exists()) {
            try { file.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        config = YamlConfiguration.loadConfiguration(file);
        homes.clear();
        donates.clear();

        ConfigurationSection donateSec = config.getConfigurationSection("donates");
        if (donateSec != null) {
            for (String key : donateSec.getKeys(false)) {
                donates.put(UUID.fromString(key), donateSec.getString(key));
            }
        }

        ConfigurationSection homesSec = config.getConfigurationSection("homes");
        if (homesSec != null) {
            for (String uuidStr : homesSec.getKeys(false)) {
                UUID uuid = UUID.fromString(uuidStr);
                ConfigurationSection pSec = homesSec.getConfigurationSection(uuidStr);
                if (pSec == null) continue;
                Map<String, Location> map = new HashMap<>();
                for (String homeName : pSec.getKeys(false)) {
                    String worldName = pSec.getString(homeName + ".world");
                    if (worldName == null) continue;
                    World world = Bukkit.getWorld(worldName);
                    if (world == null) continue;
                    double x = pSec.getDouble(homeName + ".x");
                    double y = pSec.getDouble(homeName + ".y");
                    double z = pSec.getDouble(homeName + ".z");
                    float yaw = (float) pSec.getDouble(homeName + ".yaw");
                    float pitch = (float) pSec.getDouble(homeName + ".pitch");
                    map.put(homeName.toLowerCase(), new Location(world, x, y, z, yaw, pitch));
                }
                homes.put(uuid, map);
            }
        }
    }

    public void save() {
        config.set("donates", null);
        ConfigurationSection dSec = config.createSection("donates");
        donates.forEach((uuid, donate) -> dSec.set(uuid.toString(), donate));

        config.set("homes", null);
        ConfigurationSection hSec = config.createSection("homes");
        for (Map.Entry<UUID, Map<String, Location>> entry : homes.entrySet()) {
            ConfigurationSection pSec = hSec.createSection(entry.getKey().toString());
            for (Map.Entry<String, Location> hEntry : entry.getValue().entrySet()) {
                Location loc = hEntry.getValue();
                if (loc.getWorld() == null) continue;
                String path = hEntry.getKey();
                pSec.set(path + ".world", loc.getWorld().getName());
                pSec.set(path + ".x", loc.getX());
                pSec.set(path + ".y", loc.getY());
                pSec.set(path + ".z", loc.getZ());
                pSec.set(path + ".yaw", loc.getYaw());
                pSec.set(path + ".pitch", loc.getPitch());
            }
        }

        try { config.save(file); } catch (IOException e) { e.printStackTrace(); }
    }

    public int getMaxHomes(UUID uuid) {
        String donate = donates.getOrDefault(uuid, "ИГРОК").toUpperCase();
        return switch (donate) {
            case "FENIX" -> 2;
            case "KRONOS" -> 3;
            case "HRANITEL" -> 4;
            case "ЦУНДЕРОЧКА" -> 5;
            case "DEDMOROZ" -> 6;
            case "DADMIN" -> 7;
            default -> 1;
        };
    }

    public String getDonate(UUID uuid) {
        return donates.getOrDefault(uuid, "ИГРОК");
    }

    public void setDonate(UUID uuid, String donate) {
        donates.put(uuid, donate.toUpperCase());
        save();
    }

    public boolean setHome(UUID uuid, String name, Location loc) {
        Map<String, Location> map = homes.computeIfAbsent(uuid, k -> new HashMap<>());
        String key = name.toLowerCase();
        if (!map.containsKey(key) && map.size() >= getMaxHomes(uuid)) return false;
        map.put(key, loc.clone());
        save();
        return true;
    }

    public Location getHome(UUID uuid, String name) {
        return homes.getOrDefault(uuid, Collections.emptyMap()).get(name.toLowerCase());
    }

    public boolean deleteHome(UUID uuid, String name) {
        Map<String, Location> map = homes.get(uuid);
        if (map == null) return false;
        if (map.remove(name.toLowerCase()) != null) {
            save();
            return true;
        }
        return false;
    }

    public Map<String, Location> getHomes(UUID uuid) {
        return homes.getOrDefault(uuid, Collections.emptyMap());
    }
}
