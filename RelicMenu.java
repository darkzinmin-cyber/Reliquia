package com.reliquias;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/** Menu com todas as relíquias: clique numa para pegar. */
public final class RelicMenu implements InventoryHolder {

    private static final int[] SLOTS = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25};

    private final Inventory inventory;

    private RelicMenu() {
        this.inventory = Bukkit.createInventory(this, 36, Component.text("Relíquias", NamedTextColor.DARK_PURPLE));
        Relic[] all = Relic.values();
        for (int i = 0; i < all.length && i < SLOTS.length; i++) {
            inventory.setItem(SLOTS[i], all[i].create());
        }
    }

    public static void open(Player player) {
        player.openInventory(new RelicMenu().inventory);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}

final class MenuListener implements Listener {

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof RelicMenu)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!p.hasPermission("reliquias.admin")) return;
        if (e.getClickedInventory() == null || !(e.getClickedInventory().getHolder() instanceof RelicMenu)) return;
        Relic relic = Relic.of(e.getCurrentItem());
        if (relic == null) return;
        for (ItemStack left : p.getInventory().addItem(relic.create()).values()) {
            p.getWorld().dropItemNaturally(p.getLocation(), left);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof RelicMenu) {
            e.setCancelled(true);
        }
    }
}
