/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.minecraft.nbt.MouseNbt;
import ru.mousecray.mousecore.api.utils.MouseRandom;
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.item.ICoin;
import ru.mousecray.mouseeconomy.main.item.ItemCoin;
import ru.mousecray.mouseeconomy.wallet.capacity.WalletCapacity;
import ru.mousecray.mouseeconomy.wallet.type.WalletType;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Random;

@ParametersAreNonnullByDefault
public class ItemLegendaryWallet extends ItemWallet {
    public ItemLegendaryWallet(WalletType type, WalletCapacity<?>... capacities) {
        super(type, null, null, capacities);
    }

    @Nullable
    @Override
    public CoinValue putCoin(Level level, LivingEntity entity, ItemStack wallet, ItemStack coin) {
        CoinValue coinValue = super.putCoin(level, entity, wallet, coin);
        if (coinValue != null && coinValue.isNull()) {
            if (!level.isClientSide()) {
                if (!(coin.getItem() instanceof ICoin) || wallet.getItem() != this) return null;

                if (MouseNbt.forMod(MEStaticData.MOUSEECONOMY_MOD_ID).on(coin).get(ItemCoin.IS_NEW)) {
                    Random rand = new Random();
                    if (MouseRandom.chance(rand, 1.0)) super.putCoin(level, entity, wallet, coin.copy());
                }
            }
        }
        return coinValue;
    }
}