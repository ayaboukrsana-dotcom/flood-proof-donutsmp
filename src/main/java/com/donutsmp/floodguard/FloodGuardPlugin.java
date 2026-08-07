package com.donutsmp.floodguard;

import org.bukkit.plugin.java.JavaPlugin;

public final class FloodGuardPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(new WaterLavaListener(this), this);
        getLogger().info("DonutFloodGuard activado - agua/lava en superficie duran "
            + getConfig().getInt("timer-seconds") + " segundos.");
    }
}
