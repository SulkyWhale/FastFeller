package io.github.sulkywhale.fastfeller;

import io.github.sulkywhale.fastfeller.listeners.BlockBreakListener;
import org.bukkit.plugin.java.JavaPlugin;

public class FastFeller extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new BlockBreakListener(), this);

        getLogger().info("Plugin enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("Plugin disabled.");
    }
}
