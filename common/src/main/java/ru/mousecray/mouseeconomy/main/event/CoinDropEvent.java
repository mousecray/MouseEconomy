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
import ru.mousecray.mousecore.api.arch.event.MouseEvent;
import ru.mousecray.mousecore.api.utils.MouseSide;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;

import javax.annotation.Nullable;

public class CoinDropEvent extends MouseEvent {
    @Nullable private final Player                 player;
    private final           LivingEntity           target;
    private final           DamageSource           causeSource;
    private final           NonNullList<CoinValue> coins;

    public CoinDropEvent(@Nullable Player player, LivingEntity target, DamageSource causeSource, NonNullList<CoinValue> coins) {
        this.player = player;
        this.target = target;
        this.causeSource = causeSource;
        this.coins = coins;
    }

    @Override public boolean isCancelable()  { return true; }

    @Override public MouseSide getSide()     { return MouseSide.SERVER; }
    
    @Nullable public Player getPlayer()      { return player; }
    public LivingEntity getTarget()          { return target; }
    public DamageSource getCauseSource()     { return causeSource; }
    public NonNullList<CoinValue> getCoins() { return coins; }
}