package com.gabut;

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
    public JamWekerItem(Properties properties) {
        super(properties);
    }

    // KRIIING: monster di sekitar mental dan keliatan tembus tembok
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            for (Monster mob : level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(8.0))) {
                mob.knockback(1.5, player.getX() - mob.getX(), player.getZ() - mob.getZ());
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2.0f, 1.8f);
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 200);
        }
        return InteractionResult.SUCCESS;
    }
}
