/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.event;

import net.minecraft.core.NonNullList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class MEEventPipeline {
    private static final MEEventPipeline INSTANCE = new MEEventPipeline();

    private final List<Consumer<CoinDropEvent>>                 dropListeners              = new CopyOnWriteArrayList<>();
    private final List<BiPredicate<Player, ItemEntity>>         coinPickupListeners        = new CopyOnWriteArrayList<>();
    private final List<PlayerCoinDropListener>                  playerCoinDropListeners    = new CopyOnWriteArrayList<>();
    private final List<InventoryMenuInitListener>               inventoryMenuInitListeners = new CopyOnWriteArrayList<>();
    private final List<BiPredicate<Player, Entity>>             playerAttackListeners      = new CopyOnWriteArrayList<>();
    private final List<BiPredicate<LivingEntity, DamageSource>> mobAttackListeners         = new CopyOnWriteArrayList<>();
    private final List<BiConsumer<Player, ItemStack>>           playerCraftingListeners    = new CopyOnWriteArrayList<>();
    private final List<BiConsumer<Player, List<ItemStack>>>     playerFishingListeners     = new CopyOnWriteArrayList<>();
    private final List<HarvestFarmListener>                     playerHarvestFarmListeners = new CopyOnWriteArrayList<>();
    private final List<Predicate<LivingEntity>>                 playerDeathListeners       = new CopyOnWriteArrayList<>();
    private final List<Consumer<Player>>                        playerTickListeners        = new CopyOnWriteArrayList<>();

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

    public void registerPlayerAttackListener(BiPredicate<Player, Entity> listener) {
        playerAttackListeners.add(listener);
    }

    public void registerMobAttackListener(BiPredicate<LivingEntity, DamageSource> listener) {
        mobAttackListeners.add(listener);
    }

    public void registerPlayerCraftingListener(BiConsumer<Player, ItemStack> listener) {
        playerCraftingListeners.add(listener);
    }

    public void registerPlayerFishingListener(BiConsumer<Player, List<ItemStack>> listener) {
        playerFishingListeners.add(listener);
    }

    public void registerPlayerHarvestFarmListener(HarvestFarmListener listener) {
        playerHarvestFarmListeners.add(listener);
    }

    public void registerPlayerDeathListener(Predicate<LivingEntity> listener) {
        playerDeathListeners.add(listener);
    }

    public void registerPlayerTickListener(Consumer<Player> listener) {
        playerTickListeners.add(listener);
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

    public boolean firePlayerAttack(Player player, Entity target) {
        for (BiPredicate<Player, Entity> listener : playerAttackListeners) {
            if (listener.test(player, target)) return true;
        }
        return false;
    }

    public boolean fireMobAttack(LivingEntity entity, DamageSource source) {
        for (BiPredicate<LivingEntity, DamageSource> listener : mobAttackListeners) {
            if (listener.test(entity, source)) return true;
        }
        return false;
    }

    public void firePlayerCrafting(Player player, ItemStack craftedItem) {
        for (BiConsumer<Player, ItemStack> listener : playerCraftingListeners) {
            listener.accept(player, craftedItem);
        }
    }

    public void firePlayerFishing(Player player, List<ItemStack> drops) {
        for (BiConsumer<Player, List<ItemStack>> listener : playerFishingListeners) {
            listener.accept(player, drops);
        }
    }

    public void firePlayerHarvestFarm(Player player, BlockState state, List<ItemStack> drops) {
        for (HarvestFarmListener listener : playerHarvestFarmListeners) {
            listener.onHarvest(player, state, drops);
        }
    }

    public boolean firePlayerDeath(LivingEntity entity) {
        for (Predicate<LivingEntity> listener : playerDeathListeners) {
            if (listener.test(entity)) return true;
        }
        return false;
    }

    public void firePlayerTick(Player player) {
        for (Consumer<Player> listener : playerTickListeners) {
            listener.accept(player);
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

    @FunctionalInterface
    public interface HarvestFarmListener {
        void onHarvest(Player player, BlockState state, List<ItemStack> drops);
    }
}