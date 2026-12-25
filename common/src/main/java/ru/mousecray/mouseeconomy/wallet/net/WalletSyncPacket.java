/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.wallet.net;

import net.minecraft.world.item.ItemStack;
import ru.mousecray.mousecore.api.arch.net.MousePacket;

public record WalletSyncPacket(ItemStack stack) implements MousePacket { }