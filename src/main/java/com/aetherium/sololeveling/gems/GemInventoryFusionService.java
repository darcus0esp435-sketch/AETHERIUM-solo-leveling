package com.aetherium.sololeveling.gems;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;

/** Adaptador transaccional que conecta la fusión de dominio al inventario Bukkit. */
public final class GemInventoryFusionService {
    public enum Result { SUCCESS, FAILURE, NOT_ENOUGH, NO_RATE, INVALID_BONUS_TABLE, DUPLICATE_ID }

    private final JavaPlugin plugin;
    private final GemItemService items;
    private final GemFusionService fusion;
    private final GemBonusRollService bonusRolls;
    private final GemBonusProfileRegistry bonusProfiles;
    private final GemIdentityRegistry identities;
    private final RandomGenerator random;

    public GemInventoryFusionService(JavaPlugin plugin, GemItemService items, GemFusionService fusion,
                                     GemBonusRollService bonusRolls, GemBonusProfileRegistry bonusProfiles,
                                     GemIdentityRegistry identities, RandomGenerator random) {
        this.plugin = Objects.requireNonNull(plugin);
        this.items = Objects.requireNonNull(items);
        this.fusion = Objects.requireNonNull(fusion);
        this.bonusRolls = Objects.requireNonNull(bonusRolls);
        this.bonusProfiles = Objects.requireNonNull(bonusProfiles);
        this.identities = Objects.requireNonNull(identities);
        this.random = Objects.requireNonNull(random);
    }

    public Result fuseFromInventory(Player player) {
        List<MaterialSlot> compatible = findMaterials(player);
        if (compatible.size() < 5) return Result.NOT_ENOUGH;
        List<MaterialSlot> selected = compatible.subList(0, 5);
        List<GemInstance> materials = selected.stream().map(MaterialSlot::gem).toList();
        int inputLevel = materials.getFirst().data().level();
        String ratePath = "gem-fusion.base-chance-by-level." + inputLevel;
        if (!plugin.getConfig().contains(ratePath)) return Result.NO_RATE;
        double chance = plugin.getConfig().getDouble(ratePath);
        if (!Double.isFinite(chance) || chance < 0.0D || chance > 1.0D) return Result.NO_RATE;
        if (materials.stream().map(GemInstance::id).distinct().count() != 5) return Result.DUPLICATE_ID;
        if (materials.stream().anyMatch(gem -> !identities.claim(gem.id(), player.getUniqueId()))) {
            return Result.DUPLICATE_ID;
        }

        int outputLevel = inputLevel + 1;
        if (outputLevel > 100 && bonusProfiles.find(outputLevel).isEmpty()) {
            return Result.INVALID_BONUS_TABLE;
        }

        FusionOutcome outcome;
        try {
            outcome = fusion.fuse(materials, chance, false, inputs -> createUpgrade(inputs, outputLevel));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return Result.NOT_ENOUGH;
        }

        // Revalidación inmediata: ningún material se consume si el inventario cambió.
        for (MaterialSlot slot : selected) {
            ItemStack currentItem = player.getInventory().getItem(slot.slot());
            var current = items.readGem(currentItem);
            if (current.isEmpty() || !current.get().id().equals(slot.gem().id())
                    || currentItem.getAmount() != 1) return Result.NOT_ENOUGH;
        }

        for (GemInstance consumed : outcome.consumed()) {
            MaterialSlot slot = selected.stream()
                    .filter(candidate -> candidate.gem().id().equals(consumed.id()))
                    .findFirst().orElseThrow();
            player.getInventory().setItem(slot.slot(), null);
            identities.release(consumed.id(), player.getUniqueId());
        }

        if (outcome.successful()) {
            GemInstance created = outcome.createdGem().orElseThrow();
            ItemStack resultItem = items.createItem(created);
            Map<Integer, ItemStack> leftovers = player.getInventory().addItem(resultItem);
            leftovers.values().forEach(leftover ->
                    player.getWorld().dropItemNaturally(player.getLocation(), leftover));
            identities.claim(created.id(), player.getUniqueId());
            player.sendMessage(ChatColor.LIGHT_PURPLE + outcome.announcementTitle());
            player.sendMessage(ChatColor.GREEN + outcome.announcementMessage());
            return Result.SUCCESS;
        }

        player.sendMessage(ChatColor.LIGHT_PURPLE + outcome.announcementTitle());
        player.sendMessage(ChatColor.YELLOW + outcome.announcementMessage());
        return Result.FAILURE;
    }

    private GemInstance createUpgrade(List<GemInstance> inputs, int outputLevel) {
        GemType outputType = chooseType(inputs);
        List<SecondaryBonus> bonuses = outputLevel <= 100
                ? List.of()
                : bonusRolls.generateForLevel(outputLevel, bonusProfiles);
        return new GemInstance(UUID.randomUUID(), new GemData(outputType, outputLevel), bonuses);
    }

    private GemType chooseType(List<GemInstance> inputs) {
        Map<GemType, Long> counts = inputs.stream().collect(Collectors.groupingBy(
                gem -> gem.data().type(), LinkedHashMap::new, Collectors.counting()));
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        long roll = random.nextLong(total);
        long cursor = 0;
        for (Map.Entry<GemType, Long> entry : counts.entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().name())).toList()) {
            cursor += entry.getValue();
            if (roll < cursor) return entry.getKey();
        }
        throw new IllegalStateException("No se pudo seleccionar el tipo de gema resultante");
    }

    private List<MaterialSlot> findMaterials(Player player) {
        Map<String, List<MaterialSlot>> groups = new LinkedHashMap<>();
        ItemStack[] contents = player.getInventory().getStorageContents();
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack item = contents[slot];
            var parsed = items.readGem(item);
            if (parsed.isEmpty() || item.getAmount() != 1) continue;
            GemInstance gem = parsed.get();
            String group = gem.data().level() < 50
                    ? gem.data().level() + ":" + gem.data().type().name()
                    : gem.data().level() + ":ADVANCED";
            groups.computeIfAbsent(group, ignored -> new ArrayList<>()).add(new MaterialSlot(slot, gem));
        }
        return groups.values().stream().filter(group -> group.size() >= 5).findFirst().orElse(List.of());
    }

    private record MaterialSlot(int slot, GemInstance gem) {}
}
