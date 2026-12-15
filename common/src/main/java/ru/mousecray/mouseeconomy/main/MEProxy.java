/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main;

import ru.mousecray.mousecore.api.arch.loader.common.MouseCreativeTabLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseItemLoader;
import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;
import ru.mousecray.mouseeconomy.main.reg.MECreativeTabs;
import ru.mousecray.mouseeconomy.main.reg.MEItems;

public class MEProxy implements MouseProxy {
    @Override public MouseItemLoader createItemLoader()               { return new MEItems(); }
    @Override public MouseCreativeTabLoader createCreativeTabLoader() { return new MECreativeTabs(); }
}