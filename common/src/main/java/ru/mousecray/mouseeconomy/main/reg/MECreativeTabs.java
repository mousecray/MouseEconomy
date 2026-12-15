/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.reg;

import net.minecraft.world.item.CreativeModeTab;
import ru.mousecray.mousecore.api.arch.loader.common.MouseCreativeTabLoader;
import ru.mousecray.mouseeconomy.main.tab.MECreativeTab;

public class MECreativeTabs implements MouseCreativeTabLoader {
    public static final CreativeModeTab ME_MAIN_TAB = new MECreativeTab();
}