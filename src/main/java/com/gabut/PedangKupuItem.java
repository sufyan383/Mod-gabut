package com.gabut;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class PedangKupuItem extends Item {
    public PedangKupuItem(Properties properties) {
        super(properties);
    }

    // Tiap kena: heal dikit + kupu-kupu
    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        attacker.heal(1.0f);
        if (target.level() instanceof ServerLevel server) {
            server.sendParticles(GabutMod.KUPU_KUPU, target.getX(), target.getY() + 1.0, target.getZ(), 4, 0.4, 0.4, 0.4, 0.0);
        }
    }
}
