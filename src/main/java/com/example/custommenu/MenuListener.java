package com.example.custommenu;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class MenuListener implements Listener {

    private final CustomMenuPlugin plugin;
    private final AuctionManager auctionManager;
    private final WarpManager warpManager;

    public MenuListener(CustomMenuPlugin plugin, AuctionManager auctionManager, WarpManager warpManager) {
        this.plugin = plugin;
        this.auctionManager = auctionManager;
        this.warpManager = warpManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (event.getInventory().getHolder() instanceof MenuHolder) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            // Каждая кнопка занимает 3x3 слота: реагируем на любой её фрагмент.
            if (isButtonTile(slot, 10)) {
                AuctionGui.openMain(player, auctionManager, 1);
            } else if (isButtonTile(slot, 13)) {
                DonateGui.open(player);
            } else if (isButtonTile(slot, 16)) {
                WarpGui.open(player, warpManager);
            }
            return;
        }

        if (event.getInventory().getHolder() instanceof DonateHolder) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            if (slot == 45) {
                new MenuCommand().onCommand(player, null, "menu", new String[0]);
            }
            return;
        }

        if (event.getInventory().getHolder() instanceof WarpHolder) {
            event.setCancelled(true);
            int slot = event.getRawSlot();

            if (slot == 45) {
                new MenuCommand().onCommand(player, null, "menu", new String[0]);
                return;
            }

            if (slot >= 0 && slot < 45) {
                ItemStack clicked = event.getCurrentItem();
                if (clicked == null || clicked.getType() == Material.AIR || clicked.getType() == Material.BARRIER) return;

                if (clicked.hasItemMeta() && clicked.getItemMeta() != null && clicked.getItemMeta().hasDisplayName()) {
                    String displayName = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                            .serialize(clicked.getItemMeta().displayName()).toLowerCase();
                    var loc = warpManager.getWarp(displayName);
                    if (loc != null) {
                        player.teleport(loc);
                        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
                        player.sendMessage("§aВы телепортированы на варп §e" + displayName);
                        player.closeInventory();
                    }
                }
            }
            return;
        }

        if (event.getInventory().getHolder() instanceof AuctionHolder holder) {
            event.setCancelled(true);
            int slot = event.getRawSlot();

            if (holder.getType() == AuctionHolder.Type.MAIN_AH) {
                if (slot >= 0 && slot < 45) {
                    int index = (holder.getPage() - 1) * AuctionGui.ITEMS_PER_PAGE + slot;
                    if (index < auctionManager.getAllItems().size()) {
                        AuctionItem listing = auctionManager.getAllItems().get(index);
                        if (listing.getStatus() == AuctionItem.Status.ACTIVE && !listing.isExpired()) {
                            if (auctionManager.buyItem(listing, player)) {
                                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
                                player.sendMessage("§aВы купили предмет за $" + listing.getPrice());
                            }
                            AuctionGui.openMain(player, auctionManager, holder.getPage());
                        }
                    }
                    return;
                }

                switch (slot) {
                    case 45 -> AuctionGui.openMain(player, auctionManager, holder.getPage());
                    case 46 -> AuctionGui.openMyItems(player, auctionManager);
                    case 47 -> {
                        if (holder.getPage() > 1) {
                            AuctionGui.openMain(player, auctionManager, holder.getPage() - 1);
                        }
                    }
                    case 49 -> { }
                    case 51 -> AuctionGui.openMain(player, auctionManager, holder.getPage() + 1);
                }
            } else if (holder.getType() == AuctionHolder.Type.MY_AH) {
                if (slot >= 0 && slot < 45) {
                    ItemStack clicked = event.getCurrentItem();
                    if (clicked != null && clicked.getType() != Material.GRAY_DYE) {
                        for (AuctionItem item : auctionManager.getAllItems()) {
                            if (item.getSellerUuid().equals(player.getUniqueId())
                                    && item.getStatus() == AuctionItem.Status.ACTIVE) {
                                if (auctionManager.cancelItem(item, player)) {
                                    player.sendMessage("§eЛот снят с продажи, предмет возвращён.");
                                    AuctionGui.openMyItems(player, auctionManager);
                                    return;
                                }
                            }
                        }
                    }
                } else if (slot == 45) {
                    AuctionGui.openMain(player, auctionManager, 1);
                }
            }
        }
    }

    private boolean isButtonTile(int clickedSlot, int firstSlot) {
        int row = clickedSlot / 9;
        int column = clickedSlot % 9;
        int firstRow = firstSlot / 9;
        int firstColumn = firstSlot % 9;
        return row >= firstRow && row < firstRow + 3
                && column >= firstColumn && column < firstColumn + 3;
    }

}
