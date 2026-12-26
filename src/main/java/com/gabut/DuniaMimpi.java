package com.gabut;

import java.util.Set;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

public class DuniaMimpi {
    public static final ResourceKey<Level> MIMPI = ResourceKey.create(Registries.DIMENSION, GabutMod.id("mimpi"));
    private static final String TAG = "gabut_pulang;";
    private static final BlockPos RUMAH = new BlockPos(-4, 4, 0);

    public static void register() {
        // hancurin Blok Mimpi = masuk
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, be) -> {
            if (state.is(GabutMod.BLOK_MIMPI) && player instanceof ServerPlayer sp && level.dimension() != MIMPI) {
                masuk(sp, pos);
            }
        });
        // pintu di dunia mimpi gak bisa dihancurin, biar gak kejebak
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, be) ->
                level.dimension() != MIMPI || !(state.getBlock() instanceof DoorBlock));
        // buka pintu dari DALAM rumah = bangun
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (player instanceof ServerPlayer sp && level.dimension() == MIMPI
                    && level.getBlockState(hit.getBlockPos()).getBlock() instanceof DoorBlock
                    && sp.getZ() > 1.0 && sp.getZ() < 8.0 && sp.getX() > -3.0 && sp.getX() < 4.0) {
                pulang(sp);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> {
            dispatcher.register(Commands.literal("toko").executes(ctx -> {
                var source = ctx.getSource();
                TagKey<Structure> tag = TagKey.create(Registries.STRUCTURE, GabutMod.id("toko"));
                BlockPos asal = BlockPos.containing(source.getPosition());
                BlockPos toko = source.getLevel().findNearestMapStructure(tag, asal, 100, false);
                String pesan = toko == null ? "Toko Mimpi gak ketemu di dunia ini."
                        : "Toko Mimpi ada di X=" + toko.getX() + " Z=" + toko.getZ();
                source.sendSuccess(() -> Component.literal(pesan), false);
                return 1;
            }));
            // jalan darurat kalau kejebak
            dispatcher.register(Commands.literal("bangun").executes(ctx -> {
                ServerPlayer sp = ctx.getSource().getPlayerOrException();
                if (sp.level().dimension() == MIMPI) pulang(sp);
                return 1;
            }));
        });
    }

    private static void masuk(ServerPlayer player, BlockPos asal) {
        ServerLevel mimpi = player.level().getServer().getLevel(MIMPI);
        if (mimpi == null) return;
        player.getTags().stream().filter(t -> t.startsWith(TAG)).toList().forEach(player::removeTag);
        player.addTag(TAG + asal.getX() + ";" + asal.getY() + ";" + asal.getZ());
        // rumah dibikin ulang (loot terisi lagi) kalau gak ada orang di dalam
        if (mimpi.players().isEmpty()) {
            mimpi.getStructureManager().get(GabutMod.id("rumah_mimpi")).ifPresent(t ->
                    t.placeInWorld(mimpi, RUMAH, RUMAH, new StructurePlaceSettings(), mimpi.getRandom(), 2));
        }
        player.teleportTo(mimpi, 0.5, 5.0, -6.5, Set.<Relative>of(), 0.0f, 0.0f, true);
        mimpi.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.4f, 1.5f);
    }

    private static void pulang(ServerPlayer player) {
        ServerLevel dunia = player.level().getServer().overworld();
        BlockPos tujuan = dunia.getRespawnData().pos();
        for (String t : player.getTags()) {
            if (t.startsWith(TAG)) {
                String[] a = t.split(";");
                tujuan = new BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
            }
        }
        player.teleportTo(dunia, tujuan.getX() + 0.5, tujuan.getY(), tujuan.getZ() + 0.5,
                Set.<Relative>of(), player.getYRot(), 0.0f, true);
    }
}
