/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mouseeconomy.main.economy;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.minecraft.nbt.MouseNbt;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mousecore.api.utils.MouseMath;
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.main.economy.coin.NormalCoinType;
import ru.mousecray.mouseeconomy.main.item.ItemCoin;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Random;

public class CoinHelper {
    private static final long[]           DIVISORS      = { 1L, 64L, 4096L, 262144L, 16777216L, 1073741824L, 68719476736L };
    private static final String[]         SUFFIXES      = { "K", "M", "B", "T", "Q", "Qi" };
    private static final NormalCoinType[] COIN_TYPES    = NormalCoinType.values();
    private static       long             lastRemaining = 0;

    public static String formatBalanceLong(long value) {
        if (value == 0) return "0";
        boolean negative = value < 0;
        long    absValue = Math.abs(value);
        if (absValue < 1000) return (negative ? "-" : "") + absValue;
        @SuppressWarnings("UnnecessaryLocalVariable") double dValue    = absValue;
        int                                                  magnitude = (int) Math.floor(Math.log10(dValue) / 3);
        double                                               divisor   = Math.pow(10, magnitude * 3);
        double                                               shortened = dValue / divisor;
        DecimalFormat                                        df        = new DecimalFormat("#.###");
        String                                               formatted = df.format(shortened);
        String                                               suffix    = SUFFIXES[magnitude - 1];
        return (negative ? "-" : "") + formatted + suffix;
    }

    public static String formatBalanceNormal(long value) {
        if (value == 0) return "0";
        boolean negative = value < 0;
        long    absValue = Math.abs(value);
        if (absValue < 1000) return (negative ? "-" : "") + absValue;
        @SuppressWarnings("UnnecessaryLocalVariable") double dValue    = absValue;
        int                                                  magnitude = (int) Math.floor(Math.log10(dValue) / 3);
        double                                               divisor   = Math.pow(10, magnitude * 3);
        double                                               shortened = dValue / divisor;
        DecimalFormat                                        df        = new DecimalFormat("#.##");
        String                                               formatted = df.format(shortened);
        String                                               suffix    = SUFFIXES[magnitude - 1];
        return (negative ? "-" : "") + formatted + suffix;
    }

    public static String formatBalanceShort(long value) {
        if (value == 0) return "0";
        boolean negative = value < 0;
        long    absValue = Math.abs(value);
        if (absValue < 1000) return (negative ? "-" : "") + absValue;
        @SuppressWarnings("UnnecessaryLocalVariable") double dValue    = absValue;
        int                                                  magnitude = (int) Math.floor(Math.log10(dValue) / 3);
        double                                               divisor   = Math.pow(10, magnitude * 3);
        double                                               shortened = dValue / divisor;
        DecimalFormat                                        df        = new DecimalFormat("#.#");
        String                                               formatted = df.format(shortened);
        String                                               suffix    = SUFFIXES[magnitude - 1];
        return (negative ? "-" : "") + formatted + suffix;
    }

    @SuppressWarnings({ "DuplicateBranchesInSwitch", "UnnecessaryDefault" })
    public static float getDifficultyMultiplier(Difficulty difficulty) {
        return switch (difficulty) {
            case PEACEFUL -> 0.25f;
            case EASY -> 0.5f;
            case HARD -> 1.5f;
            case NORMAL -> 1.0f;
            default -> 1.0f;
        };
    }

    public static void dropInWorld(Level level, DamageSource cause, LivingEntity entity,
                                   Random rand,
                                   List<CoinValue> normal, List<CoinValue> specific, List<CoinValue> resource,
                                   List<CoinValue> other,
                                   boolean isNew,
                                   boolean playSound
    ) {
        ArrayList<ItemEntity> capturedDrops = new ArrayList<>();

        NonNullList<CoinValue> finalCoins = NonNullList.create();
        if (normal != null && !normal.isEmpty()) {
            long sum = normal
                    .stream()
                    .mapToLong(val -> fromTypeToBronze(((NormalCoinType) val.getType()), val.getValue()))
                    .sum();
            CoinValue fullNormal = CoinValue.create(sum, NormalCoinType.BRONZE);
            if (fullNormal.isPositive()) {
                EnumMap<NormalCoinType, Long> displayCoins = getDisplayCoins(
                        getMaxCoin(fullNormal.getValue()), fullNormal.getValue()
                );
                displayCoins.put(NormalCoinType.BRONZE, displayCoins.get(NormalCoinType.BRONZE) + getDisplayRemainingBronze());
                displayCoins.forEach((type, value) -> {
                    int i = rand.nextInt(4) + 2;
                    if (fullNormal.isLessOrEqual(CoinValue.create((long) i, type))) i = fullNormal.getAsInt();
                    long[] groups = MouseMath.distributeNumber(value, i);
                    if (groups != null) {
                        for (long group : groups) {
                            if (group > 0) {
                                long[] stacks = MouseMath.distributeNumber(group, 64);
                                if (stacks != null) {
                                    for (long stack : stacks) if (stack > 0) finalCoins.add(CoinValue.create(stack, type));
                                }
                            }
                        }
                    }
                });
            }
        }

        if (specific != null && !specific.isEmpty()) {
            for (CoinValue spec : specific) {
                if (spec != null && spec.isPositive()) {
                    int i = rand.nextInt(4) + 2;
                    if (spec.isLessOrEqual(CoinValue.create(i, spec.getType()))) i = spec.getAsInt();
                    int[] array = MouseMath.distributeNumber(spec.getAsInt(), i);
                    if (array != null) for (int i1 : array) if (i1 > 0) finalCoins.add(CoinValue.create(i1, spec.getType()));
                }
            }
        }

        if (resource != null && !resource.isEmpty()) {
            for (CoinValue res : resource) {
                if (res != null && res.isPositive()) {
                    int i = rand.nextInt(4) + 2;
                    if (res.isLessOrEqual(CoinValue.create(i, res.getType()))) i = res.getAsInt();
                    int[] array = MouseMath.distributeNumber(res.getAsInt(), i);
                    if (array != null) for (int i1 : array) if (i1 > 0) finalCoins.add(CoinValue.create(i1, res.getType()));
                }
            }
        }

        if (other != null && !other.isEmpty()) {
            for (CoinValue oth : other) {
                if (oth != null && oth.isPositive()) {
                    int i = rand.nextInt(4) + 2;
                    if (oth.isLessOrEqual(CoinValue.create(i, oth.getType()))) i = oth.getAsInt();
                    long[] array = MouseMath.distributeNumber(oth.getValue(), i);
                    if (array != null) for (long i1 : array) if (i1 > 0) finalCoins.add(CoinValue.create(i1, oth.getType()));
                }
            }
        }

        Entity trueSource = cause.getEntity();
        // TODO:
        // CoinDropEvent coinDropEvent = MPEventPipeline.instance().fireCoinDropEvent(
        //         trueSource instanceof Player ? ((Player) trueSource) : null, entity, cause, finalCoins
        // );
        // if (coinDropEvent.isCanceled() || finalCoins.isEmpty()) return;
        if (finalCoins.isEmpty()) return;

        for (CoinValue finalCoin : finalCoins) {
            ItemStack stack = new ItemStack(finalCoin.getType().getItem(), finalCoin.getAsInt());
            if (isNew) MouseNbt.forMod(MEStaticData.MOUSEECONOMY_MOD_ID).on(stack).edit(tag -> ItemCoin.IS_NEW.set(tag, true));
            capturedDrops.add(new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), stack));
        }

        // TODO: DamageSource dropSource = MouseDamageSources.of(level, MEDamages.ON_DROPPED_COIN);
        DamageSource dropSource  = cause;
        int          i           = PlatformHelper.getInstance().getLootingLevel(entity, trueSource, dropSource);
        boolean      recentlyHit = entity.getKillCredit() instanceof Player;
        if (!PlatformHelper.getInstance().fireLivingDrops(entity, dropSource, capturedDrops, i, recentlyHit)) {
            for (ItemEntity item : capturedDrops) {
                float scatter    = 0.4F;
                float upVelocity = 0.5F;

                item.setDeltaMovement(
                        (rand.nextFloat() - 0.5F) * scatter,
                        rand.nextFloat() * upVelocity,
                        (rand.nextFloat() - 0.5F) * scatter
                );
                item.setPickUpDelay(40);
                if (playSound) {
                    // TODO: level.playSound(null, entity.blockPosition(), MESounds.COIN_DROP, SoundSource.PLAYERS, 1f, 1f + (rand.nextFloat() - 0.5f));
                }
                level.addFreshEntity(item);
            }
        }
    }

    public static long fromBronzeToType(NormalCoinType toType, long bronze)  { return bronze / DIVISORS[toType.getID()]; }

    public static long fromTypeToBronze(NormalCoinType fromType, long value) { return value * DIVISORS[fromType.getID()]; }

    public static NormalCoinType getMaxCoin(long bronze) {
        for (int i = COIN_TYPES.length - 1; i >= 0; --i) {
            NormalCoinType type = COIN_TYPES[i];
            if (fromBronzeToType(type, bronze) > 0) return type;
        }
        return NormalCoinType.BRONZE;
    }

    public static EnumMap<NormalCoinType, Long> getDisplayCoins(NormalCoinType startType, long bronze) {
        EnumMap<NormalCoinType, Long> display   = new EnumMap<>(NormalCoinType.class);
        long                          remaining = bronze;

        int startIndex = startType.getID();

        long divisor = DIVISORS[startIndex];
        long coins   = remaining / divisor;

        if (coins > 0) {
            display.put(COIN_TYPES[startIndex], coins);
            remaining -= coins * divisor;
        }

        for (int i = startIndex - 1; i >= 0; --i) {
            divisor /= 64;
            long displayCoins = Math.min(remaining / divisor, 64);
            if (displayCoins > 0) {
                display.put(COIN_TYPES[i], displayCoins);
                remaining -= displayCoins * divisor;
            }
        }

        lastRemaining = remaining;

        return display;
    }

    public static long getDisplayRemainingBronze() { return lastRemaining; }
}