/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  appeng.client.gui.implementations.GuiPatternTerm
 *  appeng.client.gui.implementations.GuiPatternTermEx
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.inventory.GuiContainer
 *  net.minecraftforge.client.event.GuiScreenEvent$ActionPerformedEvent$Pre
 *  net.minecraftforge.client.event.GuiScreenEvent$InitGuiEvent$Post
 *  net.minecraftforge.common.MinecraftForge
 */
package com.gali.ae2_auto_pattern_upload.client.event;

import appeng.client.gui.implementations.GuiPatternTerm;
import appeng.client.gui.implementations.GuiPatternTermEx;
import com.gali.ae2_auto_pattern_upload.MyMod;
import com.gali.ae2_auto_pattern_upload.network.ModNetwork;
import com.gali.ae2_auto_pattern_upload.network.RequestProvidersListPacket;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import java.lang.reflect.Field;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;

public class GuiUploadButtonHandler {
    public static final int BUTTON_UPLOAD_ID = 999;
    private GuiButton uploadButton;

    public static void register() {
        MinecraftForge.EVENT_BUS.register((Object)new GuiUploadButtonHandler());
    }

    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        int ySize;
        int guiTop;
        int guiLeft;
        GuiScreen gui = event.gui;
        if (gui == null) {
            return;
        }
        if (!(gui instanceof GuiPatternTerm) && !(gui instanceof GuiPatternTermEx)) {
            return;
        }
        if (!(gui instanceof GuiContainer)) {
            return;
        }
        GuiContainer container = (GuiContainer)gui;
        try {
            // Production uses SRG field names; the MCP aliases only exist in a dev workspace.
            guiLeft = GuiUploadButtonHandler.getGuiField(container, "guiLeft", "field_147003_i");
            guiTop = GuiUploadButtonHandler.getGuiField(container, "guiTop", "field_147009_r");
            ySize = GuiUploadButtonHandler.getGuiField(container, "ySize", "field_147000_g");
        }
        catch (ReflectiveOperationException e) {
            MyMod.LOG.error("Could not read pattern terminal GUI bounds; skipping upload button", (Throwable)e);
            return;
        }
        int encodeButtonX = guiLeft + 147;
        int encodeButtonY = guiTop + ySize - 142;
        int uploadBtnWidth = 12;
        int uploadBtnHeight = 12;
        int uploadBtnX = encodeButtonX - uploadBtnWidth;
        int uploadBtnY = encodeButtonY + 2;
        this.uploadButton = new GuiButton(999, uploadBtnX, uploadBtnY, uploadBtnWidth, uploadBtnHeight, "\u2191");
        event.buttonList.add(this.uploadButton);
    }

    private static int getGuiField(GuiContainer gui, String mcpName, String srgName) throws ReflectiveOperationException {
        for (Class<?> type = gui.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (String name : new String[]{mcpName, srgName}) {
                try {
                    Field field = type.getDeclaredField(name);
                    field.setAccessible(true);
                    return field.getInt(gui);
                }
                catch (NoSuchFieldException noSuchFieldException) {
                }
            }
        }
        throw new NoSuchFieldException(mcpName + " / " + srgName);
    }

    @SubscribeEvent
    public void onActionPerformed(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (event.button == null || this.uploadButton == null) {
            return;
        }
        if (event.button == this.uploadButton) {
            ModNetwork.CHANNEL.sendToServer((IMessage)new RequestProvidersListPacket());
            event.setCanceled(true);
        }
    }
}

