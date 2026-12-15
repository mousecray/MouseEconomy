/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mouseeconomy.main.economy.coin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import ru.mousecray.mouseeconomy.main.reg.MEItems;

import java.util.function.Supplier;

public enum SpecificCoinType implements CoinType {
    MYTHIC(() -> MEItems.MYTHIC_COIN, Rarity.EPIC);

    private final Supplier<Item> item;
    private final Rarity         rarity;

    SpecificCoinType(Supplier<Item> item, Rarity rarity) {
        this.item = item;
        this.rarity = rarity;
    }

    @Override public Item getItem()     { return item.get(); }
    @Override public int getID()        { return ordinal() + NormalCoinType.values().length; }
    @Override public Rarity getRarity() { return rarity; }
}