/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mouseeconomy.main.event.MEClientEventPipeline;

@Mixin(InventoryScreen.class)
public abstract class MixinWalletInventoryScreen {
    @Inject(method = "renderBg", at = @At("TAIL"))
    private void mouseeconomy$renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        InventoryScreen                 self = (InventoryScreen) (Object) this;
        AbstractContainerScreenAccessor acc  = (AbstractContainerScreenAccessor) self;
        MEClientEventPipeline.instance().fireInventoryBgRender(
                self,
                guiGraphics,
                acc.mouseeconomy$getLeftPos(),
                acc.mouseeconomy$getTopPos(),
                self.getMenu()
        );
    }
}