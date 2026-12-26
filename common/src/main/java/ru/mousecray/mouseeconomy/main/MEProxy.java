/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main;

import ru.mousecray.mousecore.api.arch.loader.common.*;
import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;
import ru.mousecray.mouseeconomy.main.eventhandler.MEEventLoader;
import ru.mousecray.mouseeconomy.main.reg.*;

public class MEProxy implements MouseProxy {
    @Override public MouseItemLoader createItemLoader()               { return new MEItems(); }
    @Override public MouseCreativeTabLoader createCreativeTabLoader() { return new MECreativeTabs(); }
    @Override public MouseSoundLoader createSoundLoader()             { return new MESounds(); }
    @Override public MouseDamageLoader createDamageLoader()           { return new MEDamages(); }
    @Override public MouseTriggerLoader createTriggerLoader()         { return new METriggers(); }
    @Override public MouseEventLoader createEventLoader()             { return new MEEventLoader(); }
}