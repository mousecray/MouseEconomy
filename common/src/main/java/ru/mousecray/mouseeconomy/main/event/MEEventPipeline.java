/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.event;

import net.minecraft.core.NonNullList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

public final class MEEventPipeline {
    private static final MEEventPipeline INSTANCE = new MEEventPipeline();

    private final List<Consumer<CoinDropEvent>>         dropListeners              = new CopyOnWriteArrayList<>();
    private final List<BiPredicate<Player, ItemEntity>> coinPickupListeners        = new CopyOnWriteArrayList<>();
    private final List<PlayerCoinDropListener>          playerCoinDropListeners    = new CopyOnWriteArrayList<>();
    private final List<InventoryMenuInitListener>       inventoryMenuInitListeners = new CopyOnWriteArrayList<>();

    private MEEventPipeline()                { }

    public static MEEventPipeline instance() { return INSTANCE; }

    public void registerCoinDropListener(Consumer<CoinDropEvent> listener) {
        dropListeners.add(listener);
    }

    public void registerCoinPickupListener(BiPredicate<Player, ItemEntity> listener) {
        coinPickupListeners.add(listener);
    }

    public void registerPlayerCoinDropListener(PlayerCoinDropListener listener) {
        playerCoinDropListeners.add(listener);
    }

    public void registerInventoryMenuInitListener(InventoryMenuInitListener listener) {
        inventoryMenuInitListeners.add(listener);
    }

    public CoinDropEvent fireCoinDropEvent(@Nullable Player cause, LivingEntity target, DamageSource causeSource, NonNullList<CoinValue> coins) {
        CoinDropEvent event = new CoinDropEvent(cause, target, causeSource, coins);
        for (Consumer<CoinDropEvent> listener : dropListeners) {
            listener.accept(event);
            if (event.isCanceled()) break;
        }
        return event;
    }

    public boolean fireCoinPickup(Player player, ItemEntity entityItem) {
        for (BiPredicate<Player, ItemEntity> listener : coinPickupListeners) {
            if (listener.test(player, entityItem)) return true;
        }
        return false;
    }

    public void firePlayerCoinDrop(Player player, DamageSource source, Collection<ItemEntity> drops) {
        for (PlayerCoinDropListener listener : playerCoinDropListeners) {
            listener.onPlayerDrops(player, source, drops);
        }
    }

    public void fireInventoryMenuInit(InventoryMenu menu, Player owner, Consumer<Slot> slotAdder) {
        for (InventoryMenuInitListener listener : inventoryMenuInitListeners) {
            listener.onInit(menu, owner, slotAdder);
        }
    }

    @FunctionalInterface
    public interface PlayerCoinDropListener {
        void onPlayerDrops(Player player, DamageSource source, Collection<ItemEntity> drops);
    }

    @FunctionalInterface
    public interface InventoryMenuInitListener {
        void onInit(InventoryMenu menu, Player owner, Consumer<Slot> slotAdder);
    }
}