package me.ggboy.managers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.ItemDesyncEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.mixins.accessors.BundlePacketAccessor;
import me.ggboy.modules.core.AntiCheat;
import me.ggboy.utils.player.InventorySnapshot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
public class HotbarSlotTracker implements MinecraftAccess {
   public final List<InventorySnapshot> inventorySnapshots = new CopyOnWriteArrayList<>();
   private int serverSlot;

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      List inventorySnapshots = this.inventorySnapshots;
      Predicate predicate = refArg -> ((InventorySnapshot) refArg).isExpired();
      inventorySnapshots.removeIf(predicate);
   }

   public ItemStack getServerHeldStack() {
      return mc.player != null && this.getServerSlot() != -1 ? mc.player.getInventory().getStack(this.getServerSlot()) : null;
   }

   public HotbarSlotTracker() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   public void sendSlotPacket(int i) {
      mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(i));
   }

   public int getServerSlot() {
      return this.serverSlot;
   }

   public void syncSelectedSlot() {
      if (this.needsSlotSync()) {
         this.sendSlotPacket(mc.player.getInventory().selectedSlot);

         for (InventorySnapshot inventorySnapshot : this.inventorySnapshots) {
            inventorySnapshot.markSynced();
         }
      }
   }

   public boolean needsSlotSync() {
      return mc.player.getInventory().selectedSlot != this.serverSlot;
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof UpdateSelectedSlotC2SPacket updateSelectedSlotC2SPacket) {
         int i = updateSelectedSlotC2SPacket.getSelectedSlot();
         if (!PlayerInventory.isValidHotbarIndex(i) || this.serverSlot == i) {
            event.setCancelled(true);
            return;
         }

         this.serverSlot = i;
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof UpdateSelectedSlotS2CPacket updateSelectedSlotS2CPacket) {
         this.serverSlot = updateSelectedSlotS2CPacket.slot();
      }

      if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).noServerSlot.getValue()) {
         if (event.getPacket() instanceof BundleS2CPacket bundleS2CPacket) {
            ArrayList list = new ArrayList();

            for (Packet packet : bundleS2CPacket.getPackets()) {
               if (!(packet instanceof ScreenHandlerSlotUpdateS2CPacket)) {
                  list.add(packet);
               }
            }

            ((BundlePacketAccessor)bundleS2CPacket).setIterable(list);
         }

         if (event.getPacket() instanceof ScreenHandlerSlotUpdateS2CPacket screenHandlerSlotUpdateS2CPacket) {
            int i = screenHandlerSlotUpdateS2CPacket.getSlot() - 36;
            if (i < 0 || i > 8) {
               return;
            }

            if (screenHandlerSlotUpdateS2CPacket.getStack().isEmpty()) {
               return;
            }

            for (InventorySnapshot inventorySnapshot : this.inventorySnapshots) {
               if (inventorySnapshot.getPrevSlotIndex() == i || inventorySnapshot.getSlotIndex() == i) {
                  ItemStack stack = inventorySnapshot.getStack(i);
                  if (!this.isSameItemAndName(stack, screenHandlerSlotUpdateS2CPacket.getStack())) {
                     event.setCancelled(true);
                     break;
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onItemDesync(ItemDesyncEvent event) {
      if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).noServerSlot.getValue()) {
         if (this.needsSlotSync()) {
            event.setCancelled(true);
            event.setStack(this.getServerHeldStack());
         }
      }
   }

   private boolean isSameItemAndName(Object obj, Object obj2) {
      return ((ItemStack)obj).getItem().equals(((ItemStack)obj2).getItem()) && ((ItemStack)obj).getName().equals(((ItemStack)obj2).getName());
   }
}
