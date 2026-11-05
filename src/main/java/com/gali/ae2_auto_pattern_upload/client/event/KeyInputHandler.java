/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  codechicken.nei.guihook.GuiContainerManager
 *  codechicken.nei.guihook.IContainerInputHandler
 *  net.minecraft.client.gui.GuiTextField
 *  net.minecraft.client.gui.inventory.GuiContainer
 *  net.minecraft.item.ItemStack
 */
package com.gali.ae2_auto_pattern_upload.client.event;

import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.guihook.IContainerInputHandler;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public class KeyInputHandler
implements IContainerInputHandler {
    private static final int KEY_F = 33;

    public static void register() {
        GuiContainerManager.addInputHandler((IContainerInputHandler)new KeyInputHandler());
    }

    public boolean keyTyped(GuiContainer gui, char keyChar, int keyCode) {
        if (keyCode != 33) {
            return false;
        }
        if (!this.isAE2Gui(gui)) {
            return false;
        }
        Object searchField = this.findSearchField(gui);
        if (searchField == null) {
            return false;
        }
        if (this.isSearchFieldFocused(searchField)) {
            return false;
        }
        ItemStack stackUnderMouse = GuiContainerManager.getStackMouseOver((GuiContainer)gui);
        if (stackUnderMouse == null) {
            return false;
        }
        String itemName = stackUnderMouse.getDisplayName();
        if (itemName == null || itemName.isEmpty()) {
            return false;
        }
        return this.setSearchText(searchField, itemName);
    }

    public void onKeyTyped(GuiContainer gui, char keyChar, int keyID) {
    }

    public boolean lastKeyTyped(GuiContainer gui, char keyChar, int keyCode) {
        return false;
    }

    public void onMouseClicked(GuiContainer gui, int mousex, int mousey, int button) {
    }

    public boolean mouseClicked(GuiContainer gui, int mousex, int mousey, int button) {
        return false;
    }

    public void onMouseUp(GuiContainer gui, int mousex, int mousey, int button) {
    }

    public void onMouseDragged(GuiContainer gui, int mousex, int mousey, int button, long heldTime) {
    }

    public void onMouseScrolled(GuiContainer gui, int mousex, int mousey, int scrolled) {
    }

    public boolean mouseScrolled(GuiContainer gui, int mousex, int mousey, int scrolled) {
        return false;
    }

    private boolean isAE2Gui(GuiContainer gui) {
        if (gui == null) {
            return false;
        }
        String className = gui.getClass().getName();
        return className.startsWith("appeng.") || className.startsWith("com.glodblock.");
    }

    private Object findSearchField(GuiContainer gui) {
        for (Class<?> clazz = gui.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            for (Field field : clazz.getDeclaredFields()) {
                try {
                    String fieldName = field.getName().toLowerCase();
                    if (!fieldName.contains("search") || !field.getType().getName().contains("TextField")) continue;
                    field.setAccessible(true);
                    Object value = field.get(gui);
                    if (value == null) continue;
                    return value;
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            }
        }
        return null;
    }

    private boolean isSearchFieldFocused(Object searchField) {
        try {
            if (searchField instanceof GuiTextField) {
                return ((GuiTextField)searchField).isFocused();
            }
            Method isFocused = searchField.getClass().getMethod("isFocused", new Class[0]);
            return (Boolean)isFocused.invoke(searchField, new Object[0]);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private boolean setSearchText(Object searchField, String text) {
        try {
            if (searchField instanceof GuiTextField) {
                ((GuiTextField)searchField).setText(text);
                return true;
            }
            Method setText = searchField.getClass().getMethod("setText", String.class);
            setText.invoke(searchField, text);
            return true;
        }
        catch (Throwable throwable) {
            return false;
        }
    }
}

