/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy;

import ru.mousecray.mousecore.api.DisplayName;
import ru.mousecray.mousecore.api.anno.FieldsAreNonnullByDefault;
import ru.mousecray.mousecore.api.arch.MousecoreConfig;
import ru.mousecray.mousecore.api.config.MouseConfig;
import ru.mousecray.mousecore.api.config.sect.ConfigSect;
import ru.mousecray.mousecore.api.config.utils.ConfigLang;
import ru.mousecray.mousecore.api.log.MouseLogger;

@FieldsAreNonnullByDefault
public class MEConfig extends MousecoreConfig {
    public final ConfigSect SECT_WALLET;

    public MEConfig() {
        super(1, MEStaticData.MOUSEECONOMY_MOD_ID);

        SECT_WALLET = getInternal().getSection(new DisplayName(Const.SECT_WALLETS_NAME, "Wallets"));
    }

    @Override
    protected MouseConfig setupStructure(String modId, String folderName, MouseLogger logger) {
        return MouseConfig
                //@formatter:off
        .create(modId, Const.FILE_GENERAL_NAME, folderName, logger)
            .setAutoDisable()
            .setSchemaVersion(getConfigVersion())

            .createDictionary()
                .setDefaults()
            .buildDictionary()

            /* SECTIONS */
            .createSection(null, Const.SECT_WALLETS_NAME, "Wallets")
                .setDisplayName(ConfigLang.RU_RU, "Кошельки")
                .setComment("Setting of coin wallets.")
                .setComment(ConfigLang.RU_RU, "Настройка кошельков для монет.")
                .createDisabler()
                .buildDisabler()
            .buildSection()

            /* PARAMETERS */

        .buildConfig();
        //@formatter:on
    }

    private static class Const {
        static final String FILE_GENERAL_NAME = "general";

        static final String SECT_WALLETS_NAME = "modules";

        static final String SECT_MODULES = SECT_WALLETS_NAME;
    }
}