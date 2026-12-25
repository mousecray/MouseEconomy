/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.reg;

import net.minecraft.world.effect.MobEffect;
import ru.mousecray.mousecore.api.arch.loader.common.MouseEffectLoader;
import ru.mousecray.mouseeconomy.wallet.effect.MEMagicEffect;

public final class WalletEffects implements MouseEffectLoader {
    public static final MobEffect DOUBLE_CRAFT        = new MEMagicEffect(0xCFB53B);
    public static final MobEffect DOUBLE_MYTHIC       = new MEMagicEffect(0xB300B3);
    public static final MobEffect DOUBLE_FISHING      = new MEMagicEffect(0x0000C2);
    public static final MobEffect DOUBLE_FARM_HARVEST = new MEMagicEffect(0x2BB52B);
    public static final MobEffect IMMORTALITY         = new MEMagicEffect(0x434A52);
}