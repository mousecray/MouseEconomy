/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.reg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import ru.mousecray.mousecore.api.arch.loader.common.MouseSoundLoader;
import ru.mousecray.mouseeconomy.MEStaticData;

public final class WalletSounds implements MouseSoundLoader {
    public static final SoundEvent WALLET_SHUFFLE_HOTBAR = SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath(MEStaticData.MOUSEECONOMY_MOD_ID, "wallet_shuffle_hotbar")
    );
    public static final SoundEvent WALLET_EFFECT_USE     = SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath(MEStaticData.MOUSEECONOMY_MOD_ID, "wallet_effect_use")
    );
}