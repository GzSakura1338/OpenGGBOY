package me.ggboy.modules.misc;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityVelocityEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class PacketLogger extends Module {
   public BooleanSetting sendMovePacket = new BooleanSetting("SendMovePacket", "发送移动包", false);
   public BooleanSetting updateSlot = new BooleanSetting("UpdateSlot", "快捷栏选择", false);
   public BooleanSetting playerAction = new BooleanSetting("PlayerAction", "玩家动作", false);
   public BooleanSetting playerMove = new BooleanSetting("PlayerMove", "玩家移动", false);
   public BooleanSetting fallDistance = new BooleanSetting("FallDistance", "下落距离", false);
   public BooleanSetting mineDown = new BooleanSetting("MineDown", "挖脚下方块", false);
   public BooleanSetting lagTest = new BooleanSetting("LagTest", "触发拉回", false);
   public NumberSetting mineDownDelay = new NumberSetting("MineDownDelay", "发包延迟", new BooleanVisibility(this.mineDown, true), 0, 0, 1000);
   public BooleanSetting mineNorth = new BooleanSetting("MineNorth", "挖北边方块", false);
   public BooleanSetting tickPrint = new BooleanSetting("tickPrint", "输出tick数目", false);
   public BooleanSetting showTargetDirection = new BooleanSetting("ShowTargetDirection", "显示目标方块点击面", false);
   public BooleanSetting s2cVelocity = new BooleanSetting("S2cVelocity", "服务端移动", false);
   private int tickNumber = 1;
   private int mineDownDelayTicks = 0;

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.sendMovePacket.getValue()) {
            mc.getNetworkHandler()
               .sendPacket(
                  new Full(
                     mc.player.getX(),
                     mc.player.getY(),
                     mc.player.getZ() + 0.21585,
                     mc.player.getYaw(),
                     mc.player.getPitch(),
                     mc.player.isOnGround(),
                     mc.player.horizontalCollision
                  )
               );
         }

         if (this.lagTest.getValue()) {
            mc.player
               .networkHandler
               .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, mc.player.getBlockPos().north(), Direction.UP));
            ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
            PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, mc.player.getBlockPos().down(), Direction.UP);
            networkHandler.sendPacket(playerActionC2SPacket);
         }

         if (this.fallDistance.getValue()) {
            this.sendMessage("FallDistance:" + mc.player.fallDistance + "  landingPos:" + mc.player.getLandingPos());
         }

         if (mc.world.getBlockState(mc.player.getBlockPos().down()).getBlock() != Blocks.AIR && this.mineDown.getValue()) {
            if (this.mineDownDelayTicks < this.mineDownDelay.getValue().intValue()) {
               this.mineDownDelayTicks++;
            } else {
               this.mineDownDelayTicks = 0;
               if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()) {
                  Class<PacketMine> classValue = PacketMine.class;
                  if (((PacketMine)GGBoyClient.moduleManager.getModule(classValue)).secondaryTask != null
                     || ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).packetMineTask != null) {
                     return;
                  }
               }

               mc.player
                  .networkHandler
                  .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, mc.player.getBlockPos().down(), Direction.UP));
            }
         }

         if (mc.world.getBlockState(mc.player.getBlockPos().north()).getBlock() != Blocks.AIR && this.mineNorth.getValue()) {
            mc.player
               .networkHandler
               .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, mc.player.getBlockPos().north(), Direction.UP));
            mc.player
               .networkHandler
               .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, mc.player.getBlockPos().north(), Direction.UP));
            BlockPos north = mc.player.getBlockPos().north();
            Direction direction = Direction.UP;
            Vec3d vec = new Vec3d(
               north.getX() + 0.5 + direction.getVector().getX() * 0.5,
               north.getY() + 0.5 + direction.getVector().getY() * 0.5,
               north.getZ() + 0.5 + direction.getVector().getZ() * 0.5
            );
            BlockHitResult hitResult = new BlockHitResult(vec, Direction.UP, mc.player.getBlockPos().north(), false);
            ActionResult actionResult = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
            Module.sendSequencedPacket(arg -> new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hitResult, arg));
         }

         if (this.tickPrint.getValue()) {
            this.sendMessage("===================tick:" + this.tickNumber + "=======================");
            this.tickNumber++;
         }

         if (this.showTargetDirection.getValue() && mc.crosshairTarget != null && mc.crosshairTarget.getType() == Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)mc.crosshairTarget).getBlockPos();

            for (Direction direction2 : (Iterable<Direction>) (PlacementUtils.getVisibleSides(mc.player.getEyePos(), blockPos.toCenterPos()))) {
               this.sendMessage(direction2.name());
            }
         }
      }
   }

   public PacketLogger() {
      super("PacketLogger", "发包日志", ModuleCategory.MISCELLANEOUS);
      this.setDescription("发包日志");
   }

   @Override
   public void onEnable() {
      this.tickNumber = 1;
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (this.playerAction.getValue() && event.getPacket() instanceof PlayerActionC2SPacket playerActionC2SPacket) {
         this.sendMessage(
            "Action:" + playerActionC2SPacket.getAction().name() + " Pos:" + playerActionC2SPacket.getPos() + " Direction:" + playerActionC2SPacket.getDirection().name() + " Sequence:" + playerActionC2SPacket.getSequence()
         );
      }

      if (this.playerMove.getValue() && event.getPacket() instanceof PositionAndOnGround positionAndOnGround) {
         this.sendMessage(
            "PositionAndOnGround:"
               + positionAndOnGround.getX(0.0)
               + "->x "
               + positionAndOnGround.getY(0.0)
               + "->y "
               + positionAndOnGround.getZ(0.0)
               + "->z "
               + positionAndOnGround.isOnGround()
               + "->isOnGround"
               + positionAndOnGround.horizontalCollision()
               + "->horizontalCollision"
         );
      }

      if (this.playerMove.getValue() && event.getPacket() instanceof Full full) {
         this.sendMessage(
            "Full:"
               + full.getX(0.0)
               + "->x "
               + full.getY(0.0)
               + "->y "
               + full.getZ(0.0)
               + "->z "
               + full.getYaw(0.0F)
               + "->yaw "
               + full.getPitch(0.0F)
               + "->pitch "
               + full.isOnGround()
               + "->isOnGround"
               + full.horizontalCollision()
               + "->horizontalCollision"
         );
      }

      if (this.playerMove.getValue() && event.getPacket() instanceof LookAndOnGround lookAndOnGround) {
         this.sendMessage(
            "LookAndOnGround:"
               + lookAndOnGround.getYaw(0.0F)
               + "->yaw "
               + lookAndOnGround.getPitch(0.0F)
               + "->pitch "
               + lookAndOnGround.isOnGround()
               + "->isOnGround"
               + lookAndOnGround.horizontalCollision()
               + "->horizontalCollision"
         );
      }

      if (this.playerMove.getValue() && event.getPacket() instanceof OnGroundOnly onGroundOnly) {
         this.sendMessage("OnGroundOnly:" + onGroundOnly.isOnGround() + "->isOnGround");
      }

      if (event.getPacket() instanceof UpdateSelectedSlotC2SPacket arg && this.updateSlot.getValue()) {
         this.sendMessage(String.format("UpdateSlot - slot: %d", arg.getSelectedSlot()));
      }
   }

   @EventHandler(priority = 999999)
   public void onEntityVelocity(EntityVelocityEvent event) {
      if (this.s2cVelocity.getValue() && event.getEntity() == mc.player) {
         this.sendMessage(
            String.format("S2C Velocity, x: %s, y: %s, z: %s, isExplosion: %s", event.getX(), event.getY(), event.getZ(), event.isExplosion())
         );
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
   }
}
