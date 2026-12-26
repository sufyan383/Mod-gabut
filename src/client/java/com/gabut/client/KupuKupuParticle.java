package com.gabut.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;

public class KupuKupuParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    public KupuKupuParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, sprites.get(0, 1));
        this.sprites = sprites;
        this.lifetime = 100 + random.nextInt(80);
        this.quadSize = 0.2f;
        this.gravity = 0.0f;
        this.hasPhysics = false;
    }

    @Override
    public void tick() {
        super.tick();
        if (removed) return;
        // terbang acak sambil pelan-pelan naik
        xd = xd * 0.9 + (random.nextDouble() - 0.5) * 0.04;
        yd = yd * 0.9 + (random.nextDouble() - 0.4) * 0.03;
        zd = zd * 0.9 + (random.nextDouble() - 0.5) * 0.04;
        setSprite(sprites.get((age / 3) % 2, 1)); // kepak sayap
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }
}
