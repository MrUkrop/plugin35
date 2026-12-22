package com.example.custommenu;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class AuctionManager {

    private final JavaPlugin plugin;
    private final File file;
    private FileConfiguration config;

    private final List<AuctionItem> items = new ArrayList<>();
    private final Map<UUID, Double> balances = new HashMap<>();

    public AuctionManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "auctions.yml");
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
        items.clear();
        balances.clear();

        // Загрузка балансов
        ConfigurationSection balSec = config.getConfigurationSection("balances");
        if (balSec != null) {
            for (String key : balSec.getKeys(false)) {
                balances.put(UUID.fromString(key), balSec.getDouble(key, 10_000_000.0));
            }
        }

        // Загрузка лотов
        List<?> list = config.getList("items");
        if (list != null) {
            for (Object obj : list) {
                if (obj instanceof Map<?, ?> map) {
                    try {
                        String id = String.valueOf(map.get("id"));
                        UUID seller = UUID.fromString(String.valueOf(map.get("sellerUuid")));
                        String sellerName = String.valueOf(map.get("sellerName"));
                        ItemStack stack = (ItemStack) map.get("item");
                        double price = Double.parseDouble(String.valueOf(map.get("price")));
                        long expires = Long.parseLong(String.valueOf(map.get("expiresAt")));
                        AuctionItem.Status status = AuctionItem.Status.valueOf(String.valueOf(map.get("status")));
                        if (stack != null) {
                            items.add(new AuctionItem(id, seller, sellerName, stack, price, expires, status));
                        }
                    } catch (Exception ignored) {}
                }
            }
        }

        // Демо-товары больше НЕ добавляются автоматически.
        // Старые демо-лоты из auctions.yml нужно удалить вручную.
    }

    public void save() {
        config.set("balances", null);
        ConfigurationSection balSec = config.createSection("balances");
        for (Map.Entry<UUID, Double> entry : balances.entrySet()) {
            balSec.set(entry.getKey().toString(), entry.getValue());
        }

        List<Map<String, Object>> serialized = new ArrayList<>();
        for (AuctionItem item : items) {
            // В файл сохраняем только активные лоты
            if (item.getStatus() != AuctionItem.Status.ACTIVE || item.isExpired()) {
                continue;
            }
            Map<String, Object> map = new HashMap<>();
            map.put("id", item.getId());
            map.put("sellerUuid", item.getSellerUuid().toString());
            map.put("sellerName", item.getSellerName());
            map.put("item", item.getItemStack());
            map.put("price", item.getPrice());
            map.put("expiresAt", item.getExpiresAt());
            map.put("status", item.getStatus().name());
            serialized.add(map);
        }
        config.set("items", serialized);

        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public double getBalance(UUID uuid) {
        return balances.getOrDefault(uuid, 10_000_000.0);
    }

    public void setBalance(UUID uuid, double amount) {
        balances.put(uuid, amount);
    }

    public boolean withdraw(UUID uuid, double amount) {
        double bal = getBalance(uuid);
        if (bal < amount) return false;
        balances.put(uuid, bal - amount);
        return true;
    }

    public void deposit(UUID uuid, double amount) {
        balances.put(uuid, getBalance(uuid) + amount);
    }

    public List<AuctionItem> getAllItems() {
        return items;
    }

    public void addItem(AuctionItem item) {
        items.add(0, item);
        save();
    }

    public boolean buyItem(AuctionItem listing, Player buyer) {
        if (listing.getStatus() != AuctionItem.Status.ACTIVE || listing.isExpired()) {
            return false;
        }
        if (listing.getSellerUuid().equals(buyer.getUniqueId())) {
            buyer.sendMessage("§cНельзя купить собственный товар.");
            return false;
        }
        if (!withdraw(buyer.getUniqueId(), listing.getPrice())) {
            buyer.sendMessage("§cНедостаточно средств!");
            return false;
        }

        deposit(listing.getSellerUuid(), listing.getPrice());
        if (Bukkit.getPlayer(listing.getSellerUuid()) != null) {
            Bukkit.getPlayer(listing.getSellerUuid()).sendMessage(
                    "§aВаш товар был куплен игроком " + buyer.getName() + " за $" + listing.getPrice()
            );
        }

        buyer.getInventory().addItem(listing.getItemStack());
        listing.setStatus(AuctionItem.Status.SOLD);
        save();
        return true;
    }

    public boolean cancelItem(AuctionItem listing, Player seller) {
        if (!listing.getSellerUuid().equals(seller.getUniqueId())) return false;
        if (listing.getStatus() != AuctionItem.Status.ACTIVE) return false;

        listing.setStatus(AuctionItem.Status.CANCELLED);
        seller.getInventory().addItem(listing.getItemStack());
        save();
        return true;
    }

    /**
     * Удаляет из памяти и с диска все неактуальные лоты (SOLD, CANCELLED, истёкшие).
     */
    public void purgeInactive() {
        items.removeIf(item -> item.getStatus() != AuctionItem.Status.ACTIVE || item.isExpired());
        save();
    }
}
