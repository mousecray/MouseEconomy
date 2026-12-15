/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;

import java.util.Random;

public interface ICoin {
    void onPickup(Level level, Entity entity, ItemStack stack, Random rand);
    void onDropWhenDeath(Level level, Entity entity, ItemStack stack, Random rand);
    void onToss(Level level, Entity entity, ItemStack stack, Random rand);

    CoinType getCoinType();
    int getCoinID();
}