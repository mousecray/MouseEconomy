/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mouseeconomy.main.economy.coin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtKey;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;

import javax.annotation.Nullable;

public interface CoinType {
    NbtKey<Integer> KEY_TYPE  = NbtKey.ofInt("type", 0);
    NbtKey<Long>    KEY_VALUE = NbtKey.ofLong("value", 0L);

    Item getItem();
    int getID();
    default Rarity getRarity()         { return Rarity.COMMON; }
    default String getTranslationKey() { return getItem().getDescriptionId(); }

    default void saveToNbt(CompoundTag tag, CoinValue value) {
        KEY_TYPE.set(tag, getID());
        KEY_VALUE.set(tag, value.getValue());
    }

    @Nullable
    static CoinValue loadFromNbt(CompoundTag tag) {
        if (KEY_TYPE.has(tag)) {
            CoinType type = fromID(KEY_TYPE.get(tag));
            return type != null ? CoinValue.create(KEY_VALUE.get(tag), type) : null;
        }
        return null;
    }

    @Nullable
    static CoinType fromID(int id) {
        return switch (id) {
            case 0 -> NormalCoinType.BRONZE;
            case 1 -> NormalCoinType.SILVER;
            case 2 -> NormalCoinType.GOLD;
            case 3 -> NormalCoinType.DIAMOND;
            case 4 -> NormalCoinType.EMERALD;
            case 5 -> NormalCoinType.RUBY;
            case 6 -> NormalCoinType.AMETHYST;
            case 7 -> SpecificCoinType.MYTHIC;
            case 8 -> ResourceCoinType.WOOL;
            case 9 -> ResourceCoinType.WOOD;
            case 10 -> ResourceCoinType.STONE;
            case 11 -> ResourceCoinType.COAL;
            case 12 -> ResourceCoinType.LAPIS;
            case 13 -> ResourceCoinType.REDSTONE;
            case 14 -> ResourceCoinType.OBSIDIAN;
            case 15 -> ResourceCoinType.NETHERITE;
            default -> null;
        };
    }
}