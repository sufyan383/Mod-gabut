package com.gabut;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class GulingProjectile extends ThrowableItemProjectile {
    public GulingProjectile(EntityType<? extends GulingProjectile> type, Level level) {
        super(type, level);
    }

    public GulingProjectile(EntityType<? extends GulingProjectile> type, LivingEntity owner, Level level, ItemStack stack) {
        super(type, owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return GabutMod.GULING;
    }

    // Yang kena jadi ngantuk 5 detik
    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (hit.getEntity() instanceof LivingEntity target && level() instanceof ServerLevel) {
            int lama = getItem().is(GabutMod.GULING_PLUS) ? 200 : 100;
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, lama, 6));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, lama, 2));
        }
    }

    // Gulingnya jatuh lagi, jadi gak ilang
    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 15, 0.3, 0.3, 0.3, 0.05);
            spawnAtLocation(server, getItem().copy());
            discard();
        }
    }
}
