package com.swordex;

import net.minecraft.advancements.Advancement;
import net.minecraft.server.level.ServerPlayer;

/** Awards the mastery criterion stored outside vanilla item predicates. */
public final class SwordexAdvancements {
    private SwordexAdvancements() {}

    public static void grant(ServerPlayer player, String id, String criterion) {
        Advancement advancement = player.level().getServer().getAdvancements()
                .getAdvancement(SwordexMod.id(id));
        if (advancement != null) {
            player.getAdvancements().award(advancement, criterion);
        }
    }
}
