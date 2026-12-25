/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet;

import ru.mousecray.mousecore.api.arch.loader.common.MouseEffectLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseItemLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MousePacketLoader;
import ru.mousecray.mousecore.api.arch.loader.common.MouseSoundLoader;
import ru.mousecray.mousecore.api.arch.proxy.MouseProxy;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mouseeconomy.main.event.MEEventPipeline;
import ru.mousecray.mouseeconomy.wallet.eventhandler.PotionEffectHandler;
import ru.mousecray.mouseeconomy.wallet.eventhandler.WalletClientSlotHandler;
import ru.mousecray.mouseeconomy.wallet.eventhandler.WalletCoinHandler;
import ru.mousecray.mouseeconomy.wallet.eventhandler.WalletSlotHandler;
import ru.mousecray.mouseeconomy.wallet.reg.WalletEffects;
import ru.mousecray.mouseeconomy.wallet.reg.WalletItems;
import ru.mousecray.mouseeconomy.wallet.reg.WalletPackets;
import ru.mousecray.mouseeconomy.wallet.reg.WalletSounds;

public class WalletProxy implements MouseProxy {
    public WalletProxy() {
        MEEventPipeline pipeline = MEEventPipeline.instance();
        pipeline.registerCoinDropListener(PotionEffectHandler::onDropCoin);
        pipeline.registerCoinPickupListener(WalletCoinHandler::onPickupCoin);
        pipeline.registerPlayerCoinDropListener(WalletCoinHandler::onPlayerDrops);
        pipeline.registerInventoryMenuInitListener(WalletSlotHandler::onInventoryMenuInit);

        if (PlatformHelper.getInstance().isClientSide()) WalletClientSlotHandler.init();
    }
    @Override public MouseItemLoader createItemLoader()     { return new WalletItems(); }
    @Override public MouseSoundLoader createSoundLoader()   { return new WalletSounds(); }
    @Override public MouseEffectLoader createEffectLoader() { return new WalletEffects(); }
    @Override public MousePacketLoader createPacketLoader() { return new WalletPackets(); }
}