package com.example.darkhorror;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class DarkHorrorMod implements ModInitializer {
    public static final String MOD_ID = "darkhorror";

    @Override
    public void onInitialize() {
        // Sleep block
        if (HorrorConfig.BLOCK_SLEEPING) {
            EntitySleepEvents.ALLOW_SLEEPING.register((player, sleepingPos) -> {
                if (player instanceof ServerPlayer sp) {
                    SleepScare.start(sp);
                }
                return new Player.BedSleepingProblem(Component.literal(HorrorConfig.SLEEP_TITLE));
            });
        }

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            SleepScare.tick(server);
            if (HorrorConfig.DYNAMIC_LIGHT) {
                DynamicLights.tick(server);
            }
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(DynamicLights::removeAll);
    }
}
