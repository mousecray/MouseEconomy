/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.item;

import ru.mousecray.mouseeconomy.wallet.capacity.NormalWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.capacity.ResourceWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.capacity.SpecificWalletCapacity;
import ru.mousecray.mouseeconomy.wallet.type.WalletType;

public class ItemInfinityWallet extends ItemWallet {
    public ItemInfinityWallet(WalletType type) {
        super(type, null, null,
                NormalWalletCapacity.createInfinite(),
                SpecificWalletCapacity.createInfinite(),
                ResourceWalletCapacity.createInfinite());
    }
}