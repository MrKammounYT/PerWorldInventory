package com.kammoun.perWorldInventory.Listeners;

import com.kammoun.perWorldInventory.Main;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;

public class PlayerWorldChange implements Listener {

    private final Main plugin;

    public PlayerWorldChange(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onWorldChangeEvent(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        World newWorld = player.getWorld();
        World oldWorld = event.getFrom();
        plugin.getInventoriesManager().savePlayerState(player, oldWorld);
        plugin.getInventoriesManager().savePlayerState(player, newWorld);

    }

}
