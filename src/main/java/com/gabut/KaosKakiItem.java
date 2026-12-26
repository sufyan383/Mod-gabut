package com.gabut;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class KaosKakiItem extends Item {
    public KaosKakiItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
            KaosKakiProjectile kaos = new KaosKakiProjectile(GabutMod.KAOS_KAKI_TERBANG, player, level, stack.copyWithCount(1));
            kaos.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 1.4f, 1.0f);
            level.addFreshEntity(kaos);
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
