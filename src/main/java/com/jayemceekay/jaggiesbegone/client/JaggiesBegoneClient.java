package com.jayemceekay.jaggiesbegone.client;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.resource.*;
import net.minecraft.resource.*;
import net.minecraft.util.Identifier;

public class JaggiesBegoneClient implements ClientModInitializer {
    public static volatile boolean mipmaps;
    public static volatile boolean fxaa;
    public static volatile boolean reset;
    public void onInitializeClient() {
        var holder = AutoConfig.register(JaggiesBegoneConfig.class, GsonConfigSerializer::new);
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            public Identifier getFabricId() { return Identifier.of("jaggiesbegone","reload"); }
            public void reload(ResourceManager manager) { reset = true; }
        });
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            var config = holder.getConfig();
            fxaa = config.enableFXAA;
            if (mipmaps != config.enableAutoMipmaps) {
                mipmaps = config.enableAutoMipmaps;
                if (client.world != null) client.worldRenderer.reload();
            }
        });
    }
}
