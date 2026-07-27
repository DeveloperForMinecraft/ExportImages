package com.WhiteEty.exportimages;

import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ClientCommandHandler {

    @SubscribeEvent
    public void onClientChat(ClientChatEvent event) {
        String message = event.getMessage().trim();
        String lower = message.toLowerCase();

        if (!lower.startsWith("//")) {
            return;
        }

        event.setCanceled(true);
        addToChatHistory(message);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        if (lower.equals("//spos1")) {
            BlockPos pos = RaycastHelper.getTargetedBlock(mc);
            if (pos == null) {
                sendMessage(mc, "§c[ExportImages] Наведите прицел на блок.");
                return;
            }
            SelectionManager.setPos1(pos);
            sendMessage(mc, "§a[ExportImages] Позиция 1: §f" + formatPos(pos));
            return;
        }

        if (lower.equals("//spos2")) {
            BlockPos pos = RaycastHelper.getTargetedBlock(mc);
            if (pos == null) {
                sendMessage(mc, "§c[ExportImages] Наведите прицел на блок.");
                return;
            }
            SelectionManager.setPos2(pos);
            sendMessage(mc, "§a[ExportImages] Позиция 2: §f" + formatPos(pos));
            return;
        }

        if (lower.equals("//sexport")) {
            if (!SelectionManager.isComplete()) {
                sendMessage(mc, "§c[ExportImages] Сначала выделите область: //spos1 и //spos2");
                return;
            }
            MapExporter.export();
            return;
        }

        if (lower.equals("//sclear")) {
            SelectionManager.clear();
            sendMessage(mc, "§e[ExportImages] Выделение сброшено.");
            return;
        }

        if (lower.equals("//shelp") || lower.equals("//exportimages")) {
            printHelp(mc);
            return;
        }

        sendMessage(mc, "§c[ExportImages] Неизвестная команда. Введите //shelp");
    }

    private static void printHelp(Minecraft mc) {
        sendMessage(mc, "§6[ExportImages] Команды:");
        sendMessage(mc, "§e//spos1 §7- первая точка (блок под прицелом)");
        sendMessage(mc, "§e//spos2 §7- вторая точка (блок под прицелом)");
        sendMessage(mc, "§e//sexport §7- собрать карты в области и сохранить PNG");
        sendMessage(mc, "§e//sclear §7- сбросить выделение");
        sendMessage(mc, "§e//shelp §7- эта справка");
    }

    private static String formatPos(BlockPos pos) {
        return pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
    }

    private static void sendMessage(Minecraft mc, String message) {
        mc.player.displayClientMessage(new StringTextComponent(message), false);
    }

    private void addToChatHistory(String message) {
        Minecraft mc = Minecraft.getInstance();
        try {
            if (mc.gui != null && mc.gui.getChat().getRecentChat() != null) {
                mc.gui.getChat().getRecentChat().add(message);
            }
        } catch (Throwable ignored) {
        }
    }
}
