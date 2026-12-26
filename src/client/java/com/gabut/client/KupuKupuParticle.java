package com.gabut.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;

public class KupuKupuParticle extends SingleQuadParticle {
    private final SpriteSet sprites;

    public KupuKupuParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, sprites.get(0, 2));
        this.sprites = sprites;
        this.lifetime = 100 + random.nextInt(80);
        this.quadSize = 0.18f + random.nextFloat() * 0.1f;
        this.gravity = 0.0f;
        this.hasPhysics = false;
        // warna pelangi acak tiap kupu-kupu
        int rgb = Mth.hsvToRgb(random.nextFloat(), 0.75f, 1.0f);
        setColor(((rgb >> 16) & 255) / 255.0f, ((rgb >> 8) & 255) / 255.0f, (rgb & 255) / 255.0f);
    }

    @Override
    public void tick() {
        super.tick();
        if (removed) return;
        // terbang acak sambil pelan-pelan naik
        xd = xd * 0.9 + (random.nextDouble() - 0.5) * 0.04;
        yd = yd * 0.9 + (random.nextDouble() - 0.4) * 0.03;
        zd = zd * 0.9 + (random.nextDouble() - 0.5) * 0.04;
        int frame = (age / 2) % 4; // kepak sayap: 0,1,2,1
        setSprite(sprites.get(frame == 3 ? 1 : frame, 2));
    }

    // biar tetap terang walau malam
    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @Override
    protected Layer getLayer() {
        return Layer.OPAQUE;
    }
}
