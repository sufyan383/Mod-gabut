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
import net.minecraft.world.phys.HitResult;

public class KaosKakiProjectile extends ThrowableItemProjectile {
    public KaosKakiProjectile(EntityType<? extends KaosKakiProjectile> type, Level level) {
        super(type, level);
    }

    public KaosKakiProjectile(EntityType<? extends KaosKakiProjectile> type, LivingEntity owner, Level level, ItemStack stack) {
        super(type, owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return GabutMod.KAOS_KAKI;
    }

    // Bau menyebar 3 blok, pelempar aman
    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel server) {
            for (LivingEntity korban : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(getItem().is(GabutMod.KAOS_KAKI_PLUS) ? 5.0 : 3.0))) {
                if (korban == getOwner()) continue;
                korban.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1));
                korban.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 160, 0));
                korban.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 120, 2));
            }
            server.sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY() + 0.5, getZ(), 60, 1.5, 0.8, 1.5, 0.0);
            discard();
        }
    }
}
