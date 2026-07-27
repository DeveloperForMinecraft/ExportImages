package com.WhiteEty.exportimages;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FileManager {

    public static Path resolveOutputPath(String serverAddress, String timestamp) throws IOException {
        Path gameDir = Minecraft.getInstance().gameDirectory.toPath();
        Path root = gameDir.resolve("exported_images");
        Path serverDir = root.resolve(sanitize(serverAddress));
        Files.createDirectories(serverDir);
        return serverDir.resolve(timestamp + ".png");
    }

    public static String createTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date());
    }

    private static String sanitize(String address) {
        return address.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    public static String getServerAddress() {
        Minecraft mc = Minecraft.getInstance();
        ServerData serverData = mc.getCurrentServer();
        if (serverData != null && serverData.ip != null) {
            return serverData.ip;
        }
        return "singleplayer";
    }
}
