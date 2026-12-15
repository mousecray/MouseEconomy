/*******************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 ******************************************************************************/

package ru.mousecray.mouseeconomy.main.economy.coin;

import net.minecraft.world.item.Item;
import ru.mousecray.mouseeconomy.main.reg.MEItems;

import java.util.function.Supplier;

public enum ResourceCoinType implements CoinType {
    WOOL(() -> MEItems.WOOL_COIN),
    WOOD(() -> MEItems.WOOD_COIN),
    STONE(() -> MEItems.STONE_COIN),
    COAL(() -> MEItems.COAL_COIN),
    LAPIS(() -> MEItems.LAPIS_COIN),
    REDSTONE(() -> MEItems.REDSTONE_COIN),
    OBSIDIAN(() -> MEItems.OBSIDIAN_COIN),
    NETHERITE(() -> MEItems.NETHERITE_COIN);

    private final Supplier<Item> item;

    ResourceCoinType(Supplier<Item> item) { this.item = item; }

    @Override public Item getItem()       { return item.get(); }
    @Override public int getID()          { return ordinal() + SpecificCoinType.values().length + NormalCoinType.values().length; }
}