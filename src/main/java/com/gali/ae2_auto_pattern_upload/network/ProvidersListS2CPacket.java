/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 */
package com.gali.ae2_auto_pattern_upload.network;

import com.gali.ae2_auto_pattern_upload.client.gui.GuiProviderSelect;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

public class ProvidersListS2CPacket
implements IMessage {
    private List<Long> ids;
    private List<String> names;
    private List<Integer> emptySlots;

    public ProvidersListS2CPacket() {
        this.ids = new ArrayList<Long>();
        this.names = new ArrayList<String>();
        this.emptySlots = new ArrayList<Integer>();
    }

    public ProvidersListS2CPacket(List<Long> ids, List<String> names, List<Integer> emptySlots) {
        this.ids = ids;
        this.names = names;
        this.emptySlots = emptySlots;
    }

    public void fromBytes(ByteBuf buf) {
        int size = buf.readInt();
        this.ids = new ArrayList<Long>(size);
        this.names = new ArrayList<String>(size);
        this.emptySlots = new ArrayList<Integer>(size);
        for (int i = 0; i < size; ++i) {
            this.ids.add(buf.readLong());
            this.names.add(this.readString(buf));
            this.emptySlots.add(buf.readInt());
        }
    }

    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.ids.size());
        for (int i = 0; i < this.ids.size(); ++i) {
            buf.writeLong(this.ids.get(i).longValue());
            this.writeString(buf, this.names.get(i));
            buf.writeInt(this.emptySlots.get(i).intValue());
        }
    }

    private void writeString(ByteBuf buf, String str) {
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        buf.writeShort(bytes.length);
        buf.writeBytes(bytes);
    }

    private String readString(ByteBuf buf) {
        short len = buf.readShort();
        byte[] bytes = new byte[len];
        buf.readBytes(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static class Handler
    implements IMessageHandler<ProvidersListS2CPacket, IMessage> {
        public IMessage onMessage(final ProvidersListS2CPacket message, MessageContext ctx) {
            Minecraft minecraft = Minecraft.getMinecraft();
            minecraft.func_152344_a(new Runnable(){

                @Override
                public void run() {
                    int validIndex = -1;
                    int validCount = 0;
                    for (int i = 0; i < message.emptySlots.size(); ++i) {
                        if (message.emptySlots.get(i) <= 0) continue;
                        validIndex = i;
                        if (++validCount > 1) break;
                    }
                    if (validCount == 1) {
                        ModNetwork.CHANNEL.sendToServer((IMessage)new UploadPatternPacket(message.ids.get(validIndex).longValue()));
                        return;
                    }
                    GuiScreen current = Minecraft.getMinecraft().currentScreen;
                    Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new GuiProviderSelect(current, message.ids, message.names, message.emptySlots));
                }
            });
            return null;
        }
    }
}

