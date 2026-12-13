/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy;

import ru.mousecray.mousecore.api.arch.MousecoreMod;
import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;

public class MouseEconomy extends MousecoreMod<MouseEconomyConfig> {
    protected MouseEconomy()                              { super(MEStaticData.MOUSEECONOMY_MOD_ID); }

    @Override protected MouseProxy createProxy()          { return new MouseEconomyProxy(); }
    @Override protected MouseEconomyConfig createConfig() { return new MouseEconomyConfig(getLogger()); }
}
