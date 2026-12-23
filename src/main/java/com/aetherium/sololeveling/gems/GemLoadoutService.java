package com.aetherium.sololeveling.gems;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;

/** Cinco ranuras persistentes con aplicación de atributos y control de identidad en jugadores conectados. */
public final class GemLoadoutService {
    public static final int SLOT_COUNT = 5;

    public enum Result {
        EQUIPPED, UNEQUIPPED, SLOT_OCCUPIED, SLOT_EMPTY, INVALID_GEM,
        DUPLICATE_TYPE, DUPLICATE_INSTANCE, STACK_NOT_ALLOWED
    }

    private final NamespacedKey[] slotKeys = new NamespacedKey[SLOT_COUNT];
    private final GemItemService gemItems;
    private final GemAttributeService attributes;

    public GemLoadoutService(JavaPlugin plugin, GemItemService gemItems, GemAttributeService attributes) {
        this.gemItems = gemItems;
        this.attributes = attributes;
        for (int i = 0; i < SLOT_COUNT; i++) {
            slotKeys[i] = new NamespacedKey(plugin, "player_gem_slot_" + (i + 1));
        }
    }

    public Result equipFromMainHand(Player player, int slotNumber) {
        int index = checkedIndex(slotNumber);
        ItemStack hand = player.getInventory().getItemInMainHand();
        Optional<GemInstance> parsed = gemItems.readGem(hand);
        if (parsed.isEmpty()) return Result.INVALID_GEM;
        if (hand.getAmount() != 1) return Result.STACK_NOT_ALLOWED;

        GemInstance candidate = parsed.get();
        List<GemInstance> equipped = getEquipped(player);
        if (countOnlineOccurrences(candidate.id()) > 1 || equipped.stream().anyMatch(g -> g.id().equals(candidate.id()))) {
            return Result.DUPLICATE_INSTANCE;
        }
        if (equipped.stream().anyMatch(g -> g.data().type() == candidate.data().type())) {
            return Result.DUPLICATE_TYPE;
        }
        if (getSlotItem(player, index).isPresent()) return Result.SLOT_OCCUPIED;

        String encoded = Base64.getEncoder().encodeToString(hand.serializeAsBytes());
        player.getPersistentDataContainer().set(slotKeys[index], PersistentDataType.STRING, encoded);
        player.getInventory().setItemInMainHand(null);
        attributes.refresh(player, getEquipped(player));
        player.updateInventory();
        return Result.EQUIPPED;
    }

    public Result unequip(Player player, int slotNumber) {
        int index = checkedIndex(slotNumber);
        Optional<ItemStack> stored = getSlotItem(player, index);
        if (stored.isEmpty()) return Result.SLOT_EMPTY;

        player.getPersistentDataContainer().remove(slotKeys[index]);
        var leftovers = player.getInventory().addItem(stored.get());
        leftovers.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        attributes.refresh(player, getEquipped(player));
        player.updateInventory();
        return Result.UNEQUIPPED;
    }

    public List<GemInstance> getEquipped(Player player) {
        List<GemInstance> gems = new ArrayList<>();
        Set<UUID> seenIds = new HashSet<>();
        Set<GemType> seenTypes = new HashSet<>();
        for (int i = 0; i < SLOT_COUNT; i++) {
            getSlotItem(player, i).flatMap(gemItems::readGem).ifPresent(gem -> {
                if (seenIds.add(gem.id()) && seenTypes.add(gem.data().type())) gems.add(gem);
            });
        }
        return List.copyOf(gems);
    }

    public void clearInvalidSlot(Player player, int zeroBasedIndex) {
        if (zeroBasedIndex < 0 || zeroBasedIndex >= SLOT_COUNT) return;
        player.getPersistentDataContainer().remove(slotKeys[zeroBasedIndex]);
        attributes.refresh(player, getEquipped(player));
    }

    public Optional<ItemStack> getSlotItem(Player player, int zeroBasedIndex) {
        if (zeroBasedIndex < 0 || zeroBasedIndex >= SLOT_COUNT) {
            throw new IllegalArgumentException("Índice de ranura fuera de rango");
        }
        String encoded = player.getPersistentDataContainer().get(slotKeys[zeroBasedIndex], PersistentDataType.STRING);
        if (encoded == null || encoded.isBlank()) return Optional.empty();
        try {
            return Optional.of(ItemStack.deserializeBytes(Base64.getDecoder().decode(encoded)));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    /** Counts copies in connected player inventories and equipped slots. */
    private int countOnlineOccurrences(UUID id) {
        int count = 0;
        for (Player online : Bukkit.getOnlinePlayers()) {
            for (ItemStack item : online.getInventory().getContents()) {
                if (gemItems.readGem(item).map(gem -> gem.id().equals(id)).orElse(false)) count++;
            }
            for (int slot = 0; slot < SLOT_COUNT; slot++) {
                if (getSlotItem(online, slot).flatMap(gemItems::readGem)
                        .map(gem -> gem.id().equals(id)).orElse(false)) count++;
            }
        }
        return count;
    }

    private int checkedIndex(int slotNumber) {
        if (slotNumber < 1 || slotNumber > SLOT_COUNT) {
            throw new IllegalArgumentException("La ranura debe estar entre 1 y 5");
        }
        return slotNumber - 1;
    }
}
