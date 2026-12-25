/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.effect;

import net.minecraft.world.effect.MobEffectCategory;
import ru.mousecray.mousecore.api.arch.content.MouseMobEffect;

public class MEMagicEffect extends MouseMobEffect {
    public MEMagicEffect(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }
}