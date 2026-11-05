/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.NetworkRegistry
 *  cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper
 *  cpw.mods.fml.relauncher.Side
 */
package com.gali.ae2_auto_pattern_upload.network;

import com.gali.ae2_auto_pattern_upload.network.ProvidersListS2CPacket;
import com.gali.ae2_auto_pattern_upload.network.RequestProvidersListPacket;
import com.gali.ae2_auto_pattern_upload.network.UploadPatternPacket;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public final class ModNetwork {
    public static final String CHANNEL_ID = "ae2apu";
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("ae2apu");
    private static int discriminator = 0;

    private ModNetwork() {
    }

    public static void registerPackets() {
        CHANNEL.registerMessage(RequestProvidersListPacket.Handler.class, RequestProvidersListPacket.class, discriminator++, Side.SERVER);
        CHANNEL.registerMessage(ProvidersListS2CPacket.Handler.class, ProvidersListS2CPacket.class, discriminator++, Side.CLIENT);
        CHANNEL.registerMessage(UploadPatternPacket.Handler.class, UploadPatternPacket.class, discriminator++, Side.SERVER);
    }
}

