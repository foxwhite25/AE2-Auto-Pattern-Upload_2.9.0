/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  appeng.api.networking.crafting.ICraftingProvider
 */
package com.gali.ae2_auto_pattern_upload.network;

import appeng.api.networking.crafting.ICraftingProvider;

final class CraftingProviderResolver {
    private CraftingProviderResolver() {
    }

    static ICraftingProvider resolve(Object machine) {
        if (machine instanceof ICraftingProvider) {
            return (ICraftingProvider)machine;
        }
        Object metaTile = CraftingProviderResolver.resolveMetaTile(machine);
        if (metaTile instanceof ICraftingProvider) {
            return (ICraftingProvider)metaTile;
        }
        return null;
    }

    static Object resolveDisplayObject(Object machine, ICraftingProvider provider) {
        if (provider != machine) {
            return provider;
        }
        Object metaTile = CraftingProviderResolver.resolveMetaTile(machine);
        if (metaTile != null) {
            return metaTile;
        }
        return machine;
    }

    private static Object resolveMetaTile(Object machine) {
        if (machine == null) {
            return null;
        }
        try {
            return machine.getClass().getMethod("getMetaTileEntity", new Class[0]).invoke(machine, new Object[0]);
        }
        catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}

