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
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.item.ICoin;
import ru.mousecray.mouseeconomy.main.item.ItemCoin;
import ru.mousecray.mouseeconomy.wallet.capacity.WalletCapacity;
import ru.mousecray.mouseeconomy.wallet.controller.LeakWalletController;
import ru.mousecray.mouseeconomy.wallet.controller.MagicWalletController;
import ru.mousecray.mouseeconomy.wallet.type.WalletType;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Random;

@ParametersAreNonnullByDefault
public class ItemLeakMagicWallet extends ItemWallet {
    public ItemLeakMagicWallet(WalletType type, WalletType normalType, WalletCapacity<?>... capacities) {
        super(type, null, normalType, capacities);
    }

    @Override
    public void randomTick(Level level, LivingEntity entity, ItemStack wallet) {
        super.randomTick(level, entity, wallet);
        if (!level.isClientSide()) {
            Random rand = new Random();
            LeakWalletController.fireDrop(level, entity, wallet, rand, this);
        }
    }

    @Nullable
    @Override
    public CoinValue putCoin(Level level, LivingEntity entity, ItemStack wallet, ItemStack coin) {
        CoinValue coinValue = super.putCoin(level, entity, wallet, coin);
        if (coinValue != null && ((coinValue.isNull() && coin.getCount() > 0) || coinValue.getValue() < coin.getCount())) {
            if (!level.isClientSide()) {
                if (!(coin.getItem() instanceof ICoin) || wallet.getItem() != this) return null;

                if (MouseNbt.forMod(MEStaticData.MOUSEECONOMY_MOD_ID).on(coin).has(ItemCoin.IS_NEW)) {
                    MagicWalletController.onPutCoin(level, entity);
                }
            }
        }
        return coinValue;
    }
}