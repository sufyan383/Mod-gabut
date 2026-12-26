package com.gabut;

import java.util.Set;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.phys.AABB;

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
    private static final BlockPos RUMAH = new BlockPos(0, 4, 0);
    private static final BlockPos PINTU = new BlockPos(1, 5, 8);
    private static final String FASE = "gabut_fase;";
    private static final String MONSTER = "gabut_monster";
    private static final int WAKTU_KELUAR = 1800;  // 90 detik
    private static final int SEHARI = 24000;       // 20 menit
    private static final Map<UUID, ServerBossEvent> BAR = new HashMap<>();

    public static void register() {
        // hancurin Blok Mimpi = masuk
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, be) -> {
            if (state.is(GabutMod.BLOK_MIMPI) && player instanceof ServerPlayer sp && level.dimension() != MIMPI) {
                masuk(sp, pos);
            }
        });
        // dunia mimpi gak bisa dirusak (kecuali creative)
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, be) ->
                level.dimension() != MIMPI || player.isCreative());
        ServerTickEvents.END_SERVER_TICK.register(DuniaMimpi::tik);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> BAR.clear());
        // buka pintu dari DALAM rumah = bangun
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (player instanceof ServerPlayer sp && level.dimension() == MIMPI
                    && level.getBlockState(hit.getBlockPos()).getBlock() instanceof DoorBlock
                    && diDalam(sp)) {
                if (fase(sp)[0] == 2) {
                    sp.displayClientMessage(Component.literal("Pintunya terkunci... tunggu sampai besok."), true);
                    return InteractionResult.FAIL;
                }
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
                if (sp.level().dimension() == MIMPI) {
                    if (fase(sp)[0] == 2) sp.displayClientMessage(Component.literal("Kamu terjebak, tunggu besok."), false);
                    else pulang(sp);
                }
                return 1;
            }));
        });
    }

    private static void masuk(ServerPlayer player, BlockPos asal) {
        ServerLevel mimpi = player.level().getServer().getLevel(MIMPI);
        if (mimpi == null) return;
        player.getTags().stream().filter(t -> t.startsWith(TAG)).toList().forEach(player::removeTag);
        player.addTag(TAG + asal.getX() + ";" + asal.getY() + ";" + asal.getZ());
        setFase(player, 0, 0);
        // rumah dibikin ulang (loot terisi lagi) kalau gak ada orang di dalam
        if (mimpi.players().isEmpty()) bangunRumah(mimpi);
        player.teleportTo(mimpi, -5.5, 5.0, 8.5, Set.<Relative>of(), -90.0f, 0.0f, true);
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
        setFase(player, 0, 0);
        player.teleportTo(dunia, tujuan.getX() + 0.5, tujuan.getY(), tujuan.getZ() + 0.5,
                Set.<Relative>of(), player.getYRot(), 0.0f, true);
    }

    private static void bangunRumah(ServerLevel mimpi) {
        for (Mob m : monster(mimpi)) m.discard();
        // bersihin bangunan lama
        for (BlockPos pos : BlockPos.betweenClosed(-8, 4, -4, 16, 20, 22)) {
            mimpi.setBlock(pos, pos.getY() == 4 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        }
        mimpi.getStructureManager().get(Identifier.withDefaultNamespace("village/plains/houses/plains_library_1")).ifPresent(t ->
                t.placeInWorld(mimpi, RUMAH, RUMAH,
                        new StructurePlaceSettings().addProcessor(JigsawReplacementProcessor.INSTANCE), mimpi.getRandom(), 2));
        peti(mimpi, new BlockPos(4, 5, 2), Direction.SOUTH);
        peti(mimpi, new BlockPos(4, 5, 14), Direction.NORTH);
    }

    private static void peti(ServerLevel level, BlockPos pos, Direction arah) {
        level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, arah), 2);
        if (level.getBlockEntity(pos) instanceof RandomizableContainer peti) {
            peti.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, GabutMod.id("chests/mimpi")));
        }
    }

    private static boolean diDalam(ServerPlayer p) {
        return p.getX() > 2.0 && p.getX() < 10.0 && p.getZ() > 1.5 && p.getZ() < 15.5;
    }

    // {fase, sisa tick}: 0 = di luar, 1 = waktu keluar, 2 = terjebak
    private static int[] fase(ServerPlayer p) {
        for (String t : p.getTags()) {
            if (t.startsWith(FASE)) {
                String[] a = t.split(";");
                return new int[]{Integer.parseInt(a[1]), Integer.parseInt(a[2])};
            }
        }
        return new int[]{0, 0};
    }

    private static void setFase(ServerPlayer p, int fase, int sisa) {
        p.getTags().stream().filter(t -> t.startsWith(FASE)).toList().forEach(p::removeTag);
        p.addTag(FASE + fase + ";" + sisa);
    }

    private static List<Mob> monster(ServerLevel level) {
        return level.getEntitiesOfClass(Mob.class, new AABB(-32, 0, -32, 48, 64, 48), m -> m.getTags().contains(MONSTER));
    }

    private static void tik(MinecraftServer server) {
        // hapus bar pemain yang udah keluar
        BAR.entrySet().removeIf(e -> {
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            if (p != null && p.level().dimension() == MIMPI && fase(p)[0] != 0) return false;
            e.getValue().removeAllPlayers();
            return true;
        });
        ServerLevel mimpi = server.getLevel(MIMPI);
        if (mimpi == null) return;
        for (ServerPlayer p : List.copyOf(mimpi.players())) {
            if (!p.isAlive()) continue;
            int[] f = fase(p);
            if (f[0] == 0) {
                if (diDalam(p)) {
                    tutupPintu(mimpi);
                    setFase(p, 1, WAKTU_KELUAR);
                    p.displayClientMessage(Component.literal("Pintu tertutup... keluar sebelum waktunya habis!"), false);
                }
                continue;
            }
            int sisa = f[1] - 1;
            if (sisa > 0) {
                setFase(p, f[0], sisa);
            } else if (f[0] == 1) {
                setFase(p, 2, SEHARI);
                tutupPintu(mimpi);
                munculkanMonster(mimpi, p);
                p.displayClientMessage(Component.literal("Waktu habis! Monster Mimpi menjebakmu sehari."), false);
            } else {
                for (Mob m : monster(mimpi)) m.discard();
                setFase(p, 1, WAKTU_KELUAR);
                p.displayClientMessage(Component.literal("Pagi datang! Cepat keluar lewat pintu."), false);
            }
            ServerBossEvent bar = BAR.computeIfAbsent(p.getUUID(), id -> new ServerBossEvent(Component.empty(),
                    BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS));
            if (!bar.getPlayers().contains(p)) {
                bar.removeAllPlayers();
                bar.addPlayer(p);
            }
            int[] now = fase(p);
            int total = now[0] == 1 ? WAKTU_KELUAR : SEHARI;
            int detik = now[1] / 20;
            bar.setName(Component.literal((now[0] == 1 ? "Waktu keluar " : "Terjebak, besok dalam ")
                    + detik / 60 + ":" + String.format("%02d", detik % 60)));
            bar.setColor(now[0] == 1 ? BossEvent.BossBarColor.PINK : BossEvent.BossBarColor.PURPLE);
            bar.setProgress(Math.min(1.0f, (float) now[1] / total));
        }
    }

    private static void tutupPintu(ServerLevel level) {
        BlockState state = level.getBlockState(PINTU);
        if (state.getBlock() instanceof DoorBlock pintu) pintu.setOpen(null, level, state, PINTU, false);
    }

    private static void munculkanMonster(ServerLevel level, ServerPlayer target) {
        for (int i = 0; i < 2; i++) {
            var m = EntityType.VEX.create(level, EntitySpawnReason.EVENT);
            if (m == null) continue;
            m.snapTo(target.getX() + i * 2 - 1, target.getY() + 2, target.getZ(), 0.0f, 0.0f);
            m.setCustomName(Component.literal("Monster Mimpi"));
            m.setPersistenceRequired();
            m.addTag(MONSTER);
            level.addFreshEntity(m);
            m.setTarget(target);
        }
    }
}
