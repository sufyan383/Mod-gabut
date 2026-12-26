package com.gabut;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class TntProjectile extends ThrowableItemProjectile {
    public TntProjectile(EntityType<? extends TntProjectile> type, Level level) {
        super(type, level);
    }

    public TntProjectile(EntityType<? extends TntProjectile> type, LivingEntity owner, Level level, ItemStack stack) {
        super(type, owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.TNT;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0; // terbang lurus
    }

    @Override
    public void tick() {
        super.tick();
        // biar gak terbang selamanya kalau ditembak ke langit
        if (!level().isClientSide() && !isRemoved() && tickCount > 100) {
            meledak();
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide()) {
            meledak();
        }
    }

    private void meledak() {
        if (!(level() instanceof ServerLevel server)) return;
        double x = getX(), y = getY(), z = getZ();
        discard();
        // 4.0 = kekuatan TNT biasa
        server.explode(this, x, y, z, 4.0f, Level.ExplosionInteraction.TNT);
        server.sendParticles(GabutMod.KUPU_KUPU, x, y + 1.0, z, 30, 1.5, 1.0, 1.5, 0.0);
    }
}
