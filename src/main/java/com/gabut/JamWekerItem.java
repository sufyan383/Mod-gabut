package com.gabut;

import java.util.HashMap;
import java.util.Map;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class JamWekerItem extends Item {
    private static final Map<Monster, Integer> DITANDAI = new HashMap<>();

    public static void registerTanda() {
        ServerTickEvents.END_SERVER_TICK.register(server -> DITANDAI.entrySet().removeIf(e -> {
            Monster mob = e.getKey();
            int sisa = e.getValue() - 1;
            e.setValue(sisa);
            if (sisa % 5 == 0 && mob.isAlive() && mob.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.END_ROD, mob.getX(), mob.getY() + mob.getBbHeight() + 0.4, mob.getZ(),
                        3, 0.15, 0.1, 0.15, 0.0);
            }
            return sisa <= 0 || !mob.isAlive() || mob.isRemoved();
        }));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> DITANDAI.clear());
    }

    public JamWekerItem(Properties properties) {
        super(properties);
    }

    // KRIIING: monster di sekitar mental, lemes, dan ditandai partikel
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            for (Monster mob : level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(8.0))) {
                mob.knockback(1.5, player.getX() - mob.getX(), player.getZ() - mob.getZ());
                DITANDAI.put(mob, 160); // tanda partikel, bukan Glowing (bikin layar item di sebagian HP)
                mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2.0f, 1.8f);
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 200);
        }
        return InteractionResult.SUCCESS;
    }
}
