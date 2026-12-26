package com.gabut;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class JamWekerItem extends Item {
    private static int sisaStop = 0;
    private final int durasi;

    public JamWekerItem(Properties properties, int durasi) {
        super(properties);
        this.durasi = durasi;
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (sisaStop > 0 && --sisaStop == 0) server.tickRateManager().setFrozen(false);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(JamWekerItem::lepas);
    }

    private static void lepas(MinecraftServer server) {
        if (sisaStop > 0) server.tickRateManager().setFrozen(false);
        sisaStop = 0;
    }

    // Waktu berhenti: semua beku kecuali pemain
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            MinecraftServer server = level.getServer();
            // kalau dibekukan lewat /tick freeze, jangan diutak-atik
            if (sisaStop == 0 && server.tickRateManager().isFrozen()) return InteractionResult.PASS;
            server.tickRateManager().setFrozen(true);
            sisaStop = durasi;
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2.0f, 0.6f);
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 300);
        }
        return InteractionResult.SUCCESS;
    }
}
