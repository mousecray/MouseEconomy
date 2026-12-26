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
import ru.mousecray.mouseeconomy.wallet.eventhandler.WalletClientSlotHandler;
import ru.mousecray.mouseeconomy.wallet.eventhandler.WalletEventLoader;
import ru.mousecray.mouseeconomy.wallet.eventhandler.WalletSlotHandler;
import ru.mousecray.mouseeconomy.wallet.reg.*;

public class WalletProxy implements MouseProxy {
    public WalletProxy() {
        MEEventPipeline.instance().registerInventoryMenuInitListener(WalletSlotHandler::onInventoryMenuInit);

        if (PlatformHelper.getInstance().isClientSide()) WalletClientSlotHandler.init();
    }

    @Override public MouseItemLoader createItemLoader()       { return new WalletItems(); }
    @Override public MouseSoundLoader createSoundLoader()     { return new WalletSounds(); }
    @Override public MouseEffectLoader createEffectLoader()   { return new WalletEffects(); }
    @Override public MousePacketLoader createPacketLoader()   { return new WalletPackets(); }
    @Override public MouseTriggerLoader createTriggerLoader() { return new WalletTriggers(); }
    @Override public MouseEventLoader createEventLoader()     { return new WalletEventLoader(); }
}