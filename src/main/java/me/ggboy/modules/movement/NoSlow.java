package me.ggboy.modules.movement;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientSetCurrentHandEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerTickPostEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.utils.network.PacketUtils;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
public class NoSlow extends Module {
   public BooleanSetting items = new BooleanSetting("Items", "Removes the slowness effect from eating or using items.", true);
   public BooleanSetting soulSand = new BooleanSetting("SoulSand", "Removes the slowness effect from walking on soul sand.", false);
   public BooleanSetting slimeBlocks = new BooleanSetting("SlimeBlocks", "Removes the slowness effect from walking on slime blocks.", false);
   public BooleanSetting honeyBlocks = new BooleanSetting("HoneyBlocks", "Removes the slowness effect from walking on honey blocks.", false);
   public BooleanSetting nCPStrict = new BooleanSetting("NCPStrict", "Makes use of ground bypasses for the NoCheatPlus anticheat.", false);
   public BooleanSetting airStrict = new BooleanSetting("AirStrict", "Makes use of air bypasses for the NoCheatPlus anticheat.", false);
   public BooleanSetting grimStrict = new BooleanSetting("GrimStrict", "Makes use of bypasses for the Grim anticheat.", false);
   private boolean airStrictPending = false;

   public NoSlow() {
      super("NoSlow", "Removes the slowness effect that you receive when doing certain actions.", ModuleCategory.MOVEMENT);
   }

   @EventHandler
   public void onClientSetCurrentHand(ClientSetCurrentHandEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.airStrict.getValue()
            && !this.airStrictPending
            && !mc.player.isRiding()
            && !mc.player.isSneaking()
            && mc.player.isUsingItem()
            && this.items.getValue()
            && !this.grimStrict.getValue()) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.PRESS_SHIFT_KEY));
            this.airStrictPending = true;
         }
      }
   }

   public boolean shouldBypassGrimStrict() {
      return this.grimStrict.getValue()
         && mc.player.getActiveHand() == Hand.MAIN_HAND
         && (mc.player.getOffHandStack().getComponents().contains(DataComponentTypes.FOOD) || mc.player.getOffHandStack().getItem() == Items.SHIELD);
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.nCPStrict.getValue()) {
            if (event.getPacket() instanceof Full
               || event.getPacket() instanceof PositionAndOnGround
               || event.getPacket() instanceof LookAndOnGround
               || event.getPacket() instanceof OnGroundOnly) {
               mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot));
            }

            if (event.getPacket() instanceof ClickSlotC2SPacket) {
               if (mc.player.isUsingItem()) {
                  mc.player.stopUsingItem();
               }

               if (mc.player.isSprinting()) {
                  ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
                  ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING);
                  networkHandler.sendPacket(clientCommandC2SPacket);
               }

               if (mc.player.isSneaking()) {
                  mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
               }
            }
         }
      }
   }

   @EventHandler
   public void onPlayerTickPost(PlayerTickPostEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.grimStrict.getValue()) {
            if (mc.player.isUsingItem() && !mc.player.isRiding() && !mc.player.isGliding()) {
               if (mc.player.getActiveHand() == Hand.OFF_HAND) {
                  mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot % 8 + 1));
                  mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot % 7 + 2));
                  mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot));
               } else {
                  PacketUtils.sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.OFF_HAND, arg, mc.player.getYaw(), mc.player.getPitch()));
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      GGBoyClient.playerTracker.setTimerSpeed(1.0F);
      if (mc.player != null) {
         if (this.airStrict.getValue() && this.airStrictPending) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
         }

         this.airStrictPending = false;
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.airStrict.getValue() && this.airStrictPending && !mc.player.isUsingItem()) {
            ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY);
            mc.getNetworkHandler().sendPacket(clientCommandC2SPacket);
            this.airStrictPending = false;
         }
      }
   }
}
