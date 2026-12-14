package com.example.envat;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Set;

public class EnvatMod implements ClientModInitializer {

    private static boolean enabled = false;
    private static final Queue<Integer> queue = new ArrayDeque<>();

    private static final Set<String> KEEP = Set.of(
            "end_crystal", "obsidian", "respawn_anchor", "glowstone",
            "ender_pearl", "experience_bottle", "totem_of_undying",
            "crossbow", "arrow", "spectral_arrow", "tipped_arrow",
            "shield", "cobweb", "mace", "elytra", "firework_rocket"
    );

    private static boolean keep(ItemStack s) {
        String id = Registries.ITEM.getId(s.getItem()).getPath();
        return KEEP.contains(id)
                || id.endsWith("_axe")
                || id.endsWith("_pickaxe")
                || id.endsWith("_sword")
                || id.endsWith("_spear")
                || id.endsWith("shulker_box");
    }

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
            dispatcher.register(ClientCommandManager.literal("envat").executes(ctx -> {
                enabled = true;
                ctx.getSource().sendFeedback(Text.literal("§aEnvanter butonu açıldı."));
                return Command.SINGLE_SUCCESS;
            }));
            dispatcher.register(ClientCommandManager.literal("envatma").executes(ctx -> {
                enabled = false;
                ctx.getSource().sendFeedback(Text.literal("§cEnvanter butonu kapatıldı."));
                return Command.SINGLE_SUCCESS;
            }));
        });

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (enabled && screen instanceof InventoryScreen) {
                Screens.getButtons(screen).add(
                        ButtonWidget.builder(Text.literal("Gereksiz Eşyaları At"), b -> fill(client))
                                .dimensions(w / 2 - 70, 4, 140, 20)
                                .build());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (queue.isEmpty() || client.player == null || client.interactionManager == null) return;
            int slot = queue.poll();
            client.interactionManager.clickSlot(
                    client.player.playerScreenHandler.syncId,
                    slot, 1, SlotActionType.THROW, client.player);
        });
    }

    private static void fill(MinecraftClient client) {
        if (client.player == null) return;
        queue.clear();
        for (int i = 9; i <= 44; i++) {
            ItemStack s = client.player.playerScreenHandler.getSlot(i).getStack();
            if (!s.isEmpty() && !keep(s)) queue.add(i);
        }
    }
}
