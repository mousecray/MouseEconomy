/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.reg;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import ru.mousecray.mousecore.api.arch.loader.common.MouseDamageLoader;
import ru.mousecray.mousecore.api.arch.utils.MouseDamageSources;
import ru.mousecray.mouseeconomy.MEStaticData;

public final class MEDamages implements MouseDamageLoader {
    public static final DamageType ON_DROPPED_COIN = new DamageType(
            MEStaticData.MOUSEECONOMY_MOD_ID + ".on_dropped_coin",
            DamageScaling.NEVER,
            0.0F
    );

    public static final ResourceKey<DamageType> ON_DROPPED_COIN_KEY = MouseDamageSources.key(
            MEStaticData.MOUSEECONOMY_MOD_ID,
            "on_dropped_coin"
    );
}