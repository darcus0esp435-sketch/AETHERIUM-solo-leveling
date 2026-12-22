package com.aetherium.sololeveling.gems;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

/** Comandos iniciales para administrar las cinco ranuras de gemas. */
public final class GemCommand implements CommandExecutor, TabCompleter {
    private final GemLoadoutService loadout;

    public GemCommand(GemLoadoutService loadout) {
        this.loadout = loadout;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando solo puede usarlo un jugador.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("ver")) {
            player.sendMessage(ChatColor.LIGHT_PURPLE + "" + ChatColor.BOLD + "✧ TUS GEMAS AETHERIUM ✧");
            for (int i = 0; i < GemLoadoutService.SLOT_COUNT; i++) {
                final int slot = i;
                String description = loadout.getSlotItem(player, i)
                        .flatMap(loadoutItem -> loadoutItem.hasItemMeta()
                                ? java.util.Optional.ofNullable(loadoutItem.getItemMeta().getDisplayName())
                                : java.util.Optional.empty())
                        .orElse(ChatColor.GRAY + "Vacía");
                player.sendMessage(ChatColor.GOLD + "Ranura " + (slot + 1) + ": " + description);
            }
            player.sendMessage(ChatColor.GRAY + "Usa /gemas equipar <1-5> con una gema en la mano.");
            player.sendMessage(ChatColor.GRAY + "Usa /gemas quitar <1-5> para recuperar una gema.");
            return true;
        }

        if (args.length != 2) {
            player.sendMessage(ChatColor.RED + "Uso: /gemas <ver|equipar|quitar> <1-5>");
            return true;
        }

        int slot;
        try {
            slot = Integer.parseInt(args[1]);
            if (slot < 1 || slot > GemLoadoutService.SLOT_COUNT) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            player.sendMessage(ChatColor.RED + "La ranura debe ser un número del 1 al 5.");
            return true;
        }

        if (args[0].equalsIgnoreCase("equipar")) {
            GemLoadoutService.Result result = loadout.equipFromMainHand(player, slot);
            switch (result) {
                case EQUIPPED -> player.sendMessage(ChatColor.GREEN + "Gema equipada en la ranura " + slot + ".");
                case INVALID_GEM -> player.sendMessage(ChatColor.RED + "Sostén una gema AETHERIUM válida en la mano principal.");
                case STACK_NOT_ALLOWED -> player.sendMessage(ChatColor.RED + "Las gemas con identidad única deben equiparse de una en una.");
                case SLOT_OCCUPIED -> player.sendMessage(ChatColor.RED + "Esa ranura ya está ocupada. Retira primero su gema.");
                case DUPLICATE_TYPE -> player.sendMessage(ChatColor.RED + "No puedes equipar dos gemas del mismo tipo.");
                case DUPLICATE_INSTANCE -> player.sendMessage(ChatColor.RED + "Esa gema ya está equipada.");
                default -> player.sendMessage(ChatColor.RED + "No se pudo equipar la gema.");
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("quitar")) {
            GemLoadoutService.Result result = loadout.unequip(player, slot);
            if (result == GemLoadoutService.Result.UNEQUIPPED) {
                player.sendMessage(ChatColor.GREEN + "Gema retirada de la ranura " + slot + ".");
            } else {
                player.sendMessage(ChatColor.RED + "Esa ranura está vacía.");
            }
            return true;
        }

        player.sendMessage(ChatColor.RED + "Uso: /gemas <ver|equipar|quitar> <1-5>");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("ver", "equipar", "quitar");
        if (args.length == 2 && (args[0].equalsIgnoreCase("equipar") || args[0].equalsIgnoreCase("quitar"))) {
            return List.of("1", "2", "3", "4", "5");
        }
        return List.of();
    }
}
