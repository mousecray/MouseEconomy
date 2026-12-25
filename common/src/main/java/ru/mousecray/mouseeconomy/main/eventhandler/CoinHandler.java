/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.eventhandler;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.arch.utils.MouseDamageSources;
import ru.mousecray.mousecore.api.minecraft.nbt.MouseNbt;
import ru.mousecray.mousecore.api.utils.MouseRandom;
import ru.mousecray.mousecore.api.utils.QuantityDistribution;
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.main.economy.CoinHelper;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.NormalCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.ResourceCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.SpecificCoinType;
import ru.mousecray.mouseeconomy.main.event.MEEventPipeline;
import ru.mousecray.mouseeconomy.main.item.ICoin;
import ru.mousecray.mouseeconomy.main.item.ItemCoin;
import ru.mousecray.mouseeconomy.main.reg.MEDamages;
import ru.mousecray.mouseeconomy.main.reg.MESounds;

import javax.annotation.Nonnull;
import java.util.*;

@SuppressWarnings("resource")
public class CoinHandler {
    public static void onMobDeath(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof Mob mob)) return;
        if (source.is(MEDamages.ON_DROPPED_COIN_KEY)) return;

        Level level = mob.level();
        if (level.isClientSide()) return;
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;

        float  maxHealth            = mob.getMaxHealth();
        float  difficultyMultiplier = CoinHelper.getDifficultyMultiplier(level.getDifficulty());
        Random rand                 = new Random();

        List<CoinValue> normal   = new ArrayList<>();
        List<CoinValue> specific = new ArrayList<>();
        List<CoinValue> resource = new ArrayList<>();

        long    bronze = 0L;
        boolean isBoss = !mob.canChangeDimensions();

        if (!isBoss) {
            if (mob instanceof Animal || mob instanceof Villager) {
                bronze = (long) (maxHealth * 0.25F * difficultyMultiplier);
            } else if (mob instanceof Enemy) {
                bronze = (long) (maxHealth * 1.0F * difficultyMultiplier);
            }
        } else {
            bronze = (long) (maxHealth * 150.0F * difficultyMultiplier);
            bronze = Math.min(bronze, CoinHelper.fromTypeToBronze(NormalCoinType.GOLD, 15L));
            normal.add(CoinValue.create(bronze, NormalCoinType.BRONZE));
            specific.add(CoinValue.create(rand.nextInt(3) + 1, SpecificCoinType.MYTHIC));
        }

        if (bronze > 0L) {
            bronze += MouseRandom.rollLong(rand, Math.round(bronze * 0.24), Math.round(bronze * 0.26), 50.0, QuantityDistribution.FLAT_RANDOM);
            if (mob.isBaby()) bronze /= 2L;
            if (bronze > 0L) normal.add(CoinValue.create(bronze, NormalCoinType.BRONZE));
        }

        CoinHelper.dropInWorld(level, source, mob, rand, normal, specific, resource, null, true, true);
    }

    public static void onEntityDrops(LivingEntity entity, Collection<ItemEntity> drops) {
        Random rand = new Random();
        for (ItemEntity itemEntity : drops) {
            ItemStack stack = itemEntity.getItem();
            if (stack.getItem() instanceof ICoin coin) {
                coin.onDropWhenDeath(entity.level(), entity, stack, rand);
            }
        }
    }

    public static void onPlayerDrops(Player player, DamageSource source, Collection<ItemEntity> drops) {
        Random rand = new Random();
        for (ItemEntity itemEntity : drops) {
            ItemStack stack = itemEntity.getItem();
            if (stack.getItem() instanceof ICoin coin) {
                coin.onDropWhenDeath(player.level(), player, stack, rand);
            }
        }

        Level level = player.level();
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;

        MEEventPipeline.instance().firePlayerCoinDrop(player, source, drops);
    }

    public static void onThrowCoin(Player player, ItemEntity entityItem) {
        if (entityItem.level().isClientSide()) return;
        ItemStack stack = entityItem.getItem();
        if (stack.getItem() instanceof ICoin coin) {
            coin.onToss(entityItem.level(), player, stack, new Random());
        }
    }

    public static boolean onPickupCoin(Player player, ItemEntity entityItem) {
        Level level = player.level();
        if (level.isClientSide()) return false;

        ItemStack stack = entityItem.getItem();
        Item      item  = stack.getItem();
        if (!(item instanceof ICoin coin)) return false;

        if (MEEventPipeline.instance().fireCoinPickup(player, entityItem)) {
            return true;
        }

        return deliverCoinStacksToInventory(player, entityItem, stack, coin, Collections.singletonList(stack.copy()), new Random());
    }

    public static boolean deliverCoinStacksToInventory(
            Player player, ItemEntity entityItem, ItemStack originalStack, ICoin coin,
            List<ItemStack> stackToDrop, Random rand
    ) {
        Level level = player.level();
        if (stackToDrop.isEmpty()) return false;

        List<ItemStack> inventoryResult = new ArrayList<>();
        for (ItemStack itemStack : stackToDrop) {
            ItemStack remain = canAddStackToInventory(player, itemStack);

            if (remain.isEmpty()) {
                coin.onPickup(level, player, itemStack.copy(), rand);
                level.playSound(null, player.blockPosition(), MESounds.COIN_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F + (rand.nextFloat() - 0.5F));
                player.getInventory().add(itemStack.copy());
            } else {
                int canBeAdded = itemStack.getCount() - remain.getCount();
                if (canBeAdded > 0) {
                    ItemStack toAdd = itemStack.copy();
                    toAdd.setCount(canBeAdded);
                    coin.onPickup(level, player, toAdd, rand);
                    player.getInventory().add(toAdd);
                    level.playSound(null, player.blockPosition(), MESounds.COIN_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F + (rand.nextFloat() - 0.5F));
                }
                if (remain.getCount() > 0) {
                    inventoryResult.add(remain);
                } else if (canBeAdded == 0) {
                    inventoryResult.add(itemStack);
                }
            }
        }

        if (!inventoryResult.isEmpty()) {
            boolean         firstSimilar = false;
            List<CoinValue> normal       = new ArrayList<>();
            List<CoinValue> specific     = new ArrayList<>();
            List<CoinValue> resource     = new ArrayList<>();
            List<CoinValue> other        = new ArrayList<>();

            for (ItemStack resultStack : inventoryResult) {
                if (resultStack.getItem() instanceof ICoin resultCoin) {
                    CoinType resultType = resultCoin.getCoinType();
                    if (!firstSimilar && resultType == coin.getCoinType()) {
                        if (resultStack.getCount() < originalStack.getCount()) {
                            originalStack.setCount(resultStack.getCount());
                        }
                        firstSimilar = true;
                    } else {
                        if (resultType instanceof NormalCoinType) {
                            normal.add(CoinValue.create(resultStack.getCount(), resultType));
                        } else if (resultType instanceof SpecificCoinType) {
                            specific.add(CoinValue.create(resultStack.getCount(), resultType));
                        } else if (resultType instanceof ResourceCoinType) {
                            resource.add(CoinValue.create(resultStack.getCount(), resultType));
                        } else if (resultType != null) {
                            other.add(CoinValue.create(resultStack.getCount(), resultType));
                        }
                    }
                }
            }

            if (!firstSimilar || (!normal.isEmpty() || !specific.isEmpty() || !resource.isEmpty() || !other.isEmpty())) {
                boolean      isNew      = MouseNbt.forMod(MEStaticData.MOUSEECONOMY_MOD_ID).on(originalStack).get(ItemCoin.IS_NEW);
                DamageSource dropSource = MouseDamageSources.of(level, MEDamages.ON_DROPPED_COIN_KEY, player);
                CoinHelper.dropInWorld(level, dropSource, player, rand, normal, specific, resource, other, isNew, false);
            }

            if (!firstSimilar) {
                entityItem.setItem(ItemStack.EMPTY);
                entityItem.discard();
                return true;
            }
        } else {
            entityItem.setItem(ItemStack.EMPTY);
            entityItem.discard();
            return true;
        }
        return false;
    }

    private static ItemStack canAddStackToInventory(@Nonnull Player player, @Nonnull ItemStack stack) {
        if (stack.isEmpty() || player.isCreative()) return ItemStack.EMPTY;

        Inventory inventory    = player.getInventory();
        int       stackSize    = stack.getCount();
        int       maxStackSize = Math.min(stack.getMaxStackSize(), inventory.getMaxStackSize());

        if (inventory.getFreeSlot() != -1) return ItemStack.EMPTY;

        int totalSpace = 0;
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            ItemStack slotStack = inventory.getItem(i);
            if (ItemStack.isSameItemSameTags(slotStack, stack) && !slotStack.isDamaged() && !slotStack.isEnchanted()) {
                totalSpace += maxStackSize - slotStack.getCount();
            }
        }

        if (totalSpace >= stackSize) return ItemStack.EMPTY;

        int remaining = stackSize - totalSpace;
        if (remaining > 0) {
            ItemStack result = stack.copy();
            result.setCount(remaining);
            return result;
        }

        return ItemStack.EMPTY;
    }
}