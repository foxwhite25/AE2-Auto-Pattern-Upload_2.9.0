/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.event.FMLInitializationEvent
 */
package com.gali.ae2_auto_pattern_upload;

import com.gali.ae2_auto_pattern_upload.CommonProxy;
import com.gali.ae2_auto_pattern_upload.client.event.GuiUploadButtonHandler;
import com.gali.ae2_auto_pattern_upload.client.event.KeyInputHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;

public class ClientProxy
extends CommonProxy {
    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        GuiUploadButtonHandler.register();
        KeyInputHandler.register();
    }
}

