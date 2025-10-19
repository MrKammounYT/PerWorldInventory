package com.kammoun.perWorldInventory.Managers;

import com.kammoun.perWorldInventory.Main;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class InventoriesManager {

    private final Main main;
    private final File dataFolder;

    public InventoriesManager(Main main) {
        this.main = main;
        this.dataFolder = new File(main.getDataFolder(), "playerdata");
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }

    public void savePlayerState(Player player, World world) {
        if (player == null || world == null) return;

        YamlConfiguration config = getOrCreatePlayerDataFile(player);
        if (config == null) {
            main.getLogger().severe("Failed to load or create player data file for: " + player.getName());
            return;
        }

        String worldName = world.getName();
        String basePath = "worlds." + worldName;

        config.set(basePath + ".inventory", player.getInventory().getContents());
        config.set(basePath + ".armor", player.getInventory().getArmorContents());
        config.set(basePath + ".gamemode", player.getGameMode().name());

        config.set(basePath + ".stats.can-fly", player.getAllowFlight());
        config.set(basePath + ".stats.display-name", player.getDisplayName());
        config.set(basePath + ".stats.exhaustion", player.getExhaustion());
        config.set(basePath + ".stats.exp", player.getExp());
        config.set(basePath + ".stats.food", player.getFoodLevel());
        config.set(basePath + ".stats.flying", player.isFlying());
        config.set(basePath + ".stats.health", player.getHealth());
        config.set(basePath + ".stats.level", player.getLevel());
        config.set(basePath + ".stats.potion-effects", player.getActivePotionEffects());
        config.set(basePath + ".stats.saturation", player.getSaturation());
        config.set(basePath + ".stats.fall-distance", player.getFallDistance());
        config.set(basePath + ".stats.fire-ticks", player.getFireTicks());
        config.set(basePath + ".stats.max-air", player.getMaximumAir());
        config.set(basePath + ".stats.remaining-air", player.getRemainingAir());

        try {
            File playerFile = new File(dataFolder, player.getUniqueId() + ".yml");
            config.save(playerFile);
        } catch (IOException e) {
            main.getLogger().severe("Could not save player data for: " + player.getName());
            e.printStackTrace();
        }
    }

    public void loadPlayerState(Player player, World world) {
        if (player == null || world == null) return;

        clearPlayerState(player);

        File playerFile = new File(dataFolder, player.getUniqueId() + ".yml");
        if (!playerFile.exists()) {
            player.setGameMode(Bukkit.getDefaultGameMode());
            return;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);
        String worldName = world.getName();
        String basePath = "worlds." + worldName;

        if (!config.contains(basePath)) {
            player.setGameMode(Bukkit.getDefaultGameMode());
            return;
        }

        List<?> inventoryList = config.getList(basePath + ".inventory");
        if (inventoryList != null) {
            player.getInventory().setContents(inventoryList.toArray(new ItemStack[0]));
        }

        List<?> armorList = config.getList(basePath + ".armor");
        if (armorList != null) {
            player.getInventory().setArmorContents(armorList.toArray(new ItemStack[0]));
        }

        try {
            GameMode gm = GameMode.valueOf(config.getString(basePath + ".gamemode", Bukkit.getDefaultGameMode().name()));
            player.setGameMode(gm);
        } catch (IllegalArgumentException ignored) {
            player.setGameMode(Bukkit.getDefaultGameMode());
        }

        String statsPath = basePath + ".stats.";
        player.setAllowFlight(config.getBoolean(statsPath + "can-fly", false));
        player.setDisplayName(config.getString(statsPath + "display-name", player.getName()));
        player.setExhaustion((float) config.getDouble(statsPath + "exhaustion", 0.0));
        player.setExp((float) config.getDouble(statsPath + "exp", 0.0));
        player.setFoodLevel(config.getInt(statsPath + "food", 20));
        player.setFlying(config.getBoolean(statsPath + "flying", false));
        player.setHealth(config.getDouble(statsPath + "health", 20.0));
        player.setLevel(config.getInt(statsPath + "level", 0));
        player.setSaturation((float) config.getDouble(statsPath + "saturation", 5.0));
        player.setFallDistance((float) config.getDouble(statsPath + "fall-distance", 0.0));
        player.setFireTicks(config.getInt(statsPath + "fire-ticks", -20));
        player.setMaximumAir(config.getInt(statsPath + "max-air", 300));
        player.setRemainingAir(config.getInt(statsPath + "remaining-air", 300));

        List<?> potionEffectsList = config.getList(statsPath + "potion-effects");
        if (potionEffectsList != null) {
            for (Object effectObject : potionEffectsList) {
                if (effectObject instanceof PotionEffect) {
                    player.addPotionEffect((PotionEffect) effectObject);
                }
            }
        }
    }

    @Nullable
    private YamlConfiguration getOrCreatePlayerDataFile(Player player) {
        File playerFile = new File(dataFolder, player.getUniqueId().toString() + ".yml");
        if (!playerFile.exists()) {
            try {
                if (playerFile.createNewFile()) {
                    return YamlConfiguration.loadConfiguration(playerFile);
                }
                return null;
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }
        return YamlConfiguration.loadConfiguration(playerFile);
    }

    private void clearPlayerState(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(5.0F);
        player.setExhaustion(0.0F);
        player.setExp(0);
        player.setLevel(0);
        player.setAllowFlight(false);
        player.setFlying(false);
        player.setFallDistance(0.0F);
        player.setFireTicks(-20);
        player.setRemainingAir(player.getMaximumAir());
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }
    }
}
