/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.eventhandler;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import ru.mousecray.mousecore.api.minecraft.nbt.MouseNbt;
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.wallet.controller.MagicWalletController;

@SuppressWarnings("resource")
public class MagicWalletHandler {
    public static boolean onPlayerAttack(Player player, Entity target) {
        if (target.level().isClientSide()) return false;

        if (target instanceof Enemy) {
            boolean isFake = MouseNbt.forMod(MEStaticData.MOUSEECONOMY_MOD_ID).on(target).has(MagicWalletController.KEY_FAKE_MOB);
            if (isFake) {
                target.discard();
                return true;
            }
        }
        return false;
    }

    public static boolean onMobAttack(LivingEntity entity, DamageSource source) {
        if (entity.level().isClientSide()) return false;

        if (entity instanceof Player) {
            Entity attacker = source.getEntity();
            if (attacker instanceof Enemy) {
                boolean isFake = MouseNbt.forMod(MEStaticData.MOUSEECONOMY_MOD_ID).on(attacker).has(MagicWalletController.KEY_FAKE_MOB);
                if (isFake) {
                    attacker.discard();
                    return true;
                }
            }
        }
        return false;
    }
}