/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.eventhandler;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import ru.mousecray.mouseeconomy.wallet.inventory.WalletInventory;
import ru.mousecray.mouseeconomy.wallet.inventory.WalletSlot;
import ru.mousecray.mouseeconomy.wallet.item.IWallet;

import java.util.function.Consumer;

@SuppressWarnings("resource")
public final class WalletSlotHandler {
    private WalletSlotHandler() { }

    public static void onInventoryMenuInit(InventoryMenu menu, Player owner, Consumer<Slot> slotAdder) {
        slotAdder.accept(new WalletSlot(WalletInventory.get(owner), 0, 152, 62));
        menu.broadcastChanges();
    }

    public static void onPlayerTick(Player player) {
        if (player.level().isClientSide()) return;
        if (player.tickCount % 20 != 0) return;

        ItemStack walletStack = WalletInventory.getEquippedWallet(player);
        if (!walletStack.isEmpty() && walletStack.getItem() instanceof IWallet wallet) {
            wallet.randomTick(player.level(), player, walletStack);
        }
    }
}