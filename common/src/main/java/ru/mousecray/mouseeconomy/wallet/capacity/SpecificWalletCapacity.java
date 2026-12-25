/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.capacity;

import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.SpecificCoinType;

public class SpecificWalletCapacity implements WalletCapacity<SpecificCoinType> {
    private final long mythicCapacity;

    public SpecificWalletCapacity(long mythicCapacity)              { this.mythicCapacity = mythicCapacity; }
    public static SpecificWalletCapacity createInfinite()           { return new SpecificWalletCapacity(Long.MAX_VALUE); }
    public static SpecificWalletCapacity create(int mythicCapacity) { return new SpecificWalletCapacity(mythicCapacity); }

    @SuppressWarnings({ "SwitchStatementWithTooFewBranches", "UnnecessaryDefault" }) @Override
    public long getCapacity(CoinType type) {
        return switch (((SpecificCoinType) type)) {
            case MYTHIC -> mythicCapacity;
            default -> 0L;
        };
    }

    @Override public Class<SpecificCoinType> getSupportedCoins() { return SpecificCoinType.class; }
    @Override public boolean isInfinite(CoinType type)           { return getCapacity(type) == Long.MAX_VALUE; }
}