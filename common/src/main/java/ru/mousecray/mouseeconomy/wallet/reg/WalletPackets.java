/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.reg;

import net.minecraft.world.item.ItemStack;
import ru.mousecray.mousecore.api.arch.loader.common.MousePacketLoader;
import ru.mousecray.mousecore.api.arch.net.MousePacketType;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;
import ru.mousecray.mouseeconomy.wallet.inventory.WalletInventory;
import ru.mousecray.mouseeconomy.wallet.item.IWallet;
import ru.mousecray.mouseeconomy.wallet.net.WalletSyncPacket;

public final class WalletPackets implements MousePacketLoader {
    public static final MousePacketType.Server<WalletSyncPacket> WALLET_SYNC = MousePacketType.server(
            WalletSyncPacket.class,
            (buf, packet) -> buf.writeItem(packet.stack()),
            buf -> new WalletSyncPacket(buf.readItem()),
            (packet, sender) -> {
                if (sender == null || !sender.isCreative()) return;
                ItemStack stack = packet.stack();
                if (!stack.isEmpty() && !(stack.getItem() instanceof IWallet)) return;

                WalletInventory.get(sender).setItem(0, stack);
                MouseAnchors.flush(sender);
                sender.inventoryMenu.broadcastChanges();
            }
    );
}