package com.example.darkhorror;

import java.util.Random;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public class DarkHorrorClient implements ClientModInitializer {
    private static final Random RNG = new Random();

    private static float dark = HorrorConfig.DAY_DARKNESS;
    private static float scary = 0f;
    private static int ticks = 0;
    private static int faceLeft = 0;
    private static int faceCooldown = 0;
    private static float faceX = 0.5f;
    private static float faceY = 0.5f;
    private static boolean heartbeatPlayed = false;

    @Override
    public void onInitializeClient() {
        if (HorrorConfig.BLACK_LOADING_SCREEN) {
            ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
                if (isLoadingScreen(screen)) {
                    ScreenEvents.afterRender(screen).register((s, g, mx, my, dt) ->
                            g.fill(0, 0, s.width, s.height, 0xFF000000));
                }
            });
        }
        ClientTickEvents.END_CLIENT_TICK.register(DarkHorrorClient::tick);
        HudRenderCallback.EVENT.register(DarkHorrorClient::render);
    }

    private static boolean isLoadingScreen(Screen s) {
        return s instanceof LevelLoadingScreen
                || s instanceof ProgressScreen
                || s instanceof GenericMessageScreen;
    }

    // ------------------------------------------------------------------ TICK
    private static void tick(Minecraft mc) {
        ticks++;
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            dark = HorrorConfig.DAY_DARKNESS;
            scary = 0f;
            faceLeft = 0;
            return;
        }

        int light = mc.level.getMaxLocalRawBrightness(p.blockPosition().above());

        float target = HorrorConfig.DAY_DARKNESS
                + (HorrorConfig.MAX_DARKNESS - HorrorConfig.DAY_DARKNESS) * (1f - light / 15f);
        dark += (target - dark) * 0.05f;

        boolean inScary = light <= HorrorConfig.SCARY_LIGHT_LEVEL;
        scary = inScary ? Math.min(1f, scary + 0.02f) : Math.max(0f, scary - 0.05f);

        if (scary > 0.6f && !heartbeatPlayed) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, 1.0f, 1.0f));
            heartbeatPlayed = true;
        }
        if (scary < 0.1f) heartbeatPlayed = false;

        // Smiley face event
        if (faceCooldown > 0) faceCooldown--;
        if (faceLeft > 0) {
            faceLeft--;
        } else if (light <= HorrorConfig.FACE_LIGHT_LEVEL && faceCooldown == 0
                && RNG.nextInt(Math.max(1, HorrorConfig.FACE_CHANCE)) == 0) {
            faceLeft = HorrorConfig.FACE_DURATION_TICKS;
            faceCooldown = HorrorConfig.FACE_COOLDOWN_TICKS;
            faceX = 0.25f + RNG.nextFloat() * 0.5f;
            faceY = 0.30f + RNG.nextFloat() * 0.35f;
        }

        // Screen shake (camera hilta hai)
        if (scary > 0.3f && mc.screen == null && HorrorConfig.SHAKE_STRENGTH > 0f) {
            float s = scary * HorrorConfig.SHAKE_STRENGTH;
            p.setYRot(p.getYRot() + (RNG.nextFloat() - 0.5f) * 2.0f * s);
            p.setXRot(Mth.clamp(p.getXRot() + (RNG.nextFloat() - 0.5f) * 1.5f * s, -90f, 90f));
        }
    }

    // ---------------------------------------------------------------- RENDER
    private static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;

        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();

        // 1) Fog / dhundh
        int fogA = (int) (HorrorConfig.FOG_STRENGTH * 255f * (0.7f + 0.3f * (dark / Math.max(0.01f, HorrorConfig.MAX_DARKNESS))));
        g.fill(0, 0, w, h, argb(fogA, 140, 140, 150));

        // 2) Andhera
        g.fill(0, 0, w, h, argb((int) (dark * 255f), 0, 0, 0));

        // 3) Kono me red-dark blurry vignette
        float vStrength = HorrorConfig.VIGNETTE_STRENGTH * (0.6f + 0.4f * scary);
        int steps = 18;
        int step = Math.max(2, Math.min(w, h) / 60);
        for (int i = 0; i < steps; i++) {
            float t = 1f - i / (float) steps;
            int a = (int) (255f * vStrength * t * t * 0.9f);
            int c = argb(a, 70, 0, 0);
            g.fill(i * step, 0, (i + 1) * step, h, c);
            g.fill(w - (i + 1) * step, 0, w - i * step, h, c);
            g.fill(0, i * step, w, (i + 1) * step, c);
            g.fill(0, h - (i + 1) * step, w, h - i * step, c);
        }

        // 4) Glitch bars
        if (scary > 0.15f) {
            int n = (int) (scary * 8f);
            for (int i = 0; i < n; i++) {
                int y = RNG.nextInt(h);
                int bh = 2 + RNG.nextInt(10);
                int x = RNG.nextInt(Math.max(1, w / 2));
                int bw = w / 4 + RNG.nextInt(Math.max(1, w / 2));
                int col = switch (RNG.nextInt(3)) {
                    case 0 -> argb(70, 255, 0, 0);
                    case 1 -> argb(60, 0, 255, 255);
                    default -> argb(50, 255, 255, 255);
                };
                g.fill(x, y, x + bw, y + bh, col);
            }
            if (scary > 0.5f && RNG.nextInt(30) == 0) {
                g.fill(0, 0, w, h, argb(200, 0, 0, 0)); // black flash
            }
        }

        // 5) Scary smiley face
        if (faceLeft > 0) {
            int size = (int) (Math.min(w, h) * 0.45f);
            int a = 60 + RNG.nextInt(160);
            drawFace(g, (int) (faceX * w), (int) (faceY * h), size, a);
        }

        // 6) RUN! text
        if (scary > 0.5f && ((ticks / 5) % 4 != 3)) {
            float scale = 6f;
            int ox = RNG.nextInt(7) - 3;
            int oy = RNG.nextInt(7) - 3;
            var pose = g.pose();
            pose.pushMatrix();
            pose.translate(w / 2f + ox, h / 2f + oy);
            pose.scale(scale, scale);
            String text = HorrorConfig.RUN_TEXT;
            g.drawString(mc.font, text, -mc.font.width(text) / 2, -mc.font.lineHeight / 2, 0xFFFF0000, true);
            pose.popMatrix();
        }
    }

    /** Creepy smiley: chamakti aankhein + badi toothy muskaan, sirf rectangles se bana hai. */
    private static void drawFace(GuiGraphics g, int cx, int cy, int s, int a) {
        int white = argb(a, 235, 235, 225);
        int black = argb(a, 0, 0, 0);

        // Aankhein
        int ew = Math.max(2, (int) (s * 0.14f));
        int eh = Math.max(2, (int) (s * 0.22f));
        int ex = (int) (s * 0.30f);
        int ey = (int) (s * 0.25f);
        for (int side = -1; side <= 1; side += 2) {
            int x = cx + side * ex - ew / 2;
            int y = cy - ey;
            g.fill(x, y, x + ew, y + eh, white);
            int pw = Math.max(1, ew / 4);
            g.fill(x + ew / 2 - pw / 2, y + eh / 2 - pw, x + ew / 2 + pw / 2, y + eh / 2 + pw, black);
        }

        // Muskaan (kinare upar, beech neeche) + daant
        int cols = 40;
        int colW = Math.max(1, (int) Math.ceil(s / (float) cols));
        int thick = Math.max(3, (int) (s * 0.10f));
        for (int i = -cols / 2; i <= cols / 2; i++) {
            float t = (i * i) / (float) ((cols / 2) * (cols / 2));
            int x = cx + (int) (i * s / (float) cols);
            int y = cy + (int) (s * 0.12f + (1f - t) * s * 0.20f);
            g.fill(x, y, x + colW, y + thick, (i % 3 == 0) ? black : white);
        }
    }

    private static int argb(int a, int r, int gr, int b) {
        a = Mth.clamp(a, 0, 255);
        return (a << 24) | (r << 16) | (gr << 8) | b;
    }
}
