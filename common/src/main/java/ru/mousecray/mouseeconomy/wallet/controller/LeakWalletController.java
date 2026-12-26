/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.controller;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.arch.utils.MouseDamageSources;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;
import ru.mousecray.mousecore.api.utils.MouseRandom;
import ru.mousecray.mouseeconomy.main.economy.CoinHelper;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.NormalCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.ResourceCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.SpecificCoinType;
import ru.mousecray.mouseeconomy.main.reg.MEDamages;
import ru.mousecray.mouseeconomy.wallet.item.IWallet;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LeakWalletController {
    public static void fireDrop(Level level, LivingEntity entity, ItemStack wallet, Random rand, IWallet provider) {
        if (MouseRandom.chance(rand, 1.0)) {
            List<CoinType> coins = provider.getCurrentCoins(level, entity, wallet);
            if (coins.isEmpty()) return;

            List<CoinValue> normal   = new ArrayList<>();
            List<CoinValue> specific = new ArrayList<>();
            List<CoinValue> resource = new ArrayList<>();
            List<CoinValue> other    = new ArrayList<>();

            int typesDrop = rand.nextInt(3) + 1;
            for (int i = 0; i < typesDrop; ++i) {
                CoinType type = coins.get(rand.nextInt(coins.size()));
                if (type != null) {
                    CoinValue single    = CoinValue.createSingle(type);
                    CoinValue notEnough = provider.takeCoin(level, entity, wallet, single);
                    if (notEnough != null) {
                        CoinValue requested = type instanceof NormalCoinType normalType
                                ? CoinValue.create(CoinHelper.fromTypeToBronze(normalType, single.getValue()), NormalCoinType.BRONZE)
                                : single;
                        CoinValue taken = requested.minus(notEnough);
                        if (taken.isPositive()) {
                            if (type instanceof NormalCoinType) normal.add(taken);
                            else if (type instanceof SpecificCoinType) specific.add(taken);
                            else if (type instanceof ResourceCoinType) resource.add(taken);
                            else other.add(taken);
                        }
                    }
                }
            }

            if (normal.isEmpty() && specific.isEmpty() && resource.isEmpty() && other.isEmpty()) return;

            MouseAnchors.flush(entity);
            DamageSource damageSource = MouseDamageSources.of(level, MEDamages.ON_DROPPED_COIN_KEY, entity);
            CoinHelper.dropInWorld(
                    level, damageSource, entity, rand,
                    normal, specific, resource, other,
                    true, true
            );
        }
    }
}