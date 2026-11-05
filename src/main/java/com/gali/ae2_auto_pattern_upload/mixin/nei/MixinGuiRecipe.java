/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  codechicken.nei.recipe.GuiRecipe
 *  codechicken.nei.recipe.IRecipeHandler
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.gali.ae2_auto_pattern_upload.mixin.nei;

import codechicken.nei.recipe.GuiRecipe;
import codechicken.nei.recipe.IRecipeHandler;
import com.gali.ae2_auto_pattern_upload.util.RecipeNameUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GuiRecipe.class}, remap=false)
public abstract class MixinGuiRecipe {
    @Shadow(remap=false)
    public abstract IRecipeHandler getHandler();

    @Inject(method={"setRecipePage(I)V"}, at={@At(value="TAIL")}, remap=false)
    private void ae2AutoPatternUpload$captureSelectedRecipePage(int handlerIndex, CallbackInfo ci) {
        IRecipeHandler handler = this.getHandler();
        if (handler != null) {
            RecipeNameUtil.captureFromRecipeHandler(handler);
        }
    }
}

