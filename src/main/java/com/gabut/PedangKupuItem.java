package com.gabut;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class PedangKupuItem extends Item {
    private final boolean plus;

    public PedangKupuItem(Properties properties, boolean plus) {
        super(properties);
        this.plus = plus;
    }

    // Tiap kena: heal dikit + kupu-kupu
    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        attacker.heal(plus ? 2.0f : 1.0f);
        // versi upgrade: 30% critical
        if (plus && target.level() instanceof ServerLevel level && level.getRandom().nextFloat() < 0.3f) {
            target.invulnerableTime = 0;
            target.hurtServer(level, level.damageSources().mobAttack(attacker), 6.0f);
            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0, target.getZ(), 25, 0.3, 0.5, 0.3, 0.2);
        }
        if (target.level() instanceof ServerLevel server) {
            server.sendParticles(GabutMod.KUPU_KUPU, target.getX(), target.getY() + 1.0, target.getZ(), 4, 0.4, 0.4, 0.4, 0.0);
        }
    }
}
