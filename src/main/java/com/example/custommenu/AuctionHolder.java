package com.example.custommenu;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class AuctionHolder implements InventoryHolder {

    public enum Type { MAIN_AH, MY_AH }

    private final Type type;
    private final int page;
    private Inventory inventory;

    public AuctionHolder(Type type, int page) {
        this.type = type;
        this.page = page;
    }

    public Type getType() {
        return type;
    }

    public int getPage() {
        return page;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
