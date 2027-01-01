package id.a31boost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.ParticleStatus;

public final class A31Boost implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            var options = client.options;

            // Lightweight preset for low-end devices.
            options.renderDistance().set(2);
            options.simulationDistance().set(2);
            options.entityDistanceScaling().set(0.5);
            options.biomeBlendRadius().set(0);
            options.maxFramerate().set(60);
            options.enableVsync().set(false);
            options.cloudStatus().set(CloudStatus.OFF);
            options.particles().set(ParticleStatus.MINIMAL);
            options.entityShadows().set(false);
            options.bobView().set(false);
        });
    }
}
