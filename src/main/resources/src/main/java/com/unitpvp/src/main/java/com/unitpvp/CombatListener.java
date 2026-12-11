package com.unitpvp;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class CombatListener implements Listener {

    private final UnitPvP plugin;

    public CombatListener(UnitPvP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player dead = e.getEntity();
        Player killer = dead.getKiller();

        plugin.addDeath(dead.getUniqueId());
        if (killer != null) plugin.addKill(killer.getUniqueId());

        if (plugin.ffa().contains(dead) || plugin.duels().isInDuel(dead)) {
            e.getDrops().clear();
            e.setDroppedExp(0);
        }
        plugin.duels().finish(dead);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player p = e.getPlayer();
        boolean inFFA = plugin.ffa().contains(p);

        Location loc = plugin.point(inFFA ? "ffa" : "spawn");
        if (loc != null) e.setRespawnLocation(loc);

        if (inFFA) {
            plugin.getServer().getScheduler().runTask(plugin, () -> plugin.giveKit(p));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        plugin.ffa().leave(p);
        plugin.duels().finish(p);
    }
}
