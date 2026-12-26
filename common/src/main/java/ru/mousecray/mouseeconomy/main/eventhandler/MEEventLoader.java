/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.eventhandler;

import ru.mousecray.mousecore.api.arch.ctx.common.MouseEventContext;
import ru.mousecray.mousecore.api.arch.event.MouseCommonEvents;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingDeathEvent;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingDropsEvent;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerDropsEvent;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerItemPickupEvent;
import ru.mousecray.mousecore.api.arch.event.entity.player.MousePlayerItemTossEvent;
import ru.mousecray.mousecore.api.arch.loader.common.MouseEventLoader;

public final class MEEventLoader implements MouseEventLoader, MouseCommonEvents {
    @Override
    public void create(MouseEventContext ctx) {
        ctx.registerCommonEvents(this);
    }

    @Override
    public void onLivingDeath(MouseLivingDeathEvent event) {
        CoinHandler.onMobDeath(event.getEntity(), event.getSource());
    }

    @Override
    public void onLivingDrops(MouseLivingDropsEvent event) {
        CoinHandler.onEntityDrops(event.getEntity(), event.getDrops());
    }

    @Override
    public void onPlayerDrops(MousePlayerDropsEvent event) {
        CoinHandler.onPlayerDrops(event.getEntity(), event.getDrops());
    }

    @Override
    public void onPlayerItemToss(MousePlayerItemTossEvent event) {
        CoinHandler.onThrowCoin(event.getEntity(), event.getItemEntity());
    }

    @Override
    public void onPlayerItemPickup(MousePlayerItemPickupEvent event) {
        if (CoinHandler.onPickupCoin(event.getEntity(), event.getItemEntity())) event.setCanceled(true);
    }
}