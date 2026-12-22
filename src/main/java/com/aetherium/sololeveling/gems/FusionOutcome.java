package com.aetherium.sololeveling.gems;

import java.util.List;
import java.util.Optional;

public record FusionOutcome(
        boolean successful,
        List<GemInstance> consumed,
        Optional<GemInstance> returnedGem,
        Optional<GemInstance> createdGem,
        boolean vipCatalystConsumed,
        String announcementTitle,
        String announcementMessage) {

    public FusionOutcome {
        consumed = List.copyOf(consumed);
        returnedGem = returnedGem == null ? Optional.empty() : returnedGem;
        createdGem = createdGem == null ? Optional.empty() : createdGem;
    }
}
