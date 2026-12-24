package com.aetherium.moblevels.commands;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.achievements.Achievement;
import com.aetherium.moblevels.achievements.PlayerStats;
import com.aetherium.moblevels.config.PluginConfig;
import com.aetherium.moblevels.data.MobProfile;
import com.aetherium.moblevels.data.MobRank;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * /aml — admin + player commands (stats, top, achievements).
 */
public final class AMLCommand implements CommandExecutor, TabCompleter {

    private final AetheriumMobLevels plugin;

    public AMLCommand(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        return switch (sub) {
            case "help" -> { sendHelp(sender); yield true; }
            case "stats" -> cmdStats(sender, args);
            case "top" -> cmdTop(sender, args);
            case "achievements", "logros" -> cmdAchievements(sender);
            case "reload" -> cmdReload(sender);
            case "info", "check" -> cmdCheck(sender);
            case "setlevel" -> cmdSetLevel(sender, args);
            case "setrank" -> cmdSetRank(sender, args);
            default -> {
                sender.sendMessage(PluginConfig.color("&cSubcomando desconocido. &7/aml help"));
                yield true;
            }
        };
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(PluginConfig.color("&6&lAETHERIUM Mob Levels &7— comandos"));
        sender.sendMessage(PluginConfig.color("&e/aml stats [jugador] &7— daño, kills y logros"));
        sender.sendMessage(PluginConfig.color("&e/aml top [damage|kills] &7— ranking"));
        sender.sendMessage(PluginConfig.color("&e/aml achievements &7— lista de logros y progreso"));
        if (sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(PluginConfig.color("&c/aml reload &7— recargar config"));
            sender.sendMessage(PluginConfig.color("&c/aml check &7— info del mob que miras"));
            sender.sendMessage(PluginConfig.color("&c/aml setlevel <n> &7— nivel al mob mirado"));
            sender.sendMessage(PluginConfig.color("&c/aml setrank <rank> &7— rango al mob mirado"));
        }
    }

    private boolean cmdStats(CommandSender sender, String[] args) {
        if (!sender.hasPermission("aetherium.moblevels.stats")
                && !sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(PluginConfig.color("&cNo tienes permiso."));
            return true;
        }

        Player target;
        if (args.length >= 2) {
            if (!sender.hasPermission("aetherium.moblevels.stats.others")
                    && !sender.hasPermission("aetherium.moblevels.admin")) {
                sender.sendMessage(PluginConfig.color("&cNo puedes ver stats de otros."));
                return true;
            }
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(PluginConfig.color("&cJugador no encontrado (debe estar online)."));
                return true;
            }
        } else {
            if (!(sender instanceof Player p)) {
                sender.sendMessage(PluginConfig.color("&cUso: /aml stats <jugador>"));
                return true;
            }
            target = p;
        }

        PlayerStats stats = plugin.getAchievementManager().getStats(target);
        int unlocked = stats.getUnlocked().size();
        int total = plugin.getAchievementManager().getAchievementsSorted().size();

        sender.sendMessage(PluginConfig.color("&6&l━━ Stats de &e" + target.getName() + " &6━━"));
        sender.sendMessage(PluginConfig.color("&7Daño total: &f" + format(stats.getTotalDamage())));
        sender.sendMessage(PluginConfig.color("&7Golpe más fuerte: &f" + format(stats.getHighestHit())));
        sender.sendMessage(PluginConfig.color("&7Kills totales: &f" + stats.getTotalKills()));
        sender.sendMessage(PluginConfig.color("&7Logros: &f" + unlocked + "&7/&f" + total));
        for (MobRank rank : MobRank.values()) {
            double d = stats.getDamageByRank(rank);
            int k = stats.getKillsByRank(rank);
            if (d > 0 || k > 0) {
                sender.sendMessage(PluginConfig.color("  &8• &7" + rank.name()
                        + ": &f" + format(d) + " dmg &8| &f" + k + " kills"));
            }
        }
        return true;
    }

    private boolean cmdTop(CommandSender sender, String[] args) {
        if (!sender.hasPermission("aetherium.moblevels.top")
                && !sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(PluginConfig.color("&cNo tienes permiso."));
            return true;
        }

        String mode = args.length >= 2 ? args[1].toLowerCase(Locale.ROOT) : "damage";
        boolean byKills = mode.equals("kills") || mode.equals("kill");

        List<PlayerStats> top = byKills
                ? plugin.getAchievementManager().getTopByTotalKills(10)
                : plugin.getAchievementManager().getTopByTotalDamage(10);

        sender.sendMessage(PluginConfig.color("&6&l━━ Top 10 "
                + (byKills ? "Kills" : "Daño") + " ━━"));

        if (top.isEmpty()) {
            sender.sendMessage(PluginConfig.color("&7Aún no hay datos (pelea un poco primero)."));
            return true;
        }

        int i = 1;
        for (PlayerStats s : top) {
            String name = resolveName(s.getUuid());
            String value = byKills ? String.valueOf(s.getTotalKills()) : format(s.getTotalDamage());
            sender.sendMessage(PluginConfig.color("&e#" + i + " &f" + name + " &7— &a" + value));
            i++;
        }
        return true;
    }

    private boolean cmdAchievements(CommandSender sender) {
        if (!sender.hasPermission("aetherium.moblevels.achievements")
                && !sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(PluginConfig.color("&cNo tienes permiso."));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(PluginConfig.color("&cSolo jugadores."));
            return true;
        }

        if (!plugin.getAchievementManager().isEnabled()) {
            sender.sendMessage(PluginConfig.color("&cLos logros están desactivados."));
            return true;
        }

        PlayerStats stats = plugin.getAchievementManager().getStats(player);
        sender.sendMessage(PluginConfig.color("&6&l━━ Logros ━━"));

        for (Achievement a : plugin.getAchievementManager().getAchievementsSorted()) {
            boolean done = stats.isUnlocked(a.getId());
            double current = plugin.getAchievementManager().getCurrentValue(stats, a);
            double target = a.getTarget();
            String bar = progressBar(current, target);
            String status = done ? "&a✔" : "&7○";
            sender.sendMessage(PluginConfig.color(status + " " + a.getName()
                    + " &8— &7" + a.getDescription()));
            if (!done) {
                sender.sendMessage(PluginConfig.color("   " + bar + " &f"
                        + format(current) + "&7/&f" + format(target)));
            }
        }
        return true;
    }

    private boolean cmdReload(CommandSender sender) {
        if (!sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(PluginConfig.color("&cNo tienes permiso."));
            return true;
        }
        plugin.reload();
        sender.sendMessage(PluginConfig.color("&aConfiguración recargada."));
        return true;
    }

    private boolean cmdCheck(CommandSender sender) {
        if (!sender.hasPermission("aetherium.moblevels.check")
                && !sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(PluginConfig.color("&cNo tienes permiso."));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(PluginConfig.color("&cSolo jugadores."));
            return true;
        }
        LivingEntity target = getTargetMob(player);
        if (target == null) {
            sender.sendMessage(PluginConfig.color("&cMira a un mob cercano."));
            return true;
        }
        MobProfile profile = plugin.getLevelManager().getProfile(target);
        if (profile == null) {
            sender.sendMessage(PluginConfig.color("&7Ese mob no tiene nivel asignado."));
            return true;
        }
        sender.sendMessage(PluginConfig.color("&6" + target.getType().name()
                + " &7Lv &f" + profile.getLevel()
                + " &7Rank &f" + profile.getRank().name()
                + (profile.isSpecial() ? " &e[special]" : "")));
        return true;
    }

    private boolean cmdSetLevel(CommandSender sender, String[] args) {
        if (!sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(PluginConfig.color("&cNo tienes permiso."));
            return true;
        }
        if (!(sender instanceof Player player) || args.length < 2) {
            sender.sendMessage(PluginConfig.color("&cUso: /aml setlevel <nivel>"));
            return true;
        }
        int level;
        try {
            level = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(PluginConfig.color("&cNivel inválido."));
            return true;
        }
        LivingEntity target = getTargetMob(player);
        if (target == null) {
            sender.sendMessage(PluginConfig.color("&cMira a un mob cercano."));
            return true;
        }
        MobRank rank = plugin.getLevelManager().getRank(target);
        if (rank == null) rank = MobRank.NORMAL;
        plugin.getLevelManager().setLevelAndRank(target, level, rank);
        sender.sendMessage(PluginConfig.color("&aNivel fijado a &f" + level + " &a(" + rank.name() + ")"));
        return true;
    }

    private boolean cmdSetRank(CommandSender sender, String[] args) {
        if (!sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(PluginConfig.color("&cNo tienes permiso."));
            return true;
        }
        if (!(sender instanceof Player player) || args.length < 2) {
            sender.sendMessage(PluginConfig.color("&cUso: /aml setrank <NORMAL|ELITE|CHAMPION|BOSS|WORLD_BOSS>"));
            return true;
        }
        MobRank rank = MobRank.fromString(args[1]);
        if (rank == null) {
            sender.sendMessage(PluginConfig.color("&cRango inválido."));
            return true;
        }
        LivingEntity target = getTargetMob(player);
        if (target == null) {
            sender.sendMessage(PluginConfig.color("&cMira a un mob cercano."));
            return true;
        }
        Integer level = plugin.getLevelManager().getLevel(target);
        if (level == null) level = 1;
        plugin.getLevelManager().setLevelAndRank(target, level, rank);
        sender.sendMessage(PluginConfig.color("&aRango fijado a &f" + rank.name()));
        return true;
    }

    @Nullable
    private LivingEntity getTargetMob(Player player) {
        Entity target = player.getTargetEntity(8);
        if (target instanceof LivingEntity le && !(le instanceof Player)) return le;
        return null;
    }

    private String resolveName(UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) return online.getName();
        String name = Bukkit.getOfflinePlayer(uuid).getName();
        return name != null ? name : uuid.toString().substring(0, 8);
    }

    private static String format(double v) {
        if (v >= 1_000_000) return String.format(Locale.ROOT, "%.1fM", v / 1_000_000);
        if (v >= 1_000) return String.format(Locale.ROOT, "%.1fK", v / 1_000);
        return String.format(Locale.ROOT, "%.0f", v);
    }

    private static String progressBar(double current, double target) {
        int slots = 10;
        double pct = target <= 0 ? 1.0 : Math.min(1.0, current / target);
        int filled = (int) Math.round(pct * slots);
        StringBuilder sb = new StringBuilder("&a");
        for (int i = 0; i < slots; i++) {
            if (i == filled) sb.append("&7");
            sb.append("|");
        }
        return sb.toString();
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> base = new ArrayList<>(Arrays.asList("help", "stats", "top", "achievements"));
            if (sender.hasPermission("aetherium.moblevels.admin")) {
                base.addAll(Arrays.asList("reload", "check", "setlevel", "setrank"));
            }
            return filter(base, args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("top")) {
            return filter(List.of("damage", "kills"), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("stats")) {
            List<String> names = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) names.add(p.getName());
            return filter(names, args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("setrank")) {
            List<String> ranks = new ArrayList<>();
            for (MobRank r : MobRank.values()) ranks.add(r.name());
            return filter(ranks, args[1]);
        }
        return List.of();
    }

    private static List<String> filter(List<String> options, String token) {
        String t = token.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String o : options) {
            if (o.toLowerCase(Locale.ROOT).startsWith(t)) out.add(o);
        }
        return out;
    }
}
