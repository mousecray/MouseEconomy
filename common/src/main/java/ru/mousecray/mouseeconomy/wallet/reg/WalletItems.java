/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.reg;

import net.minecraft.world.item.Item;
import ru.mousecray.mousecore.api.arch.loader.common.MouseItemLoader;
import ru.mousecray.mouseeconomy.main.economy.CoinHelper;
import ru.mousecray.mouseeconomy.main.economy.coin.NormalCoinType;
import ru.mousecray.mouseeconomy.wallet.capacity.NormalWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.capacity.ResourceWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.capacity.SpecificWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.item.*;
import ru.mousecray.mouseeconomy.wallet.type.DefaultWalletType;

public class WalletItems implements MouseItemLoader {
    public static final Item SMALL_WALLET   = new ItemNormalWallet(
            DefaultWalletType.SMALL, DefaultWalletType.LEAK_SMALL,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.GOLD, 1)),
            SpecificWalletCapacity.create(1),
            ResourceWalletCapacity.createSingle(64)
    );
    public static final Item LEATHER_WALLET = new ItemNormalWallet(
            DefaultWalletType.LEATHER, DefaultWalletType.LEAK_LEATHER,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.GOLD, 10)),
            SpecificWalletCapacity.create(5),
            ResourceWalletCapacity.createSingle(128)
    );
    public static final Item FAT_WALLET     = new ItemNormalWallet(
            DefaultWalletType.FAT, DefaultWalletType.LEAK_FAT,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.GOLD, 50)),
            SpecificWalletCapacity.create(10),
            ResourceWalletCapacity.createSingle(256)
    );
    public static final Item BIG_WALLET     = new ItemNormalWallet(
            DefaultWalletType.BIG, DefaultWalletType.LEAK_BIG,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.DIAMOND, 10)),
            SpecificWalletCapacity.create(20),
            ResourceWalletCapacity.createSingle(512)
    );
    public static final Item HUGE_WALLET    = new ItemNormalWallet(
            DefaultWalletType.HUGE, DefaultWalletType.LEAK_HUGE,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.EMERALD, 10)),
            SpecificWalletCapacity.create(50),
            ResourceWalletCapacity.createSingle(1024)
    );

    public static final Item MAGIC_WALLET  = new ItemMagicWallet(
            DefaultWalletType.MAGIC, DefaultWalletType.LEAK_MAGIC,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.EMERALD, 25)),
            SpecificWalletCapacity.create(100),
            ResourceWalletCapacity.createSingle(2048)
    );
    public static final Item CHEST_WALLET  = new ItemChestWallet(
            DefaultWalletType.CHEST, DefaultWalletType.LEAK_CHEST
    );
    public static final Item FOREST_WALLET = new ItemForestWallet(
            DefaultWalletType.FOREST, DefaultWalletType.LEAK_FOREST,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.EMERALD, 25)),
            SpecificWalletCapacity.create(100),
            ResourceWalletCapacity.createSingle(2048)
    );

    public static final Item LEAK_SMALL_WALLET   = new ItemLeakNormalWallet(
            DefaultWalletType.LEAK_SMALL, DefaultWalletType.SMALL,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.GOLD, 1)),
            SpecificWalletCapacity.create(1),
            ResourceWalletCapacity.createSingle(64)
    );
    public static final Item LEAK_LEATHER_WALLET = new ItemLeakNormalWallet(
            DefaultWalletType.LEAK_LEATHER, DefaultWalletType.LEATHER,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.GOLD, 10)),
            SpecificWalletCapacity.create(5),
            ResourceWalletCapacity.createSingle(128)
    );
    public static final Item LEAK_FAT_WALLET     = new ItemLeakNormalWallet(
            DefaultWalletType.LEAK_FAT, DefaultWalletType.FAT,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.GOLD, 50)),
            SpecificWalletCapacity.create(10),
            ResourceWalletCapacity.createSingle(256)
    );
    public static final Item LEAK_BIG_WALLET     = new ItemLeakNormalWallet(
            DefaultWalletType.LEAK_BIG, DefaultWalletType.BIG,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.DIAMOND, 10)),
            SpecificWalletCapacity.create(20),
            ResourceWalletCapacity.createSingle(512)
    );
    public static final Item LEAK_HUGE_WALLET    = new ItemLeakNormalWallet(
            DefaultWalletType.LEAK_HUGE, DefaultWalletType.HUGE,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.EMERALD, 10)),
            SpecificWalletCapacity.create(50),
            ResourceWalletCapacity.createSingle(1024)
    );
    public static final Item LEAK_MAGIC_WALLET   = new ItemLeakMagicWallet(
            DefaultWalletType.LEAK_MAGIC, DefaultWalletType.MAGIC,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.EMERALD, 25)),
            SpecificWalletCapacity.create(100),
            ResourceWalletCapacity.createSingle(2048)
    );
    public static final Item LEAK_CHEST_WALLET   = new ItemLeakChestWallet(
            DefaultWalletType.LEAK_CHEST, DefaultWalletType.CHEST
    );
    public static final Item LEAK_FOREST_WALLET  = new ItemLeakForestWallet(
            DefaultWalletType.LEAK_FOREST, DefaultWalletType.FOREST,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.EMERALD, 25)),
            SpecificWalletCapacity.create(100),
            ResourceWalletCapacity.createSingle(2048)
    );

    public static final Item EPIC_WALLET      = new ItemEpicWallet(
            DefaultWalletType.EPIC,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.RUBY, 50)),
            SpecificWalletCapacity.create(500),
            ResourceWalletCapacity.createSingle(4096)
    );
    public static final Item LEGENDARY_WALLET = new ItemLegendaryWallet(
            DefaultWalletType.LEGENDARY,
            NormalWalletCapacity.create(CoinHelper.fromTypeToBronze(NormalCoinType.AMETHYST, 50)),
            SpecificWalletCapacity.create(1000),
            ResourceWalletCapacity.createSingle(8192)
    );

    public static final Item INFINITY_WALLET = new ItemInfinityWallet(
            DefaultWalletType.INFINITY
    );
}