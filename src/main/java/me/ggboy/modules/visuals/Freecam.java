package me.ggboy.modules.visuals;

import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KeyboardInputEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.MovementUtils;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector2d;
public class Freecam extends Module {
   public NumberSetting horizontalSpeed = new NumberSetting("HorizontalSpeed", "The speed at which your camera will move horizontally.", 1.0F, 0.1F, 3.0F);
   public NumberSetting verticalSpeed = new NumberSetting("VerticalSpeed", "The speed at which your camera will move vertically.", 0.5F, 0.1F, 3.0F);
   public BooleanSetting rotate = new BooleanSetting("rotate", "自动转头", false);
   private float yaw;
   private float pitch;
   private float prevYaw;
   private float prevPitch;
   private float playerYaw;
   private float playerPitch;
   private double x;
   private double y;
   private double z;
   private double prevX;
   private double prevY;
   private double prevZ;

   @Generated
   public double getPrevX() {
      return this.prevX;
   }

   public double getInterpolatedZ() {
      double d = this.prevZ;
      double d2 = this.z;
      RenderTickCounter renderTickCounter = mc.getRenderTickCounter();
      boolean flag = true;
      return MathUtils.lerp(d, d2, renderTickCounter.getTickDelta(flag));
   }

   @Generated
   public BooleanSetting getRotate() {
      return this.rotate;
   }

   @Generated
   public void setY(double d) {
      this.y = d;
   }

   @Generated
   public float getYaw() {
      return this.prevYaw;
   }

   @Generated
   public void setPlayerPitch(float f) {
      this.playerPitch = f;
   }

   @Generated
   public float getPlayerYaw() {
      return this.playerYaw;
   }

   @Generated
   public void setZ(double d) {
      this.z = d;
   }

   @Generated
   public NumberSetting getHorizontalSpeed() {
      return this.horizontalSpeed;
   }

   @Generated
   public void setHorizontalSpeed(NumberSetting numberSetting) {
      this.horizontalSpeed = numberSetting;
   }

   @Generated
   public void setVerticalSpeed(NumberSetting numberSetting) {
      this.verticalSpeed = numberSetting;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null) {
         this.prevYaw = this.yaw;
         this.prevPitch = this.pitch;
         if (this.rotate.getValue()) {
            if (mc.crosshairTarget instanceof EntityHitResult) {
               BlockPos blockPos = ((EntityHitResult)mc.crosshairTarget).getEntity().getBlockPos();
               GGBoyClient.rotationManager.submitPriorityRotation((float)AngleUtils.getYawTo(blockPos), (float)AngleUtils.getPitchTo(blockPos), 0);
            } else {
               Vec3d pos = mc.crosshairTarget.getPos();
               BlockPos blockPos2 = ((BlockHitResult)mc.crosshairTarget).getBlockPos();
               if (!mc.world.getBlockState(blockPos2).isAir()) {
                  GGBoyClient.rotationManager.submitPriorityRotation((float)AngleUtils.getYawTo(pos), (float)AngleUtils.getPitchTo(pos), 0);
               }
            }
         }

         this.yaw = mc.player.getYaw();
         this.pitch = mc.player.getPitch();
      }
   }

   @Generated
   public void setRotate(BooleanSetting booleanSetting) {
      this.rotate = booleanSetting;
   }

   @Generated
   public float getPrevPitch() {
      return this.prevPitch;
   }

   @Generated
   public NumberSetting getVerticalSpeed() {
      return this.verticalSpeed;
   }

   @Generated
   public void setPlayerYaw(float f) {
      this.playerYaw = f;
   }

   @Generated
   public void setYaw(float f) {
      this.yaw = f;
   }

   public Freecam() {
      super("Freecam", "Allows you to move your camera anywhere you want without restriction.", ModuleCategory.VISUALS);
      this.setDescription("灵魂出窍");
   }

   @Generated
   public void setPrevZ(double d) {
      this.prevZ = d;
   }

   @Generated
   public double getPrevY() {
      return this.prevY;
   }

   @Override
   public void onDisable() {
      if (mc.player != null && mc.world != null) {
         mc.chunkCullingEnabled = true;
         mc.player.setYaw(this.playerYaw);
         mc.player.setPitch(this.playerPitch);
      }
   }

   @Generated
   public void setPrevYaw(float f) {
      this.prevYaw = f;
   }

   public double getInterpolatedX() {
      return MathUtils.lerp(this.prevX, this.x, mc.getRenderTickCounter().getTickDelta(true));
   }

   @EventHandler
   public void onKeyboardInput(KeyboardInputEvent event) {
      if (mc.player != null) {
         Vector2d vector2d = MovementUtils.getDirectionalInput(this.horizontalSpeed.getValue().doubleValue());
         this.prevX = this.x;
         this.prevY = this.y;
         this.prevZ = this.z;
         this.x = this.x + vector2d.x;
         this.z = this.z + vector2d.y;
         if (mc.options.jumpKey.isPressed()) {
            this.y = this.y + this.verticalSpeed.getValue().doubleValue();
         }

         if (mc.options.sneakKey.isPressed()) {
            this.y = this.y - this.verticalSpeed.getValue().doubleValue();
         }

         mc.player.input.playerInput = new PlayerInput(
            mc.player.input.playerInput.forward(),
            mc.player.input.playerInput.backward(),
            mc.player.input.playerInput.left(),
            mc.player.input.playerInput.right(),
            false,
            false,
            false
         );
         mc.player.input.movementForward = 0.0F;
         mc.player.input.movementSideways = 0.0F;
      }
   }

   public float getInterpolatedPitch() {
      return (float)MathUtils.lerp(this.prevPitch, this.pitch, mc.getRenderTickCounter().getTickDelta(true));
   }

   @Generated
   public void setX(double d) {
      this.x = d;
   }

   public double getInterpolatedY() {
      return MathUtils.lerp(this.prevY, this.y, mc.getRenderTickCounter().getTickDelta(true));
   }

   @Generated
   public void setPrevPitch(float f) {
      this.prevPitch = f;
   }

   public float getInterpolatedYaw() {
      double d = this.prevYaw;
      double d2 = this.yaw;
      RenderTickCounter renderTickCounter = mc.getRenderTickCounter();
      boolean flag = true;
      return (float)MathUtils.lerp(d, d2, renderTickCounter.getTickDelta(flag));
   }

   @Generated
   public void setPitch(float f) {
      this.pitch = f;
   }

   @Override
   public void onEnable() {
      if (mc.player != null && mc.world != null) {
         mc.chunkCullingEnabled = false;
         this.playerYaw = this.yaw = this.prevYaw = mc.player.getYaw();
         this.playerPitch = this.pitch = this.prevPitch = mc.player.getPitch();
         this.x = this.prevX = mc.player.getX();
         this.y = this.prevY = mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose());
         this.z = this.prevZ = mc.player.getZ();
      } else {
         this.setEnabled(false);
      }
   }

   @Generated
   public float getPlayerPitch() {
      return this.playerPitch;
   }

   @Generated
   public void setPrevX(double d) {
      this.prevX = d;
   }

   @Generated
   public double getPrevZ() {
      return this.prevZ;
   }

   @Generated
   public void setPrevY(double d) {
      this.prevY = d;
   }
}
