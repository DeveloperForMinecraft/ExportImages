package com.WhiteEty.exportimages;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.item.ItemFrameEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.storage.MapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MapExporter {
    private static final Logger LOGGER = LogManager.getLogger("ExportImages");
    private static final int MAP_SIZE = 128;

    private MapExporter() {
    }

    public static void export() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }

        BlockPos min = SelectionManager.getMin();
        BlockPos max = SelectionManager.getMax();
        AxisAlignedBB box = new AxisAlignedBB(
                min.getX(), min.getY(), min.getZ(),
                max.getX() + 1.0D, max.getY() + 1.0D, max.getZ() + 1.0D
        );

        List<ItemFrameEntity> frames = mc.level.getEntitiesOfClass(ItemFrameEntity.class, box);
        List<MapFrame> mapFrames = new ArrayList<>();

        for (ItemFrameEntity frame : frames) {
            ItemStack stack = frame.getItem();
            if (!(stack.getItem() instanceof FilledMapItem)) {
                continue;
            }

            MapData mapData = FilledMapItem.getSavedData(stack, mc.level);
            if (mapData == null || mapData.colors == null) {
                continue;
            }

            mapFrames.add(new MapFrame(frame, mapData));
        }

        if (mapFrames.isEmpty()) {
            sendMessage(mc, "§c[ExportImages] В выделенной области не найдено карт в рамках.");
            return;
        }

        Direction wallFacing = detectDominantFacing(mapFrames);
        List<MapFrame> wallFrames = new ArrayList<>();
        for (MapFrame frame : mapFrames) {
            if (frame.facing == wallFacing) {
                wallFrames.add(frame);
            }
        }

        if (wallFrames.isEmpty()) {
            wallFrames = mapFrames;
            wallFacing = mapFrames.get(0).facing;
        }

        if (wallFrames.size() < mapFrames.size()) {
            sendMessage(mc, "§e[ExportImages] Найдено несколько стен. Экспортируется стена, смотрящая на §f" + wallFacing.getName());
        }

        try {
            Path outputPath = stitchAndSave(wallFrames, wallFacing);
            sendMessage(mc, "§a[ExportImages] Сохранено: §f" + wallFrames.size() + " §aкарт(ы) -> §f" + outputPath);
        } catch (IOException e) {
            LOGGER.error("Не удалось сохранить PNG", e);
            sendMessage(mc, "§c[ExportImages] Ошибка при сохранении файла. Подробности в логах.");
        }
    }

    private static Path stitchAndSave(List<MapFrame> frames, Direction facing) throws IOException {
        int minPrimary = frames.stream().mapToInt(f -> getPrimary(f.pos, facing)).min().orElse(0);
        int maxPrimary = frames.stream().mapToInt(f -> getPrimary(f.pos, facing)).max().orElse(0);
        int minSecondary = frames.stream().mapToInt(f -> getSecondary(f.pos, facing)).min().orElse(0);
        int maxSecondary = frames.stream().mapToInt(f -> getSecondary(f.pos, facing)).max().orElse(0);

        int columns = maxPrimary - minPrimary + 1;
        int rows = maxSecondary - minSecondary + 1;
        int width = columns * MAP_SIZE;
        int height = rows * MAP_SIZE;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for (MapFrame frame : frames) {
            int primary = getPrimary(frame.pos, facing);
            int secondary = getSecondary(frame.pos, facing);
            boolean invertX = (facing == Direction.NORTH || facing == Direction.EAST);
            int col = invertX ? (maxPrimary - primary) : (primary - minPrimary);
            int row = maxSecondary - secondary;
            drawMap(image, frame.mapData, col * MAP_SIZE, row * MAP_SIZE);
        }

        String timestamp = FileManager.createTimestamp();
        String serverAddress = FileManager.getServerAddress();
        Path outputPath = FileManager.resolveOutputPath(serverAddress, "map_export_" + timestamp);
        ImageIO.write(image, "png", outputPath.toFile());
        return outputPath;
    }

    private static void drawMap(BufferedImage image, MapData mapData, int offsetX, int offsetY) {
        byte[] colors = mapData.colors;
        for (int y = 0; y < MAP_SIZE; y++) {
            for (int x = 0; x < MAP_SIZE; x++) {
                int colorIndex = colors[x + y * MAP_SIZE] & 0xFF;
                int rgb = MapColorConverter.toArgb(colorIndex);
                image.setRGB(offsetX + x, offsetY + y, rgb);
            }
        }
    }

    private static int getPrimary(BlockPos pos, Direction facing) {
        if (facing.getAxis() == Direction.Axis.Y) {
            return pos.getX();
        }
        if (facing.getAxis() == Direction.Axis.Z) {
            return pos.getX();
        }
        return pos.getZ();
    }

    private static int getSecondary(BlockPos pos, Direction facing) {
        if (facing.getAxis() == Direction.Axis.Y) {
            return pos.getZ();
        }
        return pos.getY();
    }

    private static Direction detectDominantFacing(List<MapFrame> frames) {
        Map<Direction, Integer> counts = new EnumMap<>(Direction.class);
        for (MapFrame frame : frames) {
            counts.merge(frame.facing, 1, Integer::sum);
        }

        return counts.entrySet().stream()
                .max(Comparator.comparingInt(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .orElse(Direction.NORTH);
    }

    private static void sendMessage(Minecraft mc, String message) {
        mc.player.displayClientMessage(new StringTextComponent(message), false);
    }

    private static final class MapFrame {
        private final BlockPos pos;
        private final Direction facing;
        private final MapData mapData;

        private MapFrame(ItemFrameEntity frame, MapData mapData) {
            this.pos = frame.getPos();
            this.facing = frame.getDirection();
            this.mapData = mapData;
        }
    }
}
