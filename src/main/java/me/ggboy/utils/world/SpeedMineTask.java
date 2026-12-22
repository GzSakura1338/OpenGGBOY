package me.ggboy.utils.world;

import java.awt.Color;
import java.util.Objects;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.impl.SpeedMineBreakEvent;
import me.ggboy.managers.RotationManager;
import me.ggboy.modules.player.SpeedMine;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.RotationCalculator;
import me.ggboy.utils.player.SlotSwitch;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
public class SpeedMineTask {
   private final BlockPos pos;
   private BlockState state;
   private final int mineDuration;
   private float progress;
   private float prevProgress;
   private int retryCount;
   private boolean active;
   private boolean instantMode;
   public final SpeedMine owner;

   @Generated
   public BlockState getState() {
      return this.state;
   }

   @Generated
   public float getProgress() {
      return this.progress;
   }

   @Generated
   public int getMineDuration() {
      return this.mineDuration;
   }

   public SpeedMineTask(SpeedMine speedMine, BlockPos pos, int i) {
      this.owner = speedMine;
      this.pos = pos;
      this.state = MinecraftAccess.mc.world.getBlockState(pos);
      this.mineDuration = i;
      this.sendFinishPackets();
   }

   @Generated
   public float getPrevProgress() {
      return this.prevProgress;
   }

   @Generated
   public boolean isInstantMode() {
      return this.instantMode;
   }

   @Generated
   public void setProgress(float f) {
      this.progress = f;
   }

   public void sendFinishPackets() {
      Direction direction = WorldUtils.getMineDirection(this.pos, true);
      if (this.owner.booleanSetting.getValue()) {
         MinecraftAccess.mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction));
         MinecraftAccess.mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.pos, direction));
         ClientPlayNetworkHandler networkHandler = MinecraftAccess.mc.getNetworkHandler();
         PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction);
         networkHandler.sendPacket(playerActionC2SPacket);
      } else {
         MinecraftAccess.mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.pos, direction));
         MinecraftAccess.mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.pos, direction));
      }

      MinecraftAccess.mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
      this.progress = 0.0F;
      this.prevProgress = 0.0F;
      this.retryCount = 0;
      this.active = true;
      this.instantMode = false;
   }

   public float getRequiredProgress() {
      return this.owner.getSecondaryTask() != null && this.pos.equals(this.owner.getSecondaryTask().getPos())
         ? 1.0F
         : this.owner.speed.getValue().floatValue();
   }

   public void render(MatrixStack matrices) {
      BlockPos pos = this.pos;
      if (!MinecraftAccess.mc.world.getBlockState(pos).isReplaceable()
         || this.instantMode && !Objects.equals("None".toUpperCase(), this.owner.instantRender.getValue().toUpperCase())) {
         Box box = new Box(this.pos);
         double d = MathHelper.lerp(
            MinecraftAccess.mc.getRenderTickCounter().getTickDelta(false), this.prevProgress / this.getRequiredProgress(), this.progress / this.getRequiredProgress()
         );
         if (Objects.equals("Expand".toUpperCase(), this.owner.animation.getValue().toUpperCase())) {
            Box box2 = new Box(this.pos).contract(0.5);
            double d2 = MathHelper.clamp(d / 2.0, 0.0, 0.5);
            box = box2.expand(d2);
         }

         if (Objects.equals("Rise".toUpperCase(), this.owner.animation.getValue().toUpperCase())) {
            box = new Box(
               this.pos.getX(),
               this.pos.getY(),
               this.pos.getZ(),
               this.pos.getX() + 1.0,
               this.pos.getY() + d,
               this.pos.getZ() + 1.0
            );
         }

         Color color = this.owner.fillColor.getColor();
         Color color2 = this.owner.outlineColor.getColor();
         String value = this.owner.color.getValue();
         if (Objects.equals("Static".toUpperCase(), value.toUpperCase())) {
            color = d >= 0.9 ? new Color(0, 255, 0, this.owner.fillColor.getAlpha()) : new Color(255, 0, 0, this.owner.fillColor.getAlpha());
            color2 = d >= 0.9 ? new Color(0, 255, 0, this.owner.outlineColor.getAlpha()) : new Color(255, 0, 0, this.owner.outlineColor.getAlpha());
         } else if (Objects.equals("Smooth".toUpperCase(), this.owner.color.getValue().toUpperCase())) {
            color = new Color(
               255 - (int)(MathHelper.clamp(d, 0.0, 1.0) * 255.0), (int)(MathHelper.clamp(d, 0.0, 1.0) * 255.0), 0, this.owner.fillColor.getAlpha()
            );
            color2 = new Color(
               255 - (int)(MathHelper.clamp(d, 0.0, 1.0) * 255.0),
               (int)(MathHelper.clamp(d, 0.0, 1.0) * 255.0),
               0,
               this.owner.outlineColor.getAlpha()
            );
         }

         if (d >= this.getRequiredProgress() && this.instantMode && Objects.equals("Custom".toUpperCase(), this.owner.instantRender.getValue().toUpperCase())) {
            color = ColorUtil.withAlpha(this.owner.instantColor.getColor(), this.owner.fillColor.getAlpha());
            color2 = ColorUtil.withAlpha(this.owner.instantColor.getColor(), this.owner.outlineColor.getAlpha());
         }

         label53: {
            if (!Objects.equals("Fill".toUpperCase(), this.owner.render2.getValue().toUpperCase())) {
               value = this.owner.render2.getValue();
               if (!Objects.equals("Both".toUpperCase(), value.toUpperCase())) {
                  break label53;
               }
            }

            RenderUtils.queueFilledBox(matrices, box, color);
         }

         if (Objects.equals("Outline".toUpperCase(), this.owner.render2.getValue().toUpperCase())
            || Objects.equals("Both".toUpperCase(), this.owner.render2.getValue().toUpperCase())) {
            RenderUtils.queueBoxOutline(matrices, box, color2);
         }
      }
   }

   public void abort() {
      if (!this.owner.booleanSetting.getValue()) {
         MinecraftAccess.mc
            .getNetworkHandler()
            .sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.pos, WorldUtils.getMineDirection(this.pos, true)));
         MinecraftAccess.mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
      }

      this.progress = 0.0F;
      this.prevProgress = 0.0F;
      this.retryCount = 0;
      this.active = false;
      this.instantMode = false;
   }

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   @Generated
   public int getRetryCount() {
      return this.retryCount;
   }

   @Generated
   public boolean isActive() {
      return this.active;
   }

   public boolean tick() {
      if (this.owner.isOutOfRange(this.pos)) {
         this.abort();
         return true;
      } else {
         if (this.owner.getSecondaryTask() != null && this.pos.equals(this.owner.getSecondaryTask().getPos())) {
            this.instantMode = false;
            if (MinecraftAccess.mc.world.getBlockState(this.pos).isReplaceable()) {
               this.abort();
               return true;
            }

            Direction direction = WorldUtils.getMineDirection(this.pos, true);
            BlockState state = MinecraftAccess.mc.world.getBlockState(this.pos);
            if (!state.isReplaceable() && state.getBlock() != this.state.getBlock()) {
               this.state = state;
            }

            if (this.active) {
               int i;
               label156: {
                  if (!Objects.equals("None".toUpperCase(), this.owner.switchMode.getValue().toUpperCase())) {
                     i = HotbarUtils.findBestToolSlot(
                        this.state,
                        0,
                        !Objects.equals("AltSwap".toUpperCase(), this.owner.switchMode.getValue().toUpperCase())
                              && !Objects.equals("AltPickup".toUpperCase(), this.owner.switchMode.getValue().toUpperCase())
                           ? 8
                           : 35
                     );
                     if (i != -1) {
                        break label156;
                     }
                  }

                  i = MinecraftAccess.mc.player.getInventory().selectedSlot;
               }

               float f = WorldUtils.getMiningSpeed(this.state, i) / GGBoyClient.playerTracker.getTimerSpeed();
               this.prevProgress = this.progress;
               this.progress = MathHelper.clamp(this.progress + f, 0.0F, this.getRequiredProgress());
               if (Objects.equals("Normal".toUpperCase(), this.owner.rotate.getValue().toUpperCase())
                  && this.progress + f * 2.0F >= this.getRequiredProgress()) {
                  RotationManager rotationManager = GGBoyClient.rotationManager;
                  float[] floats = RotationCalculator.rotationTo(WorldUtils.getFaceCenter(this.pos, direction));
                  int i2 = GGBoyClient.rotationManager.getModulePriority(GGBoyClient.moduleManager.getModule(SpeedMine.class));
                  float[] floats2 = floats;
                  rotationManager.submitPriorityRotationArray(floats2, i2);
               }

               if (!(this.progress >= this.getRequiredProgress())
                  || state.isReplaceable()
                  || !this.owner.whileEating.getValue() && MinecraftAccess.mc.player.isUsingItem()) {
                  return false;
               }

               if (!this.instantMode || this.owner.millisTimer.hasElapsed(this.owner.instantDelay.getValue().longValue() * 50L)) {
                  GGBoyClient.EVENT_BUS.post(new SpeedMineBreakEvent(this.pos));
                  if (Objects.equals("Packet".toUpperCase(), this.owner.rotate.getValue().toUpperCase())) {
                     GGBoyClient.rotationManager.sendRotationPacket(RotationCalculator.rotationTo(WorldUtils.getFaceCenter(this.pos, direction)));
                  }

                  int i3 = MinecraftAccess.mc.player.getInventory().selectedSlot;
                  HotbarUtils.selectSlot(this.owner.switchMode.getValue(), i, i3);
                  MinecraftAccess.mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction));
                  if (this.owner.grim.getValue()) {
                     MinecraftAccess.mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.pos.up(500), direction));
                  }

                  MinecraftAccess.mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                  if (this.owner.strict.getValue() || this.owner.booleanSetting.getValue()) {
                     this.owner.slotSwitch = new SlotSwitch(i, i3, System.currentTimeMillis());
                  } else if (this.owner.slotSwitch == null) {
                     HotbarUtils.restoreSlot(this.owner.switchMode.getValue(), i, i3);
                  }

                  if (this.instantMode) {
                  }

                  this.owner.mineDelayTimer.reset();
               }

               this.retryCount++;
               if (this.owner.booleanSetting.getValue()) {
                  return true;
               }

               return false;
            }
         } else {
            Direction direction2 = WorldUtils.getMineDirection(this.pos, true);
            BlockState state2 = MinecraftAccess.mc.world.getBlockState(this.pos);
            if (!state2.isReplaceable() && state2.getBlock() != this.state.getBlock()) {
               this.state = state2;
            }

            if (this.active) {
               int i4;
               label172: {
                  if (!Objects.equals("None".toUpperCase(), this.owner.switchMode.getValue().toUpperCase())) {
                     i4 = HotbarUtils.findBestToolSlot(
                        this.state,
                        0,
                        !Objects.equals("AltSwap".toUpperCase(), this.owner.switchMode.getValue().toUpperCase())
                              && !Objects.equals("AltPickup".toUpperCase(), this.owner.switchMode.getValue().toUpperCase())
                           ? 8
                           : 35
                     );
                     if (i4 != -1) {
                        break label172;
                     }
                  }

                  i4 = MinecraftAccess.mc.player.getInventory().selectedSlot;
               }

               float f2 = WorldUtils.getMiningSpeed(this.state, i4) / GGBoyClient.playerTracker.getTimerSpeed();
               this.prevProgress = this.progress;
               this.progress = MathHelper.clamp(this.progress + f2, 0.0F, this.getRequiredProgress());
               if (Objects.equals("Normal".toUpperCase(), this.owner.rotate.getValue().toUpperCase()) && this.progress + f2 * 2.0F >= this.getRequiredProgress()
                  )
                {
                  RotationManager rotationManager2 = GGBoyClient.rotationManager;
                  float[] floats3 = RotationCalculator.rotationTo(WorldUtils.getFaceCenter(this.pos, direction2));
                  int i5 = GGBoyClient.rotationManager.getModulePriority(GGBoyClient.moduleManager.getModule(SpeedMine.class));
                  float[] floats4 = floats3;
                  rotationManager2.submitPriorityRotationArray(floats4, i5);
               }

               if (!(this.progress >= this.getRequiredProgress())
                  || state2.isReplaceable()
                  || !this.owner.whileEating.getValue() && MinecraftAccess.mc.player.isUsingItem()) {
                  return false;
               }

               if (!this.instantMode || this.owner.millisTimer.hasElapsed(this.owner.instantDelay.getValue().longValue() * 50L)) {
                  GGBoyClient.EVENT_BUS.post(new SpeedMineBreakEvent(this.pos));
                  if (Objects.equals("Packet".toUpperCase(), this.owner.rotate.getValue().toUpperCase())) {
                     GGBoyClient.rotationManager.sendRotationPacket(RotationCalculator.rotationTo(WorldUtils.getFaceCenter(this.pos, direction2)));
                  }

                  int i6 = MinecraftAccess.mc.player.getInventory().selectedSlot;
                  HotbarUtils.selectSlot(this.owner.switchMode.getValue(), i4, i6);
                  MinecraftAccess.mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction2));
                  if (this.owner.grim.getValue()) {
                     MinecraftAccess.mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.pos.up(500), direction2));
                  }

                  MinecraftAccess.mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                  if (!this.owner.strict.getValue()) {
                     if (this.owner.booleanSetting.getValue()) {
                     }

                     if (this.owner.slotSwitch == null) {
                        HotbarUtils.restoreSlot(this.owner.switchMode.getValue(), i4, i6);
                     }
                  } else {
                     this.owner.slotSwitch = new SlotSwitch(i4, i6, System.currentTimeMillis());
                  }

                  if (!this.instantMode) {
                     this.owner.mineDelayTimer.reset();
                  }
               }

               this.retryCount++;
               if (!this.owner.instant.getValue()) {
                  this.sendFinishPackets();
               } else {
                  this.instantMode = true;
                  this.owner.millisTimer.reset();
               }

               if (this.owner.booleanSetting.getValue()) {
               }

               return false;
            }
         }

         this.sendFinishPackets();
         return false;
      }
   }
}
