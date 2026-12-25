/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.item;

import ru.mousecray.mouseeconomy.wallet.capacity.WalletCapacity;
import ru.mousecray.mouseeconomy.wallet.type.WalletType;

public class ItemNormalWallet extends ItemWallet {
    public ItemNormalWallet(WalletType type, WalletType leakType, WalletCapacity<?>... capacities) {
        super(type, leakType, null, capacities);
    }
}