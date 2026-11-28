package com.example.darkhorror;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Dynamic light: player ke sir ki jagah ek invisible LIGHT block lagta hai
 * jab wo light wali cheez pakde. Jab hilta hai to block hat ke aage lag jata hai.
 */
public final class DynamicLights {
    private DynamicLights() {}

    private record Placed(ResourceKey<Level> dim, BlockPos pos) {}

    private static final Map<UUID, Placed> PLACED = new HashMap<>();

    /** Kaunsi item kitni light de. Yahan aur items add kar sakte ho. */
    private static final Map<Item, Integer> LIGHT_ITEMS = new HashMap<>();
    static {
        LIGHT_ITEMS.put(Items.TORCH, 14);
        LIGHT_ITEMS.put(Items.SOUL_TORCH, 10);
        LIGHT_ITEMS.put(Items.REDSTONE_TORCH, 7);
        LIGHT_ITEMS.put(Items.LANTERN, 15);
        LIGHT_ITEMS.put(Items.SOUL_LANTERN, 10);
        LIGHT_ITEMS.put(Items.GLOWSTONE, 15);
        LIGHT_ITEMS.put(Items.SEA_LANTERN, 15);
        LIGHT_ITEMS.put(Items.SHROOMLIGHT, 15);
        LIGHT_ITEMS.put(Items.JACK_O_LANTERN, 15);
        LIGHT_ITEMS.put(Items.END_ROD, 14);
        LIGHT_ITEMS.put(Items.CAMPFIRE, 15);
        LIGHT_ITEMS.put(Items.SOUL_CAMPFIRE, 10);
        LIGHT_ITEMS.put(Items.LAVA_BUCKET, 15);
        LIGHT_ITEMS.put(Items.OCHRE_FROGLIGHT, 15);
        LIGHT_ITEMS.put(Items.VERDANT_FROGLIGHT, 15);
        LIGHT_ITEMS.put(Items.PEARLESCENT_FROGLIGHT, 15);
        LIGHT_ITEMS.put(Items.CRYING_OBSIDIAN, 10);
        LIGHT_ITEMS.put(Items.MAGMA_BLOCK, 3);
        LIGHT_ITEMS.put(Items.CANDLE, 3);
        LIGHT_ITEMS.put(Items.GLOW_BERRIES, 14);
    }

    private static int lightOf(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        return LIGHT_ITEMS.getOrDefault(stack.getItem(), 0);
    }

    public static void tick(MinecraftServer server) {
        // offline players ka light hatao
        Iterator<Map.Entry<UUID, Placed>> it = PLACED.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Placed> e = it.next();
            if (server.getPlayerList().getPlayer(e.getKey()) == null) {
                removeBlock(server, e.getValue());
                it.remove();
            }
        }

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            int level = Math.max(lightOf(p.getMainHandItem()), lightOf(p.getOffhandItem()));
            update(server, p, level);
        }
    }

    private static void update(MinecraftServer server, ServerPlayer p, int lightLevel) {
        Level world = p.level();
        Placed old = PLACED.get(p.getUUID());
        BlockPos target = p.blockPosition().above();

        if (old != null) {
            boolean same = old.dim().equals(world.dimension()) && old.pos().equals(target);
            if (lightLevel <= 0 || !same) {
                removeBlock(server, old);
                PLACED.remove(p.getUUID());
                old = null;
            } else {
                // same jagah: bas level update karo
                BlockState cur = world.getBlockState(target);
                if (cur.is(Blocks.LIGHT)) {
                    if (cur.getValue(BlockStateProperties.LEVEL) != lightLevel) {
                        world.setBlock(target, lightState(lightLevel), 3);
                    }
                    return;
                } else {
                    PLACED.remove(p.getUUID());
                    old = null;
                }
            }
        }

        if (lightLevel > 0 && world.getBlockState(target).isAir()) {
            world.setBlock(target, lightState(lightLevel), 3);
            PLACED.put(p.getUUID(), new Placed(world.dimension(), target));
        }
    }

    private static BlockState lightState(int level) {
        return Blocks.LIGHT.defaultBlockState().setValue(BlockStateProperties.LEVEL, level);
    }

    private static void removeBlock(MinecraftServer server, Placed placed) {
        Level world = server.getLevel(placed.dim());
        if (world == null) return;
        if (world.getBlockState(placed.pos()).is(Blocks.LIGHT)) {
            world.setBlock(placed.pos(), Blocks.AIR.defaultBlockState(), 3);
        }
    }

    public static void removeAll(MinecraftServer server) {
        for (Placed p : PLACED.values()) {
            removeBlock(server, p);
        }
        PLACED.clear();
    }
}
