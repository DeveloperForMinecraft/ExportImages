package com.WhiteEty.exportimages;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;

public final class RaycastHelper {
    private static final double MAX_REACH = 512.0D;

    private RaycastHelper() {
    }

    public static BlockPos getTargetedBlock(Minecraft mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.level == null) {
            return null;
        }

        RayTraceResult hit = player.pick(MAX_REACH, 1.0F, false);
        if (hit.getType() != RayTraceResult.Type.BLOCK) {
            return null;
        }

        return ((BlockRayTraceResult) hit).getBlockPos();
    }
}
