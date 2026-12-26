/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.main.item;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.mousecray.mousecore.api.arch.content.MouseItem;
import ru.mousecray.mousecore.api.arch.content.build.ItemBuilder;
import ru.mousecray.mousecore.api.arch.content.build.MCContext;
import ru.mousecray.mousecore.api.minecraft.nbt.MouseNbt;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtKey;
import ru.mousecray.mouseeconomy.MEStaticData;
import ru.mousecray.mouseeconomy.main.economy.CoinValue;
import ru.mousecray.mouseeconomy.main.economy.coin.CoinType;
import ru.mousecray.mouseeconomy.main.reg.MECreativeTabs;
import ru.mousecray.mouseeconomy.main.reg.MESounds;
import ru.mousecray.mouseeconomy.main.reg.METriggers;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Random;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ItemCoin extends MouseItem implements ICoin {
    public static final NbtKey<Boolean> IS_NEW = NbtKey.ofBoolean("isNew", false);

    private final CoinType type;

    public ItemCoin(CoinType type) {
        super(MCContext.create(type).build());
        this.type = type;
    }

    @Override
    public void createProperties(ItemBuilder b, MCContext context) {
        b.setMaxStackSize(64);
        b.setRarity(context.get(CoinType.class).getRarity());
        b.setCreativeTab(MECreativeTabs.ME_MAIN_TAB);
    }

    @Override public CoinType getCoinType() { return type; }
    @Override public int getCoinID()        { return type.getID(); }

    @Override
    public void onPickup(Level level, Entity entity, ItemStack stack, Random rand) {
        Item item = stack.getItem();
        if (item != this) return;

        MouseNbt.forMod(MEStaticData.MOUSEECONOMY_MOD_ID).on(stack).remove(IS_NEW);

        level.playSound(null, entity.blockPosition(), MESounds.COIN_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F + (rand.nextFloat() - 0.5F));

        if (level.isClientSide()) return;
        if (entity instanceof ServerPlayer player) METriggers.GET_COIN.trigger(player, CoinValue.create(stack.getCount(), ((ICoin) item).getCoinType()));
    }

    @Override
    public void onToss(Level level, Entity entity, ItemStack stack, Random rand) {
        level.playSound(null, entity.blockPosition(), MESounds.COIN_DROP, SoundSource.PLAYERS, 1.0F, 1.0F + (rand.nextFloat() - 0.5F));
    }

    @Override
    public void onDropWhenDeath(Level level, Entity entity, ItemStack stack, Random rand) {
        MouseNbt.forMod(MEStaticData.MOUSEECONOMY_MOD_ID).on(stack).edit(tag -> IS_NEW.set(tag, true));
    }
}