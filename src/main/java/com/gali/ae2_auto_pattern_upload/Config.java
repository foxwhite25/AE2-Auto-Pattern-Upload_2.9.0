/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.config.Configuration
 */
package com.gali.ae2_auto_pattern_upload;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public class Config {
    public static String greeting = "Hello World";

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);
        greeting = configuration.getString("greeting", "general", greeting, "How shall I greet?");
        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}

