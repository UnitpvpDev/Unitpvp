package com.unitpvp;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class UnitPvP extends JavaPlugin {

    public static final MiniMessage MM = MiniMessage.miniMessage();

    private final Map<UUID, Integer> kills = new HashMap<>();
    private final Map<UUID, Integer> deaths = new HashMap<>();
    private FFAManager ffa;
    private DuelManager duels;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ffa = new FFAManager(this);
        duels = new DuelManager(this);
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
        Bukkit.getScheduler().runTaskTimer(this, this::refreshHud, 20L, 20L);
        getLogger().info("UnitPvP enabled");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) return true;

        switch (cmd.getName().toLowerCase()) {
            case "spawn" -> {
                if (duels.isInDuel(p)) {
                    p.sendMessage("§cما تقدر ترجع للسباون وأنت في دويل");
                    return true;
                }
                ffa.leave(p);
                teleport(p, "spawn");
            }
            case "ffa" -> ffa.join(p);
            case "duel" -> duels.request(p, args);
            case "duelaccept" -> duels.accept(p);
            case "setpoint" -> {
                if (args.length < 1) {
                    p.sendMessage("§cاستخدم: /setpoint spawn | ffa | duel1 | duel2");
                    return true;
                }
                getConfig().set(args[0].toLowerCase(), p.getLocation());
                saveConfig();
                p.sendMessage("§aتم حفظ النقطة: " + args[0]);
            }
            default -> { return false; }
        }
        return true;
    }

    public Location point(String name) {
        return getConfig().getObject(name, Location.class);
    }

    public boolean teleport(Player p, String name) {
        Location loc = point(name);
        if (loc == null) {
            p.sendMessage("§cالنقطة " + name + " غير مضبوطة بعد");
            return false;
        }
        p.teleport(loc);
        return true;
    }

    public void giveKit(Player p) {
        p.getInventory().clear();
        p.getInventory().setArmorContents(new ItemStack[]{
                new ItemStack(Material.IRON_BOOTS),
                new ItemStack(Material.IRON_LEGGINGS),
                new ItemStack(Material.IRON_CHESTPLATE),
                new ItemStack(Material.IRON_HELMET)
        });
        p.getInventory().addItem(
                new ItemStack(Material.IRON_SWORD),
                new ItemStack(Material.GOLDEN_APPLE, 4)
        );
        p.setFoodLevel(20);
        p.setHealth(p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());
    }

    public void addKill(UUID id) { kills.merge(id, 1, Integer::sum); }
    public void addDeath(UUID id) { deaths.merge(id, 1, Integer::sum); }
    public FFAManager ffa() { return ffa; }
    public DuelManager duels() { return duels; }

    private void refreshHud() {
        int online = Bukkit.getOnlinePlayers().size();
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendPlayerListHeaderAndFooter(
                    MM.deserialize("<gradient:#ffaa00:#ff5500><bold>UnitPvP</bold></gradient>\n<gray>FFA • Duels • Kits</gray>\n"),
                    MM.deserialize("\n<gray>Online: <white>" + online + "</white>")
            );
            p.setScoreboard(buildBoard(p, online));
        }
    }

    private Scoreboard buildBoard(Player p, int online) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective obj = board.registerNewObjective("unitpvp", Criteria.DUMMY,
                MM.deserialize("<gradient:#ffaa00:#ff5500><bold>UnitPvP</bold></gradient>"));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        int k = kills.getOrDefault(p.getUniqueId(), 0);
        int d = deaths.getOrDefault(p.getUniqueId(), 0);
        String kd = d == 0 ? String.valueOf(k) : String.format("%.2f", (double) k / d);

        String[] lines = {
                "§7-----------",
                "§fKills: §a" + k,
                "§fDeaths: §c" + d,
                "§fK/D: §e" + kd,
                "§8 ",
                "§fOnline: §b" + online,
                "§7-----------§r",
                "§6UnitPvP"
        };
        for (int i = 0; i < lines.length; i++) {
            obj.getScore(lines[i]).setScore(lines.length - i);
        }
        return board;
    }
              }
