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
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;
import ru.mousecray.mouseeconomy.wallet.type.WalletType;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public interface IWallet {
    WalletType getWalletType();
    int getWalletID();
    @Nullable WalletType getLeakType();
    @Nullable WalletType getNormalType();

    @Nonnull CoinValue getCapacity(CoinType type);

    void randomTick(Level level, LivingEntity entity, ItemStack wallet);

    @Nullable CoinValue putCoin(Level level, LivingEntity entity, ItemStack wallet, ItemStack coin);
    @Nullable CoinValue takeCoin(Level level, LivingEntity entity, ItemStack wallet, CoinValue coinValue);
    @Nullable CoinValue getCoin(Level level, LivingEntity entity, ItemStack wallet, @Nullable CoinType type);

    @Nonnull List<CoinType> getCurrentCoins(Level level, LivingEntity entity, ItemStack wallet);

    void onEquip(Level level, LivingEntity entity, ItemStack wallet);
    void onUnequip(Level level, LivingEntity entity, ItemStack wallet);
}