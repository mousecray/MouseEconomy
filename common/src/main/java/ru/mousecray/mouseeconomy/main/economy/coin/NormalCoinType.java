/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mouseeconomy.main.economy.coin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import ru.mousecray.mouseeconomy.main.reg.MEItems;

import java.util.function.Supplier;

public enum NormalCoinType implements CoinType {
    BRONZE(() -> MEItems.BRONZE_COIN, Rarity.COMMON),
    SILVER(() -> MEItems.SILVER_COIN, Rarity.COMMON),
    GOLD(() -> MEItems.GOLD_COIN, Rarity.UNCOMMON),
    DIAMOND(() -> MEItems.DIAMOND_COIN, Rarity.RARE),
    EMERALD(() -> MEItems.EMERALD_COIN, Rarity.RARE),
    RUBY(() -> MEItems.RUBY_COIN, Rarity.EPIC),
    AMETHYST(() -> MEItems.AMETHYST_COIN, Rarity.EPIC);

    private final Supplier<Item> item;
    private final Rarity         rarity;

    NormalCoinType(Supplier<Item> item, Rarity rarity) {
        this.item = item;
        this.rarity = rarity;
    }

    @Override public Item getItem()     { return item.get(); }
    @Override public int getID()        { return ordinal(); }
    @Override public Rarity getRarity() { return rarity; }
}