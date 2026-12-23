package ru.burhelper;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Locale;

/** Collects a client-only 3x3 block-plane preview. It never sends packets or mines blocks. */
public final class BurHelperRenderer {
    private BurHelperRenderer() {}

    public static void register() {
        WorldRenderEvents.END_EXTRACTION.register(context -> collectOverlay());
    }

    private static void collectOverlay() {
        Minecraft client = Minecraft.getInstance();
        if (!BurHelperConfig.enabled || client.player == null || client.level == null
                || client.levelRenderer == null || client.screen != null) return;

        ItemStack held = client.player.getMainHandItem();
        if (!hasBurThreeByThree(held)) return;
        if (!(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;

        BlockPos center = hit.getBlockPos();
        Direction.Axis normal = hit.getDirection().getAxis();
        GizmoStyle style = new GizmoStyle(
                BurHelperConfig.strokeArgb(),
                2.0f,
                BurHelperConfig.fillEnabled ? BurHelperConfig.fillArgb() : 0x00000000
        );

        // The per-frame collector is opened by LevelRenderer for this render pass.
        // A separate scope here makes the collector available to Gizmos.cuboid().
        try (Gizmos.TemporaryCollection ignored = client.levelRenderer.collectPerFrameGizmos()) {
            for (int horizontal = -1; horizontal <= 1; horizontal++) {
                for (int vertical = -1; vertical <= 1; vertical++) {
                    BlockPos target = switch (normal) {
                        case X -> center.offset(0, vertical, horizontal);
                        case Y -> center.offset(horizontal, 0, vertical);
                        case Z -> center.offset(horizontal, vertical, 0);
                    };
                    // A tiny inset avoids z-fighting with the block faces.
                    Gizmos.cuboid(new AABB(target).inflate(-0.003), style);
                }
            }
        }
    }

    public static boolean hasBurThreeByThree(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null || lore.lines().isEmpty()) return false;

        StringBuilder description = new StringBuilder();
        for (Component line : lore.lines()) {
            description.append(line.getString().toLowerCase(Locale.ROOT)).append(' ');
        }

        String text = description.toString()
                .replace('х', 'x')
                .replace('×', 'x')
                .replaceAll("\\s+", " ");
        return text.contains("бур") && (text.contains("3x3") || text.contains("копает 3"));
    }
}
