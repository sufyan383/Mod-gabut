package com.gabut.client;

import com.gabut.DuniaMimpi;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.LevelLoadingScreen;

// Ganti tampilan "loading terrain" pas masuk/keluar dunia mimpi
public class LayarMimpi {
    private static boolean tadiDiMimpi = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null) tadiDiMimpi = false;
            else if (!(client.screen instanceof LevelLoadingScreen)) tadiDiMimpi = client.level.dimension() == DuniaMimpi.MIMPI;
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof LevelLoadingScreen)) return;
            ScreenEvents.afterRender(screen).register((s, g, mouseX, mouseY, delta) -> {
                boolean keMimpi = client.level != null && client.level.dimension() == DuniaMimpi.MIMPI;
                if (!keMimpi && !tadiDiMimpi) return;
                g.fillGradient(0, 0, s.width, s.height, 0xFF2A1650, 0xFFD58AC8);
                long waktu = System.currentTimeMillis();
                for (int i = 0; i < 60; i++) { // bintang kelap-kelip
                    int x = (i * 137) % Math.max(1, s.width);
                    int y = (i * 71) % Math.max(1, s.height);
                    if ((waktu / 200 + i) % 7 != 0) g.fill(x, y, x + 2, y + 2, 0xFFFFF6C8);
                }
                g.drawCenteredString(client.font, keMimpi ? "Kamu mulai bermimpi..." : "Kamu terbangun...",
                        s.width / 2, s.height / 2, 0xFFFFFFFF);
            });
        });
    }
}
