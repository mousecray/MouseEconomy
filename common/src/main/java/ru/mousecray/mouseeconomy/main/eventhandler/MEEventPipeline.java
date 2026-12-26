/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.eventhandler;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class MEEventPipeline {
    private static final MEEventPipeline INSTANCE = new MEEventPipeline();

    private final List<InventoryMenuInitListener> inventoryMenuInitListeners = new CopyOnWriteArrayList<>();

    private MEEventPipeline() { }

    public static MEEventPipeline instance() {
        return INSTANCE;
    }

    public void registerInventoryMenuInitListener(InventoryMenuInitListener listener) {
        inventoryMenuInitListeners.add(listener);
    }

    public void fireInventoryMenuInit(InventoryMenu menu, Player owner, Consumer<Slot> slotAdder) {
        for (InventoryMenuInitListener listener : inventoryMenuInitListeners) listener.onInit(menu, owner, slotAdder);
    }

    @FunctionalInterface
    public interface InventoryMenuInitListener {
        void onInit(InventoryMenu menu, Player owner, Consumer<Slot> slotAdder);
    }
}