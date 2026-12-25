/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.eventhandler;

import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.economy.coin.SpecificCoinType;
import ru.mousecray.mouseeconomy.main.event.CoinDropEvent;
import ru.mousecray.mouseeconomy.wallet.reg.WalletEffects;
import ru.mousecray.mouseeconomy.wallet.reg.WalletSounds;

import java.util.List;

@SuppressWarnings("resource")
public class PotionEffectHandler {
    public static void onPlayerCrafting(Player player, ItemStack craftedItem) {
        if (player.level().isClientSide()) return;

        MobEffectInstance effect = player.getEffect(WalletEffects.DOUBLE_CRAFT);
        if (effect != null) {
            int count = effect.getAmplifier() + 1;
            for (int i = 0; i < count; ++i) {
                player.getInventory().add(craftedItem.copy());
            }
            player.removeEffect(WalletEffects.DOUBLE_CRAFT);
            player.level().playSound(null, player.blockPosition(), WalletSounds.WALLET_EFFECT_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    public static void onPlayerFishing(Player player, List<ItemStack> drops) {
        if (player.level().isClientSide()) return;

        MobEffectInstance effect = player.getEffect(WalletEffects.DOUBLE_FISHING);
        if (effect != null) {
            int count = effect.getAmplifier() + 1;
            int size  = drops.size();
            for (int i = 0; i < size; ++i) {
                for (int c = 0; c < count; ++c) {
                    drops.add(drops.get(i).copy());
                }
            }
            player.removeEffect(WalletEffects.DOUBLE_FISHING);
            player.level().playSound(null, player.blockPosition(), WalletSounds.WALLET_EFFECT_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    public static void onPlayerHarvestFarm(Player player, BlockState state, List<ItemStack> drops) {
        if (player.level().isClientSide()) return;

        if (state.getBlock() instanceof CropBlock) {
            MobEffectInstance effect = player.getEffect(WalletEffects.DOUBLE_FARM_HARVEST);
            if (effect != null) {
                int count = effect.getAmplifier() + 1;
                int size  = drops.size();
                for (int i = 0; i < size; ++i) {
                    for (int c = 0; c < count; ++c) {
                        drops.add(drops.get(i).copy());
                    }
                }
                player.removeEffect(WalletEffects.DOUBLE_FARM_HARVEST);
                player.level().playSound(null, player.blockPosition(), WalletSounds.WALLET_EFFECT_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
    }

    public static boolean onPlayerDeath(LivingEntity entity) {
        if (entity.level().isClientSide()) return false;

        if (entity instanceof Player player) {
            MobEffectInstance effect = player.getEffect(WalletEffects.IMMORTALITY);
            if (effect != null) {
                player.setHealth(player.getMaxHealth());
                player.removeEffect(WalletEffects.IMMORTALITY);
                player.level().playSound(null, player.blockPosition(), WalletSounds.WALLET_EFFECT_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
                return true;
            }
        }
        return false;
    }

    public static void onDropCoin(CoinDropEvent event) {
        LivingEntity target = event.getTarget();
        if (target.level().isClientSide()) return;

        Player player = event.getPlayer();
        if (player != null && !event.isCanceled()) {
            MobEffectInstance effect = player.getEffect(WalletEffects.DOUBLE_MYTHIC);
            if (effect != null) {
                int                    count        = effect.getAmplifier() + 1;
                NonNullList<CoinValue> drops        = event.getCoins();
                int                    originalSize = drops.size();
                for (int i = 0; i < originalSize; ++i) {
                    CoinValue drop = drops.get(i);
                    if (drop.getType() == SpecificCoinType.MYTHIC) {
                        for (int c = 0; c < count; ++c) {
                            drops.add(drop.copy());
                        }
                    }
                }
                player.removeEffect(WalletEffects.DOUBLE_MYTHIC);
                Level level = player.level();
                level.playSound(null, player.blockPosition(), WalletSounds.WALLET_EFFECT_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
    }
}