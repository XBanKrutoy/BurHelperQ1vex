package ru.burhelper;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class BurHelperRenderer {
    private BurHelperRenderer() {}

    public static void register() {
        // 1.21.11 uses the vanilla Gizmos pipeline for debug/world overlays.
        WorldRenderEvents.END_EXTRACTION.register(context -> collectOverlay());
    }

    private static void collectOverlay() {
        Minecraft client = Minecraft.getInstance();
        if (!BurHelperConfig.enabled || client.player == null || client.level == null || client.screen != null) return;
        if (!hasBur(client.player.getMainHandItem())) return;
        if (!(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;

        BlockPos center = hit.getBlockPos();
        Direction.Axis faceAxis = hit.getDirection().getAxis();
        int stroke = 0xFF000000 | (BurHelperConfig.red() << 16) | (BurHelperConfig.green() << 8) | BurHelperConfig.blue();
        int alpha = Math.max(1, Math.min(255, Math.round((100 - BurHelperConfig.transparency) * 2.55f)));
        int fill = (alpha << 24) | (BurHelperConfig.red() << 16) | (BurHelperConfig.green() << 8) | BurHelperConfig.blue();
        GizmoStyle style = BurHelperConfig.fillEnabled
                ? GizmoStyle.filledAndStroked(stroke, 2.0f, fill)
                : GizmoStyle.stroke(stroke, 2.0f);

        // The level renderer exposes a scoped collector for per-frame debug gizmos.
        try (Gizmos.TemporaryCollection ignored = client.levelRenderer.collectPerFrameGizmos()) {
            for (int u = -1; u <= 1; u++) {
                for (int v = -1; v <= 1; v++) {
                    BlockPos pos = switch (faceAxis) {
                        case X -> center.offset(0, u, v);
                        case Y -> center.offset(u, 0, v);
                        case Z -> center.offset(u, v, 0);
                    };
                    Gizmos.cuboid(new AABB(pos).inflate(-0.006), style);
                }
            }
        }
    }

    private static boolean hasBur(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return false;
        StringBuilder text = new StringBuilder();
        for (Component line : lore.lines()) text.append(line.getString().toLowerCase()).append(' ');
        String value = text.toString();
        return value.contains("бур") && (value.contains("3x3") || value.contains("3х3") || value.contains("копает 3"));
    }
}
