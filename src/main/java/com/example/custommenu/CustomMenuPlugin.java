package com.example.custommenu;

import org.bukkit.plugin.java.JavaPlugin;

public final class CustomMenuPlugin extends JavaPlugin {

    private AuctionManager auctionManager;
    private WarpManager warpManager;
    private HomeManager homeManager;

    @Override
    public void onEnable() {
        this.auctionManager = new AuctionManager(this);
        this.auctionManager.load();

        this.warpManager = new WarpManager(this);
        this.warpManager.load();

        this.homeManager = new HomeManager(this);
        this.homeManager.load();

        this.getCommand("menu").setExecutor(new MenuCommand());
        this.getCommand("ah").setExecutor(new AhCommand(this, auctionManager));
        this.getCommand("setwarp").setExecutor(new SetWarpCommand(warpManager));
        this.getCommand("warp").setExecutor(new WarpCommand(warpManager));
        this.getCommand("sethome").setExecutor(new HomeCommand(homeManager));
        this.getCommand("home").setExecutor(new HomeCommand(homeManager));
        this.getCommand("delhome").setExecutor(new HomeCommand(homeManager));
        this.getCommand("homes").setExecutor(new HomeCommand(homeManager));
        this.getCommand("donate").setExecutor(new DonateCommand(homeManager));

        getServer().getPluginManager().registerEvents(new MenuListener(this, auctionManager, warpManager), this);
    }

    @Override
    public void onDisable() {
        if (auctionManager != null) auctionManager.save();
        if (warpManager != null) warpManager.save();
        if (homeManager != null) homeManager.save();
    }

    public AuctionManager getAuctionManager() { return auctionManager; }
    public WarpManager getWarpManager() { return warpManager; }
    public HomeManager getHomeManager() { return homeManager; }
}
