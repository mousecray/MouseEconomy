/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.eventhandler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.main.event.CreativeSlotAccessor;
import ru.mousecray.mouseeconomy.main.event.MEClientEventPipeline;
import ru.mousecray.mouseeconomy.mixin.SlotAccessor;
import ru.mousecray.mouseeconomy.wallet.inventory.WalletSlot;
import ru.mousecray.mouseeconomy.wallet.net.WalletSyncPacket;
import ru.mousecray.mouseeconomy.wallet.reg.WalletPackets;

import javax.annotation.Nullable;

public final class WalletClientSlotHandler {
    private static final ResourceLocation BG_TEXTURE    = ResourceLocation.fromNamespaceAndPath(
            MEStaticData.MOUSEECONOMY_MOD_ID,
            "textures/gui/container/slot/wallet_slot_background.png"
    );
    private static final ResourceLocation EMPTY_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            MEStaticData.MOUSEECONOMY_MOD_ID,
            "textures/gui/container/slot/wallet_slot_empty.png"
    );

    private WalletClientSlotHandler() { }

    public static void init() {
        MEClientEventPipeline pipeline = MEClientEventPipeline.instance();
        pipeline.registerInventoryBgRenderListener(WalletClientSlotHandler::onInventoryBgRender);
        pipeline.registerCreativeTabSelectListener(WalletClientSlotHandler::onCreativeTabSelect);
        pipeline.registerCreativeSlotClickListener(WalletClientSlotHandler::onCreativeSlotClick);
        pipeline.registerCreativeBgRenderListener(WalletClientSlotHandler::onCreativeBgRender);
    }

    private static void onInventoryBgRender(InventoryScreen screen, GuiGraphics guiGraphics, int leftPos, int topPos, InventoryMenu menu) {
        for (Slot slot : menu.slots) {
            if (slot instanceof WalletSlot) {
                renderWalletSlot(guiGraphics, slot, leftPos, topPos);
                break;
            }
        }
    }

    private static void onCreativeTabSelect(CreativeModeInventoryScreen screen, CreativeModeTab tab, CreativeModeInventoryScreen.ItemPickerMenu menu) {
        if (tab == null || tab.getType() != CreativeModeTab.Type.INVENTORY) return;
        for (Slot slot : menu.slots) {
            if (slot instanceof CreativeSlotAccessor accessor && accessor.mouseeconomy$getTargetSlot() instanceof WalletSlot) {
                SlotAccessor posAcc = (SlotAccessor) slot;
                posAcc.mouseeconomy$setX(173);
                posAcc.mouseeconomy$setY(90);
            }
        }
    }

    private static boolean onCreativeSlotClick(
            CreativeModeInventoryScreen screen,
            @Nullable Slot slot,
            int slotId,
            int mouseButton,
            ClickType type
    ) {
        if (!(slot instanceof CreativeSlotAccessor accessor)) return false;
        if (!(accessor.mouseeconomy$getTargetSlot() instanceof WalletSlot targetSlot)) return false;

        Minecraft   mc     = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null) return false;

        CreativeModeInventoryScreen.ItemPickerMenu pickerMenu       = screen.getMenu();
        ItemStack                                  cursorStack      = pickerMenu.getCarried();
        ItemStack                                  stack            = slot.getItem();
        int                                        serverSlotNumber = targetSlot.index;
        ItemStack                                  newStack         = stack;
        boolean                                    changed          = false;

        if (type == ClickType.PICKUP) {
            if (cursorStack.isEmpty() && !stack.isEmpty()) {
                newStack = ItemStack.EMPTY;
                pickerMenu.setCarried(stack.copy());
                slot.set(newStack);
                mc.gameMode.handleCreativeModeItemAdd(pickerMenu.getCarried(), serverSlotNumber);
                changed = true;
            } else if (!cursorStack.isEmpty() && slot.mayPlace(cursorStack)) {
                newStack = cursorStack.copy();
                pickerMenu.setCarried(stack.copy());
                slot.set(newStack);
                mc.gameMode.handleCreativeModeItemAdd(newStack, serverSlotNumber);
                changed = true;
            }
        } else if (type == ClickType.QUICK_MOVE && !stack.isEmpty()) {
            newStack = ItemStack.EMPTY;
            mc.gameMode.handleCreativeModeItemAdd(newStack, serverSlotNumber);
            player.getInventory().add(stack.copy());
            slot.set(newStack);
            changed = true;
        } else if (type == ClickType.THROW && slot.hasItem()) {
            newStack = ItemStack.EMPTY;
            ItemStack thrown = stack.copy();
            thrown.setCount(mouseButton == 0 ? 1 : stack.getMaxStackSize());
            player.drop(thrown, false, true);
            mc.gameMode.handleCreativeModeItemAdd(newStack, serverSlotNumber);
            slot.set(newStack);
            changed = true;
        } else if (type == ClickType.SWAP && !stack.isEmpty() && mouseButton >= 0 && mouseButton < 9) {
            ItemStack hotbarStack = player.getInventory().getItem(mouseButton);
            if (slot.mayPlace(hotbarStack)) {
                newStack = hotbarStack.copy();
                slot.set(newStack);
                player.getInventory().setItem(mouseButton, stack.copy());
                mc.gameMode.handleCreativeModeItemAdd(newStack, serverSlotNumber);
                changed = true;
            }
        } else if (type == ClickType.CLONE && cursorStack.isEmpty() && !stack.isEmpty()) {
            newStack = stack.copy();
            newStack.setCount(newStack.getMaxStackSize());
            pickerMenu.setCarried(newStack);
            mc.gameMode.handleCreativeModeItemAdd(newStack, serverSlotNumber);
            changed = true;
        }

        if (changed) {
            WalletPackets.WALLET_SYNC.sendToServer(new WalletSyncPacket(newStack));
            player.inventoryMenu.broadcastChanges();
        }
        return true;
    }

    private static void onCreativeBgRender(
            CreativeModeInventoryScreen screen,
            @Nullable CreativeModeTab tab,
            GuiGraphics guiGraphics,
            int leftPos,
            int topPos,
            CreativeModeInventoryScreen.ItemPickerMenu menu
    ) {
        if (tab == null || tab.getType() != CreativeModeTab.Type.INVENTORY) return;
        for (Slot slot : menu.slots) {
            if (slot instanceof CreativeSlotAccessor accessor && accessor.mouseeconomy$getTargetSlot() instanceof WalletSlot) {
                renderWalletSlot(guiGraphics, slot, leftPos, topPos);
            }
        }
    }

    private static void renderWalletSlot(GuiGraphics guiGraphics, Slot slot, int leftPos, int topPos) {
        int slotX = leftPos + slot.x - 1;
        int slotY = topPos + slot.y - 1;
        guiGraphics.blit(BG_TEXTURE, slotX, slotY, 0, 0, 18, 18, 18, 18);
        if (!slot.hasItem()) {
            guiGraphics.blit(EMPTY_TEXTURE, slotX, slotY, 0, 0, 18, 18, 18, 18);
        }
    }
}