/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.reg;

import net.minecraft.world.item.Item;
import ru.mousecray.mousecore.api.arch.loader.common.MouseItemLoader;
import ru.mousecray.mouseeconomy.wallet.capacity.NormalWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.capacity.ResourceWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.capacity.SpecificWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.item.*;
import ru.mousecray.mouseeconomy.wallet.type.DefaultWalletType;

public class WalletItems implements MouseItemLoader {
    public static final Item SMALL_WALLET   = new ItemNormalWallet(
            DefaultWalletType.SMALL,
            DefaultWalletType.LEAK_SMALL,
            NormalWalletCapacity.create(4_096L),
            ResourceWalletCapacity.create(
                    25, 25, 25,
                    25, 0, 0,
                    0, 0
            ),
            SpecificWalletCapacity.create(1)
    );
    public static final Item LEATHER_WALLET = new ItemNormalWallet(
            DefaultWalletType.LEATHER,
            DefaultWalletType.LEAK_LEATHER,
            NormalWalletCapacity.create(40_960L),
            ResourceWalletCapacity.createSingle(50),
            SpecificWalletCapacity.create(5)
    );
    public static final Item FAT_WALLET     = new ItemNormalWallet(
            DefaultWalletType.FAT,
            DefaultWalletType.LEAK_FAT,
            NormalWalletCapacity.create(2_621_440L),
            ResourceWalletCapacity.createSingle(100),
            SpecificWalletCapacity.create(20)
    );
    public static final Item BIG_WALLET     = new ItemNormalWallet(
            DefaultWalletType.BIG,
            DefaultWalletType.LEAK_BIG,
            NormalWalletCapacity.create(167_772_160L),
            ResourceWalletCapacity.createSingle(250),
            SpecificWalletCapacity.create(50)
    );
    public static final Item HUGE_WALLET    = new ItemNormalWallet(
            DefaultWalletType.HUGE,
            DefaultWalletType.LEAK_HUGE,
            NormalWalletCapacity.create(10_737_418_240L),
            ResourceWalletCapacity.createSingle(500),
            SpecificWalletCapacity.create(100)
    );

    public static final Item MAGIC_WALLET  = new ItemMagicWallet(
            DefaultWalletType.MAGIC,
            DefaultWalletType.LEAK_MAGIC,
            NormalWalletCapacity.create(2_621_440L),
            ResourceWalletCapacity.create(
                    100, 100, 100,
                    100, 10000,
                    10000, 10000,
                    10000
            ),
            SpecificWalletCapacity.create(20)
    );
    public static final Item CHEST_WALLET  = new ItemChestWallet(
            DefaultWalletType.CHEST,
            DefaultWalletType.LEAK_CHEST
    );
    public static final Item FOREST_WALLET = new ItemForestWallet(
            DefaultWalletType.FOREST,
            DefaultWalletType.LEAK_FOREST,
            NormalWalletCapacity.create(2_621_440L),
            ResourceWalletCapacity.create(
                    10000, 10000,
                    10000, 10000,
                    100, 100,
                    100, 100
            ),
            SpecificWalletCapacity.create(20)
    );

    public static final Item LEAK_SMALL_WALLET   = new ItemLeakNormalWallet(
            DefaultWalletType.LEAK_SMALL,
            DefaultWalletType.SMALL,
            NormalWalletCapacity.create(4_096L),
            ResourceWalletCapacity.create(
                    25, 25, 25,
                    25, 0, 0,
                    0, 0
            ),
            SpecificWalletCapacity.create(1)
    );
    public static final Item LEAK_LEATHER_WALLET = new ItemLeakNormalWallet(
            DefaultWalletType.LEAK_LEATHER,
            DefaultWalletType.LEATHER,
            NormalWalletCapacity.create(40_960L),
            ResourceWalletCapacity.createSingle(50),
            SpecificWalletCapacity.create(5)
    );
    public static final Item LEAK_FAT_WALLET     = new ItemLeakNormalWallet(
            DefaultWalletType.LEAK_FAT,
            DefaultWalletType.FAT,
            NormalWalletCapacity.create(2_621_440L),
            ResourceWalletCapacity.createSingle(100),
            SpecificWalletCapacity.create(20)
    );
    public static final Item LEAK_BIG_WALLET     = new ItemLeakNormalWallet(
            DefaultWalletType.LEAK_BIG,
            DefaultWalletType.BIG,
            NormalWalletCapacity.create(167_772_160L),
            ResourceWalletCapacity.createSingle(250),
            SpecificWalletCapacity.create(50)
    );
    public static final Item LEAK_HUGE_WALLET    = new ItemLeakNormalWallet(
            DefaultWalletType.LEAK_HUGE,
            DefaultWalletType.HUGE,
            NormalWalletCapacity.create(10_737_418_240L),
            ResourceWalletCapacity.createSingle(500),
            SpecificWalletCapacity.create(100)
    );

    public static final Item LEAK_MAGIC_WALLET  = new ItemLeakMagicWallet(
            DefaultWalletType.LEAK_MAGIC,
            DefaultWalletType.MAGIC,
            NormalWalletCapacity.create(2_621_440L),
            ResourceWalletCapacity.create(
                    100, 100, 100,
                    100, 10000,
                    10000, 10000,
                    10000
            ),
            SpecificWalletCapacity.create(20)
    );
    public static final Item LEAK_CHEST_WALLET  = new ItemLeakChestWallet(
            DefaultWalletType.LEAK_CHEST,
            DefaultWalletType.CHEST
    );
    public static final Item LEAK_FOREST_WALLET = new ItemLeakForestWallet(
            DefaultWalletType.LEAK_FOREST,
            DefaultWalletType.FOREST,
            NormalWalletCapacity.create(2_621_440L),
            ResourceWalletCapacity.create(
                    10000, 10000,
                    10000, 10000,
                    100, 100,
                    100, 100
            ),
            SpecificWalletCapacity.create(20)
    );

    public static final Item EPIC_WALLET      = new ItemEpicWallet(
            DefaultWalletType.EPIC,
            NormalWalletCapacity.create(687_194_767_360L),
            ResourceWalletCapacity.createSingle(500),
            SpecificWalletCapacity.create(500)
    );
    public static final Item LEGENDARY_WALLET = new ItemLegendaryWallet(
            DefaultWalletType.LEGENDARY,
            NormalWalletCapacity.create(6_871_947_673_600L),
            ResourceWalletCapacity.createSingle(1000),
            SpecificWalletCapacity.create(1000)
    );

    public static final Item INFINITY_WALLET = new ItemInfinityWallet(
            DefaultWalletType.INFINITY
    );
}