package com.kammoun.perWorldInventory;

import com.kammoun.perWorldInventory.Managers.InventoriesManager;
import org.bukkit.plugin.java.JavaPlugin;


public final class Main extends JavaPlugin {

    private InventoriesManager inventoriesManager;

    @Override
    public void onEnable() {
        // Plugin startup logic
        this.inventoriesManager = new InventoriesManager(this);

    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public InventoriesManager getInventoriesManager() {
        return inventoriesManager;
    }
}
