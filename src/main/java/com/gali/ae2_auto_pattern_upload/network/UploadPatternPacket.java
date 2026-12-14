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
 *  appeng.container.slot.SlotRestrictedInput
 *  appeng.helpers.IInterfaceHost
 *  appeng.items.misc.ItemEncodedPattern
 *  appeng.parts.AEBasePart
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.inventory.Container
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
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
import appeng.container.slot.SlotRestrictedInput;
import appeng.items.misc.ItemEncodedPattern;
import appeng.parts.AEBasePart;
import com.gali.ae2_auto_pattern_upload.network.CraftingProviderResolver;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.lang.reflect.Field;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

public class UploadPatternPacket
implements IMessage {
    private long providerId;

    public UploadPatternPacket() {
    }

    public UploadPatternPacket(long providerId) {
        this.providerId = providerId;
    }

    public void fromBytes(ByteBuf buf) {
        this.providerId = buf.readLong();
    }

    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.providerId);
    }

    public static class Handler
    implements IMessageHandler<UploadPatternPacket, IMessage> {
        public IMessage onMessage(UploadPatternPacket message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            Container container = player.openContainer;
            IActionHost terminal = this.resolveTerminal(container);
            if (terminal == null) {
                player.addChatMessage((IChatComponent)new ChatComponentText("[AE2 APU] \u5f53\u524d\u7ec8\u7aef\u6ca1\u6709\u8bc6\u522b\u5230\u6837\u677f\u7ec8\u7aef\u3002"));
                return null;
            }
            SlotRestrictedInput outputSlot = this.resolveOutputSlot(container);
            if (outputSlot == null) {
                player.addChatMessage((IChatComponent)new ChatComponentText("[AE2 APU] \u627e\u4e0d\u5230\u6837\u677f\u8f93\u51fa\u69fd\u3002"));
                return null;
            }
            ItemStack encodedPattern = outputSlot.getStack();
            if (encodedPattern == null || encodedPattern.stackSize <= 0) {
                player.addChatMessage((IChatComponent)new ChatComponentText("[AE2 APU] \u8f93\u51fa\u69fd\u662f\u7a7a\u7684\uff1b\u8bf7\u5148\u7f16\u7801\u6837\u677f\u5e76\u8ba9\u5b83\u7559\u5728\u8f93\u51fa\u69fd\u3002"));
                return null;
            }
            if (!this.isSupportedPattern(encodedPattern)) {
                player.addChatMessage((IChatComponent)new ChatComponentText("[AE2 APU] \u8f93\u51fa\u69fd\u7269\u54c1\u7c7b\u578b\u672a\u652f\u6301\uff1a" + encodedPattern.getItem().getClass().getName() + "\uff08" + encodedPattern.getUnlocalizedName() + "\uff09\u3002"));
                return null;
            }
            try {
                IGridNode node = terminal.getActionableNode();
                if (node == null) {
                    player.addChatMessage((IChatComponent)new ChatComponentText("[AE2 APU] \u6837\u677f\u7ec8\u7aef\u6ca1\u6709\u8fde\u63a5\u5230 ME \u7f51\u7edc\u3002"));
                    return null;
                }
                IGrid grid = node.getGrid();
                if (grid == null) {
                    player.addChatMessage((IChatComponent)new ChatComponentText("[AE2 APU] \u65e0\u6cd5\u53d6\u5f97\u7ec8\u7aef\u6240\u5728\u7684 ME \u7f51\u7edc\u3002"));
                    return null;
                }
                ProviderTarget target = this.findProvider(grid, message.providerId);
                if (target == null) {
                    player.addChatMessage((IChatComponent)new ChatComponentText("[AE2 APU] \u627e\u4e0d\u5230\u6240\u9009\u4f9b\u5e94\u5668\uff1b\u8bf7\u91cd\u65b0\u6253\u5f00\u5217\u8868\u518d\u9009\u4e00\u6b21\u3002"));
                    return null;
                }
                String providerName = ProviderNameResolver.resolve(target.displayObject, target.provider);
                boolean placedInProvider = this.insertPatternIntoProvider(target.provider, encodedPattern.copy());
                if (placedInProvider) {
                    outputSlot.putStack(null);
                    outputSlot.onSlotChanged();
                    container.detectAndSendChanges();
                    if (terminal instanceof AEBasePart) {
                        AEBasePart part = (AEBasePart)terminal;
                        part.saveChanges();
                    }
                    player.addChatMessage((IChatComponent)new ChatComponentText("[AE2 APU] \u6837\u677f\u5df2\u4e0a\u4f20\u5230\u4f9b\u5e94\u5668\uff1a" + providerName + "\u3002"));
                } else {
                    player.addChatMessage((IChatComponent)new ChatComponentText("[AE2 APU] \u4f9b\u5e94\u5668 " + providerName + " \u6ca1\u6709\u53ef\u7528\u6837\u677f\u69fd\uff0c\u6216\u65e0\u6cd5\u63a5\u53d7\u8be5\u6837\u677f\u3002"));
                }
            }
            catch (Throwable t) {
                t.printStackTrace();
                player.addChatMessage((IChatComponent)new ChatComponentText("[AE2 APU] \u4e0a\u4f20\u65f6\u53d1\u751f\u5f02\u5e38\uff1a" + t.getClass().getSimpleName()));
            }
            return null;
        }

        private boolean isSupportedPattern(ItemStack stack) {
            return stack != null && stack.getItem() instanceof ItemEncodedPattern;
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

        private SlotRestrictedInput resolveOutputSlot(Container container) {
            Class<?> type;
            Class<?> clazz = type = container == null ? null : container.getClass();
            while (type != null && type != Object.class) {
                try {
                    Field field = type.getDeclaredField("patternSlotOUT");
                    field.setAccessible(true);
                    Object slot = field.get(container);
                    if (slot instanceof SlotRestrictedInput) {
                        return (SlotRestrictedInput)slot;
                    }
                }
                catch (NoSuchFieldException field) {
                }
                catch (Exception exception) {
                    return null;
                }
                type = type.getSuperclass();
            }
            return null;
        }

        private ProviderTarget findProvider(IGrid grid, long providerId) {
            for (Class hostClass : grid.getMachinesClasses()) {
                IMachineSet machines = grid.getMachines(hostClass);
                if (machines == null) continue;
                for (IGridNode machineNode : machines) {
                    ICraftingProvider provider;
                    IGridHost machine;
                    if (machineNode == null || (machine = machineNode.getMachine()) == null || (provider = CraftingProviderResolver.resolve(machine)) == null || (long)System.identityHashCode(provider) != providerId) continue;
                    return new ProviderTarget(provider, CraftingProviderResolver.resolveDisplayObject(machine, provider));
                }
            }
            return null;
        }

        private static final class ProviderTarget {
            final ICraftingProvider provider;
            final Object displayObject;

            ProviderTarget(ICraftingProvider provider, Object displayObject) {
                this.provider = provider;
                this.displayObject = displayObject;
            }
        }

        private boolean insertPatternIntoProvider(ICraftingProvider provider, ItemStack pattern) {
            if (provider instanceof IInterfaceViewable) {
                IInterfaceViewable host = (IInterfaceViewable)provider;
                IInventory patterns = host.getPatterns();
                if (patterns != null && this.insertIntoPatternInventory(patterns, pattern, host.rows() * host.rowSize())) {
                    this.saveProviderChanges(host);
                    return true;
                }
                return false;
            }
            if (provider instanceof IInventory) {
                IInventory inventory = (IInventory)provider;
                return this.insertIntoInventory(inventory, pattern);
            }
            return false;
        }

        private boolean insertIntoPatternInventory(IInventory patterns, ItemStack pattern, int maxSlots) {
            if (patterns == null) {
                return false;
            }
            int limit = Math.min(maxSlots, patterns.getSizeInventory());
            for (int i = 0; i < limit; ++i) {
                ItemStack slot = patterns.getStackInSlot(i);
                if (slot != null && slot.stackSize > 0 || !patterns.isItemValidForSlot(i, pattern)) continue;
                ItemStack copy = pattern.copy();
                copy.stackSize = 1;
                patterns.setInventorySlotContents(i, copy);
                patterns.markDirty();
                return true;
            }
            return false;
        }

        private boolean insertIntoInventory(IInventory inventory, ItemStack pattern) {
            if (inventory == null) {
                return false;
            }
            for (int i = 0; i < inventory.getSizeInventory(); ++i) {
                ItemStack slot = inventory.getStackInSlot(i);
                if (slot != null && slot.stackSize > 0 || !inventory.isItemValidForSlot(i, pattern)) continue;
                ItemStack copy = pattern.copy();
                copy.stackSize = 1;
                inventory.setInventorySlotContents(i, copy);
                inventory.markDirty();
                return true;
            }
            return false;
        }

        private void saveProviderChanges(IInterfaceViewable view) {
            // Do not call IInterfaceHost.saveChanges() here. Several addon hosts (the
            // AssemblerMatrix in GT-Never-Reset and GT Not Leisure, the Programmable Hatches
            // interface covers) implement it by delegating back to DualityInterface.saveChanges,
            // which calls the host again and overflows the stack. Changing the pattern inventory
            // already notified the host, so marking the tile dirty is enough to persist the change.
            if (view.getTileEntity() != null) {
                view.getTileEntity().markDirty();
            }
        }
    }
}

