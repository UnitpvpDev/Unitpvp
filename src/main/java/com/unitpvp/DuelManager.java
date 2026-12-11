package com.unitpvp;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DuelManager {

    private final UnitPvP plugin;
    private final Map<UUID, UUID> requests = new HashMap<>();
    private final Map<UUID, UUID> active = new HashMap<>();

    public DuelManager(UnitPvP plugin) {
        this.plugin = plugin;
    }

    public void request(Player from, String[] args) {
        if (args.length < 1) {
            from.sendMessage("§cاستخدم: /duel <اسم اللاعب>");
            return;
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null || target.equals(from)) {
            from.sendMessage("§cاللاعب غير متاح");
            return;
        }
        if (isInDuel(from) || isInDuel(target)) {
            from.sendMessage("§cأحدكم في دويل حالياً");
            return;
        }
        requests.put(target.getUniqueId(), from.getUniqueId());
        from.sendMessage("§aأرسلت التحدي إلى " + target.getName());
        target.sendMessage("§e" + from.getName() + " §7تحداك! اكتب §a/duelaccept");
    }

    public void accept(Player p) {
        UUID challengerId = requests.remove(p.getUniqueId());
        Player challenger = challengerId == null ? null : Bukkit.getPlayer(challengerId);
        if (challenger == null) {
            p.sendMessage("§cما عندك تحدي");
            return;
        }

        Location a = plugin.point("duel1");
        Location b = plugin.point("duel2");
        if (a == null || b == null) {
            p.sendMessage("§cالأرينا غير مضبوطة (/setpoint duel1 و /setpoint duel2)");
            return;
        }

        plugin.ffa().leave(p);
        plugin.ffa().leave(challenger);
        active.put(p.getUniqueId(), challenger.getUniqueId());
        active.put(challenger.getUniqueId(), p.getUniqueId());

        p.teleport(a);
        challenger.teleport(b);
        plugin.giveKit(p);
        plugin.giveKit(challenger);

        p.sendMessage("§aبدأ الدويل مع " + challenger.getName());
        challenger.sendMessage("§aبدأ الدويل مع " + p.getName());
    }

    public boolean isInDuel(Player p) {
        return active.containsKey(p.getUniqueId());
    }

    public void finish(Player loser) {
        UUID winnerId = active.remove(loser.getUniqueId());
        if (winnerId == null) return;
        active.remove(winnerId);

        Player winner = Bukkit.getPlayer(winnerId);
        if (winner == null) return;

        winner.sendMessage("§aفزت بالدويل!");
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            winner.getInventory().clear();
            plugin.teleport(winner, "spawn");
        }, 40L);
    }
}
