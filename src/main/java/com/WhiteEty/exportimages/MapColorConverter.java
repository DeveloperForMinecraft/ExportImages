package com.WhiteEty.exportimages;

import net.minecraft.block.material.MaterialColor;

final class MapColorConverter {
    private MapColorConverter() {
    }

    static int toArgb(int colorIndex) {
        if (colorIndex <= 0) {
            return 0x00000000;
        }

        MaterialColor materialColor = MaterialColor.MATERIAL_COLORS[colorIndex / 4];
        if (materialColor == null) {
            return 0x00000000;
        }

        int rgb = materialColor.calculateRGBColor(colorIndex % 4);
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return 0xFF000000 | (b << 16) | (g << 8) | r;
    }
}
