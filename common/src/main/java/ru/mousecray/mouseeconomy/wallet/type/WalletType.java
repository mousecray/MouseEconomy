/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.type;

import net.minecraft.world.item.Item;

import javax.annotation.Nullable;

public interface WalletType {
    Item getItem();
    int getID();
    default String getTranslationKey() { return getItem().getDescriptionId(); }
    boolean isLeaked();
    boolean canTransformToLeak();

    @Nullable
    static WalletType fromID(int id) {
        DefaultWalletType[] values = DefaultWalletType.values();
        if (id >= 0 && id < values.length) return values[id];
        return null;
    }
}