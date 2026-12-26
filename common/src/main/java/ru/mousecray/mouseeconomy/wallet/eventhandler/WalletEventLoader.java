/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.eventhandler;

import ru.mousecray.mousecore.api.arch.ctx.common.MouseEventContext;
import ru.mousecray.mousecore.api.arch.event.MouseCommonEvents;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingAllowDeathEvent;
import ru.mousecray.mousecore.api.arch.event.entity.living.MouseLivingHurtEvent;
import ru.mousecray.mousecore.api.arch.event.entity.player.*;
import ru.mousecray.mousecore.api.arch.event.level.block.MouseBlockHarvestDropsEvent;
import ru.mousecray.mousecore.api.arch.loader.common.MouseEventLoader;
import ru.mousecray.mousecore.api.utils.MouseSide;
import ru.mousecray.mouseeconomy.main.event.CoinDropEvent;
import ru.mousecray.mouseeconomy.main.event.MEEventListener;
import ru.mousecray.mouseeconomy.main.eventhandler.MEEventLoader;

public final class WalletEventLoader implements MouseEventLoader, MouseCommonEvents, MEEventListener {
    @Override
    public void create(MouseEventContext ctx) {
        ctx.registerCommonEvents(this, order -> {
            order.forEvent(MousePlayerItemPickupEvent.class).beforeListener(MEEventLoader.class);
            order.forEvent(MousePlayerDropsEvent.class).afterListener(MEEventLoader.class);
        });
        ctx.registerCustomEvents(MouseSide.SERVER, MEEventListener.class, () -> this);
    }

    @Override
    public void onPlayerItemPickup(MousePlayerItemPickupEvent event) {
        if (WalletCoinHandler.onPickupCoin(event.getEntity(), event.getItemEntity())) {
            event.setCanceled(true);
        }
    }

    @Override
    public void onPlayerDrops(MousePlayerDropsEvent event) {
        WalletCoinHandler.onPlayerDrops(event.getEntity(), event.getSource(), event.getDrops());
    }

    @Override
    public void onPlayerAttackEntity(MousePlayerAttackEntityEvent event) {
        if (MagicWalletHandler.onPlayerAttack(event.getEntity(), event.getTarget())) {
            event.setCanceled(true);
        }
    }

    @Override
    public void onLivingHurt(MouseLivingHurtEvent event) {
        if (MagicWalletHandler.onMobAttack(event.getEntity(), event.getSource())) {
            event.setCanceled(true);
        }
    }

    @Override
    public void onPlayerItemCrafted(MousePlayerItemCraftedEvent event) {
        PotionEffectHandler.onPlayerCrafting(event.getEntity(), event.getCrafting());
    }

    @Override
    public void onPlayerItemFished(MousePlayerItemFishedEvent event) {
        if (!event.isCanceled()) {
            PotionEffectHandler.onPlayerFishing(event.getEntity(), event.getDrops());
        }
    }

    @Override
    public void onBlockHarvestDrops(MouseBlockHarvestDropsEvent event) {
        PotionEffectHandler.onPlayerHarvestFarm(event.getPlayer(), event.getState(), event.getDrops());
    }

    @Override
    public void onLivingAllowDeath(MouseLivingAllowDeathEvent event) {
        if (PotionEffectHandler.onPlayerDeath(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @Override
    public void onPlayerTick(MousePlayerTickEvent event) {
        if (event.getPhase() == MousePlayerTickEvent.Phase.END) {
            WalletSlotHandler.onPlayerTick(event.getEntity());
        }
    }

    @Override
    public void onCoinDrop(CoinDropEvent event) {
        PotionEffectHandler.onDropCoin(event);
    }
}