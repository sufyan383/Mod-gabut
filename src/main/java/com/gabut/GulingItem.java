package com.gabut;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

public class GulingItem extends Item {
    private static final int LAMA_MAKS = 72000;

    public GulingItem(Properties properties) {
        super(properties);
    }

    // Klik kanan = peluk, jongkok + klik kanan = lempar
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
            GulingProjectile guling = new GulingProjectile(GabutMod.GULING_TERBANG, player, level, stack.copyWithCount(1));
            guling.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 1.3f, 1.0f);
            level.addFreshEntity(guling);
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return LAMA_MAKS;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int sisa) {
        if (level.isClientSide()) return;
        int lama = LAMA_MAKS - sisa;
        if (lama % 10 == 0) {
            user.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 1));
        }
        if (lama > 0 && lama % (stack.is(GabutMod.GULING_PLUS) ? 20 : 40) == 0) {
            user.heal(1.0f); // setengah hati tiap 2 detik
        }
        if (lama >= 300) { // 15 detik: ketiduran
            user.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
            user.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 6));
            user.stopUsingItem();
        }
    }

    // Dipukulin: damage kecil, mental jauh
    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.knockback(stack.is(GabutMod.GULING_PLUS) ? 3.0 : 1.8, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
    }
}
