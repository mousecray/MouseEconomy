/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.nbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtBox;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtKey;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtPipeline;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtProcessor;
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.NormalCoinType;

import java.util.ArrayList;
import java.util.List;

public class WalletNBTPipeline extends NbtPipeline {
    public static final NbtKey<Long>        KEY_BRONZE   = NbtKey.ofLong("bronze", 0L);
    public static final NbtKey<CompoundTag> KEY_SPECIFIC = NbtKey.ofCompound("specific");
    public static final NbtKey<CompoundTag> KEY_RESOURCE = NbtKey.ofCompound("resource");
    public static final NbtKey<CompoundTag> KEY_OTHER    = NbtKey.ofCompound("other");

    public static final NbtPipeline.Type<ItemStack, WalletNBTPipeline> TYPE = NbtPipeline.Type.forItemStack(
            NbtBox.forMod(MEStaticData.MOUSEECONOMY_MOD_ID, "wallet"),
            WalletNBTPipeline::new
    );

    protected WalletNBTPipeline(NbtProcessor<ItemStack> handle) {
        super(handle);
    }

    public static WalletNBTPipeline get(ItemStack stack) {
        return TYPE.of(stack);
    }

    public CoinValue loadBronzeBalance() {
        return CoinValue.create(handle.get(KEY_BRONZE), NormalCoinType.BRONZE);
    }

    public void saveBronzeBalance(CoinValue balance) {
        handle.edit(tag -> {
            if (balance == null || balance.isNull()) {
                tag.remove(KEY_BRONZE.name());
            } else {
                KEY_BRONZE.set(tag, balance.getValue());
            }
        });
    }

    public CoinValue loadSpecificBalance(CoinType type) {
        CompoundTag specificTag = handle.get(KEY_SPECIFIC);
        String      key         = String.valueOf(type.getID());
        if (specificTag.contains(key)) {
            return CoinValue.create(specificTag.getLong(key), type);
        }
        return CoinValue.createEmpty(type);
    }

    public void saveSpecificBalance(CoinValue balance) {
        handle.edit(tag -> {
            CompoundTag specificTag = tag.getCompound(KEY_SPECIFIC.name());
            String      key         = String.valueOf(balance.getType().getID());
            if (balance.isNull()) {
                specificTag.remove(key);
            } else {
                specificTag.putLong(key, balance.getValue());
            }
            if (specificTag.isEmpty()) {
                tag.remove(KEY_SPECIFIC.name());
            } else {
                tag.put(KEY_SPECIFIC.name(), specificTag);
            }
        });
    }

    public CoinValue loadResourceBalance(CoinType type) {
        CompoundTag resourceTag = handle.get(KEY_RESOURCE);
        String      key         = String.valueOf(type.getID());
        if (resourceTag.contains(key)) {
            return CoinValue.create(resourceTag.getLong(key), type);
        }
        return CoinValue.createEmpty(type);
    }

    public void saveResourceBalance(CoinValue balance) {
        handle.edit(tag -> {
            CompoundTag resourceTag = tag.getCompound(KEY_RESOURCE.name());
            String      key         = String.valueOf(balance.getType().getID());
            if (balance.isNull()) {
                resourceTag.remove(key);
            } else {
                resourceTag.putLong(key, balance.getValue());
            }
            if (resourceTag.isEmpty()) {
                tag.remove(KEY_RESOURCE.name());
            } else {
                tag.put(KEY_RESOURCE.name(), resourceTag);
            }
        });
    }

    public CoinValue loadOtherBalance(CoinType type) {
        CompoundTag otherTag = handle.get(KEY_OTHER);
        String      key      = String.valueOf(type.getID());
        if (otherTag.contains(key)) {
            return CoinValue.create(otherTag.getLong(key), type);
        }
        return CoinValue.createEmpty(type);
    }

    public void saveOtherBalance(CoinValue balance) {
        handle.edit(tag -> {
            CompoundTag otherTag = tag.getCompound(KEY_OTHER.name());
            String      key      = String.valueOf(balance.getType().getID());
            if (balance.isNull()) {
                otherTag.remove(key);
            } else {
                otherTag.putLong(key, balance.getValue());
            }
            if (otherTag.isEmpty()) {
                tag.remove(KEY_OTHER.name());
            } else {
                tag.put(KEY_OTHER.name(), otherTag);
            }
        });
    }

    public List<CoinType> loadAllBalanceTypes() {
        List<CoinType> result = new ArrayList<>();
        if (handle.get(KEY_BRONZE) > 0L) {
            result.add(NormalCoinType.BRONZE);
        }
        CompoundTag specificTag = handle.get(KEY_SPECIFIC);
        for (String key : specificTag.getAllKeys()) {
            try {
                CoinType type = CoinType.fromID(Integer.parseInt(key));
                if (type != null && specificTag.getLong(key) > 0L) result.add(type);
            } catch (NumberFormatException ignored) { }
        }
        CompoundTag resourceTag = handle.get(KEY_RESOURCE);
        for (String key : resourceTag.getAllKeys()) {
            try {
                CoinType type = CoinType.fromID(Integer.parseInt(key));
                if (type != null && resourceTag.getLong(key) > 0L) result.add(type);
            } catch (NumberFormatException ignored) { }
        }
        CompoundTag otherTag = handle.get(KEY_OTHER);
        for (String key : otherTag.getAllKeys()) {
            try {
                CoinType type = CoinType.fromID(Integer.parseInt(key));
                if (type != null && otherTag.getLong(key) > 0L) result.add(type);
            } catch (NumberFormatException ignored) { }
        }
        return result;
    }
}