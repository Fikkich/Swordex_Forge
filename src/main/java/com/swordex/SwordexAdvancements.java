package com.swordex;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

/** Awards the mastery criterion stored outside vanilla item predicates. */
public final class SwordexAdvancements {
    private SwordexAdvancements() {}

    public static void grant(ServerPlayer player, String id, String criterion) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements()
                .get(SwordexMod.id(id));
        if (advancement != null) {
            player.getAdvancements().award(advancement, criterion);
        }
    }
}
