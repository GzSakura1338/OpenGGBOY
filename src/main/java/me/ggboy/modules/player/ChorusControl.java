package me.ggboy.modules.player;

import java.util.Objects;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KeyInputEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
public class ChorusControl extends Module {
   public BindSetting confirm = new BindSetting("Confirm", "The key that will be used to confirm the teleportation.", 340);
   public ModeSetting mode = new ModeSetting(
      "Mode", "The rendering that will be applied to the target block.", "Both", new String[]{"None", "Fill", "Outline", "Both"}
   );
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color that will be used for the fill rendering.", new ModeVisibility(this.mode, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color that will be used for the outline rendering.", new ModeVisibility(this.mode, "Outline", "Both"), ColorUtil.getLightBlue120()
   );
   private PlayerPositionLookS2CPacket pendingTeleport;
   private boolean holding = false;

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.holding) {
            if (event.getPacket() instanceof PlayerMoveC2SPacket arg && arg.changesPosition()) {
               event.setCancelled(true);
            }

            if (event.getPacket() instanceof TeleportConfirmC2SPacket) {
               event.setCancelled(true);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (mc.getNetworkHandler() != null && this.pendingTeleport != null) {
         this.pendingTeleport.apply(mc.getNetworkHandler());
         this.pendingTeleport = null;
         this.holding = false;
      }
   }

   @EventHandler
   public void onKeyInput(KeyInputEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.pendingTeleport != null) {
            if (event.getKey() == this.confirm.getKey()) {
               this.pendingTeleport.apply(mc.getNetworkHandler());
               this.pendingTeleport = null;
               this.holding = false;
            }
         }
      }
   }

   public ChorusControl() {
      super("ChorusControl", "Allows you to control the position that you will be teleported to when chorusing.", ModuleCategory.PLAYER);
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.pendingTeleport != null) {
            Vec3d vec = new Vec3d(
               this.pendingTeleport.change().position().getX(), this.pendingTeleport.change().position().getY(), this.pendingTeleport.change().position().getZ()
            );
            Box box = PlayerEntity.STANDING_DIMENSIONS.getBoxAt(vec);
            if (Objects.equals("Fill".toUpperCase(), this.mode.getValue().toUpperCase())
               || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
               RenderUtils.queueFilledBox(event.getMatrices(), box, this.fillColor.getColor());
            }

            if (Objects.equals("Outline".toUpperCase(), this.mode.getValue().toUpperCase())
               || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
               RenderUtils.queueBoxOutline(event.getMatrices(), box, this.outlineColor.getColor());
            }
         }
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (mc.player != null && mc.world != null) {
         if (event.getPacket() instanceof PlayerPositionLookS2CPacket arg && this.holding) {
            event.setCancelled(true);
            this.pendingTeleport = arg;
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         if (!this.holding && mc.player.isUsingItem()) {
            ItemStack stack = mc.player.getStackInHand(mc.player.getActiveHand());
            if (stack.getItem() == Items.CHORUS_FRUIT && stack.getMaxUseTime(mc.player) - mc.player.getItemUseTime() <= 1) {
               this.holding = true;
            }
         }
      }
   }
}
