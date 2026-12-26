package com.gabut;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TntStickItem extends Item {
    private final boolean plus;

    public TntStickItem(Properties properties, boolean plus) {
        super(properties);
        this.plus = plus;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            TntProjectile tnt = new TntProjectile(GabutMod.TNT_TERBANG, player, level, new ItemStack(Items.TNT));
            tnt.plus = plus;
            Vec3 arah = player.getLookAngle();
            tnt.shoot(arah.x, arah.y, arah.z, 1.6f, 0.0f); // lurus sesuai crosshair
            level.addFreshEntity(tnt);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 1.0f, 1.0f);
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 10);
        }
        return InteractionResult.SUCCESS;
    }
}
