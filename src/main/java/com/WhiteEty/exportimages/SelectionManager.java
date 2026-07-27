package com.WhiteEty.exportimages;

import net.minecraft.util.math.BlockPos;

public class SelectionManager {
    private static BlockPos pos1;
    private static BlockPos pos2;

    public static void setPos1(BlockPos pos) {
        pos1 = pos;
    }

    public static void setPos2(BlockPos pos) {
        pos2 = pos;
    }

    public static BlockPos getPos1() {
        return pos1;
    }

    public static BlockPos getPos2() {
        return pos2;
    }

    public static boolean isComplete() {
        return pos1 != null && pos2 != null;
    }

    public static BlockPos getMin() {
        return new BlockPos(
                Math.min(pos1.getX(), pos2.getX()),
                Math.min(pos1.getY(), pos2.getY()),
                Math.min(pos1.getZ(), pos2.getZ())
        );
    }

    public static BlockPos getMax() {
        return new BlockPos(
                Math.max(pos1.getX(), pos2.getX()),
                Math.max(pos1.getY(), pos2.getY()),
                Math.max(pos1.getZ(), pos2.getZ())
        );
    }

    public static void clear() {
        pos1 = null;
        pos2 = null;
    }
}
