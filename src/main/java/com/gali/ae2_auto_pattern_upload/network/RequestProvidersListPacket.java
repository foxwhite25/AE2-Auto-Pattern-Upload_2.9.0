/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  appeng.api.networking.IGrid
 *  appeng.api.networking.IGridHost
 *  appeng.api.networking.IGridNode
 *  appeng.api.networking.IMachineSet
 *  appeng.api.networking.crafting.ICraftingProvider
 *  appeng.api.networking.security.IActionHost
 *  appeng.api.util.IInterfaceViewable
 *  appeng.container.implementations.ContainerPatternTerm
 *  appeng.container.implementations.ContainerPatternTermEx
 *  appeng.parts.AEBasePart
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.inventory.Container
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.tileentity.TileEntity
 */
package com.gali.ae2_auto_pattern_upload.network;

import appeng.api.networking.IGrid;
import appeng.api.networking.IGridHost;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IMachineSet;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.security.IActionHost;
import appeng.api.util.IInterfaceViewable;
import appeng.container.implementations.ContainerPatternTerm;
import appeng.container.implementations.ContainerPatternTermEx;
import appeng.helpers.ICustomNameObject;
import appeng.parts.AEBasePart;
import com.gali.ae2_auto_pattern_upload.network.CraftingProviderResolver;
import com.gali.ae2_auto_pattern_upload.network.ModNetwork;
import com.gali.ae2_auto_pattern_upload.network.ProvidersListS2CPacket;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

public class RequestProvidersListPacket
implements IMessage {
    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class Handler
    implements IMessageHandler<RequestProvidersListPacket, IMessage> {
        public IMessage onMessage(RequestProvidersListPacket message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            Container container = player.openContainer;
            if (!(container instanceof ContainerPatternTerm) && !(container instanceof ContainerPatternTermEx)) {
                return null;
            }
            try {
                IActionHost terminal = this.resolveTerminal(container);
                if (terminal == null) {
                    return null;
                }
                IGridNode node = terminal.getActionableNode();
                if (node == null) {
                    return null;
                }
                IGrid grid = node.getGrid();
                if (grid == null) {
                    return null;
                }
                ArrayList<Long> ids = new ArrayList<Long>();
                ArrayList<String> names = new ArrayList<String>();
                ArrayList<Integer> emptySlots = new ArrayList<Integer>();
                for (Class hostClass : grid.getMachinesClasses()) {
                    IMachineSet machines = grid.getMachines(hostClass);
                    if (machines == null) continue;
                    for (IGridNode machineNode : machines) {
                        ICraftingProvider provider;
                        IGridHost machine;
                        if (machineNode == null || (machine = machineNode.getMachine()) == null || (provider = CraftingProviderResolver.resolve(machine)) == null) continue;
                        long id = System.identityHashCode(provider);
                        Object displayObject = CraftingProviderResolver.resolveDisplayObject(machine, provider);
                        String name = this.resolveProviderName(displayObject, provider);
                        ids.add(id);
                        names.add(name);
                        emptySlots.add(this.estimateEmptySlots(provider));
                    }
                }
                ModNetwork.CHANNEL.sendTo((IMessage)new ProvidersListS2CPacket(ids, names, emptySlots), player);
            }
            catch (Throwable t) {
                t.printStackTrace();
            }
            return null;
        }

        private IActionHost resolveTerminal(Container container) {
            if (container instanceof ContainerPatternTerm) {
                ContainerPatternTerm term = (ContainerPatternTerm)container;
                return term.getPatternTerminal();
            }
            if (container instanceof ContainerPatternTermEx) {
                ContainerPatternTermEx termEx = (ContainerPatternTermEx)container;
                return termEx.getPatternTerminal();
            }
            return null;
        }

        private int estimateEmptySlots(ICraftingProvider provider) {
            if (provider instanceof IInterfaceViewable) {
                IInterfaceViewable host = (IInterfaceViewable)provider;
                IInventory patterns = host.getPatterns();
                if (patterns == null) {
                    return 0;
                }
                int availableSlots = host.rows() * host.rowSize();
                int limit = Math.min(availableSlots, patterns.getSizeInventory());
                int empty = 0;
                for (int i = 0; i < limit; ++i) {
                    ItemStack slot = patterns.getStackInSlot(i);
                    if (slot != null && slot.stackSize > 0) continue;
                    ++empty;
                }
                return empty;
            }
            if (provider instanceof IInventory) {
                IInventory inv = (IInventory)provider;
                int empty = 0;
                for (int i = 0; i < inv.getSizeInventory(); ++i) {
                    ItemStack slot = inv.getStackInSlot(i);
                    if (slot != null && slot.stackSize > 0) continue;
                    ++empty;
                }
                return empty;
            }
            return 0;
        }

        private String resolveProviderName(Object machine, ICraftingProvider provider) {
            Object namedObject = provider instanceof IInterfaceViewable ? provider : machine;
            String customName = this.resolveCustomName(namedObject);
            if (customName == null && namedObject != machine) {
                customName = this.resolveCustomName(machine);
            }
            if (customName != null) {
                return customName;
            }
            if (namedObject instanceof IInterfaceViewable) {
                String interfaceName = this.resolveInterfaceName((IInterfaceViewable)namedObject);
                if (this.isUsefulName(interfaceName)) {
                    return interfaceName.trim();
                }
            }
            String name = "Crafting Provider";
            if (machine instanceof TileEntity) {
                TileEntity tile = (TileEntity)machine;
                try {
                    if (tile.getBlockType() != null) {
                        name = tile.getBlockType().getLocalizedName();
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                if (machine instanceof IInventory) {
                    IInventory inv = (IInventory)machine;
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
            if (machine instanceof AEBasePart) {
                AEBasePart part = (AEBasePart)machine;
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
        private String resolveInterfaceName(IInterfaceViewable view) {
            String name = this.localizeRawName(view.getRawName(), view.getDisplayRep());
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

        private String localizeRawName(String rawName, ItemStack displayRep) {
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

        private boolean isUsefulName(String name) {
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

        private String resolveCustomName(Object machine) {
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
}

