package dev.salix.hats;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.LinkedHashMap;
import java.util.Map;

public final class SalixHatsPlugin extends JavaPlugin {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private NamespacedKey hatIdKey;
    private final Map<String, HatDefinition> hats = new LinkedHashMap<>();
    private BukkitTask particleTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.hatIdKey = new NamespacedKey(this, "hat_id");
        loadHats();

        HatsCommand command = new HatsCommand(this);
        getCommand("hats").setExecutor(command);
        getServer().getPluginManager().registerEvents(new HatsMenuListener(this), this);

        startParticleTask();
    }

    @Override
    public void onDisable() {
        stopParticleTask();
    }

    public void loadHats() {
        hats.clear();
        ConfigurationSection section = getConfig().getConfigurationSection("hats");
        if (section == null) return;

        for (String id : section.getKeys(false)) {
            ConfigurationSection hatSec = section.getConfigurationSection(id);
            if (hatSec == null) continue;

            Material mat = Material.matchMaterial(hatSec.getString("material", "PAPER"));
            if (mat == null) mat = Material.PAPER;

            hats.put(id, new HatDefinition(
                    id,
                    hatSec.getString("name", id),
                    mat,
                    hatSec.getString("item-model", ""),
                    hatSec.getStringList("lore")
            ));
        }

        if (isEnabled()) {
            startParticleTask();
        }
    }

    private void startParticleTask() {
        stopParticleTask();

        long periodTicks = Math.max(2L, getConfig().getLong("sakura-particles.period-ticks", 6L));
        int count = Math.max(1, getConfig().getInt("sakura-particles.count", 2));

        this.particleTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.isOnline() || player.isDead()) continue;

                String hatId = getEquippedHatId(player);
                if (!"sakura_hat".equals(hatId)) continue;

                Location loc = player.getLocation().add(0.0, 2.25, 0.0);
                player.getWorld().spawnParticle(
                        Particle.CHERRY_LEAVES,
                        loc,
                        count,
                        0.45,
                        0.25,
                        0.45,
                        0.01
                );
            }
        }, periodTicks, periodTicks);
    }

    private void stopParticleTask() {
        if (particleTask != null) {
            particleTask.cancel();
            particleTask = null;
        }
    }

    public String getEquippedHatId(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (!isHatItem(helmet)) return null;
        return helmet.getItemMeta()
                .getPersistentDataContainer()
                .get(hatIdKey, PersistentDataType.STRING);
    }

    public NamespacedKey getHatIdKey() {
        return hatIdKey;
    }

    public HatDefinition getHat(String id) {
        return hats.get(id);
    }

    public Map<String, HatDefinition> getHats() {
        return hats;
    }

    public Component parse(String miniMessageText) {
        return MM.deserialize(miniMessageText);
    }

    public ItemStack createHatItem(HatDefinition def) {
        ItemStack item = ItemStack.of(def.material(), 1);

        if (def.itemModel() != null && !def.itemModel().isBlank()) {
            Key modelKey = Key.key(def.itemModel());
            item.setData(DataComponentTypes.ITEM_MODEL, modelKey);
        }

        ItemMeta meta = item.getItemMeta();
        meta.displayName(MM.deserialize("<!i>" + def.nameMiniMessage()));
        if (!def.loreMiniMessage().isEmpty()) {
            meta.lore(def.loreMiniMessage().stream()
                    .map(line -> MM.deserialize("<!i>" + line))
                    .toList());
        }
        meta.getPersistentDataContainer().set(hatIdKey, PersistentDataType.STRING, def.id());
        item.setItemMeta(meta);
        return item;
    }

    public void equipHat(Player player, HatDefinition def) {
        ItemStack currentHelmet = player.getInventory().getHelmet();
        if (currentHelmet != null && !currentHelmet.getType().isAir() && !isHatItem(currentHelmet)) {
            player.sendMessage(MM.deserialize("<red>Сначала снимите текущий шлем, чтобы надеть 3D-шапку."));
            return;
        }
        player.getInventory().setHelmet(createHatItem(def));
        player.sendMessage(MM.deserialize("<green>Надета шапка: " + def.nameMiniMessage()));
    }

    public void removeHat(Player player) {
        ItemStack currentHelmet = player.getInventory().getHelmet();
        if (currentHelmet != null && isHatItem(currentHelmet)) {
            player.getInventory().setHelmet(null);
            player.sendMessage(MM.deserialize("<yellow>3D-шапка снята."));
        }
    }

    public boolean isHatItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(hatIdKey, PersistentDataType.STRING);
    }
}
