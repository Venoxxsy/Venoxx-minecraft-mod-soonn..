package com.example.darkhorror;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Jab player sone ki koshish kare to scary glitchy text + sound + andhera. */
public final class SleepScare {
    private SleepScare() {}

    private static final Map<UUID, Integer> ACTIVE = new HashMap<>();

    // Glitchy versions of the text (edit kar sakte ho)
    private static final String[] GLITCH = {
            "YOU CAN'T SLEEP!",
            "Y0U C4N'T SL33P!",
            "YOU CAN'T SLEEP!",
            "YOU CAN'T S L E E P",
            "Y O U  C A N ' T  S L E E P !",
            "YOU CAN'T SLEEP!"
    };

    public static void start(ServerPlayer p) {
        ACTIVE.put(p.getUUID(), HorrorConfig.SLEEP_SCARE_TICKS);

        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20, 0, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, HorrorConfig.SLEEP_SCARE_TICKS + 40, 0, false, false));

        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENDERMAN_STARE, SoundSource.HOSTILE, 1.0f, 0.5f);
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.0f, 1.0f);

        sendTitle(p, HorrorConfig.SLEEP_TITLE);
    }

    public static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) return;
        Iterator<Map.Entry<UUID, Integer>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> e = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            int left = e.getValue() - 1;
            if (p == null || left <= 0) {
                it.remove();
                continue;
            }
            e.setValue(left);
            if (left % 4 == 0) {
                int idx = (HorrorConfig.SLEEP_SCARE_TICKS - left) / 4;
                sendTitle(p, GLITCH[idx % GLITCH.length]);
            }
            if (left == HorrorConfig.SLEEP_SCARE_TICKS / 2) {
                p.level().playSound(null, p.getX(), p.getY(), p.getZ(),SoundEvents.WARDEN_NEARBY_CLOSEST, SoundSource.HOSTILE, 0.8f, 1.0f);
            }
        }
    }

    private static void sendTitle(ServerPlayer p, String title) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(0, 10, 5));
        p.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.literal(HorrorConfig.SLEEP_SUBTITLE).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)));
        p.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal(title).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
    }
}
