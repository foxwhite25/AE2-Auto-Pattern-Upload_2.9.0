/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  codechicken.nei.recipe.IRecipeHandler
 *  codechicken.nei.recipe.RecipeHandlerRef
 *  net.minecraft.client.gui.inventory.GuiContainer
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.gali.ae2_auto_pattern_upload.mixin.nei;

import codechicken.nei.recipe.IRecipeHandler;
import codechicken.nei.recipe.RecipeHandlerRef;
import com.gali.ae2_auto_pattern_upload.util.RecipeNameUtil;
import net.minecraft.client.gui.inventory.GuiContainer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={RecipeHandlerRef.class}, remap=false)
public abstract class MixinRecipeHandlerRef {
    @Shadow(remap=false)
    @Final
    public IRecipeHandler handler;

    @Inject(method={"fillCraftingGrid(Lnet/minecraft/client/gui/inventory/GuiContainer;I)V"}, at={@At(value="HEAD")})
    private void ae2AutoPatternUpload$captureFromFill(GuiContainer gui, int multiplier, CallbackInfo ci) {
        this.ae2AutoPatternUpload$captureRecipeName();
    }

    @Inject(method={"craft(Lnet/minecraft/client/gui/inventory/GuiContainer;I)Z"}, at={@At(value="HEAD")})
    private void ae2AutoPatternUpload$captureFromCraft(GuiContainer gui, int multiplier, CallbackInfoReturnable<Boolean> cir) {
        this.ae2AutoPatternUpload$captureRecipeName();
    }

    private void ae2AutoPatternUpload$captureRecipeName() {
        if (this.handler != null) {
            RecipeNameUtil.captureFromRecipeHandler(this.handler);
        }
    }
}

