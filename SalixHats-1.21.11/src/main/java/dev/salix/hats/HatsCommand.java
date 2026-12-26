package dev.salix.hats;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class HatsCommand implements CommandExecutor {

    private final SalixHatsPlugin plugin;

    public HatsCommand(SalixHatsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("salixhats.reload")) {
                sender.sendMessage(plugin.parse("<red>Недостаточно прав."));
                return true;
            }
            plugin.reloadConfig();
            plugin.loadHats();
            sender.sendMessage(plugin.parse("<green>Конфиг шапок перезагружен."));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }

        List<HatDefinition> list = new ArrayList<>(plugin.getHats().values());
        int size = Math.max(9, ((list.size() + 8) / 9) * 9);
        size = Math.min(54, size);

        Component title = plugin.parse(plugin.getConfig().getString("menu-title", "3D Шапки"));
        Inventory inv = Bukkit.createInventory(player, size, title);

        for (int i = 0; i < list.size() && i < size - 1; i++) {
            inv.setItem(i, plugin.createHatItem(list.get(i)));
        }

        ItemStack clearBtn = ItemStack.of(Material.BARRIER);
        ItemMeta meta = clearBtn.getItemMeta();
        meta.displayName(plugin.parse("<!i><red>Снять шапку"));
        clearBtn.setItemMeta(meta);
        inv.setItem(size - 1, clearBtn);

        player.openInventory(inv);
        return true;
    }
}
