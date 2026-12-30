package probe;

public class Check implements net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {
    public void onPreLaunch() {
        try {
            net.minecraft.SharedConstants.createGameVersion();
            net.minecraft.Bootstrap.initialize();
            Class.forName("net.minecraft.client.render.GameRenderer",false,getClass().getClassLoader());
            Class.forName("net.minecraft.client.render.RenderLayers",false,getClass().getClassLoader());
            var block = net.minecraft.block.Blocks.DANDELION.getDefaultState();
            var stone = net.minecraft.block.Blocks.STONE.getDefaultState();
            var before = net.minecraft.client.render.RenderLayers.getBlockLayer(block);
            if (before != net.minecraft.client.render.RenderLayer.getCutout()) throw new AssertionError("baseline");
            com.jayemceekay.jaggiesbegone.client.JaggiesBegoneClient.mipmaps = true;
            if (net.minecraft.client.render.RenderLayers.getBlockLayer(block) != net.minecraft.client.render.RenderLayer.getCutoutMipped()
                || net.minecraft.client.render.RenderLayers.getMovingBlockLayer(block) != net.minecraft.client.render.RenderLayer.getCutoutMipped()
                || net.minecraft.client.render.RenderLayers.getBlockLayer(stone) != net.minecraft.client.render.RenderLayer.getSolid())
                throw new AssertionError("mipmap selection");
            com.jayemceekay.jaggiesbegone.client.JaggiesBegoneClient.mipmaps = false;
            if (net.minecraft.client.render.RenderLayers.getBlockLayer(block) != before) throw new AssertionError("restore");
            System.out.println("PASS renderer and layers mixins");
            Runtime.getRuntime().halt(0);
        } catch(Throwable t) {
            t.printStackTrace();
            Runtime.getRuntime().halt(3);
        }
    }
}
