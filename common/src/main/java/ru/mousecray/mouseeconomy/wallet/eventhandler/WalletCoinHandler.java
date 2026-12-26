/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.eventhandler;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;
import ru.mousecray.mousecore.api.utils.MouseMath;
import ru.mousecray.mousecore.api.utils.MouseRandom;
import ru.mousecray.mousecore.api.utils.QuantityDistribution;
import ru.mousecray.mouseeconomy.main.economy.CoinHelper;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.economy.coin.NormalCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.ResourceCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.SpecificCoinType;
import ru.mousecray.mouseeconomy.main.eventhandler.CoinHandler;
import ru.mousecray.mouseeconomy.main.item.ICoin;
import ru.mousecray.mouseeconomy.main.reg.MESounds;
import ru.mousecray.mouseeconomy.wallet.inventory.WalletInventory;
import ru.mousecray.mouseeconomy.wallet.item.IWallet;

import java.util.*;

public class WalletCoinHandler {
    public static void onPlayerDrops(Player player, DamageSource source, Collection<ItemEntity> drops) {
        Level level = player.level();
        if (level.isClientSide()) return;
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;

        ItemStack walletStack = WalletInventory.getEquippedWallet(player);
        if (walletStack.isEmpty() || !(walletStack.getItem() instanceof IWallet wallet)) return;

        Random          rand     = new Random();
        List<CoinValue> normal   = new ArrayList<>();
        List<CoinValue> specific = new ArrayList<>();
        List<CoinValue> resource = new ArrayList<>();

        CoinValue bronze = wallet.getCoin(level, player, walletStack, NormalCoinType.BRONZE);
        if (bronze != null && bronze.isPositive()) {
            long      bronzeVal    = bronze.getValue();
            long      bonus        = MouseRandom.rollLong(rand, Math.round(bronzeVal * 0.24), Math.round(bronzeVal * 0.26), 50.0, QuantityDistribution.FLAT_RANDOM);
            CoinValue targetBronze = CoinValue.create(bronzeVal + bonus, NormalCoinType.BRONZE);
            CoinValue notEnough    = wallet.takeCoin(level, player, walletStack, targetBronze);
            if (notEnough != null) {
                CoinValue taken = targetBronze.minus(notEnough);
                if (taken.isPositive()) normal.add(taken);
            }
        }

        for (SpecificCoinType value : SpecificCoinType.values()) {
            CoinValue spec = wallet.getCoin(level, player, walletStack, value);
            if (spec != null && spec.isPositive()) {
                long      specVal    = spec.getValue();
                long      bonus      = MouseRandom.rollLong(rand, Math.round(specVal * 0.24), Math.round(specVal * 0.26), 50.0, QuantityDistribution.FLAT_RANDOM);
                CoinValue targetSpec = CoinValue.create(specVal + bonus, value);
                CoinValue notEnough  = wallet.takeCoin(level, player, walletStack, targetSpec);
                if (notEnough != null) {
                    CoinValue taken = targetSpec.minus(notEnough);
                    if (taken.isPositive()) specific.add(taken);
                }
            }
        }

        for (ResourceCoinType value : ResourceCoinType.values()) {
            CoinValue res = wallet.getCoin(level, player, walletStack, value);
            if (res != null && res.isPositive()) {
                long      resVal    = res.getValue();
                long      bonus     = MouseRandom.rollLong(rand, Math.round(resVal * 0.24), Math.round(resVal * 0.26), 50.0, QuantityDistribution.FLAT_RANDOM);
                CoinValue targetRes = CoinValue.create(resVal + bonus, value);
                CoinValue notEnough = wallet.takeCoin(level, player, walletStack, targetRes);
                if (notEnough != null) {
                    CoinValue taken = targetRes.minus(notEnough);
                    if (taken.isPositive()) resource.add(taken);
                }
            }
        }

        MouseAnchors.flush(player);
        CoinHelper.dropInWorld(level, source, player, rand, normal, specific, resource, null, true, true);
    }

    public static boolean onPickupCoin(Player player, ItemEntity entityItem) {
        ItemStack walletStack = WalletInventory.getEquippedWallet(player);
        if (walletStack.isEmpty() || !(walletStack.getItem() instanceof IWallet wallet)) {
            return false;
        }

        Level     level = player.level();
        ItemStack stack = entityItem.getItem();
        if (!(stack.getItem() instanceof ICoin coin)) return false;

        Random    rand       = new Random();
        ItemStack stackToAdd = stack.copy();
        CoinValue remain     = wallet.putCoin(level, player, walletStack, stackToAdd);

        if (remain == null || remain.getValue() < stackToAdd.getCount()) {
            level.playSound(null, player.blockPosition(), MESounds.COIN_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F + (rand.nextFloat() - 0.5F));
            MouseAnchors.flush(player);
        }

        if (remain != null && remain.isPositive()) {
            List<ItemStack> stackToDrop = new ArrayList<>();
            if (remain.getType() instanceof NormalCoinType) {
                EnumMap<NormalCoinType, Long> displayCoins = CoinHelper.getDisplayCoins(CoinHelper.getMaxCoin(remain.getValue()), remain.getValue());
                displayCoins.forEach((type, val) -> {
                    int count = val.intValue();
                    if (count > 0) stackToDrop.add(new ItemStack(type.getItem(), count));
                });
            } else {
                int[] groups = MouseMath.toGroupWithMax(remain.getValue(), 64);
                if (groups != null) {
                    for (int group : groups) {
                        if (group > 0) stackToDrop.add(new ItemStack(remain.getType().getItem(), group));
                    }
                }
            }
            CoinHandler.deliverCoinStacksToInventory(player, entityItem, stack, coin, stackToDrop, rand);
            return true;
        } else {
            coin.onPickup(level, player, stack, rand);
            entityItem.setItem(ItemStack.EMPTY);
            entityItem.discard();
            return true;
        }
    }
}