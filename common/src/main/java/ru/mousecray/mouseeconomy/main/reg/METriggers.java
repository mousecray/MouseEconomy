/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.reg;

import ru.mousecray.mousecore.api.arch.loader.common.MouseTriggerLoader;
import ru.mousecray.mouseeconomy.main.advancement.trigger.TriggerGetCoin;

public final class METriggers implements MouseTriggerLoader {
    public static final TriggerGetCoin GET_COIN = new TriggerGetCoin();
}