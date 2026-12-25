/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.inventory;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.mousecray.mousecore.api.arch.content.MouseInventory;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchorType;
import ru.mousecray.mousecore.api.minecraft.achor.MouseAnchors;
import ru.mousecray.mousecore.api.minecraft.nbt.NbtBox;
import ru.mousecray.mouseeconomy.MEStaticData;

public class WalletInventory extends MouseInventory {
    public static final MouseAnchorType<WalletInventory> ANCHOR = MouseAnchorType.builder(
                    ResourceLocation.fromNamespaceAndPath(MEStaticData.MOUSEECONOMY_MOD_ID, "wallet_inventory"),
                    WalletInventory::new
            )
            .nbtScope(NbtBox.forMod(MEStaticData.MOUSEECONOMY_MOD_ID, "wallet_inventory"))
            .serializer(WalletInventory::readFromNbt, WalletInventory::writeToNbt)
            .copyOnDeath()
            .build();

    public WalletInventory() {
        super(MEStaticData.MOUSEECONOMY_MOD_ID, 1, "wallet", null);
    }

    public static WalletInventory get(Player player) {
        return MouseAnchors.get(player, ANCHOR);
    }

    public static ItemStack getEquippedWallet(Player player) {
        return get(player).getItem(0);
    }
}