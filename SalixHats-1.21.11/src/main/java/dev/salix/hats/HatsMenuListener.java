package dev.salix.hats;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public final class HatsMenuListener implements Listener {

    private final SalixHatsPlugin plugin;

    public HatsMenuListener(SalixHatsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        String expectedTitle = plugin.getConfig().getString("menu-title", "3D Шапки");
        if (!event.getView().title().equals(plugin.parse(expectedTitle))) return;

        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) return;

        if (clicked.getType() == Material.BARRIER) {
            plugin.removeHat(player);
            player.closeInventory();
            return;
        }

        if (!clicked.hasItemMeta()) return;
        String hatId = clicked.getItemMeta()
                .getPersistentDataContainer()
                .get(plugin.getHatIdKey(), PersistentDataType.STRING);
        if (hatId == null) return;

        HatDefinition def = plugin.getHat(hatId);
        if (def != null) {
            plugin.equipHat(player, def);
            player.closeInventory();
        }
    }
}
