/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy;

import ru.mousecray.mousecore.api.arch.MousecoreMod;
import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;
import ru.mousecray.mouseeconomy.main.MEProxy;

import javax.annotation.Nullable;

public class MouseEconomy extends MousecoreMod<MEConfig> {
    private static MouseEconomy instance;

    protected MouseEconomy() {
        super(MEStaticData.MOUSEECONOMY_MOD_ID);
        instance = this;
    }

    @Nullable @Override protected MEModuleManager createModuleManager() { return new MEModuleManager(); }
    @Override protected MouseProxy createProxy()                        { return new MEProxy(); }
    @Override protected MEConfig createConfig()                         { return new MEConfig(); }

    public static MouseEconomy getInstance()                            { return instance; }
}
