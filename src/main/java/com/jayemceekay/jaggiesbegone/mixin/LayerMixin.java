package com.jayemceekay.jaggiesbegone.mixin;

import com.jayemceekay.jaggiesbegone.client.JaggiesBegoneClient;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.render.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderLayers.class)
public abstract class LayerMixin {
    @ModifyReturnValue(method={"getBlockLayer","getMovingBlockLayer"}, at=@At("RETURN"))
    private static RenderLayer jaggies$layer(RenderLayer original) {
        return JaggiesBegoneClient.mipmaps && original == RenderLayer.getCutout()
            ? RenderLayer.getCutoutMipped() : original;
    }
}
