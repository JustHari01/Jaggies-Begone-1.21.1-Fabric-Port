package com.jayemceekay.jaggiesbegone.mixin;

import com.jayemceekay.jaggiesbegone.client.JaggiesBegoneClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixinAA {
    @Unique private PostEffectProcessor jaggies$pass;
    @Unique private boolean jaggies$failed;

    @Unique private void jaggies$dispose() {
        if (jaggies$pass != null) {
            jaggies$pass.close();
            jaggies$pass = null;
        }
    }

    @Inject(method={"onResized","close"}, at=@At("HEAD"))
    private void jaggies$release(CallbackInfo ci) {
        jaggies$dispose();
        jaggies$failed = false;
    }

    @Inject(method="render", at=@At(value="INVOKE", target="Lnet/minecraft/client/render/WorldRenderer;drawEntityOutlinesFramebuffer()V", shift=At.Shift.AFTER))
    private void jaggies$filter(RenderTickCounter tick, boolean world, CallbackInfo ci) {
        if (JaggiesBegoneClient.reset || !JaggiesBegoneClient.fxaa) {
            JaggiesBegoneClient.reset = false;
            jaggies$dispose();
            jaggies$failed = false;
        }
        if (jaggies$failed || !JaggiesBegoneClient.fxaa) return;
        var mc = MinecraftClient.getInstance();
        var fb = mc.getFramebuffer();
        if (fb.textureWidth < 1 || fb.textureHeight < 1) return;
        try {
            if (jaggies$pass == null) {
                jaggies$pass = new PostEffectProcessor(mc.getTextureManager(), mc.getResourceManager(), fb,
                    Identifier.ofVanilla("shaders/post/jaggies_fxaa.json"));
                jaggies$pass.setupDimensions(fb.textureWidth, fb.textureHeight);
            }
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            jaggies$pass.render(tick.getLastFrameDuration());
        } catch (Exception e) {
            jaggies$failed = true;
            jaggies$dispose();
            org.slf4j.LoggerFactory.getLogger("JaggiesBegone").warn("FXAA unavailable until reload", e);
        } finally {
            fb.beginWrite(true);
        }
    }
}
