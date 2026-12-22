package com.aetherium.sololeveling.gems;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

import java.util.List;

/** Anuncios mundiales disparados por drops y obtención de gemas. */
public final class GemAnnouncementService {
    private static final String SIGNATURE = ChatColor.DARK_GRAY + "— El Arquitecto de AETHERIUM";

    /** Se anuncia el hallazgo al producirse el drop, sin reservarlo para quien mató al mob. */
    public void announceDrop(GemInstance gem, int sourceMobLevel) {
        if (gem.data().level() <= sourceMobLevel) return;

        Bukkit.broadcastMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "HALLAZGO EXTRAORDINARIO");
        Bukkit.broadcastMessage(ChatColor.YELLOW
                + "¡Los dioses han sonreído! Un monstruo ha dejado caer una gema superior a su propio nivel.");
        Bukkit.broadcastMessage(ChatColor.WHITE + gem.displayName() + " ha aparecido en el mundo.");
        Bukkit.broadcastMessage(SIGNATURE);
    }

    /** Se llama cuando un jugador recoge la gema; los anuncios especiales son repetibles. */
    public void announceObtained(String playerName, GemInstance gem) {
        long legendary = gem.secondaryBonuses().stream()
                .filter(b -> b.rarity() == BonusRarity.LEGENDARY).count();
        long divine = gem.secondaryBonuses().stream()
                .filter(b -> b.rarity() == BonusRarity.DIVINE).count();

        if (gem.data().level() >= 151 && legendary >= 2 && legendary <= 3) {
            broadcastSpecial("✧ EL MILAGRO DE LA CREACIÓN ✧",
                    playerName + " obtuvo " + gem.displayName() + ". Bonificaciones: "
                            + bonusSummary(gem.secondaryBonuses()));
        }

        if (gem.data().level() >= 201 && divine >= 2 && divine <= 3) {
            broadcastSpecial("✧ EL APOGEO DE LOS DIOSES ✧",
                    playerName + " obtuvo " + gem.displayName() + ". Bonificaciones: "
                            + bonusSummary(gem.secondaryBonuses()));
        }
    }

    private void broadcastSpecial(String title, String details) {
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "" + ChatColor.BOLD + title);
        Bukkit.broadcastMessage(ChatColor.WHITE + details);
        Bukkit.broadcastMessage(SIGNATURE);
    }

    private String bonusSummary(List<SecondaryBonus> bonuses) {
        return bonuses.isEmpty() ? "Sin bonificaciones secundarias"
                : bonuses.stream().map(SecondaryBonus::displayText)
                .reduce((left, right) -> left + " | " + right).orElse("");
    }
}
