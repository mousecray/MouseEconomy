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
import ru.mousecray.mousecore.api.minecraft.nbt.MouseNbt;
import ru.mousecray.mousecore.api.utils.MouseMath;
import ru.mousecray.mousecore.api.utils.MouseRandom;
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.main.economy.CoinHelper;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.NormalCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.ResourceCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.SpecificCoinType;
import ru.mousecray.mouseeconomy.main.item.ICoin;
import ru.mousecray.mouseeconomy.main.item.ItemCoin;
import ru.mousecray.mouseeconomy.main.reg.MEDamages;
import ru.mousecray.mouseeconomy.main.reg.MESounds;
import ru.mousecray.mouseeconomy.wallet.item.IWallet;
import ru.mousecray.mouseeconomy.wallet.util.WalletHelper;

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
            bronze = MouseRandom.deviationLong(rand, bronze, 25.0);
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

        ItemStack walletStack = WalletHelper.findWallet(player);
        if (walletStack != null && walletStack.getItem() instanceof IWallet wallet) {
            List<CoinValue> normal   = new ArrayList<>();
            List<CoinValue> specific = new ArrayList<>();
            List<CoinValue> resource = new ArrayList<>();

            CoinValue bronze = wallet.getCoin(level, player, walletStack, NormalCoinType.BRONZE);
            if (bronze != null) {
                bronze = bronze.plus(CoinValue.create(MouseRandom.deviationLong(rand, bronze.getValue(), 25.0), NormalCoinType.BRONZE));
                CoinValue actualBronze = wallet.takeCoin(level, player, walletStack, bronze);
                if (actualBronze != null && actualBronze.isPositive()) normal.add(actualBronze);
            }

            for (SpecificCoinType value : SpecificCoinType.values()) {
                CoinValue spec = wallet.getCoin(level, player, walletStack, value);
                if (spec != null) {
                    spec = spec.plus(CoinValue.create(MouseRandom.deviation(rand, spec.getAsInt(), 25.0), value));
                    CoinValue actualSpec = wallet.takeCoin(level, player, walletStack, spec);
                    if (actualSpec != null && actualSpec.isPositive()) specific.add(actualSpec);
                }
            }

            for (ResourceCoinType value : ResourceCoinType.values()) {
                CoinValue res = wallet.getCoin(level, player, walletStack, value);
                if (res != null) {
                    res = res.plus(CoinValue.create(MouseRandom.deviation(rand, res.getAsInt(), 25.0), value));
                    CoinValue actualRes = wallet.takeCoin(level, player, walletStack, res);
                    if (actualRes != null && actualRes.isPositive()) resource.add(actualRes);
                }
            }

            CoinHelper.dropInWorld(level, source, player, rand, normal, specific, resource, null, true, true);
        }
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

        Random          rand        = new Random();
        ItemStack       walletStack = WalletHelper.findWallet(player);
        List<ItemStack> stackToDrop = new ArrayList<>();

        if (walletStack != null && walletStack.getItem() instanceof IWallet wallet) {
            ItemStack stackToAdd = stack.copy();
            CoinValue remain     = wallet.putCoin(level, player, walletStack, stackToAdd);

            if (remain == null || remain.getValue() < stackToAdd.getCount()) {
                level.playSound(null, player.blockPosition(), MESounds.COIN_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F + (rand.nextFloat() - 0.5F));
            }

            if (remain != null && remain.isPositive()) {
                if (remain.getType() instanceof NormalCoinType) {
                    EnumMap<NormalCoinType, Long> displayCoins = CoinHelper.getDisplayCoins(CoinHelper.getMaxCoin(remain.getValue()), remain.getValue());
                    displayCoins.forEach((type, val) -> {
                        int count = val.intValue();
                        if (count > 0) stackToDrop.add(new ItemStack(type.getItem(), count));
                    });
                } else {
                    int[] groups = MouseMath.toGroupWithMax(remain.getValue(), 64);
                    if (groups != null) {
                        for (int group : groups) {
                            if (group > 0) stackToDrop.add(new ItemStack(remain.getType().getItem(), group));
                        }
                    }
                }
            } else {
                coin.onPickup(level, player, stack, rand);
                entityItem.setItem(ItemStack.EMPTY);
                entityItem.discard();
                return true;
            }
        } else {
            stackToDrop.add(stack.copy());
        }

        if (!stackToDrop.isEmpty()) {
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
                            if (resultStack.getCount() < stack.getCount()) {
                                stack.setCount(resultStack.getCount());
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
                    boolean      isNew      = MouseNbt.forMod(MEStaticData.MOUSEECONOMY_MOD_ID).on(stack).has(ItemCoin.IS_NEW);
                    DamageSource dropSource = player.damageSources().generic();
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
        }
        return false;
    }

    private static ItemStack canAddStackToInventory(@Nonnull Player player, @Nonnull ItemStack stack) {
        if (stack.isEmpty() || player.isCreative()) return ItemStack.EMPTY;

        Inventory inventory    = player.getInventory();
        int       stackSize    = stack.getCount();
        Item      item         = stack.getItem();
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