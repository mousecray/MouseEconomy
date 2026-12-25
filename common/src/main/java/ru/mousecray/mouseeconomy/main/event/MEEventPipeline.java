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
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class MEEventPipeline {
    private static final MEEventPipeline INSTANCE = new MEEventPipeline();

    private final List<Consumer<CoinDropEvent>> dropListeners = new CopyOnWriteArrayList<>();

    private MEEventPipeline()                { }

    public static MEEventPipeline instance() { return INSTANCE; }

    public void registerCoinDropListener(Consumer<CoinDropEvent> listener) {
        dropListeners.add(listener);
    }

    public CoinDropEvent fireCoinDropEvent(@Nullable Player cause, LivingEntity target, DamageSource causeSource, NonNullList<CoinValue> coins) {
        CoinDropEvent event = new CoinDropEvent(cause, target, causeSource, coins);
        for (Consumer<CoinDropEvent> listener : dropListeners) {
            listener.accept(event);
            if (event.isCanceled()) break;
        }
        return event;
    }
}