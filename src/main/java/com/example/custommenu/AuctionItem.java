package com.example.custommenu;

import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class AuctionItem {

    public enum Status {
        ACTIVE, SOLD, CANCELLED
    }

    private final String id;
    private final UUID sellerUuid;
    private final String sellerName;
    private final ItemStack itemStack;
    private final double price;
    private final long expiresAt;
    private Status status;

    public AuctionItem(String id, UUID sellerUuid, String sellerName, ItemStack itemStack,
                       double price, long expiresAt, Status status) {
        this.id = id;
        this.sellerUuid = sellerUuid;
        this.sellerName = sellerName;
        this.itemStack = itemStack;
        this.price = price;
        this.expiresAt = expiresAt;
        this.status = status;
    }

    public String getId() { return id; }
    public UUID getSellerUuid() { return sellerUuid; }
    public String getSellerName() { return sellerName; }
    public ItemStack getItemStack() { return itemStack.clone(); }
    public double getPrice() { return price; }
    public long getExpiresAt() { return expiresAt; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiresAt;
    }
}
