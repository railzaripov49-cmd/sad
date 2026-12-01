package com.railzaripov.sandevistan;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.util.math.Box;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SandevistanMod implements ModInitializer {
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();
    private static final int DURATION_TICKS = 8 * 20;
    private static final int COOLDOWN_TICKS = 20 * 20;
    private static final double RANGE = 12.0;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("sandevistan")
                .executes(context -> activate(context.getSource().getPlayer()))
            )
        );
    }

    private static int activate(ServerPlayerEntity player) {
        long now = player.getWorld().getTime();
        long readyAt = COOLDOWNS.getOrDefault(player.getUuid(), 0L);

        if (now < readyAt) {
            long seconds = (readyAt - now + 19) / 20;
            player.sendMessage(net.minecraft.text.Text.literal(
                "§bSandevistan §7перезаряжается: §f" + seconds + " сек."), true);
            return 0;
        }

        COOLDOWNS.put(player.getUuid(), now + COOLDOWN_TICKS);

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, DURATION_TICKS, 2, false, false, true));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, DURATION_TICKS, 1, false, false, true));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, DURATION_TICKS, 0, false, false, true));

        Box area = player.getBoundingBox().expand(RANGE);
        for (LivingEntity entity : player.getWorld().getEntitiesByClass(
                LivingEntity.class, area, entity -> entity != player && entity.isAlive())) {
            entity.addStatusEffect(new StatusEffectInstance(
                StatusEffects.SLOWNESS, DURATION_TICKS, 3, false, false, true));
        }

        player.sendMessage(net.minecraft.text.Text.literal("§b⚡ SANDEVISTAN ACTIVATED"), true);
        return Command.SINGLE_SUCCESS;
    }
}
