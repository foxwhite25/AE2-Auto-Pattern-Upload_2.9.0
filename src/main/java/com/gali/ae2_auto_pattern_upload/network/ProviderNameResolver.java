package com.gali.ae2_auto_pattern_upload.network;

import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.util.IInterfaceViewable;
import appeng.helpers.ICustomNameObject;
import appeng.parts.AEBasePart;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

/**
 * Resolves provider names exactly like the AE2 Interface Terminal: custom name first,
 * then the localized raw name plus the adjacent-machine suffix.
 */
final class ProviderNameResolver {
    private ProviderNameResolver() {
    }

    static String resolve(Object displayObject, ICraftingProvider provider) {
        Object namedObject = provider instanceof IInterfaceViewable ? provider : displayObject;
        String customName = resolveCustomName(namedObject);
        if (customName == null && namedObject != displayObject) {
            customName = resolveCustomName(displayObject);
        }
        if (customName != null) {
            return customName;
        }
        if (namedObject instanceof IInterfaceViewable) {
            String interfaceName = resolveInterfaceName((IInterfaceViewable)namedObject);
            if (isUsefulName(interfaceName)) {
                return interfaceName.trim();
            }
        }
        String name = "Crafting Provider";
        if (displayObject instanceof TileEntity) {
            TileEntity tile = (TileEntity)displayObject;
            try {
                if (tile.getBlockType() != null) {
                    name = tile.getBlockType().getLocalizedName();
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            if (displayObject instanceof IInventory) {
                IInventory inv = (IInventory)displayObject;
                try {
                    if (inv.hasCustomInventoryName()) {
                        name = inv.getInventoryName();
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            }
        }
        if (displayObject instanceof AEBasePart) {
            AEBasePart part = (AEBasePart)displayObject;
            try {
                String partName = part.getCustomName();
                if (partName != null && !partName.trim().isEmpty()) {
                    name = partName;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return name;
    }

    /**
     * Mirrors GuiInterfaceTerminal.translateRawName: localize the raw name, with
     * raw + ".name" as a second lookup, then append the adjacent-machine suffix.
     */
    private static String resolveInterfaceName(IInterfaceViewable view) {
        String name = localizeRawName(view.getRawName(), view.getDisplayRep());
        try {
            IChatComponent suffix = view.getNameSuffix();
            if (suffix != null) {
                name = name + suffix.getUnformattedText();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return name;
    }

    private static String localizeRawName(String rawName, ItemStack displayRep) {
        if (rawName == null || rawName.isEmpty()) {
            return "";
        }
        if (StatCollector.canTranslate(rawName)) {
            return StatCollector.translateToLocal(rawName);
        }
        String nameKey = rawName + ".name";
        if (StatCollector.canTranslate(nameKey)) {
            return StatCollector.translateToLocal(nameKey);
        }
        if (displayRep != null) {
            try {
                return displayRep.getDisplayName();
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return StatCollector.translateToFallback(rawName);
    }

    private static boolean isUsefulName(String name) {
        if (name == null) {
            return false;
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        return !"N/A".equalsIgnoreCase(trimmed) && !"Nothing".equalsIgnoreCase(trimmed)
            && !"Crafting Provider".equalsIgnoreCase(trimmed);
    }

    private static String resolveCustomName(Object machine) {
        if (!(machine instanceof ICustomNameObject)) {
            return null;
        }
        try {
            ICustomNameObject named = (ICustomNameObject)machine;
            if (!named.hasCustomName()) {
                return null;
            }
            String name = named.getCustomName();
            if (name == null) {
                return null;
            }
            name = name.trim();
            return name.isEmpty() ? null : name;
        }
        catch (Throwable throwable) {
            return null;
        }
    }
}
