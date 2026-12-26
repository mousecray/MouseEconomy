/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet;

import ru.mousecray.mousecore.api.arch.loader.common.*;
import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mouseeconomy.main.event.MEEventPipeline;
import ru.mousecray.mouseeconomy.wallet.eventhandler.*;
import ru.mousecray.mouseeconomy.wallet.reg.*;

public class WalletProxy implements MouseProxy {
    public WalletProxy() {
        MEEventPipeline pipeline = MEEventPipeline.instance();
        pipeline.registerCoinDropListener(PotionEffectHandler::onDropCoin);
        pipeline.registerCoinPickupListener(WalletCoinHandler::onPickupCoin);
        pipeline.registerPlayerCoinDropListener(WalletCoinHandler::onPlayerDrops);
        pipeline.registerInventoryMenuInitListener(WalletSlotHandler::onInventoryMenuInit);
        pipeline.registerPlayerAttackListener(MagicWalletHandler::onPlayerAttack);
        pipeline.registerMobAttackListener(MagicWalletHandler::onMobAttack);
        pipeline.registerPlayerCraftingListener(PotionEffectHandler::onPlayerCrafting);
        pipeline.registerPlayerFishingListener(PotionEffectHandler::onPlayerFishing);
        pipeline.registerPlayerHarvestFarmListener(PotionEffectHandler::onPlayerHarvestFarm);
        pipeline.registerPlayerDeathListener(PotionEffectHandler::onPlayerDeath);
        pipeline.registerPlayerTickListener(WalletSlotHandler::onPlayerTick);

        if (PlatformHelper.getInstance().isClientSide()) WalletClientSlotHandler.init();
    }

    @Override public MouseItemLoader createItemLoader()       { return new WalletItems(); }
    @Override public MouseSoundLoader createSoundLoader()     { return new WalletSounds(); }
    @Override public MouseEffectLoader createEffectLoader()   { return new WalletEffects(); }
    @Override public MousePacketLoader createPacketLoader()   { return new WalletPackets(); }
    @Override public MouseTriggerLoader createTriggerLoader() { return new WalletTriggers(); }
}