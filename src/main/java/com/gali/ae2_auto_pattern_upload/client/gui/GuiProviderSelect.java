/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.GuiTextField
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.util.StatCollector
 */
package com.gali.ae2_auto_pattern_upload.client.gui;

import com.gali.ae2_auto_pattern_upload.network.ModNetwork;
import com.gali.ae2_auto_pattern_upload.network.UploadPatternPacket;
import com.gali.ae2_auto_pattern_upload.util.RecipeNameUtil;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

public class GuiProviderSelect
extends GuiScreen {
    private static final int BUTTON_PREV = 100;
    private static final int BUTTON_NEXT = 101;
    private static final int BUTTON_RELOAD = 102;
    private static final int BUTTON_ADD = 103;
    private static final int BUTTON_DELETE = 104;
    private static final int BUTTON_CLOSE = 105;
    private static final int ENTRY_BUTTON_BASE = 200;
    private static final int PAGE_SIZE = 6;
    private final GuiScreen parent;
    private final List<Long> ids;
    private final List<String> names;
    private final List<Integer> emptySlots;
    private final List<GroupEntry> groups = new ArrayList<GroupEntry>();
    private final List<GroupEntry> filtered = new ArrayList<GroupEntry>();
    private GuiTextField searchBox;
    private GuiTextField mappingField;
    private String query = "";
    private int page = 0;
    private boolean needsRefresh = false;
    private String lastAddedMappingName = null;
    private String lastRawRecipeId = null;

    public GuiProviderSelect(List<Long> ids, List<String> names, List<Integer> emptySlots) {
        this(null, ids, names, emptySlots);
    }

    public GuiProviderSelect(GuiScreen parent, List<Long> ids, List<String> names, List<Integer> emptySlots) {
        String rawId;
        this.parent = parent;
        this.ids = ids == null ? new ArrayList<Long>() : new ArrayList<Long>(ids);
        this.names = names == null ? new ArrayList<String>() : new ArrayList<String>(names);
        this.emptySlots = emptySlots == null ? new ArrayList<Integer>() : new ArrayList<Integer>(emptySlots);
        String recent = RecipeNameUtil.getLastRecipeName();
        if (recent != null && !recent.isEmpty()) {
            this.query = recent;
        }
        if ((rawId = RecipeNameUtil.getLastRawRecipeId()) != null && !rawId.isEmpty()) {
            this.lastRawRecipeId = rawId;
        }
        RecipeNameUtil.clearLastRecipeName();
        this.buildGroups();
        this.applyFilter();
    }

    private void buildGroups() {
        LinkedHashMap<String, GroupEntry> map = new LinkedHashMap<String, GroupEntry>();
        for (int i = 0; i < this.names.size(); ++i) {
            String name = this.names.get(i);
            long id = this.ids.get(i);
            int slots = this.emptySlots.get(i);
            GroupEntry entry = (GroupEntry)map.get(name);
            if (entry == null) {
                entry = new GroupEntry();
                entry.name = name;
                map.put(name, entry);
            }
            ++entry.count;
            entry.totalSlots += Math.max(0, slots);
            if (slots <= entry.bestSlots && entry.id != 0L) continue;
            entry.bestSlots = Math.max(0, slots);
            entry.id = id;
        }
        this.groups.clear();
        this.groups.addAll(map.values());
    }

    private void applyFilter() {
        this.filtered.clear();
        String q = this.query == null ? "" : this.query.trim().toLowerCase();
        for (GroupEntry entry : this.groups) {
            if (!q.isEmpty() && !entry.name.toLowerCase().contains(q)) continue;
            this.filtered.add(entry);
        }
        if (!q.isEmpty() && this.filtered.isEmpty()) {
            this.filtered.addAll(this.groups);
        }
    }

    /**
     * Returns the only option the picker would offer, or null when there is a real choice.
     * Uses the same filtered groups as the visible list so a recipe-name query can narrow
     * the network down to one target.
     */
    public Long getSoleValidTargetId() {
        Long target = null;
        for (GroupEntry entry : this.filtered) {
            if (entry.totalSlots <= 0) continue;
            if (target != null) return null;
            target = entry.id;
        }
        return target;
    }

    public void initGui() {
        this.buttonList.clear();
        int centerX = this.width / 2;
        int startY = this.height / 2 - 70;
        if (this.searchBox == null) {
            this.searchBox = new GuiTextField(this.fontRendererObj, centerX - 120, startY - 25, 240, 18);
            this.searchBox.setMaxStringLength(64);
        } else {
            this.searchBox.xPosition = centerX - 120;
            this.searchBox.yPosition = startY - 25;
        }
        this.searchBox.setText(this.query);
        int navY = startY + 150 + 10;
        if (this.mappingField == null) {
            this.mappingField = new GuiTextField(this.fontRendererObj, centerX - 240, navY + 30, 180, 18);
            this.mappingField.setMaxStringLength(64);
        } else {
            this.mappingField.xPosition = centerX - 240;
            this.mappingField.yPosition = navY + 30;
        }
        int start = this.page * 6;
        int end = Math.min(start + 6, this.filtered.size());
        for (int i = start; i < end; ++i) {
            int localIndex = i - start;
            GroupEntry entry = this.filtered.get(i);
            String label = this.buildLabel(entry);
            GuiButton button = new GuiButton(200 + localIndex, centerX - 120, startY + localIndex * 25, 240, 20, label);
            if (entry.totalSlots <= 0) {
                button.enabled = false;
            }
            this.buttonList.add(button);
        }
        GuiButton prevBtn = new GuiButton(100, centerX - 60, navY, 20, 20, "<");
        GuiButton nextBtn = new GuiButton(101, centerX + 40, navY, 20, 20, ">");
        prevBtn.enabled = this.page > 0;
        nextBtn.enabled = (this.page + 1) * 6 < this.filtered.size();
        this.buttonList.add(prevBtn);
        this.buttonList.add(nextBtn);
        GuiButton addBtn = new GuiButton(103, centerX - 50, navY + 30, 50, 20, this.translate("gui.ae2_auto_pattern_upload.add"));
        GuiButton reloadBtn = new GuiButton(102, centerX + 10, navY + 30, 60, 20, this.translate("gui.ae2_auto_pattern_upload.reload"));
        GuiButton delBtn = new GuiButton(104, centerX + 80, navY + 30, 50, 20, this.translate("gui.ae2_auto_pattern_upload.delete"));
        GuiButton closeBtn = new GuiButton(105, centerX + 140, navY + 30, 60, 20, this.translate("gui.cancel"));
        this.buttonList.add(addBtn);
        this.buttonList.add(reloadBtn);
        this.buttonList.add(delBtn);
        this.buttonList.add(closeBtn);
    }

    private String buildLabel(GroupEntry entry) {
        return entry.name + " x" + entry.count + " - (" + entry.totalSlots + ")";
    }

    protected void actionPerformed(GuiButton button) {
        if (button == null || !button.enabled) {
            return;
        }
        int start = this.page * 6;
        if (button.id >= 200 && button.id < 206) {
            int idx = start + (button.id - 200);
            if (idx >= 0 && idx < this.filtered.size()) {
                long providerId = this.filtered.get((int)idx).id;
                this.handleSelect(providerId);
            }
            return;
        }
        switch (button.id) {
            case 100: {
                this.changePage(-1);
                break;
            }
            case 101: {
                this.changePage(1);
                break;
            }
            case 102: {
                this.reloadMappings();
                break;
            }
            case 103: {
                this.addMappingFromUI();
                break;
            }
            case 104: {
                this.deleteMappingFromUI();
                break;
            }
            case 105: {
                this.mc.displayGuiScreen(this.parent);
            }
        }
    }

    protected void handleSelect(long providerId) {
        ModNetwork.CHANNEL.sendToServer((IMessage)new UploadPatternPacket(providerId));
        this.restoreParentScreen();
    }

    private void changePage(int delta) {
        int newPage = this.page + delta;
        if (newPage < 0) {
            return;
        }
        if (newPage * 6 >= this.filtered.size()) {
            return;
        }
        this.page = newPage;
        this.needsRefresh = true;
    }

    private void reloadMappings() {
        RecipeNameUtil.reloadMappings();
        if (this.lastAddedMappingName != null && !this.lastAddedMappingName.isEmpty()) {
            this.query = this.lastAddedMappingName;
            this.page = 0;
        }
        this.applyFilter();
        this.needsRefresh = true;
        this.sendClientMessage(this.translate("ae2_auto_pattern_upload.info.mappings_reloaded"));
    }

    private void addMappingFromUI() {
        String key = this.lastRawRecipeId != null && !this.lastRawRecipeId.isEmpty() ? this.lastRawRecipeId : (this.query == null ? "" : this.query.trim());
        String value = this.mappingField == null ? "" : this.mappingField.getText().trim();
        String string = value;
        if (key.isEmpty()) {
            this.sendClientMessage(this.translate("ae2_auto_pattern_upload.info.enter_keyword"));
            return;
        }
        if (value.isEmpty()) {
            this.sendClientMessage(this.translate("ae2_auto_pattern_upload.info.enter_mapping_name"));
            return;
        }
        if (RecipeNameUtil.addOrUpdateMapping(key, value)) {
            this.sendClientMessage(String.format(this.translate("ae2_auto_pattern_upload.info.mapping_added"), key, value));
            this.lastAddedMappingName = value;
            this.query = value;
            if (this.searchBox != null) {
                this.searchBox.setText(value);
            }
            RecipeNameUtil.reloadMappings();
            this.applyFilter();
            this.needsRefresh = true;
        } else {
            this.sendClientMessage(this.translate("ae2_auto_pattern_upload.info.mapping_add_failed"));
        }
    }

    private void deleteMappingFromUI() {
        String value = this.mappingField == null ? "" : this.mappingField.getText().trim();
        String string = value;
        if (value.isEmpty()) {
            this.sendClientMessage(this.translate("ae2_auto_pattern_upload.info.enter_mapping_delete"));
            return;
        }
        int removed = RecipeNameUtil.removeMappingsByCnValue(value);
        if (removed > 0) {
            this.sendClientMessage(String.format(this.translate("ae2_auto_pattern_upload.info.mapping_deleted"), removed));
            RecipeNameUtil.reloadMappings();
            this.applyFilter();
            this.needsRefresh = true;
        } else {
            this.sendClientMessage(this.translate("ae2_auto_pattern_upload.info.mapping_not_found"));
        }
    }

    private void sendClientMessage(String msg) {
        if (this.mc != null && this.mc.thePlayer != null && msg != null && !msg.isEmpty()) {
            this.mc.thePlayer.addChatMessage((IChatComponent)new ChatComponentText(msg));
        }
    }

    public void updateScreen() {
        if (this.searchBox != null) {
            this.searchBox.updateCursorCounter();
        }
        if (this.mappingField != null) {
            this.mappingField.updateCursorCounter();
        }
        if (this.needsRefresh) {
            this.needsRefresh = false;
            this.initGui();
        }
    }

    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        try {
            super.mouseClicked(mouseX, mouseY, mouseButton);
        }
        catch (Exception exception) {
            // empty catch block
        }
        if (this.searchBox != null) {
            this.searchBox.mouseClicked(mouseX, mouseY, mouseButton);
        }
        if (this.mappingField != null) {
            this.mappingField.mouseClicked(mouseX, mouseY, mouseButton);
        }
        if (mouseButton == 1 && this.searchBox != null && this.isPointInRegion(this.searchBox.xPosition, this.searchBox.yPosition, this.searchBox.width, this.searchBox.height, mouseX, mouseY)) {
            if (!this.searchBox.getText().isEmpty()) {
                this.searchBox.setText("");
                this.query = "";
                this.page = 0;
                this.applyFilter();
                this.needsRefresh = true;
            }
            return;
        }
    }

    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == 1 || keyCode == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
            this.restoreParentScreen();
            return;
        }
        boolean handled = false;
        if (this.searchBox != null && this.searchBox.textboxKeyTyped(typedChar, keyCode)) {
            String newQuery = this.searchBox.getText();
            if (!Objects.equals(newQuery, this.query)) {
                this.query = newQuery;
                this.page = 0;
                this.applyFilter();
                this.needsRefresh = true;
            }
            handled = true;
        }
        if (this.mappingField != null && this.mappingField.textboxKeyTyped(typedChar, keyCode)) {
            handled = true;
        }
        if (!handled) {
            super.keyTyped(typedChar, keyCode);
        }
    }

    private boolean isPointInRegion(int x, int y, int width, int height, int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        String title = this.translate("ae2_auto_pattern_upload.select_provider");
        this.fontRendererObj.drawStringWithShadow(title, this.width / 2 - this.fontRendererObj.getStringWidth(title) / 2, this.height / 2 - 130, 0xFFFFFF);
        if (this.searchBox != null) {
            this.searchBox.drawTextBox();
        }
        if (this.mappingField != null) {
            this.mappingField.drawTextBox();
        }
        String mappingLabel = this.translate("gui.ae2_auto_pattern_upload.mapping_label");
        this.fontRendererObj.drawString(mappingLabel, this.mappingField.xPosition - this.fontRendererObj.getStringWidth(mappingLabel) - 4, this.mappingField.yPosition + 2, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    public boolean doesGuiPauseGame() {
        return false;
    }

    private void restoreParentScreen() {
        if (this.mc != null) {
            this.mc.displayGuiScreen(this.parent);
        }
    }

    protected String translate(String key) {
        return StatCollector.translateToLocal((String)key);
    }

    private static class GroupEntry {
        long id;
        String name;
        int totalSlots;
        int count;
        int bestSlots;

        private GroupEntry() {
        }
    }
}

