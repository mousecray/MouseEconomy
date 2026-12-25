/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.controller;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import ru.mousecray.mousecore.api.minecraft.nbt.MouseNbt;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtKey;
import ru.mousecray.mousecore.api.utils.MouseRandom;
import ru.mousecray.mousecore.api.utils.QuantityDistribution;
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.main.item.ICoin;
import ru.mousecray.mouseeconomy.wallet.reg.WalletEffects;
import ru.mousecray.mouseeconomy.wallet.reg.WalletSounds;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MagicWalletController {
    public static final NbtKey<Boolean> KEY_FAKE_MOB = NbtKey.ofBoolean("isFakeMob", false);

    public static void onPutCoin(Level level, LivingEntity entity) {
        Random rand = new Random();
        if (MouseRandom.chance(rand, 0.5)) {
            int effectType = rand.nextInt(28);
            switch (effectType) {
                case 0:
                    entity.heal(4.0F);
                    break;
                case 1:
                    attractItems(entity, level, 5.0);
                    break;
                case 2:
                    attractCoins(entity, level, 5.0);
                    break;
                case 3:
                    if (entity instanceof Player player) player.giveExperienceLevels(rand.nextInt(6) + 5);
                    break;
                case 4:
                    if (entity instanceof Player player) repairRandomItem(player, level);
                    break;
                case 5:
                    if (entity instanceof Player player) player.getFoodData().eat(2, 0.2F);
                    break;
                case 6:
                    repelMobs(entity, level, 5.0);
                    break;
                case 7:
                    if (entity instanceof Player player) applyLegendaryEffect(level, player, rand);
                    break;
                case 8:
                    if (entity instanceof Player player) shuffleHotbar(player, level);
                    break;
                case 9:
                    if (entity instanceof Player player) dropPhantomItem(player, level);
                    break;
                case 10:
                    teleportRandomMonster(entity, level, 10);
                    break;
                case 11:
                    if (entity instanceof Player player) damageRandomItem(player, level);
                    break;
                case 12:
                    if (entity instanceof Player player) player.getFoodData().setFoodLevel(Math.max(0, player.getFoodData().getFoodLevel() - 2));
                    break;
                case 13:
                    teleportEntityRandomly(entity, level, 5, 10);
                    break;
                case 14:
                    if (entity instanceof Player player) sendRandomMessageToPlayer(player, rand);
                    break;
                case 15:
                    glowNearbyMobs(level, entity, 10);
                    break;
                case 16:
                    highlightRandomBlock(level, entity, 10, 10);
                    break;
                case 17:
                    entity.setYRot(rand.nextFloat() * 360.0F);
                    break;
                case 18:
                    spawnFakeMob(level, entity, rand, 10, 10);
                    break;
                case 19:
                    entity.setDeltaMovement(entity.getDeltaMovement().x, 0.5, entity.getDeltaMovement().z);
                    break;
                case 20:
                    if (entity instanceof Player player) scanNearbyMobs(level, player, 10);
                    break;
                case 21:
                    sendRandomMessageToAll(level, entity, rand, 100.0F);
                    break;
                case 22:
                    addRandomPotionEffect(entity, rand);
                    break;
                case 23:
                    spawnRandomParticles(level, entity, rand);
                    break;
                case 24:
                    playRandomSound(level, entity, rand);
                    break;
                case 25:
                    if (entity instanceof Player player) sendRandomMessageActionSelfToPlayer(player, rand);
                    break;
                case 26:
                    if (entity instanceof Player player) sendRandomMessageActionOtherToPlayer(level, player, rand);
                    break;
                case 27:
                    sendRandomMessageToAllTwice(level, entity, 100.0F);
                    break;
            }
        }
    }

    private static void dropPhantomItem(Player player, Level level) {
        ItemStack stack = player.getMainHandItem();
        if (!stack.isEmpty()) {
            ItemEntity entityItem = new ItemEntity(level, player.getX(), player.getY() + player.getEyeHeight() - 0.3D, player.getZ(), stack.copy());
            entityItem.age = 5700;
            entityItem.setNeverPickUp();
            float speed = 0.3F;
            float yRot  = player.getYRot() * 0.017453292F;
            float xRot  = player.getXRot() * 0.017453292F;
            entityItem.setDeltaMovement(
                    -Mth.sin(yRot) * Mth.cos(xRot) * speed,
                    -Mth.sin(xRot) * speed + 0.2F,
                    Mth.cos(yRot) * Mth.cos(xRot) * speed
            );
            level.addFreshEntity(entityItem);
        }
    }

    private static void attractCoins(LivingEntity entity, Level level, double radius) {
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, entity.getBoundingBox().inflate(radius))) {
            if (!item.hasPickUpDelay() && item.getItem().getItem() instanceof ICoin) {
                double dx       = entity.getX() - item.getX();
                double dy       = entity.getY() + 0.5D - item.getY();
                double dz       = entity.getZ() - item.getZ();
                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (distance > 0.5D) {
                    item.setDeltaMovement(item.getDeltaMovement().add(dx / distance * 0.1D, dy / distance * 0.1D, dz / distance * 0.1D));
                }
            }
        }
    }

    private static void attractItems(LivingEntity entity, Level level, double radius) {
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, entity.getBoundingBox().inflate(radius))) {
            if (!item.hasPickUpDelay()) {
                double dx       = entity.getX() - item.getX();
                double dy       = entity.getY() + 0.5D - item.getY();
                double dz       = entity.getZ() - item.getZ();
                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (distance > 0.5D) {
                    item.setDeltaMovement(item.getDeltaMovement().add(dx / distance * 0.1D, dy / distance * 0.1D, dz / distance * 0.1D));
                }
            }
        }
    }

    private static void shuffleHotbar(Player player, Level level) {
        List<ItemStack> hotbar = new ArrayList<>();
        for (int i = 0; i < 9; ++i) hotbar.add(player.getInventory().getItem(i));
        Collections.shuffle(hotbar);
        for (int i = 0; i < 9; ++i) player.getInventory().setItem(i, hotbar.get(i));
        level.playSound(null, player.blockPosition(), WalletSounds.WALLET_SHUFFLE_HOTBAR, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.getInventory().setChanged();
    }

    private static void repelMobs(LivingEntity entity, Level level, double radius) {
        for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(radius))) {
            if (mob != entity) {
                double dx       = mob.getX() - entity.getX();
                double dz       = mob.getZ() - entity.getZ();
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > 0.1D) {
                    mob.setDeltaMovement(mob.getDeltaMovement().add(dx / distance * 0.5D, 0.0D, dz / distance * 0.5D));
                }
            }
        }
    }

    private static void highlightRandomBlock(Level level, LivingEntity entity, int radius, int attempt) {
        Random                   rand        = new Random();
        double                   x           = entity.getX() + (rand.nextDouble() - 0.5D) * 2 * radius;
        double                   z           = entity.getZ() + (rand.nextDouble() - 0.5D) * 2 * radius;
        double                   y           = entity.getY() + (rand.nextDouble() - 0.5D) * 2 * radius;
        BlockPos.MutableBlockPos targetPos   = new BlockPos.MutableBlockPos(x, y, z);
        int                      currAttempt = 0;
        while (currAttempt <= attempt) {
            if (level.isEmptyBlock(targetPos)) {
                Vec3      start     = new Vec3(entity.getX(), entity.getEyeY(), entity.getZ());
                Vec3      end       = new Vec3(targetPos.getX() + 0.5D, targetPos.getY() + 0.5D, targetPos.getZ() + 0.5D);
                HitResult hitResult = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
                if (hitResult.getType() == HitResult.Type.MISS) {
                    if (level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.FLAME, targetPos.getX() + 0.5D, targetPos.getY() + 0.5D, targetPos.getZ() + 0.5D, 10, 0.1D, 0.1D, 0.1D, 0.0D);
                    }
                    level.playSound(null, entity.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 1.0F, 1.0F);
                    return;
                }
            }
            x = entity.getX() + (rand.nextDouble() - 0.5D) * 2 * radius;
            y = entity.getY() + (rand.nextDouble() - 0.5D) * 2 * radius;
            z = entity.getZ() + (rand.nextDouble() - 0.5D) * 2 * radius;
            targetPos.set(x, y, z);
            currAttempt++;
        }
    }

    private static void teleportRandomMonster(LivingEntity entity, Level level, int radius) {
        for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(radius))) {
            if (mob != entity && mob instanceof Enemy) {
                mob.teleportTo(entity.getX(), entity.getY(), entity.getZ());
            }
        }
    }

    private static void teleportEntityRandomly(LivingEntity entity, Level level, int radius, int attempt) {
        BlockPos targetPos = findRandomSafePosition(level, entity, radius, attempt);
        if (!entity.blockPosition().equals(targetPos)) {
            entity.teleportTo(targetPos.getX() + 0.5D, targetPos.getY(), targetPos.getZ() + 0.5D);
        }
    }

    private static void scanNearbyMobs(Level level, Player player, int radius) {
        int entityCount = 0;
        for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius))) {
            if (mob != player) entityCount++;
        }
        player.sendSystemMessage(Component.translatable("message." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.nearby_mobs_count", entityCount));
    }

    private static void repairRandomItem(Player player, Level level) {
        for (int i = 0; i < 9; ++i) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.isDamaged()) {
                stack.setDamageValue(Math.max(0, stack.getDamageValue() - stack.getMaxDamage() / 10));
                level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.getInventory().setChanged();
                break;
            }
        }
    }

    private static void damageRandomItem(Player player, Level level) {
        for (int i = 0; i < 9; ++i) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.isDamaged()) {
                stack.setDamageValue(Math.min(stack.getMaxDamage(), stack.getDamageValue() + stack.getMaxDamage() / 10));
                level.playSound(null, player.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.getInventory().setChanged();
                break;
            }
        }
    }

    private static void glowNearbyMobs(Level level, LivingEntity entity, int radius) {
        for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(radius))) {
            if (mob != entity) mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
        }
    }

    private static BlockPos findRandomSafePosition(Level level, LivingEntity entity, int maxDistance, int maxAttempt) {
        Random                   rand        = new Random();
        double                   x           = entity.getX() + (rand.nextDouble() - 0.5D) * 2 * maxDistance;
        double                   z           = entity.getZ() + (rand.nextDouble() - 0.5D) * 2 * maxDistance;
        double                   y           = entity.getY() + (rand.nextDouble() - 0.5D) * 2 * maxDistance;
        BlockPos.MutableBlockPos targetPos   = new BlockPos.MutableBlockPos(x, y, z);
        int                      currAttempt = 0;
        while (currAttempt <= maxAttempt) {
            if (level.isEmptyBlock(targetPos) && level.isEmptyBlock(targetPos.above()) && !level.isEmptyBlock(targetPos.below())) {
                return targetPos.immutable();
            }
            x = entity.getX() + (rand.nextDouble() - 0.5D) * 2 * maxDistance;
            y = entity.getY() + (rand.nextDouble() - 0.5D) * 2 * maxDistance;
            z = entity.getZ() + (rand.nextDouble() - 0.5D) * 2 * maxDistance;
            targetPos.set(x, y, z);
            currAttempt++;
        }
        return entity.blockPosition();
    }

    private static void spawnFakeMob(Level level, LivingEntity entity, Random rand, int radius, int attempt) {
        int          mobType   = rand.nextInt(3);
        BlockPos     targetPos = findRandomSafePosition(level, entity, radius, attempt);
        LivingEntity fakeMob;
        switch (mobType) {
            case 0:
                fakeMob = new Zombie(EntityType.ZOMBIE, level);
                break;
            case 1:
                fakeMob = new Skeleton(EntityType.SKELETON, level);
                break;
            case 2:
            default:
                fakeMob = new EnderMan(EntityType.ENDERMAN, level);
                break;
        }
        fakeMob.moveTo(targetPos.getX() + 0.5D, targetPos.getY(), targetPos.getZ() + 0.5D, 0.0F, 0.0F);
        fakeMob.setInvulnerable(true);
        MouseNbt.forMod(MEStaticData.MOUSEECONOMY_MOD_ID).on(fakeMob).edit(tag -> KEY_FAKE_MOB.set(tag, true));
        level.playSound(null, entity.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 1.0F, 1.0F);
        level.addFreshEntity(fakeMob);
    }

    private static int rollDuration(Random rand, int base) {
        int bonusMin = Math.round(base * 0.23F);
        int bonusMax = Math.round(base * 0.25F);
        return base + MouseRandom.rollInt(rand, bonusMin, bonusMax, 50.0, QuantityDistribution.FLAT_RANDOM);
    }

    private static void addRandomPotionEffect(LivingEntity entity, Random rand) {
        int effectType = rand.nextInt(18);
        switch (effectType) {
            case 0:
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, rollDuration(rand, 400), 0));
                break;
            case 1:
                entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, rollDuration(rand, 200), 0));
                break;
            case 2:
                entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, rollDuration(rand, 100), 0));
                break;
            case 3:
                entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, rollDuration(rand, 200), 0));
                break;
            case 4:
                entity.addEffect(new MobEffectInstance(MobEffects.HUNGER, rollDuration(rand, 200), 0));
                break;
            case 5:
                entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, rollDuration(rand, 300), 0));
                break;
            case 6:
                entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, rollDuration(rand, 300), 0));
                break;
            case 7:
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, rollDuration(rand, 300), 0));
                break;
            case 8:
                entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, rollDuration(rand, 400), 0));
                break;
            case 9:
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, rollDuration(rand, 200), 0));
                break;
            case 10:
                entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, rollDuration(rand, 400), 0));
                break;
            case 11:
                entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, rollDuration(rand, 400), 0));
                break;
            case 12:
                entity.addEffect(new MobEffectInstance(MobEffects.JUMP, rollDuration(rand, 300), 0));
                break;
            case 13:
                entity.addEffect(new MobEffectInstance(MobEffects.POISON, rollDuration(rand, 200), 0));
                break;
            case 14:
                entity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, rollDuration(rand, 300), 0));
                break;
            case 15:
                entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, rollDuration(rand, 300), 0));
                break;
            case 16:
                entity.addEffect(new MobEffectInstance(MobEffects.LUCK, rollDuration(rand, 600), 0));
                break;
            case 17:
                entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, rollDuration(rand, 300), 0));
                break;
        }
    }

    private static void spawnRandomParticles(Level level, LivingEntity entity, Random rand) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        int    particleType = rand.nextInt(3);
        double x            = entity.getX();
        double y            = entity.getY() + 1.0D;
        double z            = entity.getZ();
        switch (particleType) {
            case 0:
                serverLevel.sendParticles(ParticleTypes.PORTAL, x, y, z, 10, 0.1D, 0.1D, 0.1D, 0.0D);
                break;
            case 1:
                serverLevel.sendParticles(ParticleTypes.FLAME, x, y, z, 10, 0.1D, 0.1D, 0.1D, 0.0D);
                break;
            case 2:
                serverLevel.sendParticles(ParticleTypes.SMOKE, x, y, z, 10, 0.1D, 0.1D, 0.1D, 0.0D);
                break;
        }
    }

    private static void playRandomSound(Level level, LivingEntity entity, Random rand) {
        int      soundType = rand.nextInt(7);
        BlockPos pos       = entity.blockPosition();
        switch (soundType) {
            case 0:
                level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.0F, 1.0F);
                break;
            case 1:
                level.playSound(null, pos, SoundEvents.CREEPER_PRIMED, SoundSource.PLAYERS, 1.0F, 1.0F);
                break;
            case 2:
                level.playSound(null, pos, SoundEvents.GHAST_SCREAM, SoundSource.PLAYERS, 1.0F, 1.0F);
                break;
            case 3:
                level.playSound(null, pos, SoundEvents.ENDERMAN_SCREAM, SoundSource.PLAYERS, 1.0F, 1.0F);
                break;
            case 4:
                level.playSound(null, pos, SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 1.0F, 1.0F);
                break;
            case 5:
                level.playSound(null, pos, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.PLAYERS, 1.0F, 1.0F);
                break;
            case 6:
                level.playSound(null, pos, SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.PLAYERS, 1.0F, 1.0F);
                break;
        }
    }

    private static void sendRandomMessageToPlayer(Player player, Random rand) {
        int messageType = rand.nextInt(26) + 1;
        player.sendSystemMessage(Component.translatable("message." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.whisper." + messageType));
    }

    private static void sendRandomMessageActionSelfToPlayer(Player player, Random rand) {
        int messageType = rand.nextInt(3) + 1;
        player.sendSystemMessage(Component.translatable("message." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.whisper_action_self." + messageType, player.getDisplayName()));
    }

    private static void sendRandomMessageActionOtherToPlayer(Level level, Player player, Random rand) {
        int          messageType = rand.nextInt(5) + 1;
        List<Player> players     = (List<Player>) level.players();
        if (players.isEmpty()) return;
        Player target = players.get(rand.nextInt(players.size()));
        player.sendSystemMessage(Component.translatable("message." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.whisper_action_other." + messageType, target.getDisplayName()));
    }

    private static void sendRandomMessageToAll(Level level, LivingEntity entity, Random rand, float radius) {
        int    messageType = rand.nextInt(29) + 1;
        double rSq         = radius * radius;
        for (Player player : level.players()) {
            if (player != entity && player.distanceToSqr(entity) <= rSq) {
                player.sendSystemMessage(Component.translatable("message." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.whisper_broadcast." + messageType, entity.getDisplayName()));
            }
        }
    }

    private static void sendRandomMessageToAllTwice(Level level, LivingEntity entity, float radius) {
        double rSq = radius * radius;
        for (Player player : level.players()) {
            if (player != entity && player.distanceToSqr(entity) <= rSq) {
                player.sendSystemMessage(Component.translatable("message." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.whisper_broadcast.30", entity.getDisplayName(), entity.getDisplayName()));
            }
        }
    }

    private static void applyLegendaryEffect(Level level, Player player, Random rand) {
        int effectType = rand.nextInt(5);
        int amplifier  = MouseRandom.chance(rand, 50.0) ? (MouseRandom.chance(rand, 50.0) ? 2 : 1) : 0;
        int duration   = 240 + MouseRandom.rollInt(rand, Math.round(300 * 0.23F), Math.round(300 * 0.25F), 50.0, QuantityDistribution.FLAT_RANDOM);
        switch (effectType) {
            case 0:
                player.addEffect(new MobEffectInstance(WalletEffects.DOUBLE_CRAFT, duration, amplifier));
                break;
            case 1:
                player.addEffect(new MobEffectInstance(WalletEffects.DOUBLE_FISHING, duration, amplifier));
                break;
            case 2:
                player.addEffect(new MobEffectInstance(WalletEffects.DOUBLE_MYTHIC, duration, amplifier));
                break;
            case 3:
                player.addEffect(new MobEffectInstance(WalletEffects.DOUBLE_FARM_HARVEST, duration, amplifier));
                break;
            case 4:
                player.addEffect(new MobEffectInstance(WalletEffects.IMMORTALITY, duration, 0));
                break;
        }
    }
}