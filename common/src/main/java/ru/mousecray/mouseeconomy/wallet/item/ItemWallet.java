/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.arch.content.MouseItem;
import ru.mousecray.mousecore.api.arch.content.build.ItemBuilder;
import ru.mousecray.mousecore.api.arch.content.build.MCContext;
import ru.mousecray.mousecore.api.platform.PlatformHelper;
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.main.economy.CoinHelper;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.NormalCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.ResourceCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.SpecificCoinType;
import ru.mousecray.mouseeconomy.main.item.ICoin;
import ru.mousecray.mouseeconomy.main.reg.MECreativeTabs;
import ru.mousecray.mouseeconomy.wallet.capacity.WalletCapacity;
import ru.mousecray.mouseeconomy.wallet.nbt.WalletNBTPipeline;
import ru.mousecray.mouseeconomy.wallet.reg.WalletTriggers;
import ru.mousecray.mouseeconomy.wallet.type.WalletType;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;

public class ItemWallet extends MouseItem implements IWallet {
    private final           WalletType             type;
    @Nullable private final WalletType             leakType;
    @Nullable private final WalletType             normalType;
    private final           Set<WalletCapacity<?>> capacities;

    public ItemWallet(WalletType type, @Nullable WalletType leakType, @Nullable WalletType normalType, WalletCapacity<?>... capacities) {
        super(MCContext.create(type).build());
        this.type = type;
        this.leakType = leakType;
        this.normalType = normalType;
        this.capacities = new HashSet<>();
        Collections.addAll(this.capacities, capacities);
    }

    @Override
    public void createProperties(ItemBuilder b, MCContext context) {
        b.setMaxStackSize(1);
        b.setCreativeTab(MECreativeTabs.ME_MAIN_TAB);
    }

    @Nonnull
    @Override
    public CoinValue getCapacity(@Nonnull CoinType type) {
        for (WalletCapacity<?> capacity : capacities) {
            if (capacity.isCoinSupported(type)) {
                return CoinValue.create(capacity.getCapacity(type), type);
            }
        }
        return CoinValue.createEmpty(type);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            // TODO: PlatformHelper.getInstance().openClientScreen(serverPlayer, ResourceLocation.fromNamespaceAndPath(MEStaticData.MOUSEECONOMY_MOD_ID, "wallet"));
        }
        return InteractionResultHolder.sidedSuccess(heldItem, level.isClientSide());
    }

    @Override
    public void randomTick(Level level, LivingEntity entity, ItemStack wallet) { }

    @Override
    @Nullable
    public CoinValue putCoin(Level level, LivingEntity entity, ItemStack wallet, ItemStack coin) {
        Item itemCoin = coin.getItem();
        if (!(itemCoin instanceof ICoin) || wallet.getItem() != this) return null;

        WalletNBTPipeline walletPipe = WalletNBTPipeline.get(wallet);
        CoinType          coinType   = ((ICoin) itemCoin).getCoinType();
        CoinValue         result;

        if (coinType instanceof NormalCoinType) {
            CoinValue bronzeBalance = walletPipe.loadBronzeBalance();
            CoinValue newBronzeBalance = bronzeBalance.plus(
                    CoinValue.create(
                            CoinHelper.fromTypeToBronze((NormalCoinType) coinType, coin.getCount()),
                            NormalCoinType.BRONZE
                    )
            );
            CoinValue capacity = getCapacity(NormalCoinType.BRONZE);
            if (newBronzeBalance.isMore(capacity)) {
                walletPipe.saveBronzeBalance(capacity);
                result = newBronzeBalance.minus(capacity);
            } else {
                walletPipe.saveBronzeBalance(newBronzeBalance);
                result = CoinValue.createEmpty(NormalCoinType.BRONZE);
            }
        } else if (coinType instanceof SpecificCoinType) {
            SpecificCoinType specificCoinType = (SpecificCoinType) coinType;
            CoinValue        specificBalance  = walletPipe.loadSpecificBalance(specificCoinType);
            CoinValue newSpecificBalance = specificBalance.plus(
                    CoinValue.create(coin.getCount(), specificCoinType)
            );
            CoinValue capacity = getCapacity(specificCoinType);
            if (newSpecificBalance.isMore(capacity)) {
                walletPipe.saveSpecificBalance(capacity);
                result = newSpecificBalance.minus(capacity);
            } else {
                walletPipe.saveSpecificBalance(newSpecificBalance);
                result = CoinValue.createEmpty(specificCoinType);
            }
        } else if (coinType instanceof ResourceCoinType) {
            ResourceCoinType resourceCoinType = (ResourceCoinType) coinType;
            CoinValue        resourceBalance  = walletPipe.loadResourceBalance(resourceCoinType);
            CoinValue newResourceBalance = resourceBalance.plus(
                    CoinValue.create(coin.getCount(), resourceCoinType)
            );
            CoinValue capacity = getCapacity(resourceCoinType);
            if (newResourceBalance.isMore(capacity)) {
                walletPipe.saveResourceBalance(capacity);
                result = newResourceBalance.minus(capacity);
            } else {
                walletPipe.saveResourceBalance(newResourceBalance);
                result = CoinValue.createEmpty(resourceCoinType);
            }
        } else if (coinType != null) {
            CoinValue otherBalance    = walletPipe.loadOtherBalance(coinType);
            CoinValue newOtherBalance = otherBalance.plus(CoinValue.create(coin.getCount(), coinType));
            CoinValue capacity        = getCapacity(coinType);
            if (newOtherBalance.isMore(capacity)) {
                walletPipe.saveOtherBalance(capacity);
                result = newOtherBalance.minus(capacity);
            } else {
                walletPipe.saveOtherBalance(newOtherBalance);
                result = CoinValue.createEmpty(coinType);
            }
        } else {
            result = CoinValue.createEmpty(coinType);
        }

        if (!level.isClientSide() && entity instanceof ServerPlayer serverPlayer) {
            boolean        isFull    = true;
            List<CoinType> coinTypes = walletPipe.loadAllBalanceTypes();
            for (CoinType finalBalType : coinTypes) {
                CoinValue capacity = getCapacity(finalBalType);
                CoinValue balance;

                if (finalBalType instanceof NormalCoinType) balance = walletPipe.loadBronzeBalance();
                else if (finalBalType instanceof SpecificCoinType) balance = walletPipe.loadSpecificBalance(finalBalType);
                else if (finalBalType instanceof ResourceCoinType) balance = walletPipe.loadResourceBalance(finalBalType);
                else balance = walletPipe.loadOtherBalance(finalBalType);

                if (balance == null || !capacity.isLess(balance)) {
                    isFull = false;
                    break;
                }
            }

            if (isFull) {
                WalletTriggers.FULL_WALLET.trigger(serverPlayer, getWalletType());
            }
        }

        return result;
    }

    @Override
    @Nullable
    public CoinValue takeCoin(Level level, LivingEntity entity, ItemStack wallet, CoinValue coinValue) {
        if (wallet.getItem() != this) return null;

        WalletNBTPipeline walletPipe = WalletNBTPipeline.get(wallet);
        CoinType          coinType   = coinValue.getType();

        if (coinType instanceof NormalCoinType) {
            CoinValue bronzeBalance = walletPipe.loadBronzeBalance();
            CoinValue value = CoinValue.create(
                    CoinHelper.fromTypeToBronze((NormalCoinType) coinType, coinValue.getValue()),
                    NormalCoinType.BRONZE
            );
            CoinValue newBronzeBalance = bronzeBalance.minus(value);
            if (newBronzeBalance != null) {
                if (newBronzeBalance.isPositiveOrNull()) {
                    walletPipe.saveBronzeBalance(newBronzeBalance);
                    return CoinValue.createEmpty(NormalCoinType.BRONZE);
                } else {
                    walletPipe.saveBronzeBalance(CoinValue.createEmpty(NormalCoinType.BRONZE));
                    return value.minus(bronzeBalance);
                }
            } else return coinValue;
        } else if (coinType instanceof SpecificCoinType) {
            SpecificCoinType specificCoinType   = (SpecificCoinType) coinType;
            CoinValue        specificBalance    = walletPipe.loadSpecificBalance(specificCoinType);
            CoinValue        newSpecificBalance = specificBalance.minus(coinValue);
            if (newSpecificBalance != null) {
                if (newSpecificBalance.isPositiveOrNull()) {
                    walletPipe.saveSpecificBalance(newSpecificBalance);
                    return CoinValue.createEmpty(specificCoinType);
                } else {
                    walletPipe.saveSpecificBalance(CoinValue.createEmpty(specificCoinType));
                    return coinValue.minus(specificBalance);
                }
            } else return coinValue;
        } else if (coinType instanceof ResourceCoinType) {
            ResourceCoinType resourceCoinType   = (ResourceCoinType) coinType;
            CoinValue        resourceBalance    = walletPipe.loadResourceBalance(resourceCoinType);
            CoinValue        newResourceBalance = resourceBalance.minus(coinValue);
            if (newResourceBalance != null) {
                if (newResourceBalance.isPositiveOrNull()) {
                    walletPipe.saveResourceBalance(newResourceBalance);
                    return CoinValue.createEmpty(resourceCoinType);
                } else {
                    walletPipe.saveResourceBalance(CoinValue.createEmpty(resourceCoinType));
                    return coinValue.minus(resourceBalance);
                }
            } else return coinValue;
        } else if (coinType != null) {
            CoinValue otherBalance    = walletPipe.loadOtherBalance(coinType);
            CoinValue newOtherBalance = otherBalance.minus(coinValue);
            if (newOtherBalance != null) {
                if (newOtherBalance.isPositiveOrNull()) {
                    walletPipe.saveOtherBalance(newOtherBalance);
                    return CoinValue.createEmpty(coinType);
                } else {
                    walletPipe.saveOtherBalance(CoinValue.createEmpty(coinType));
                    return coinValue.minus(otherBalance);
                }
            } else return coinValue;
        } else return coinValue;
    }

    @Nullable
    @Override
    public CoinValue getCoin(Level level, LivingEntity entity, ItemStack wallet, @Nullable CoinType type) {
        if (wallet.getItem() != this) return null;

        WalletNBTPipeline walletPipe = WalletNBTPipeline.get(wallet);
        if (type instanceof NormalCoinType) {
            CoinValue bronzeBalance = walletPipe.loadBronzeBalance();
            return CoinValue.create(
                    CoinHelper.fromBronzeToType(((NormalCoinType) type), bronzeBalance.getValue()),
                    type
            );
        } else if (type instanceof SpecificCoinType) {
            return walletPipe.loadSpecificBalance(type);
        } else if (type instanceof ResourceCoinType) {
            return walletPipe.loadResourceBalance(type);
        } else if (type != null) {
            return walletPipe.loadOtherBalance(type);
        } else return null;
    }

    @Nonnull
    @Override
    public List<CoinType> getCurrentCoins(Level level, LivingEntity entity, ItemStack wallet) {
        if (wallet.getItem() != this) return Collections.emptyList();
        WalletNBTPipeline walletPipe = WalletNBTPipeline.get(wallet);
        return walletPipe.loadAllBalanceTypes();
    }

    @Override public void onEquip(Level level, LivingEntity entity, ItemStack wallet)   { }
    @Override public void onUnequip(Level level, LivingEntity entity, ItemStack wallet) { }

    @Override public WalletType getWalletType()                                         { return type; }
    @Override public int getWalletID()                                                  { return type.getID(); }

    @Nullable @Override public WalletType getLeakType()                                 { return leakType; }
    @Nullable @Override public WalletType getNormalType()                               { return normalType; }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);

        if (type.isLeaked() && normalType != null) {
            tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + "." + normalType.getTranslationKey() + ".desc"));
        } else {
            tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + "." + type.getTranslationKey() + ".desc"));
        }

        if (type.isLeaked()) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + ".leak_wallet.desc"));
        }

        tooltip.add(Component.empty());

        if (PlatformHelper.getInstance().isShiftDown()) {
            WalletNBTPipeline walletPipe   = WalletNBTPipeline.get(stack);
            List<CoinType>    balanceTypes = walletPipe.loadAllBalanceTypes();

            tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.balance_title"));

            if (balanceTypes.isEmpty()) {
                tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.empty"));
                return;
            }

            MutableComponent normalLine   = Component.empty();
            MutableComponent resourceLine = Component.empty();
            MutableComponent specificLine = Component.empty();
            MutableComponent otherLine    = Component.empty();

            for (CoinType balanceType : balanceTypes) {
                if (balanceType instanceof NormalCoinType) {
                    CoinValue balance = walletPipe.loadBronzeBalance();
                    if (balance.isPositive()) {
                        EnumMap<NormalCoinType, Long> displayCoins = CoinHelper.getDisplayCoins(
                                CoinHelper.getMaxCoin(balance.getValue()), balance.getValue()
                        );
                        long remaining = CoinHelper.getDisplayRemainingBronze();
                        if (remaining > 0) {
                            displayCoins.merge(NormalCoinType.BRONZE, remaining, Long::sum);
                            if (!normalLine.getString().isEmpty()) normalLine.append(" ");
                            appendCoinWithIcon(normalLine, NormalCoinType.BRONZE, remaining, this);
                        }
                        displayCoins.forEach((t, val) -> {
                            if (!normalLine.getString().isEmpty()) normalLine.append(" ");
                            appendCoinWithIcon(normalLine, t, val, this);
                        });
                    }
                } else if (balanceType instanceof ResourceCoinType) {
                    CoinValue balance = walletPipe.loadResourceBalance(balanceType);
                    if (balance.isPositive()) {
                        if (!resourceLine.getString().isEmpty()) resourceLine.append(" ");
                        appendCoinWithIcon(resourceLine, balance.getType(), balance.getValue(), this);
                    }
                } else if (balanceType instanceof SpecificCoinType) {
                    CoinValue balance = walletPipe.loadSpecificBalance(balanceType);
                    if (balance.isPositive()) {
                        if (!specificLine.getString().isEmpty()) specificLine.append(" ");
                        appendCoinWithIcon(specificLine, balance.getType(), balance.getValue(), this);
                    }
                } else if (balanceType != null) {
                    CoinValue balance = walletPipe.loadOtherBalance(balanceType);
                    if (balance.isPositive()) {
                        if (!otherLine.getString().isEmpty()) otherLine.append(" ");
                        appendCoinWithIcon(otherLine, balance.getType(), balance.getValue(), this);
                    }
                }
            }

            boolean hasAnyBal = false;

            if (!normalLine.getString().isEmpty()) {
                tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.normal"));
                tooltip.add(normalLine);
                hasAnyBal = true;
            }
            if (!resourceLine.getString().isEmpty()) {
                tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.resource"));
                tooltip.add(resourceLine);
                hasAnyBal = true;
            }
            if (!specificLine.getString().isEmpty()) {
                tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.specific"));
                tooltip.add(specificLine);
                hasAnyBal = true;
            }
            if (!otherLine.getString().isEmpty()) {
                tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.other"));
                tooltip.add(otherLine);
                hasAnyBal = true;
            }

            if (!hasAnyBal) {
                tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.empty"));
            }
        } else {
            tooltip.add(Component.translatable("tooltip." + MEStaticData.MOUSEECONOMY_MOD_ID + ".wallet.show_balance", "Shift"));
        }
    }

    private void appendCoinWithIcon(MutableComponent builder, CoinType type, long value, IWallet wallet) {
        Item coinItem = type.getItem();
        if (coinItem != null) {
            ResourceLocation name     = BuiltInRegistries.ITEM.getKey(coinItem);
            CoinValue        capacity = wallet.getCapacity(type);
            boolean          atMax    = value >= capacity.getValue();

            builder.append("@").append(name.toString()).append("@");
            MutableComponent text = Component.literal("x" + value);
            if (atMax) {
                text.withStyle(ChatFormatting.DARK_RED);
            }
            builder.append(text);
        }
    }
}