package com.example.echocompass.event;

import com.example.echocompass.data.DeathDataState;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class DeathHandler {
    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayerEntity player) {
                ServerWorld world = player.getServerWorld();
                DeathDataState state = DeathDataState.get(world);
                state.setDeath(
                        player.getUuid(),
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        world.getRegistryKey().getValue().toString()
                );
            }
        });
    }
}
