/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy;

import ru.mousecray.mousecore.api.arch.MousecoreConfig;
import ru.mousecray.mousecore.api.config.MouseConfig;
import ru.mousecray.mousecore.api.log.MouseLogger;

public class MouseEconomyConfig extends MousecoreConfig {
    public MouseEconomyConfig(MouseLogger logger) {
        super(1, MEStaticData.MOUSEECONOMY_MOD_ID, MEStaticData.MOUSEECONOMY_MOD_ID, logger);
    }

    @Override
    protected MouseConfig setupStructure(String modId, String folderName, MouseLogger logger) {
        return MouseConfig.create(modId, "general", folderName, logger).buildConfig();
    }
}