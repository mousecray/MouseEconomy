/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mouseeconomy.main.event.MEEventPipeline;

@Mixin(InventoryMenu.class)
public abstract class MixinWalletInventoryMenu {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void mouseeconomy$onInit(Inventory playerInventory, boolean active, Player owner, CallbackInfo ci) {
        InventoryMenu self = (InventoryMenu) (Object) this;
        MEEventPipeline.instance().fireInventoryMenuInit(
                self,
                owner,
                ((AbstractContainerMenuAccessor) self)::mouseeconomy$addSlot
        );
    }
}