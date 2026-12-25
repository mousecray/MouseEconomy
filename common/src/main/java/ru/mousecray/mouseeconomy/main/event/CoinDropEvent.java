/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.event;

import net.minecraft.core.NonNullList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;

import javax.annotation.Nullable;

public class CoinDropEvent {
    @Nullable private final Player                 player;
    private final           LivingEntity           target;
    private final           DamageSource           causeSource;
    private final           NonNullList<CoinValue> coins;
    private                 boolean                canceled;

    public CoinDropEvent(@Nullable Player player, LivingEntity target, DamageSource causeSource, NonNullList<CoinValue> coins) {
        this.player = player;
        this.target = target;
        this.causeSource = causeSource;
        this.coins = coins;
    }

    @Nullable public Player getPlayer()       { return player; }
    public LivingEntity getTarget()           { return target; }
    public DamageSource getCauseSource()      { return causeSource; }
    public NonNullList<CoinValue> getCoins()  { return coins; }

    public boolean isCanceled()               { return canceled; }
    public void setCanceled(boolean canceled) { this.canceled = canceled; }
}