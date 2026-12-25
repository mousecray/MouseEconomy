/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.type;

import net.minecraft.world.item.Item;
import ru.mousecray.mouseeconomy.wallet.reg.WalletItems;

import java.util.function.Supplier;

public enum DefaultWalletType implements WalletType {
    SMALL(() -> WalletItems.SMALL_WALLET, false, true),
    LEATHER(() -> WalletItems.LEATHER_WALLET, false, true),
    FAT(() -> WalletItems.FAT_WALLET, false, true),
    BIG(() -> WalletItems.BIG_WALLET, false, true),
    HUGE(() -> WalletItems.HUGE_WALLET, false, true),

    MAGIC(() -> WalletItems.MAGIC_WALLET, false, true),
    CHEST(() -> WalletItems.CHEST_WALLET, false, true),
    FOREST(() -> WalletItems.FOREST_WALLET, false, true),

    LEAK_SMALL(() -> WalletItems.LEAK_SMALL_WALLET, true, false),
    LEAK_LEATHER(() -> WalletItems.LEAK_LEATHER_WALLET, true, false),
    LEAK_FAT(() -> WalletItems.LEAK_FAT_WALLET, true, false),
    LEAK_BIG(() -> WalletItems.LEAK_BIG_WALLET, true, false),
    LEAK_HUGE(() -> WalletItems.LEAK_HUGE_WALLET, true, false),
    LEAK_MAGIC(() -> WalletItems.LEAK_MAGIC_WALLET, true, false),
    LEAK_CHEST(() -> WalletItems.LEAK_CHEST_WALLET, true, false),
    LEAK_FOREST(() -> WalletItems.LEAK_FOREST_WALLET, true, false),

    EPIC(() -> WalletItems.EPIC_WALLET),
    LEGENDARY(() -> WalletItems.LEGENDARY_WALLET),

    INFINITY(() -> WalletItems.INFINITY_WALLET);

    private final Supplier<Item> item;
    private final boolean        leaked;
    private final boolean        canTransformToLeak;

    DefaultWalletType(Supplier<Item> item, boolean leaked, boolean canTransformToLeak) {
        this.item = item;
        this.leaked = leaked;
        this.canTransformToLeak = canTransformToLeak;
    }

    DefaultWalletType(Supplier<Item> item) {
        this(item, false, false);
    }

    @Override public Item getItem()               { return item.get(); }
    @Override public int getID()                  { return ordinal(); }
    @Override public boolean isLeaked()           { return leaked; }
    @Override public boolean canTransformToLeak() { return canTransformToLeak; }
}