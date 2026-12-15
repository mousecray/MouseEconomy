/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.reg;

import net.minecraft.world.item.Item;
import ru.mousecray.mousecore.api.arch.loader.common.MouseItemLoader;
import ru.mousecray.mouseeconomy.main.economy.coin.NormalCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.ResourceCoinType;
import ru.mousecray.mouseeconomy.main.economy.coin.SpecificCoinType;
import ru.mousecray.mouseeconomy.main.item.ItemCoin;

public class MEItems implements MouseItemLoader {
    public static final Item BRONZE_COIN   = new ItemCoin(NormalCoinType.BRONZE);
    public static final Item SILVER_COIN   = new ItemCoin(NormalCoinType.SILVER);
    public static final Item GOLD_COIN     = new ItemCoin(NormalCoinType.GOLD);
    public static final Item DIAMOND_COIN  = new ItemCoin(NormalCoinType.DIAMOND);
    public static final Item EMERALD_COIN  = new ItemCoin(NormalCoinType.EMERALD);
    public static final Item RUBY_COIN     = new ItemCoin(NormalCoinType.RUBY);
    public static final Item AMETHYST_COIN = new ItemCoin(NormalCoinType.AMETHYST);

    public static final Item MYTHIC_COIN = new ItemCoin(SpecificCoinType.MYTHIC);

    public static final Item WOOL_COIN      = new ItemCoin(ResourceCoinType.WOOL);
    public static final Item WOOD_COIN      = new ItemCoin(ResourceCoinType.WOOD);
    public static final Item COAL_COIN      = new ItemCoin(ResourceCoinType.COAL);
    public static final Item STONE_COIN     = new ItemCoin(ResourceCoinType.STONE);
    public static final Item LAPIS_COIN     = new ItemCoin(ResourceCoinType.LAPIS);
    public static final Item REDSTONE_COIN  = new ItemCoin(ResourceCoinType.REDSTONE);
    public static final Item OBSIDIAN_COIN  = new ItemCoin(ResourceCoinType.OBSIDIAN);
    public static final Item NETHERITE_COIN = new ItemCoin(ResourceCoinType.NETHERITE);
}