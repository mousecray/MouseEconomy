/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.reg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import ru.mousecray.mousecore.api.arch.loader.common.MouseSoundLoader;
import ru.mousecray.mouseeconomy.MEStaticData;

public final class MESounds implements MouseSoundLoader {
    public static final SoundEvent COIN_DROP   = SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath(MEStaticData.MOUSEECONOMY_MOD_ID, "coin_drop")
    );
    public static final SoundEvent COIN_PICKUP = SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath(MEStaticData.MOUSEECONOMY_MOD_ID, "coin_pickup")
    );
    public static final SoundEvent TRADE       = SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath(MEStaticData.MOUSEECONOMY_MOD_ID, "trade")
    );
}