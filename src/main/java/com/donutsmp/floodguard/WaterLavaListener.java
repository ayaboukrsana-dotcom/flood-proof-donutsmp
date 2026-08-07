package com.donutsmp.floodguard;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class WaterLavaListener implements Listener {

    private final FloodGuardPlugin plugin;
    private final int timerTicks;
    private final boolean useSkyAccess;
    private final int minSurfaceY;
    private final List<String> activeWorlds;

    public WaterLavaListener(FloodGuardPlugin plugin) {
        this.plugin = plugin;
        FileConfiguration config = plugin.getConfig();
        this.timerTicks = config.getInt("timer-seconds") * 20; // 20 ticks = 1 segundo
        this.useSkyAccess = config.getBoolean("use-sky-access");
        this.minSurfaceY = config.getInt("min-surface-y");
        this.activeWorlds = config.getStringList("worlds");
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();
        Material type = block.getType();

        // Solo nos interesan agua y lava (fuentes)
        if (type != Material.WATER && type != Material.LAVA) return;

        World world = block.getWorld();

        // Filtrar por mundos si la lista no está vacía
        if (!activeWorlds.isEmpty() && !activeWorlds.contains(world.getName())) return;

        // Verificar si es superficie
        if (!isSurface(block)) return;

        // Programar la eliminación
        new BukkitRunnable() {
            @Override
            public void run() {
                if (block.getType() == Material.WATER || block.getType() == Material.LAVA) {
                    block.setType(Material.AIR);
                }
            }
        }.runTaskLater(plugin, timerTicks);
    }

    private boolean isSurface(Block block) {
        if (useSkyAccess) {
            // Tiene acceso directo al cielo (luz de cielo = 15)
            return block.getLightFromSky() == 15;
        } else {
            // Solo por altura
            return block.getY() >= minSurfaceY;
        }
    }
}
