package com.unitpvp;

import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class FFAManager {

    private final UnitPvP plugin;
    private final Set<UUID> players = new HashSet<>();

    public FFAManager(UnitPvP plugin) {
        this.plugin = plugin;
    }

    public void join(Player p) {
        if (plugin.duels().isInDuel(p)) {
            p.sendMessage("§cأنت في دويل الحين");
            return;
        }
        if (plugin.teleport(p, "ffa")) {
            players.add(p.getUniqueId());
            plugin.giveKit(p);
            p.sendMessage("§aدخلت FFA! الموت يرجعك مباشرة");
        }
    }

    public void leave(Player p) {
        players.remove(p.getUniqueId());
    }

    public boolean contains(Player p) {
        return players.contains(p.getUniqueId());
    }
}
