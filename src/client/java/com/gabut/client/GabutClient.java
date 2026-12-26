package com.gabut.client;

import com.gabut.GabutMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class GabutClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        LayarMimpi.register();
        EntityRenderers.register(GabutMod.GULING_TERBANG, ThrownItemRenderer::new);
        EntityRenderers.register(GabutMod.TNT_TERBANG, ThrownItemRenderer::new);
        EntityRenderers.register(GabutMod.KAOS_KAKI_TERBANG, ThrownItemRenderer::new);
        ParticleFactoryRegistry.getInstance().register(GabutMod.KUPU_KUPU,
                sprites -> (type, level, x, y, z, vx, vy, vz, random) ->
                        new KupuKupuParticle(level, x, y, z, sprites));
    }
}
