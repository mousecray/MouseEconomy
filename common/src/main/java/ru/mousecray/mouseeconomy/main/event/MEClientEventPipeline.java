/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.event;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class MEClientEventPipeline {
    private static final MEClientEventPipeline INSTANCE = new MEClientEventPipeline();

    private final List<InventoryBgRenderListener> inventoryBgRenderListeners = new CopyOnWriteArrayList<>();
    private final List<CreativeTabSelectListener> creativeTabSelectListeners = new CopyOnWriteArrayList<>();
    private final List<CreativeSlotClickListener> creativeSlotClickListeners = new CopyOnWriteArrayList<>();
    private final List<CreativeBgRenderListener>  creativeBgRenderListeners  = new CopyOnWriteArrayList<>();

    private MEClientEventPipeline() { }

    public static MEClientEventPipeline instance() {
        return INSTANCE;
    }

    public void registerInventoryBgRenderListener(InventoryBgRenderListener listener) {
        inventoryBgRenderListeners.add(listener);
    }

    public void registerCreativeTabSelectListener(CreativeTabSelectListener listener) {
        creativeTabSelectListeners.add(listener);
    }

    public void registerCreativeSlotClickListener(CreativeSlotClickListener listener) {
        creativeSlotClickListeners.add(listener);
    }

    public void registerCreativeBgRenderListener(CreativeBgRenderListener listener) {
        creativeBgRenderListeners.add(listener);
    }

    public void fireInventoryBgRender(InventoryScreen screen, GuiGraphics guiGraphics, int leftPos, int topPos, InventoryMenu menu) {
        for (InventoryBgRenderListener listener : inventoryBgRenderListeners) {
            listener.onRenderBg(screen, guiGraphics, leftPos, topPos, menu);
        }
    }

    public void fireCreativeTabSelect(CreativeModeInventoryScreen screen, CreativeModeTab tab, CreativeModeInventoryScreen.ItemPickerMenu menu) {
        for (CreativeTabSelectListener listener : creativeTabSelectListeners) {
            listener.onSelectTab(screen, tab, menu);
        }
    }

    public boolean fireCreativeSlotClick(CreativeModeInventoryScreen screen, @Nullable Slot slot, int slotId, int mouseButton, ClickType type) {
        for (CreativeSlotClickListener listener : creativeSlotClickListeners) {
            if (listener.onSlotClick(screen, slot, slotId, mouseButton, type)) return true;
        }
        return false;
    }

    public void fireCreativeBgRender(
            CreativeModeInventoryScreen screen,
            @Nullable CreativeModeTab tab,
            GuiGraphics guiGraphics,
            int leftPos,
            int topPos,
            CreativeModeInventoryScreen.ItemPickerMenu menu
    ) {
        for (CreativeBgRenderListener listener : creativeBgRenderListeners) {
            listener.onRenderBg(screen, tab, guiGraphics, leftPos, topPos, menu);
        }
    }

    @FunctionalInterface
    public interface InventoryBgRenderListener {
        void onRenderBg(InventoryScreen screen, GuiGraphics guiGraphics, int leftPos, int topPos, InventoryMenu menu);
    }

    @FunctionalInterface
    public interface CreativeTabSelectListener {
        void onSelectTab(CreativeModeInventoryScreen screen, CreativeModeTab tab, CreativeModeInventoryScreen.ItemPickerMenu menu);
    }

    @FunctionalInterface
    public interface CreativeSlotClickListener {
        boolean onSlotClick(CreativeModeInventoryScreen screen, @Nullable Slot slot, int slotId, int mouseButton, ClickType type);
    }

    @FunctionalInterface
    public interface CreativeBgRenderListener {
        void onRenderBg(
                CreativeModeInventoryScreen screen,
                @Nullable CreativeModeTab tab,
                GuiGraphics guiGraphics,
                int leftPos,
                int topPos,
                CreativeModeInventoryScreen.ItemPickerMenu menu
        );
    }
}