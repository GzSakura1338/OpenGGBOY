package me.ggboy.modules.player;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.mixins.accessors.PlayerPositionAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.utils.player.MovementPrediction;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.util.math.BlockPos;
public class NoRotate extends Module {
   public BooleanSetting inBlocks = new BooleanSetting("InBlocks", "Whether or not to stop rotations whenever inside of a block.", false);
   public BooleanSetting spoof = new BooleanSetting("Spoof", "Sends rotation packets once you have been rubberbanded.", false);

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (mc.player != null && mc.world != null) {
         if (!this.inBlocks.getValue()) {
            ClientWorld world = mc.world;
            BlockPos pos = MovementPrediction.getFeetBlockPos(mc.player);
            if (!world.getBlockState(pos).isReplaceable()) {
               return;
            }
         }

         if (event.getPacket() instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket) {
            if (this.spoof.getValue()) {
               GGBoyClient.rotationManager.sendAnglesIfChanged(playerPositionLookS2CPacket.change().yaw(), playerPositionLookS2CPacket.change().pitch());
               GGBoyClient.rotationManager.sendAnglesIfChanged(mc.player.getYaw(), mc.player.getPitch());
            }

            ((PlayerPositionAccessor)(Object)playerPositionLookS2CPacket.change()).setYaw(mc.player.getYaw());
            ((PlayerPositionAccessor)(Object)playerPositionLookS2CPacket.change()).setPitch(mc.player.getPitch());
            playerPositionLookS2CPacket.relatives().remove(PositionFlag.X_ROT);
            playerPositionLookS2CPacket.relatives().remove(PositionFlag.Y_ROT);
         }
      }
   }

   public NoRotate() {
      super("NoRotate", "Prevents the server from forcing rotations on you.", ModuleCategory.PLAYER);
   }
}
