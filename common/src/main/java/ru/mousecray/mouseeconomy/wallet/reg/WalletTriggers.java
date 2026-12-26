/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.reg;

import ru.mousecray.mousecore.api.arch.loader.common.MouseTriggerLoader;
import ru.mousecray.mouseeconomy.wallet.advancement.trigger.TriggerFullWallet;

public final class WalletTriggers implements MouseTriggerLoader {
    public static final TriggerFullWallet FULL_WALLET = new TriggerFullWallet();
}