/*
 * ***************************************************************************
 * Copyright © 2026 mousecray
 * Licensed under the GNU Lesser General Public License, Version 3.0
 * **************************************************************************
 */

package ru.mousecray.mouseeconomy.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.mousecray.mouseeconomy.main.event.MEClientEventPipeline;

import javax.annotation.Nullable;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class MixinWalletCreativeScreen {
    @Shadow private static CreativeModeTab selectedTab;

    @Inject(method = "selectTab", at = @At("TAIL"))
    private void mouseeconomy$selectTab(CreativeModeTab tab, CallbackInfo ci) {
        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;
        MEClientEventPipeline.instance().fireCreativeTabSelect(self, tab, self.getMenu());
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void mouseeconomy$slotClicked(@Nullable Slot slot, int slotId, int mouseButton, ClickType type, CallbackInfo ci) {
        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;
        if (MEClientEventPipeline.instance().fireCreativeSlotClick(self, slot, slotId, mouseButton, type)) {
            ci.cancel();
        }
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    private void mouseeconomy$renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        CreativeModeInventoryScreen     self = (CreativeModeInventoryScreen) (Object) this;
        AbstractContainerScreenAccessor acc  = (AbstractContainerScreenAccessor) self;
        MEClientEventPipeline.instance().fireCreativeBgRender(
                self,
                selectedTab,
                guiGraphics,
                acc.mouseeconomy$getLeftPos(),
                acc.mouseeconomy$getTopPos(),
                self.getMenu()
        );
    }
}