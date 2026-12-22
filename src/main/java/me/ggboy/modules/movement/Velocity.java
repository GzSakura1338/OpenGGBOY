package me.ggboy.modules.movement;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.EntityVelocityEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.events.impl.PushEntityEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.VelocityMode;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.block.Blocks;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction.AxisDirection;
import net.minecraft.util.math.Direction;
public class Velocity extends Module {
   private final ModeSetting mode;
   private final NumberSetting lagPause;
   public final BooleanSetting ignorePearlLag;
   private final NumberSetting phaseTime;
   public final BooleanSetting flagInWall;
   public final BooleanSetting whilePushOut;
   public final BooleanSetting booleanSetting;
   public final BooleanSetting packet;
   public final BooleanSetting grimV3;
   public final BooleanSetting obsdian;
   public final BooleanSetting setGround;
   public final BooleanSetting reduce;
   public final BooleanSetting cancelAll;
   private final NumberSetting horizontal;
   private final NumberSetting vertical;
   public final BooleanSetting whileLiquid;
   public final BooleanSetting fallFlying;
   public final BooleanSetting noWaterPush;
   public final BooleanSetting noEntityPush;
   public final BooleanSetting noBlockPush;
   public final BooleanSetting noFishBob;
   public final BooleanSetting noClimb;
   public final BooleanSetting explocsion;
   public final Stopwatch stopwatch;
   private final Stopwatch lagTimer;
   public boolean active;
   public boolean lagWall;
   public static boolean pushedOut = false;

   private static boolean isWithinBlock(Object obj) {
      Box boundingBox = mc.player.getBoundingBox();
      Box box = new Box(((BlockPos)obj).getX(), boundingBox.minY, ((BlockPos)obj).getZ(), ((BlockPos)obj).getX() + 1.0, boundingBox.maxY, ((BlockPos)obj).getZ() + 1.0)
         .contract(1.0E-7);
      return mc.player.getWorld().canCollide(mc.player, box);
   }

   public Velocity() {
      super("Velocity", "Modifies the amount of knockback that you receive.", ModuleCategory.MOVEMENT);
      String s = VelocityMode.Plain.name();
      Stream stream = Arrays.stream(VelocityMode.values()).map(Enum::name);
      IntFunction intFunction = String[]::new;
      this.mode = new ModeSetting("Mode", "模式", s, (String[])stream.toArray(intFunction));
      this.lagPause = new NumberSetting("LagPause", "", new ModeVisibility(this.mode, VelocityMode.Grim.name(), VelocityMode.Wall.name()), 50, 0, 500);
      this.ignorePearlLag = new BooleanSetting("IgnorePearlLag", "", new ModeVisibility(this.mode, VelocityMode.Grim.name(), VelocityMode.Wall.name()), true);
      this.phaseTime = new NumberSetting("PhaseTime", "", new BooleanVisibility(this.ignorePearlLag, true), 250, 0, 1000);
      this.flagInWall = new BooleanSetting("FlagInWall", "", new ModeVisibility(this.mode, VelocityMode.Grim.name(), VelocityMode.Wall.name()), false);
      this.whilePushOut = new BooleanSetting("WhilePushOut", "", new BooleanVisibility(this.flagInWall, true), false);
      this.booleanSetting = new BooleanSetting("Static", "", new ModeVisibility(this.mode, VelocityMode.Grim.name()), false);
      this.packet = new BooleanSetting("Packet", "", new ModeVisibility(this.mode, VelocityMode.Grim.name(), VelocityMode.Wall.name()), false);
      this.grimV3 = new BooleanSetting("GrimV3", "", new ModeVisibility(this.mode, VelocityMode.Grim.name(), VelocityMode.Wall.name()), false);
      this.obsdian = new BooleanSetting("Obsdian", "站黑曜石全反,会卡脚", new ModeVisibility(this.mode, VelocityMode.Grim.name(), VelocityMode.Wall.name()), false);
      this.setGround = new BooleanSetting("SetGround", "", new ModeVisibility(this.mode, VelocityMode.Grim.name(), VelocityMode.Wall.name()), false);
      this.reduce = new BooleanSetting("Reduce", "", new ModeVisibility(this.mode, VelocityMode.Grim.name(), VelocityMode.Wall.name()), false);
      this.cancelAll = new BooleanSetting("CancelAll", "", new ModeVisibility(this.mode, VelocityMode.Grim.name(), VelocityMode.Wall.name(), VelocityMode.Plain.name()), false);
      this.horizontal = new NumberSetting("Horizontal", "", new BooleanVisibility(this.cancelAll, false), 0, 0, 100);
      this.vertical = new NumberSetting("Vertical", "", new BooleanVisibility(this.cancelAll, false), 0, 0, 100);
      this.whileLiquid = new BooleanSetting("WhileLiquid", "", false);
      this.fallFlying = new BooleanSetting("FallFlying", "", false);
      this.noWaterPush = new BooleanSetting("NoWaterPush", "", false);
      this.noEntityPush = new BooleanSetting("NoEntityPush", "", true);
      this.noBlockPush = new BooleanSetting("NoBlockPush", "", true);
      this.noFishBob = new BooleanSetting("NoFishBob", "", true);
      this.noClimb = new BooleanSetting("NoClimb", "", true);
      this.explocsion = new BooleanSetting("Explocsion", "", true);
      this.stopwatch = new Stopwatch();
      this.lagTimer = new Stopwatch();
      this.lagWall = false;
      this.setDescription("反击退");
   }

   @EventHandler
   public void onEntityVelocity(EntityVelocityEvent event) {
      if (this.isInWorld()) {
         if (event.getEntity() == mc.player) {
            String value = this.mode.getValue();
            if (!Objects.equals(VelocityMode.None.name(), value)) {
               if (!mc.player.isInFluid() || this.whileLiquid.getValue()) {
                  if (!mc.player.isGliding() || this.fallFlying.getValue()) {
                     String value2 = this.mode.getValue();
                     switch (value2) {
                        case "Grim":
                              Stopwatch lagTimer = this.lagTimer;
                              long l = this.lagPause.getValue().intValue();
                              if (!lagTimer.hasElapsed(l)) {
                                 return;
                              }

                              if (!PlayerUtils.isSelfColliding() && this.findObsidianSlot() == null && (!this.booleanSetting.getValue() || !PlayerUtils.isStationary())) {
                                 return;
                              }

                              if (event.getX() != 0.0 || event.getZ() != 0.0) {
                                 this.active = true;
                              }
                           
                           break;
                        case "Wall":
                              if (!this.lagTimer.hasElapsed(this.lagPause.getValue().intValue())) {
                                 return;
                              }

                              if (!PlayerUtils.isSelfColliding()) {
                                 return;
                              }

                              if (event.getX() != 0.0 || event.getZ() != 0.0) {
                                 this.active = true;
                              }
                           
                           break;
                        case "Plain":
                     }

                     if (this.cancelAll.getValue()) {
                        event.setCancelled(true);
                     } else {
                        double d = this.horizontal.getValue().intValue() / 100.0;
                        double d2 = this.vertical.getValue().intValue() / 100.0;
                        event.setX(event.getX() * d);
                        event.setZ(event.getZ() * d);
                        double d3 = event.getY() * d2;
                        event.setY(d3);
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onPushEntity(PushEntityEvent event) {
      if (this.noEntityPush.getValue() && event.getEntity().equals(mc.player)) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof PlayerPositionLookS2CPacket
         && (!this.ignorePearlLag.getValue() || this.stopwatch.hasPassed(this.phaseTime.getValue().intValue()))) {
         this.lagTimer.reset();
      }

      if (this.isInWorld()) {
         if (!mc.player.isInFluid() || this.whileLiquid.getValue()) {
            if (this.noFishBob.getValue()
               && event.getPacket() instanceof EntityStatusS2CPacket arg
               && arg.getStatus() == 31
               && arg.getEntity(mc.world) instanceof FishingBobberEntity arg2
               && arg2.getHookedEntity() == mc.player) {
               event.setCancelled(true);
            }
         }
      }
   }

   @EventHandler(priority = -1)
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.isInWorld()) {
         if (!mc.player.isInFluid() || this.whileLiquid.getValue()) {
            if (!((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()
               || !((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).switchPending) {
               if (this.flagInWall.getValue()) {
                  pushedOut = false;
                  pushOutOfBlock(mc.player.getX() - mc.player.getWidth() * 0.35, mc.player.getZ() + mc.player.getWidth() * 0.35);
                  pushOutOfBlock(mc.player.getX() - mc.player.getWidth() * 0.35, mc.player.getZ() - mc.player.getWidth() * 0.35);
                  pushOutOfBlock(mc.player.getX() + mc.player.getWidth() * 0.35, mc.player.getZ() - mc.player.getWidth() * 0.35);
                  pushOutOfBlock(mc.player.getX() + mc.player.getWidth() * 0.35, mc.player.getZ() + mc.player.getWidth() * 0.35);
               }

               if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
                  if (this.active) {
                     Stopwatch lagTimer = this.lagTimer;
                     long l = this.lagPause.getValue().intValue();
                     if (lagTimer.hasElapsed(l) && (this.flagInWall.getValue() && (!pushedOut || this.whilePushOut.getValue()) || !PlayerUtils.isSelfColliding())) {
                        mc.getNetworkHandler()
                           .sendPacket(
                              new Full(
                                 mc.player.getX(),
                                 mc.player.getY(),
                                 mc.player.getZ(),
                                 GGBoyClient.rotationPacketSender.rotation == null ? mc.player.getYaw() : GGBoyClient.rotationPacketSender.rotation.getYaw(),
                                 GGBoyClient.rotationPacketSender.rotation == null ? mc.player.getPitch() : GGBoyClient.rotationPacketSender.rotation.getPitch(),
                                 mc.player.isOnGround(),
                                 mc.player.horizontalCollision
                              )
                           );
                        if (!this.grimV3.getValue()) {
                           BlockPos findObsidianSlot2 = this.findObsidianSlot();
                           FastWeb fastWeb = (FastWeb)GGBoyClient.moduleManager.getModule(FastWeb.class);
                           if (findObsidianSlot2 != null && (!fastWeb.isEnabled() || fastWeb.findNearbyCobwebs().size() == 0) && this.obsdian.getValue()) {
                              mc.getNetworkHandler()
                                 .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, findObsidianSlot2, mc.player.getHorizontalFacing().getOpposite()));
                           } else if (!this.reduce.getValue() || PlayerUtils.isSelfColliding()) {
                              mc.getNetworkHandler()
                                 .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, mc.player.getBlockPos(), Direction.UP));
                           }
                        }
                     }

                     this.active = false;
                  }
               }
            }
         }
      }
   }

   public BlockPos findObsidianSlot() {
      return mc.world.getBlockState(mc.player.getBlockPos().down()).getBlock() == Blocks.OBSIDIAN && !PlayerUtils.isSelfColliding()
         ? mc.player.getBlockPos().down()
         : null;
   }

   @Override
   public String getSuffix() {
      String value = this.mode.getValue();
      return Objects.equals(VelocityMode.None.name(), value) ? "None" : this.mode.getValue();
   }

   private static void pushOutOfBlock(double d, double d2) {
      BlockPos pos = BlockPos.ofFloored(d, mc.player.getY(), d2);
      if (isWithinBlock(pos)) {
         double d3 = d - pos.getX();
         double d4 = d2 - pos.getZ();
         double d5 = Double.MAX_VALUE;
         Direction[] directions = new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH};
         Direction[] directions2 = directions;
         int i = directions.length;

         for (int i2 = 0; i2 < i; i2++) {
            Direction direction = directions2[i2];
            double d6 = direction.getAxis().choose(d3, 0.0, d4);
            double d7 = direction.getDirection() == AxisDirection.POSITIVE ? 1.0 - d6 : d6;
            if (d7 < d5 && !isWithinBlock(pos.offset(direction))) {
               outerLoop:
               while (true) {
                  d5 = d7;
                  Direction direction2 = direction;

                  while (++i2 < i) {
                     direction = directions2[i2];
                     d6 = direction.getAxis().choose(d3, 0.0, d4);
                     d7 = direction.getDirection() == AxisDirection.POSITIVE ? 1.0 - d6 : d6;
                     if (d7 < d5 && !isWithinBlock(pos.offset(direction))) {
                        continue outerLoop;
                     }
                  }

                  if (direction2 != null) {
                     pushedOut = true;
                  }

                  return;
               }
            }
         }
      }
   }
}
