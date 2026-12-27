package com.example.echocompass.item;

import com.example.echocompass.data.DeathDataState;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class EchoCompassItem extends Item {
    public EchoCompassItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient() && user instanceof ServerPlayerEntity player) {
            ServerWorld serverWorld = player.getServerWorld();
            DeathDataState state = DeathDataState.get(serverWorld);
            NbtCompound data = state.getDeath(player.getUuid());

            // Игрок ещё не умирал
            if (data == null) {
                player.sendMessage(
                        Text.translatable("message.echocompass.no_death")
                                .formatted(Formatting.YELLOW),
                        true
                );
                return TypedActionResult.success(stack, false);
            }

            String savedDim = data.getString("dim");
            String currentDim = serverWorld.getRegistryKey().getValue().toString();

            // Смерть была в другом измерении
            if (!savedDim.equals(currentDim)) {
                player.sendMessage(
                        Text.translatable("message.echocompass.other_dimension")
                                .formatted(Formatting.RED),
                        true
                );
                return TypedActionResult.success(stack, false);
            }

            double x = data.getDouble("x");
            double y = data.getDouble("y");
            double z = data.getDouble("z");

            player.teleport(serverWorld, x, y, z, player.getYaw(), player.getPitch());
            serverWorld.playSound(
                    null, BlockPos.ofFloored(x, y, z),
                    SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                    SoundCategory.PLAYERS, 1.0f, 1.0f
            );
            player.sendMessage(
                    Text.translatable("message.echocompass.teleported")
                            .formatted(Formatting.GREEN),
                    true
            );
        }

        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world,
                              List<Text> tooltip, TooltipContext context) {
        tooltip.add(
                Text.translatable("item.echocompass.echo_compass.tooltip")
                        .formatted(Formatting.GRAY)
        );
    }
}
