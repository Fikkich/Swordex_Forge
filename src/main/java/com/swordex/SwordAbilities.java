package com.swordex;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

/**
 * Server-authoritative implementation of the one hundred Swordex abilities.
 * Every switch entry is deliberately explicit so no two swords merely inherit
 * the same elemental/technique template.
 */
public final class SwordAbilities {
    private static final ThreadLocal<ItemStack> ACTIVE_STACK = new ThreadLocal<>();
    private static final ThreadLocal<ServerPlayer> ACTIVE_PLAYER = new ThreadLocal<>();

    private SwordAbilities() {}

    public static void register() {
        LivingDamageEvent.BUS.addListener(SwordAbilities::onDamage);
        LivingDeathEvent.BUS.addListener(SwordAbilities::onDeath);
    }

    public static int cooldownSeconds(int index) {
        if (index < 10) return 8 + index;
        if (index < 20) return 18 + (index - 10) * 2;
        if (index < 30) return index == 25 ? 60 : 28 + (index - 20) * 3;
        if (index < 50) return 45 + (index - 30) * 2;
        if (index < 70) return 70 + (index - 50) * 3;
        if (index < 90) return 120 + (index - 70) * 4;
        return 240 + (index - 90) * 18;
    }

    public static int cooldownTicks(int index, ItemStack stack) {
        return Math.max(20, Math.round(cooldownSeconds(index) * 20
                * SwordMastery.cooldownMultiplier(stack)));
    }

    public static boolean activate(ServerPlayer player, ItemStack sword, int index) {
        if (player.getCooldowns().isOnCooldown(sword)) return false;
        ServerLevel level = player.level();
        LivingEntity target = target(player, 32.0);
        ACTIVE_STACK.set(sword);
        ACTIVE_PLAYER.set(player);

        switch (index) {
            case 0 -> effectArea(player, 6, MobEffects.GLOWING, 160, 0, false);
            case 1 -> player.heal(3);
            case 2 -> add(player, MobEffects.SPEED, 160, 0);
            case 3 -> pushArea(player, 5, 0.75, 0.18, false);
            case 4 -> extinguish(level, player.blockPosition(), 4);
            case 5 -> player.getFoodData().eat(4, 0.4F);
            case 6 -> add(player, MobEffects.NIGHT_VISION, 600, 0);
            case 7 -> add(player, MobEffects.WATER_BREATHING, 600, 0);
            case 8 -> effectArea(player, 5, MobEffects.SLOWNESS, 100, 1, false);
            case 9 -> grow(level, player.blockPosition(), 4);

            case 10 -> fireRing(level, player.blockPosition(), 2);
            case 11 -> freezeArea(player, 5, 120, 1);
            case 12 -> effectArea(player, 5, MobEffects.POISON, 120, 0, false);
            case 13 -> affect(target, MobEffects.SLOWNESS, 180, 4);
            case 14 -> launch(player, 1.15, 0.85);
            case 15 -> fireballs(level, player, 1, 0, 1);
            case 16 -> frostTarget(player, target, 5, 220);
            case 17 -> teleportForward(player, 6);
            case 18 -> add(player, MobEffects.ABSORPTION, 240, 1);
            case 19 -> repair(player, sword, 28);

            case 20 -> lightning(level, target == null ? forward(player, 12) : target.position());
            case 21 -> level.setWeatherParameters(0, 2400, true, false);
            case 22 -> level.setWeatherParameters(6000, 0, false, false);
            case 23 -> summonWolf(level, player, target);
            case 24 -> summonAttackers(level, player, target, EntityType.BEE, 4);
            case 25 -> summonGolems(level, player, 1, 0);
            case 26 -> lineBlast(player, 12, 4, 0.45);
            case 27 -> fireballs(level, player, 1, 0, 2);
            case 28 -> shockwave(player, 6, 8, 1.1);
            case 29 -> pullArea(player, 8, 0.55, false);

            case 30 -> fireRing(level, player.blockPosition(), 4);
            case 31 -> iceWall(level, player, 7, 4);
            case 32 -> summonGolems(level, player, 0, 2);
            case 33 -> summonAttackers(level, player, target, EntityType.SKELETON, 2);
            case 34 -> { healArea(player, 8, 6); grow(level, player.blockPosition(), 6); }
            case 35 -> cleanseArea(player, 8, 2);
            case 36 -> swap(player, target);
            case 37 -> effectArea(player, 8, MobEffects.SLOWNESS, 160, 5, false);
            case 38 -> { add(player, MobEffects.INVISIBILITY, 300, 0); add(player, MobEffects.SPEED, 300, 1); }
            case 39 -> { add(player, MobEffects.RESISTANCE, 300, 1); add(player, MobEffects.SLOWNESS, 300, 0); }

            case 40 -> chainLightning(player, target, 5, 7);
            case 41 -> { level.setWeatherParameters(0, 1800, true, true); lightningRain(level, player.position(), 7, 10); }
            case 42 -> fireballs(level, player, 3, 12, 2);
            case 43 -> pushArea(player, 9, 1.4, 0.8, false);
            case 44 -> lineBlast(player, 18, 9, 0.9);
            case 45 -> freezeArea(target == null ? player : target, 7, 300, 7);
            case 46 -> { player.hurtServer(level, player.damageSources().magic(), 5); damageArea(player, 7, 18); }
            case 47 -> { affect(target, MobEffects.GLOWING, 500, 0); affect(target, MobEffects.WEAKNESS, 500, 2); }
            case 48 -> { player.heal(12); add(player, MobEffects.REGENERATION, 240, 2); fireRing(level, player.blockPosition(), 4); }
            case 49 -> summonGolems(level, player, 1, 2);

            case 50 -> fireballs(level, player, 1, 0, 4);
            case 51 -> lightningRain(level, target == null ? forward(player, 10) : target.position(), 12, 18);
            case 52 -> summonGolems(level, player, 3, 0);
            case 53 -> fireballs(level, player, 5, 18, 3);
            case 54 -> { pullArea(player, 12, 1.2, false); damageArea(player, 5, 14); }
            case 55 -> { teleportBehind(player, target); pushArea(player, 8, 1.6, 0.35, false); }
            case 56 -> stasis(player, 12, 240);
            case 57 -> cleanseArea(player, 12, 10);
            case 58 -> healArea(player, 12, 16);
            case 59 -> beaconArea(player, 12, 360, 1);

            case 60 -> damageArea(player, 9, 24);
            case 61 -> meteorRing(level, player, 8, 7, 2);
            case 62 -> { freezeArea(player, 11, 400, 8); effectArea(player, 11, MobEffects.BLINDNESS, 140, 0, false); }
            case 63 -> plague(player, 11, 300, 2);
            case 64 -> { lightning(level, forward(player, 8)); launch(player, 2.2, 0.45); damageArea(player, 5, 12); }
            case 65 -> summonAttackers(level, player, target, EntityType.SKELETON, 6);
            case 66 -> { if (player.experienceLevel > 0) player.giveExperienceLevels(-1); player.heal(18); add(player, MobEffects.ABSORPTION, 500, 3); }
            case 67 -> { player.heal(20); add(player, MobEffects.REGENERATION, 500, 3); add(player, MobEffects.RESISTANCE, 240, 3); }
            case 68 -> teleportForward(player, 32);
            case 69 -> { add(player, MobEffects.STRENGTH, 500, 3); add(player, MobEffects.REGENERATION, 500, 2); }

            case 70 -> summonGolems(level, player, 5, 0);
            case 71 -> { level.setWeatherParameters(0, 3600, true, true); lightningRain(level, player.position(), 18, 16); }
            case 72 -> fireballs(level, player, 9, 30, 4);
            case 73 -> { freezeArea(player, 14, 600, 10); damageArea(player, 14, 32); }
            case 74 -> { pullArea(player, 15, 2.0, false); shockwave(player, 5, 28, 0.6); }
            case 75 -> summonGolems(level, player, 4, 6);
            case 76 -> { fireballs(level, player, 7, 35, 4); effectArea(player, 10, MobEffects.WITHER, 240, 2, false); }
            case 77 -> { stasis(player, 15, 320); beaconArea(player, 15, 320, 2); }
            case 78 -> { player.heal(player.getMaxHealth()); add(player, MobEffects.ABSORPTION, 800, 4); add(player, MobEffects.REGENERATION, 600, 4); }
            case 79 -> beaconArea(player, 18, 600, 3);

            case 80 -> chainLightning(player, target, 20, 18);
            case 81 -> meteorRing(level, target == null ? player : target, 12, 12, 4);
            case 82 -> { fireRing(level, player.blockPosition(), 8); fireballs(level, player, 11, 45, 5); }
            case 83 -> { freezeArea(player, 18, 900, 12); damageArea(player, 18, 48); }
            case 84 -> { pullArea(player, 20, 3.0, false); damageArea(player, 7, 45); }
            case 85 -> summonGolems(level, player, 10, 0);
            case 86 -> { level.setDayTime(1000); healArea(player, 20, 30); fireRing(level, player.blockPosition(), 9); }
            case 87 -> { player.heal(player.getMaxHealth()); teleportForward(player, -18); add(player, MobEffects.RESISTANCE, 600, 4); }
            case 88 -> elementalCrown(level, player);
            case 89 -> { pullArea(player, 24, 3.5, false); shockwave(player, 8, 60, 2.0); }

            case 90 -> { level.setWeatherParameters(0, 6000, true, true); lightningRain(level, player.position(), 24, 22); fireballs(level, player, 13, 55, 5); damageArea(player, 20, 55); }
            case 91 -> { player.heal(player.getMaxHealth()); player.getFoodData().eat(20, 1); summonGolems(level, player, 6, 6); beaconArea(player, 20, 900, 4); }
            case 92 -> { launch(player, 3.0, 1.2); add(player, MobEffects.SPEED, 900, 5); add(player, MobEffects.STRENGTH, 900, 5); add(player, MobEffects.RESISTANCE, 900, 5); }
            case 93 -> { stasis(player, 28, 600); pushArea(player, 28, 0.1, -1.0, false); }
            case 94 -> { pullArea(player, 30, 4.5, false); chainLightning(player, target, 30, 24); damageArea(player, 9, 70); }
            case 95 -> { lightningRain(level, player.position(), 30, 25); meteorRing(level, player, 18, 16, 6); }
            case 96 -> { iceWall(level, player, 13, 7); healArea(player, 25, 40); summonGolems(level, player, 8, 4); }
            case 97 -> { meteorRing(level, player, 20, 20, 7); shockwave(player, 22, 90, 3.0); }
            case 98 -> { summonGolems(level, player, 14, 8); elementalCrown(level, player); lightningRain(level, player.position(), 20, 18); }
            case 99 -> absoluteSwordex(level, player, target);
            default -> { return false; }
        }

        if (SwordMastery.level(sword) >= SwordMastery.MAX_LEVEL) {
            player.heal(4.0F);
            add(player, MobEffects.ABSORPTION, 120, 1);
            shockwave(player, 4.5, 4.0F + index * 0.08F, 0.45);
        }
        applySpecializationBonus(player, sword);
        protectOwnerFromOwnFire(player, index);
        playAbilitySound(level, player, index);
        runeCircle(level, player, SwordRarity.of(index).color(),
                1.7 + index / 90.0);
        if (index >= 60) {
            level.sendParticles(ColorParticleOption.create(ParticleTypes.FLASH,
                            SwordRarity.of(index).color()), player.getX(),
                    player.getEyeY(), player.getZ(), 1, 0, 0, 0, 0);
            level.playSound(null, player.blockPosition(),
                    SoundEvents.WEATHER_END_FLASH, SoundSource.PLAYERS,
                    0.65F, 0.9F + index / 400.0F);
        }
        if (index == 99) {
            level.playSound(null, player.blockPosition(),
                    SoundEvents.MUSIC_DRAGON.value(), SoundSource.MUSIC,
                    0.8F, 1.0F);
        }
        SwordMastery.addXp(sword, 8 + index / 15, player);
        int cooldown = cooldownTicks(index, sword);
        player.getCooldowns().addCooldown(sword, cooldown);
        sword.hurtAndBreak(1 + index / 25, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        particles(level, SwordMastery.level(sword) >= SwordMastery.MAX_LEVEL
                        ? ParticleTypes.END_ROD : index < 30 ? ParticleTypes.ENCHANT
                        : index < 70 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.PORTAL,
                player.position().add(0, 1, 0),
                28 + index / 2 + SwordMastery.level(sword) * 3, 1.2);
        ACTIVE_STACK.remove();
        ACTIVE_PLAYER.remove();
        return true;
    }

    private static void onDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getSource().getDirectEntity() instanceof LargeFireball
                && event.getSource().getEntity() == player) {
            event.setAmount(0.0F);
            player.clearFire();
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        ItemStack held = attacker.getMainHandItem();
        if (!(held.getItem() instanceof SwordexSwordItem sword)) return;
        int index = sword.definition().index();
        LivingEntity target = event.getEntity();
        if (target.level() instanceof ServerLevel level) {
            bladeTrail(level, attacker, target, SwordRarity.of(index));
        }
        int duration = 50 + index * 2;
        if (attacker instanceof ServerPlayer player) {
            SwordMastery.addXp(held, 2 + index / 35, player);
        }
        switch (index % 8) {
            case 0 -> target.addEffect(new MobEffectInstance(MobEffects.GLOWING, duration));
            case 1 -> target.igniteForSeconds(1.5F + index / 30F);
            case 2 -> target.setTicksFrozen(Math.min(700, target.getTicksFrozen() + duration));
            case 3 -> target.addEffect(new MobEffectInstance(MobEffects.POISON, duration, index / 35));
            case 4 -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, index / 40));
            case 5 -> attacker.heal(0.5F + index / 40F);
            case 6 -> event.setAmount(event.getAmount() * (1.05F + index / 700F));
            case 7 -> target.push(attacker.getLookAngle().x * 0.5, 0.15,
                    attacker.getLookAngle().z * 0.5);
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof SwordexSwordItem sword)) return;
        SwordMastery.addXp(held, 18 + sword.definition().index() / 4, player);
    }

    private static List<LivingEntity> nearby(LivingEntity center, double radius, boolean allies) {
        radius = scaledRadius(radius);
        return center.level().getEntitiesOfClass(LivingEntity.class,
                center.getBoundingBox().inflate(radius),
                entity -> entity != center && entity.isAlive()
                        && (allies ? entity instanceof Player
                        || entity instanceof IronGolem : !(entity instanceof Player)
                        && !(entity instanceof IronGolem)));
    }

    private static LivingEntity target(ServerPlayer player, double distance) {
        Vec3 look = player.getLookAngle();
        return player.level().getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().expandTowards(look.scale(distance)).inflate(3),
                        entity -> entity != player && entity.isAlive())
                .stream().filter(entity -> {
                    Vec3 delta = entity.getEyePosition().subtract(player.getEyePosition());
                    return delta.normalize().dot(look) > 0.91;
                }).min(java.util.Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);
    }

    private static void add(LivingEntity entity, net.minecraft.core.Holder<MobEffect> effect,
            int ticks, int amplifier) {
        entity.addEffect(new MobEffectInstance(effect, ticks, amplifier));
    }

    private static void affect(LivingEntity entity, net.minecraft.core.Holder<MobEffect> effect,
            int ticks, int amplifier) {
        if (entity != null) add(entity, effect, ticks, amplifier);
    }

    private static void effectArea(LivingEntity center, double radius,
            net.minecraft.core.Holder<MobEffect> effect, int ticks, int amplifier,
            boolean allies) {
        nearby(center, radius, allies).forEach(e -> add(e, effect, ticks, amplifier));
    }

    private static void damageArea(ServerPlayer player, double radius, float damage) {
        ServerLevel level = player.level();
        nearby(player, radius, false).forEach(e ->
                e.hurtServer(level, player.damageSources().playerAttack(player),
                        scaledDamage(damage)));
    }

    private static void shockwave(ServerPlayer player, double radius, float damage, double force) {
        damageArea(player, radius, damage);
        pushArea(player, radius, force, 0.3, false);
    }

    private static void pushArea(LivingEntity center, double radius, double force,
            double vertical, boolean pull) {
        nearby(center, radius, false).forEach(entity -> {
            Vec3 delta = entity.position().subtract(center.position());
            if (delta.lengthSqr() > 0.01) {
                Vec3 motion = delta.normalize().scale(pull ? -force : force);
                entity.push(motion.x, vertical, motion.z);
            }
        });
    }

    private static void pullArea(ServerPlayer player, double radius, double force,
            boolean includePlayers) {
        for (Entity entity : player.level().getEntities(player,
                player.getBoundingBox().inflate(radius),
                e -> includePlayers || !(e instanceof Player))) {
            Vec3 delta = player.position().subtract(entity.position());
            if (delta.lengthSqr() > 0.1) entity.setDeltaMovement(
                    entity.getDeltaMovement().add(delta.normalize().scale(force)));
        }
    }

    private static void freezeArea(LivingEntity center, double radius, int ticks, int amplifier) {
        for (LivingEntity entity : nearby(center, radius, false)) {
            entity.setTicksFrozen(Math.min(1000, entity.getTicksFrozen() + ticks));
            add(entity, MobEffects.SLOWNESS, ticks, amplifier);
        }
    }

    private static void frostTarget(ServerPlayer player, LivingEntity target,
            float damage, int ticks) {
        if (target == null) return;
        target.setTicksFrozen(Math.min(900, target.getTicksFrozen() + ticks));
        add(target, MobEffects.SLOWNESS, ticks, 4);
        target.hurtServer(player.level(), player.damageSources().freeze(),
                scaledDamage(damage));
    }

    private static void chainLightning(ServerPlayer player, LivingEntity first,
            int limit, float damage) {
        ServerLevel level = player.level();
        Vec3 center = first == null ? player.position() : first.position();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(18), e -> e != player && e.isAlive());
        targets.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(center)));
        for (int i = 0; i < Math.min(limit, targets.size()); i++) {
            LivingEntity entity = targets.get(i);
            lightning(level, entity.position());
            entity.hurtServer(level, player.damageSources().lightningBolt(),
                    scaledDamage(damage));
        }
    }

    private static void lightning(ServerLevel level, Vec3 position) {
        Entity bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.setPos(position);
            level.addFreshEntity(bolt);
        }
    }

    private static void lightningRain(ServerLevel level, Vec3 center, int count, int radius) {
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2 * i / count;
            double distance = 2 + level.random.nextDouble() * radius;
            lightning(level, center.add(Math.cos(angle) * distance, 0,
                    Math.sin(angle) * distance));
        }
    }

    private static void fireballs(ServerLevel level, ServerPlayer player,
            int count, double spreadDegrees, int power) {
        for (int i = 0; i < count; i++) {
            double offset = count == 1 ? 0 : (i - (count - 1) / 2.0) * spreadDegrees / count;
            Vec3 direction = player.getLookAngle().yRot((float) Math.toRadians(offset));
            LargeFireball fireball = new LargeFireball(level, player,
                    direction.scale(1.5), power);
            fireball.setPos(player.getEyePosition().add(direction));
            level.addFreshEntity(fireball);
        }
    }

    private static void meteorRing(ServerLevel level, LivingEntity center,
            int count, int radius, int power) {
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2 * i / count;
            Vec3 target = center.position().add(Math.cos(angle) * radius, 0,
                    Math.sin(angle) * radius);
            LivingEntity owner = ACTIVE_PLAYER.get() == null ? center : ACTIVE_PLAYER.get();
            LargeFireball fireball = new LargeFireball(level, owner,
                    new Vec3(0, -1.5, 0), power);
            fireball.setPos(target.add(0, 14 + i % 4, 0));
            level.addFreshEntity(fireball);
        }
    }

    private static void summonGolems(ServerLevel level, ServerPlayer player,
            int iron, int snow) {
        int bonus = summonerBonus();
        if (iron > 0) iron += bonus;
        if (snow > 0) snow += bonus;
        for (int i = 0; i < iron; i++) {
            Mob mob = EntityType.IRON_GOLEM.create(level, EntitySpawnReason.EVENT);
            if (mob instanceof IronGolem golem) {
                golem.setPlayerCreated(true);
                placeSummon(level, player, golem, i, iron + snow);
            }
        }
        for (int i = 0; i < snow; i++) {
            Mob golem = EntityType.SNOW_GOLEM.create(level, EntitySpawnReason.EVENT);
            if (golem != null) placeSummon(level, player, golem, iron + i, iron + snow);
        }
    }

    private static void summonWolf(ServerLevel level, ServerPlayer player,
            LivingEntity target) {
        Mob mob = EntityType.WOLF.create(level, EntitySpawnReason.EVENT);
        if (mob instanceof Wolf wolf) {
            wolf.tame(player);
            if (target != null) wolf.setTarget(target);
            placeSummon(level, player, wolf, 0, 1);
        }
    }

    private static void summonAttackers(ServerLevel level, ServerPlayer player,
            LivingEntity target, EntityType<? extends Mob> type, int count) {
        count += summonerBonus();
        for (int i = 0; i < count; i++) {
            Mob mob = type.create(level, EntitySpawnReason.EVENT);
            if (mob != null) {
                if (target != null) mob.setTarget(target);
                placeSummon(level, player, mob, i, count);
            }
        }
    }

    private static void placeSummon(ServerLevel level, ServerPlayer player,
            Mob mob, int index, int total) {
        double angle = Math.PI * 2 * index / Math.max(1, total);
        mob.setPos(player.position().add(Math.cos(angle) * 3, 0,
                Math.sin(angle) * 3));
        level.addFreshEntity(mob);
    }

    private static void healArea(ServerPlayer player, double radius, float amount) {
        player.heal(amount);
        nearby(player, radius, true).forEach(entity -> entity.heal(amount));
        particles(player.level(), ParticleTypes.HEART,
                player.position().add(0, 1, 0), 36, radius / 3);
    }

    private static void cleanseArea(ServerPlayer player, double radius, float heal) {
        player.removeAllEffects();
        player.heal(heal);
        for (LivingEntity ally : nearby(player, radius, true)) {
            ally.removeAllEffects();
            ally.heal(heal);
        }
    }

    private static void beaconArea(ServerPlayer player, double radius,
            int duration, int amplifier) {
        add(player, MobEffects.SPEED, duration, amplifier);
        add(player, MobEffects.STRENGTH, duration, amplifier);
        add(player, MobEffects.RESISTANCE, duration, amplifier);
        add(player, MobEffects.REGENERATION, duration, amplifier);
        for (LivingEntity ally : nearby(player, radius, true)) {
            add(ally, MobEffects.SPEED, duration, amplifier);
            add(ally, MobEffects.STRENGTH, duration, amplifier);
            add(ally, MobEffects.RESISTANCE, duration, amplifier);
        }
    }

    private static void stasis(ServerPlayer player, double radius, int duration) {
        for (LivingEntity entity : nearby(player, radius, false)) {
            add(entity, MobEffects.SLOWNESS, duration, 20);
            add(entity, MobEffects.MINING_FATIGUE, duration, 10);
            add(entity, MobEffects.JUMP_BOOST, duration, 128);
            entity.setDeltaMovement(Vec3.ZERO);
        }
    }

    private static void plague(ServerPlayer player, double radius,
            int duration, int amplifier) {
        effectArea(player, radius, MobEffects.POISON, duration, amplifier, false);
        effectArea(player, radius, MobEffects.WITHER, duration, amplifier, false);
        effectArea(player, radius, MobEffects.WEAKNESS, duration, amplifier, false);
    }

    private static void lineBlast(ServerPlayer player, int length,
            float damage, double launch) {
        ServerLevel level = player.level();
        Vec3 look = player.getLookAngle();
        for (int step = 2; step <= length; step += 2) {
            Vec3 point = player.position().add(look.scale(step));
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class,
                    new AABB(point, point).inflate(1.8), e -> e != player && e.isAlive())) {
                entity.hurtServer(level, player.damageSources().playerAttack(player),
                        scaledDamage(damage));
                entity.push(look.x * launch, 0.35, look.z * launch);
            }
            particles(level, ParticleTypes.SWEEP_ATTACK, point.add(0, 1, 0), 3, 0.4);
        }
    }

    private static void fireRing(ServerLevel level, BlockPos center, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (Math.abs(Math.sqrt(x * x + z * z) - radius) > 0.65) continue;
                BlockPos pos = center.offset(x, 0, z);
                if (level.getBlockState(pos).isAir()
                        && level.getBlockState(pos.below()).isCollisionShapeFullBlock(level, pos.below())) {
                    level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
                }
            }
        }
    }

    private static void iceWall(ServerLevel level, ServerPlayer player,
            int width, int height) {
        Vec3 look = player.getLookAngle();
        Vec3 side = new Vec3(-look.z, 0, look.x).normalize();
        Vec3 origin = player.position().add(look.scale(4));
        for (int x = -width / 2; x <= width / 2; x++) {
            for (int y = 0; y < height; y++) {
                BlockPos pos = BlockPos.containing(origin.add(side.scale(x)).add(0, y, 0));
                if (level.getBlockState(pos).isAir()) {
                    level.setBlockAndUpdate(pos, Blocks.PACKED_ICE.defaultBlockState());
                }
            }
        }
    }

    private static void extinguish(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -2, -radius),
                center.offset(radius, 3, radius))) {
            if (level.getBlockState(pos).is(Blocks.FIRE)
                    || level.getBlockState(pos).is(Blocks.SOUL_FIRE)) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
    }

    private static void grow(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -1, -radius),
                center.offset(radius, 1, radius))) {
            BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, pos);
        }
    }

    private static void repair(ServerPlayer player, ItemStack stack, int amount) {
        if (player.experienceLevel <= 0 || !stack.isDamaged()) return;
        player.giveExperienceLevels(-1);
        stack.setDamageValue(Math.max(0, stack.getDamageValue() - amount));
    }

    private static Vec3 forward(ServerPlayer player, double distance) {
        return player.position().add(player.getLookAngle().scale(distance));
    }

    private static void teleportForward(ServerPlayer player, double distance) {
        Vec3 destination = forward(player, distance);
        player.teleportTo(destination.x, destination.y, destination.z);
    }

    private static void teleportBehind(ServerPlayer player, LivingEntity target) {
        if (target == null) {
            teleportForward(player, 12);
            return;
        }
        Vec3 behind = target.position().subtract(target.getLookAngle().scale(2));
        player.teleportTo(behind.x, behind.y, behind.z);
    }

    private static void swap(ServerPlayer player, LivingEntity target) {
        if (target == null) return;
        Vec3 first = player.position();
        player.teleportTo(target.getX(), target.getY(), target.getZ());
        target.teleportTo(first.x, first.y, first.z);
    }

    private static void launch(ServerPlayer player, double forward, double up) {
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.x * forward, up, look.z * forward);
        player.hurtMarked = true;
    }

    private static void elementalCrown(ServerLevel level, ServerPlayer player) {
        fireRing(level, player.blockPosition(), 6);
        freezeArea(player, 15, 500, 8);
        pushArea(player, 15, 2.2, 0.8, false);
        lightningRain(level, player.position(), 10, 13);
        beaconArea(player, 12, 600, 4);
    }

    private static void absoluteSwordex(ServerLevel level, ServerPlayer player,
            LivingEntity target) {
        level.setWeatherParameters(0, 6000, true, true);
        stasis(player, 32, 500);
        lightningRain(level, target == null ? player.position() : target.position(), 32, 28);
        meteorRing(level, target == null ? player : target, 24, 22, 7);
        summonGolems(level, player, 16, 8);
        healArea(player, 32, player.getMaxHealth());
        beaconArea(player, 32, 1200, 5);
        damageArea(player, 28, 100);
    }

    private static void particles(ServerLevel level, ParticleOptions particle,
            Vec3 center, int count, double spread) {
        level.sendParticles(particle, center.x, center.y, center.z, count,
                spread, spread, spread, 0.08);
    }

    private static void playAbilitySound(ServerLevel level, ServerPlayer player,
            int index) {
        var sound = switch (index % 10) {
            case 0 -> SoundEvents.AMETHYST_BLOCK_CHIME;
            case 1 -> SoundEvents.BLAZE_SHOOT;
            case 2 -> SoundEvents.GLASS_BREAK;
            case 3 -> SoundEvents.LIGHTNING_BOLT_THUNDER;
            case 4 -> SoundEvents.BREEZE_SHOOT;
            case 5 -> SoundEvents.BEACON_ACTIVATE;
            case 6 -> SoundEvents.ENDERMAN_TELEPORT;
            case 7 -> SoundEvents.IRON_GOLEM_REPAIR;
            case 8 -> SoundEvents.EVOKER_CAST_SPELL;
            default -> SoundEvents.TOTEM_USE;
        };
        level.playSound(null, player.blockPosition(), sound,
                SoundSource.PLAYERS, 0.8F + index / 160.0F,
                1.25F - Math.min(0.55F, index / 180.0F));
    }

    private static void runeCircle(ServerLevel level, ServerPlayer player,
            int color, double radius) {
        ParticleOptions particle = color == SwordRarity.ABSOLUTE.color()
                ? ParticleTypes.END_ROD : ParticleTypes.ENCHANT;
        for (int step = 0; step < 32; step++) {
            double angle = Math.PI * 2 * step / 32.0;
            level.sendParticles(particle,
                    player.getX() + Math.cos(angle) * radius,
                    player.getY() + 0.08,
                    player.getZ() + Math.sin(angle) * radius,
                    1, 0, 0.02, 0, 0);
        }
    }

    private static void bladeTrail(ServerLevel level, LivingEntity attacker,
            LivingEntity target, SwordRarity rarity) {
        Vec3 start = attacker.getEyePosition().add(attacker.getLookAngle().scale(0.5));
        Vec3 delta = target.getEyePosition().subtract(start);
        ParticleOptions particle = switch (rarity) {
            case COMMON, RARE -> ParticleTypes.SWEEP_ATTACK;
            case EPIC -> ParticleTypes.ENCHANT;
            case LEGENDARY -> ParticleTypes.FLAME;
            case MYTHIC -> ParticleTypes.PORTAL;
            case ABSOLUTE -> ParticleTypes.END_ROD;
        };
        for (int step = 1; step <= 7; step++) {
            Vec3 point = start.add(delta.scale(step / 7.0));
            level.sendParticles(particle, point.x, point.y, point.z,
                    1, 0.03, 0.03, 0.03, 0);
        }
    }

    private static double scaledRadius(double radius) {
        ItemStack stack = ACTIVE_STACK.get();
        return stack == null ? radius : radius + SwordMastery.radiusBonus(stack);
    }

    private static float scaledDamage(float damage) {
        ItemStack stack = ACTIVE_STACK.get();
        return stack == null ? damage : damage * SwordMastery.powerMultiplier(stack);
    }

    private static int summonerBonus() {
        ItemStack stack = ACTIVE_STACK.get();
        return stack != null
                && SwordMastery.specialization(stack) == SwordMastery.Specialization.SUMMONER
                ? SwordMastery.specializationRank(stack) * 2 : 0;
    }

    private static void applySpecializationBonus(ServerPlayer player, ItemStack stack) {
        int rank = SwordMastery.specializationRank(stack);
        if (rank <= 0) return;
        if (SwordMastery.specialization(stack) == SwordMastery.Specialization.SUPPORT) {
            player.heal(2.0F * rank);
            add(player, MobEffects.ABSORPTION, 100 + rank * 60, rank - 1);
            for (LivingEntity ally : nearby(player, 5 + rank * 2, true)) {
                ally.heal(1.5F * rank);
                add(ally, MobEffects.RESISTANCE, 80 + rank * 40, rank - 1);
            }
        }
    }

    private static void protectOwnerFromOwnFire(ServerPlayer player, int index) {
        if (!isFireAbility(index)) return;
        player.clearFire();
        add(player, MobEffects.FIRE_RESISTANCE, 300, 0);
    }

    private static boolean isFireAbility(int index) {
        return switch (index) {
            case 10, 15, 27, 30, 42, 48, 50, 53, 61, 72, 76, 81, 82,
                    86, 88, 90, 95, 97, 99 -> true;
            default -> false;
        };
    }
}
