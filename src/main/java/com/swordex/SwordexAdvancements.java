package com.swordex;

import net.minecraft.advancements.Advancement;
import net.minecraft.entity.player.ServerPlayerEntity;

public final class SwordexAdvancements {
    private SwordexAdvancements() {}
    public static void grant(ServerPlayerEntity player, String id, String criterion) {
        Advancement advancement = player.getServer().getAdvancements()
                .getAdvancement(SwordexMod.id(id));
        if (advancement != null) player.getAdvancements().award(advancement, criterion);
    }
}
