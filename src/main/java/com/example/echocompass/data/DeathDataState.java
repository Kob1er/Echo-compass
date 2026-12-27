package com.example.echocompass.data;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DeathDataState extends PersistentState {
    private final Map<UUID, NbtCompound> deaths = new HashMap<>();

    public static final PersistentState.Type<DeathDataState> TYPE =
            new PersistentState.Type<>(
                    DeathDataState::new,
                    DeathDataState::fromNbt,
                    null
            );

    public DeathDataState() {
    }

    /** Получить хранилище (всегда из Overworld — оно глобальное). */
    public static DeathDataState get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager()
                .getOrCreate(TYPE, "echocompass_deaths");
    }

    public void setDeath(UUID playerId, double x, double y, double z, String dimension) {
        NbtCompound data = new NbtCompound();
        data.putDouble("x", x);
        data.putDouble("y", y);
        data.putDouble("z", z);
        data.putString("dim", dimension);
        deaths.put(playerId, data);
        markDirty();
    }

    public NbtCompound getDeath(UUID playerId) {
        return deaths.get(playerId);
    }

    public static DeathDataState fromNbt(NbtCompound nbt) {
        DeathDataState state = new DeathDataState();
        NbtList list = nbt.getList("Deaths", NbtList.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound entry = list.getCompound(i);
            UUID id = entry.getUuid("UUID");
            NbtCompound data = entry.getCompound("Data");
            state.deaths.put(id, data);
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList list = new NbtList();
        for (Map.Entry<UUID, NbtCompound> e : deaths.entrySet()) {
            NbtCompound entry = new NbtCompound();
            entry.putUuid("UUID", e.getKey());
            entry.put("Data", e.getValue());
            list.add(entry);
        }
        nbt.put("Deaths", list);
        return nbt;
    }
}
