/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy;

import ru.mousecray.mousecore.api.arch.module.MouseModuleContext;
import ru.mousecray.mousecore.api.arch.module.MouseModuleManager;
import ru.mousecray.mouseeconomy.wallet.WalletModule;

public class MEModuleManager extends MouseModuleManager {
    @Override
    protected void createModules(MouseModuleContext ctx) {
        ctx.createModule(new WalletModule());
    }
}