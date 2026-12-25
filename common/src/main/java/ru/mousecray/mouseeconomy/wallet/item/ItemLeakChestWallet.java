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
import ru.mousecray.mouseeconomy.wallet.capacity.NormalWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.capacity.ResourceWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.capacity.SpecificWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.controller.LeakWalletController;
import ru.mousecray.mouseeconomy.wallet.type.WalletType;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Random;

@ParametersAreNonnullByDefault
public class ItemLeakChestWallet extends ItemWallet {
    public ItemLeakChestWallet(WalletType type, WalletType normalType) {
        super(type, null, normalType,
                NormalWalletCapacity.createInfinite(),
                SpecificWalletCapacity.createInfinite(),
                ResourceWalletCapacity.createInfinite());
    }

    @Override
    public void randomTick(Level level, LivingEntity entity, ItemStack wallet) {
        super.randomTick(level, entity, wallet);
        if (!level.isClientSide()) {
            Random rand = new Random();
            LeakWalletController.fireDrop(level, entity, wallet, rand, this);
        }
    }
}