/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.capacity;

import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.ResourceCoinType;

public class ResourceWalletCapacity implements WalletCapacity<ResourceCoinType> {
    private final long woolCapacity;
    private final long woodCapacity;
    private final long coalCapacity;
    private final long stoneCapacity;
    private final long lapisCapacity;
    private final long redstoneCapacity;
    private final long obsidianCapacity;
    private final long netheriteCapacity;

    public ResourceWalletCapacity(
            long woolCapacity, long woodCapacity, long coalCapacity, long stoneCapacity,
            long lapisCapacity, long redstoneCapacity, long obsidianCapacity, long netheriteCapacity
    ) {
        this.woolCapacity = woolCapacity;
        this.woodCapacity = woodCapacity;
        this.coalCapacity = coalCapacity;
        this.stoneCapacity = stoneCapacity;
        this.lapisCapacity = lapisCapacity;
        this.redstoneCapacity = redstoneCapacity;
        this.obsidianCapacity = obsidianCapacity;
        this.netheriteCapacity = netheriteCapacity;
    }

    public static ResourceWalletCapacity createInfinite() {
        return new ResourceWalletCapacity(
                Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE,
                Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE,
                Long.MAX_VALUE, Long.MAX_VALUE
        );
    }

    public static ResourceWalletCapacity createSingle(int singleCapacity) {
        return new ResourceWalletCapacity(
                singleCapacity, singleCapacity, singleCapacity,
                singleCapacity, singleCapacity, singleCapacity,
                singleCapacity, singleCapacity
        );
    }

    public static ResourceWalletCapacity create(
            int woolCapacity, int woodCapacity, int coalCapacity, int stoneCapacity,
            int lapisCapacity, int redstoneCapacity, int obsidianCapacity, int netheriteCapacity
    ) {
        return new ResourceWalletCapacity(
                woolCapacity, woodCapacity, coalCapacity, stoneCapacity,
                lapisCapacity, redstoneCapacity, obsidianCapacity, netheriteCapacity
        );
    }

    @SuppressWarnings("UnnecessaryDefault") @Override
    public long getCapacity(CoinType type) {
        return switch (((ResourceCoinType) type)) {
            case WOOL -> woolCapacity;
            case WOOD -> woodCapacity;
            case COAL -> coalCapacity;
            case STONE -> stoneCapacity;
            case LAPIS -> lapisCapacity;
            case REDSTONE -> redstoneCapacity;
            case OBSIDIAN -> obsidianCapacity;
            case NETHERITE -> netheriteCapacity;
            default -> 0L;
        };
    }

    @Override public Class<ResourceCoinType> getSupportedCoins() { return ResourceCoinType.class; }
    @Override public boolean isInfinite(CoinType type)           { return getCapacity(type) == Long.MAX_VALUE; }
}