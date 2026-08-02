package com.swordex;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Explosion;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** 100 progressively stronger active abilities adapted to Forge 1.16.5. */
public final class SwordAbilities {
    private SwordAbilities() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(SwordAbilities::onDamage);
        MinecraftForge.EVENT_BUS.addListener(SwordAbilities::onDeath);
    }

    public static int cooldownSeconds(int index) {
        return Math.max(2, (240 + index * 7) / 20);
    }

    public static boolean activate(ServerPlayerEntity player, ItemStack sword, int index) {
        if (player.getCooldowns().isOnCooldown(sword.getItem())) return false;
        ServerWorld world = player.getLevel();
        LivingEntity target = findTarget(player, 8.0 + index * 0.12);
        int rank = index / 20;
        double radius = 4.0 + rank * 1.6 + SwordMastery.radiusBonus(sword);
        float power = (2.0F + index * 0.32F) * SwordMastery.powerMultiplier(sword);

        switch (index % 20) {
            case 0: effectArea(player, radius, Effects.GLOWING, 120 + index * 4, rank); break;
            case 1: player.heal(3.0F + rank * 5.0F); break;
            case 2: add(player, Effects.MOVEMENT_SPEED, 180 + index * 4, rank + 1); break;
            case 3: pushArea(player, radius, 0.7 + rank * 0.35); break;
            case 4: player.clearFire(); effectArea(player, radius, Effects.FIRE_RESISTANCE, 160 + index * 3, rank); break;
            case 5: player.getFoodData().eat(4 + rank * 2, 0.5F); break;
            case 6: add(player, Effects.NIGHT_VISION, 500 + index * 8, 0); break;
            case 7: add(player, Effects.WATER_BREATHING, 500 + index * 8, rank); break;
            case 8: effectArea(player, radius, Effects.MOVEMENT_SLOWDOWN, 120 + index * 3, rank + 1); break;
            case 9: summonWolf(world, player, target, 1 + rank); break;
            case 10: fireRing(world, player, radius, 2 + rank); break;
            case 11: effectArea(player, radius, Effects.DIG_SLOWDOWN, 160 + index * 3, rank + 1); break;
            case 12: effectArea(player, radius, Effects.POISON, 120 + index * 3, rank); break;
            case 13: if (target != null) add(target, Effects.MOVEMENT_SLOWDOWN, 180 + index * 3, rank + 3); break;
            case 14: launch(player, 1.1 + rank * 0.45, 0.65 + rank * 0.18); break;
            case 15: fireballs(world, player, 1 + rank * 2, 1 + rank); break;
            case 16: lightningRain(world, target == null ? player.position() : target.position(), 1 + rank * 3, 4 + rank * 2, player); break;
            case 17: teleportForward(player, 6 + rank * 7); break;
            case 18: add(player, Effects.ABSORPTION, 220 + index * 4, 1 + rank); break;
            case 19: summonGolems(world, player, 1 + rank * 2); break;
            default: break;
        }

        if (index >= 40) damageArea(player, radius * 0.65, power * 0.35F);
        if (index >= 60) add(player, Effects.DAMAGE_RESISTANCE, 100 + index * 2, rank - 1);
        if (index >= 80) {
            add(player, Effects.REGENERATION, 180 + index * 2, 2 + rank);
            lightningRain(world, player.position(), 2 + rank, 5 + rank, player);
        }
        if (index == 99) {
            damageArea(player, 32, 100.0F);
            summonGolems(world, player, 12);
            fireballs(world, player, 15, 6);
            lightningRain(world, player.position(), 24, 28, player);
            player.heal(player.getMaxHealth());
        }

        SwordMastery.addXp(sword, 2 + index / 12, player);
        int cooldown = Math.max(40, (240 + index * 7) - SwordMastery.level(sword) * 5);
        player.getCooldowns().addCooldown(sword.getItem(),
                Math.max(20, Math.round(cooldown * SwordMastery.cooldownMultiplier(sword))));
        sword.hurtAndBreak(1 + index / 25, player,
                living -> living.broadcastBreakEvent(net.minecraft.util.Hand.MAIN_HAND));
        play(world, player, index);
        particles(world, index < 40 ? ParticleTypes.ENCHANT : index < 80
                ? ParticleTypes.FLAME : ParticleTypes.END_ROD, player.position(), 24 + index / 2);
        return true;
    }

    private static void onDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntityLiving();
        Entity source = event.getSource().getEntity();
        if (target instanceof ServerPlayerEntity && source == target
                && event.getSource().getDirectEntity() instanceof FireballEntity) {
            event.setAmount(0.0F);
            target.clearFire();
            return;
        }
        if (!(source instanceof LivingEntity)) return;
        LivingEntity attacker = (LivingEntity) source;
        ItemStack held = attacker.getMainHandItem();
        if (!(held.getItem() instanceof SwordexSwordItem)) return;
        SwordexSwordItem sword = (SwordexSwordItem) held.getItem();
        int index = sword.definition().index();
        int duration = 60 + index * 3;
        switch (index % 8) {
            case 0: add(target, Effects.GLOWING, duration, 0); break;
            case 1: target.setSecondsOnFire(1 + index / 25); break;
            case 2: add(target, Effects.MOVEMENT_SLOWDOWN, duration, index / 25); break;
            case 3: add(target, Effects.POISON, duration, index / 35); break;
            case 4: add(target, Effects.WEAKNESS, duration, index / 35); break;
            case 5: attacker.heal(0.5F + index / 40F); break;
            case 6: event.setAmount(event.getAmount() * (1.05F + index / 650F)); break;
            case 7:
                Vector3d look = attacker.getLookAngle();
                target.push(look.x * 0.55, 0.15, look.z * 0.55);
                break;
            default: break;
        }
        if (attacker instanceof ServerPlayerEntity) {
            SwordMastery.addXp(held, 1 + index / 30, (ServerPlayerEntity) attacker);
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        Entity source = event.getSource().getEntity();
        if (!(source instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) source;
        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof SwordexSwordItem) SwordMastery.addXp(held, 8, player);
    }

    private static LivingEntity findTarget(ServerPlayerEntity player, double distance) {
        Vector3d point = player.position().add(player.getLookAngle().scale(distance * 0.65));
        List<LivingEntity> list = player.level.getEntitiesOfClass(LivingEntity.class,
                new AxisAlignedBB(point, point).inflate(distance * 0.55),
                e -> e != player && e.isAlive());
        return list.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(point))).orElse(null);
    }

    private static List<LivingEntity> nearby(LivingEntity center, double radius) {
        return center.level.getEntitiesOfClass(LivingEntity.class,
                center.getBoundingBox().inflate(radius), e -> e != center && e.isAlive());
    }

    private static void add(LivingEntity entity, Effect effect, int ticks, int amplifier) {
        entity.addEffect(new EffectInstance(effect, ticks, Math.max(0, amplifier)));
    }

    private static void effectArea(LivingEntity center, double radius,
            Effect effect, int ticks, int amplifier) {
        for (LivingEntity entity : nearby(center, radius)) add(entity, effect, ticks, amplifier);
    }

    private static void damageArea(ServerPlayerEntity player, double radius, float damage) {
        for (LivingEntity entity : nearby(player, radius)) {
            entity.hurt(DamageSource.playerAttack(player), damage);
        }
    }

    private static void pushArea(ServerPlayerEntity player, double radius, double force) {
        for (LivingEntity entity : nearby(player, radius)) {
            Vector3d delta = entity.position().subtract(player.position()).normalize();
            entity.push(delta.x * force, 0.2 + force * 0.2, delta.z * force);
        }
    }

    private static void launch(ServerPlayerEntity player, double forward, double up) {
        Vector3d look = player.getLookAngle();
        player.setDeltaMovement(look.x * forward, up, look.z * forward);
        player.hurtMarked = true;
    }

    private static void teleportForward(ServerPlayerEntity player, double distance) {
        Vector3d destination = player.position().add(player.getLookAngle().scale(distance));
        player.teleportTo(destination.x, destination.y, destination.z);
    }

    private static void fireballs(ServerWorld world, ServerPlayerEntity player, int count, int power) {
        for (int i = 0; i < count; i++) {
            double offset = (i - (count - 1) / 2.0) * 0.045;
            Vector3d look = player.getLookAngle().add(offset, Math.abs(offset) * 0.2, -offset).normalize();
            FireballEntity fireball = new FireballEntity(world, player,
                    look.x * 1.5, look.y * 1.5, look.z * 1.5);
            fireball.explosionPower = power;
            fireball.setPos(player.getX() + look.x, player.getEyeY(), player.getZ() + look.z);
            world.addFreshEntity(fireball);
        }
    }

    private static void lightningRain(ServerWorld world, Vector3d center,
            int count, int radius, ServerPlayerEntity owner) {
        for (int i = 0; i < count; i++) {
            double angle = i * Math.PI * 2.0 / Math.max(1, count);
            double r = 2 + (i * 7 % Math.max(3, radius));
            LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
            if (bolt != null) {
                bolt.setCause(owner);
                bolt.moveTo(center.x + Math.cos(angle) * r, center.y,
                        center.z + Math.sin(angle) * r);
                world.addFreshEntity(bolt);
            }
        }
    }

    private static void summonGolems(ServerWorld world, ServerPlayerEntity player, int count) {
        for (int i = 0; i < count; i++) {
            IronGolemEntity golem = EntityType.IRON_GOLEM.create(world);
            if (golem == null) continue;
            double angle = i * Math.PI * 2.0 / Math.max(1, count);
            golem.setPos(player.getX() + Math.cos(angle) * 3, player.getY(),
                    player.getZ() + Math.sin(angle) * 3);
            golem.setPlayerCreated(true);
            golem.setPersistenceRequired();
            world.addFreshEntity(golem);
        }
    }

    private static void summonWolf(ServerWorld world, ServerPlayerEntity player,
            LivingEntity target, int count) {
        for (int i = 0; i < count; i++) {
            WolfEntity wolf = EntityType.WOLF.create(world);
            if (wolf == null) continue;
            wolf.setPos(player.getX() + i - count / 2.0, player.getY(), player.getZ() + 2);
            wolf.tame(player);
            if (target != null) wolf.setTarget(target);
            world.addFreshEntity(wolf);
        }
    }

    private static void fireRing(ServerWorld world, ServerPlayerEntity player,
            double radius, int power) {
        int count = 12 + power * 4;
        for (int i = 0; i < count; i++) {
            double angle = i * Math.PI * 2.0 / count;
            double x = player.getX() + Math.cos(angle) * radius;
            double z = player.getZ() + Math.sin(angle) * radius;
            world.sendParticles(ParticleTypes.FLAME, x, player.getY() + 0.4, z,
                    5, 0.1, 0.4, 0.1, 0.01);
        }
        for (LivingEntity entity : nearby(player, radius + 1)) {
            entity.setSecondsOnFire(2 + power);
        }
    }

    private static void particles(ServerWorld world, IParticleData particle,
            Vector3d pos, int count) {
        world.sendParticles(particle, pos.x, pos.y + 1, pos.z,
                count, 1.0, 0.8, 1.0, 0.05);
    }

    private static void play(ServerWorld world, ServerPlayerEntity player, int index) {
        world.playSound(null, player.blockPosition(),
                index % 3 == 0 ? SoundEvents.LIGHTNING_BOLT_THUNDER
                        : index % 3 == 1 ? SoundEvents.BLAZE_SHOOT
                        : SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundCategory.PLAYERS, 0.8F, 0.85F + (index % 8) * 0.04F);
    }
}
