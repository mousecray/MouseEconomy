/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet;

import ru.mousecray.mousecore.api.arch.module.ModuleCondition;
import ru.mousecray.mousecore.api.arch.module.MouseModule;
import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;
import ru.mousecray.mouseeconomy.MouseEconomy;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class WalletModule extends MouseModule {
    public WalletModule()                                             { super("wallet"); }

    @Nullable @Override protected MouseProxy createProxy()            { return new WalletProxy(); }

    @Override protected ModuleCondition createCondition()             { return () -> !MouseEconomy.getInstance().getConfig().SECT_WALLET.isDisabled(); }
    @Override protected void setupPackages(Consumer<String> consumer) { consumer.accept("ru.mousecray.mouseeconomy.wallet"); }
}