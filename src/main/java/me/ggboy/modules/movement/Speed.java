package me.ggboy.modules.movement;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PlayerMoveEvent;
import me.ggboy.managers.PlayerTracker;
import me.ggboy.mixins.accessors.Vec3dAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.misc.FakePlayer;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.MovementUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector2d;
public class Speed extends Module {
   public ModeSetting mode = new ModeSetting(
      "Mode", "The method that will be used to increase your speed.", "Strafe", new String[]{"Vanilla", "Strafe", "StrafeStrict", "Grim"}
   );
   public NumberSetting vanillaSpeed = new NumberSetting(
      "VanillaSpeed", "Speed", "The speed that will be applied to your movement.", new ModeVisibility(this.mode, "Vanilla"), 10.0, 0.0, 20.0
   );
   public BooleanSetting vanillaOnGround = new BooleanSetting(
      "VanillaOnGround", "OnGround", "Only applies the speed when you are on ground.", new ModeVisibility(this.mode, "Vanilla"), false
   );
   public BooleanSetting useTimer = new BooleanSetting("UseTimer", "Adds a timer multiplier when strafing.", new ModeVisibility(this.mode, "Strafe", "StrafeStrict"), false);
   public BooleanSetting bypass = new BooleanSetting("Bypass", "Allows you to use timer on certain servers.", new BooleanVisibility(this.useTimer, true), true);
   public NumberSetting threshold = new NumberSetting("Threshold", "The threshold value for the timer bypass.", new BooleanVisibility(this.bypass, true), 25, 15, 30);
   public NumberSetting timerMultiplier = new NumberSetting(
      "TimerMultiplier", "Multiplier", "The timer multiplier that will be applied to the timer.", new BooleanVisibility(this.useTimer, true), 1.08F, 1.0F, 1.2F
   );
   public BooleanSetting speedInWater = new BooleanSetting(
      "SpeedInWater", "Increases your speed while in water.", new ModeVisibility(this.mode, "Strafe", "StrafeStrict"), false
   );
   public BooleanSetting autoJump = new BooleanSetting("AutoJump", "Automatically jumps for you when on ground.", new ModeVisibility(this.mode, "Grim"), false);
   private double lastSpeed;
   private double moveSpeed;
   private double lastMoveForward;
   private int stage;
   private int timerTicks;
   private boolean jumped = false;

   @Override
   public void onDisable() {
      GGBoyClient.playerTracker.setTimerSpeed(1.0F);
      if (this.jumped) {
         mc.options.jumpKey.setPressed(false);
      }
   }

   public Speed() {
      super("Speed", "Makes it so that you move faster than normal.", ModuleCategory.MOVEMENT);
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         if (Objects.equals("Strafe".toUpperCase(), this.mode.getValue().toUpperCase())
            || Objects.equals("StrafeStrict".toUpperCase(), this.mode.getValue().toUpperCase())) {
            PlayerTracker playerTracker;
            float f;
            label96: {
               this.lastSpeed = Math.sqrt(
                  MathHelper.square(mc.player.getX() - mc.player.prevX) + MathHelper.square(mc.player.getZ() - mc.player.prevZ)
               );
               if (MovementUtils.isMoving() && !mc.player.isSneaking() && !mc.player.isInFluid() && mc.player.fallDistance < 5.0F) {
                  playerTracker = GGBoyClient.playerTracker;
                  if (this.useTimer.getValue() && (this.timerTicks > this.threshold.getValue().intValue() || !this.bypass.getValue())) {
                     f = this.timerMultiplier.getValue().floatValue();
                     break label96;
                  }
               } else {
                  playerTracker = GGBoyClient.playerTracker;
                  if (this.useTimer.getValue()) {
                  }
               }

               f = 1.0F;
            }

            playerTracker.setTimerSpeed(f);
         }

         if (Objects.equals("Grim".toUpperCase(), this.mode.getValue().toUpperCase())) {
            if (this.autoJump.getValue() && MovementUtils.isMoving() && mc.player.isOnGround() && !this.jumped) {
               mc.options.jumpKey.setPressed(true);
               this.jumped = true;
            }

            if (!mc.player.isOnGround() && this.jumped) {
               mc.options.jumpKey.setPressed(false);
               this.jumped = false;
            }

            int i = 0;

            for (Entity entity : mc.world.getEntities()) {
               if (entity != null
                  && entity != mc.player
                  && entity instanceof LivingEntity
                  && (
                     !((FakePlayer)GGBoyClient.moduleManager.getModule(FakePlayer.class)).isEnabled()
                        || ((FakePlayer)GGBoyClient.moduleManager.getModule(FakePlayer.class)).getFakePlayer() != entity
                  )
                  && !(entity instanceof ArmorStandEntity)
                  && MathHelper.sqrt((float)mc.player.squaredDistanceTo(entity)) <= 1.5) {
                  i++;
               }
            }

            if (i > 0) {
               Vector2d vector2d = MovementUtils.getDirectionalInput(0.08 * i);
               mc.player.setVelocity(mc.player.getVelocity().x + vector2d.x, mc.player.getVelocity().y, mc.player.getVelocity().z + vector2d.y);
            }
         }
      }
   }

   @EventHandler
   public void onPlayerMove(PlayerMoveEvent event) {
      if (Objects.equals("Strafe".toUpperCase(), this.mode.getValue().toUpperCase())
         || Objects.equals("StrafeStrict".toUpperCase(), this.mode.getValue().toUpperCase())) {
         if (((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).isEnabled()
            && ((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).box != null) {
            return;
         }

         if (mc.player.fallDistance >= 5.0F
            || mc.player.isSneaking()
            || mc.player.isClimbing()
            || mc.world.getBlockState(mc.player.getBlockPos()).getBlock() == Blocks.COBWEB
            || mc.player.getAbilities().flying
            || mc.player.isInFluid() && !this.speedInWater.getValue()) {
            return;
         }

         this.moveSpeed = MovementUtils.applySpeedEffects(0.2873) * (mc.player.input.movementForward <= 0.0F && this.lastMoveForward > 0.0 ? 0.66 : 1.0);
         if (this.stage == 1 && MovementUtils.isMoving() && mc.player.verticalCollision) {
            ((Vec3dAccessor)mc.player.getVelocity()).setY(MovementUtils.applyJumpBoost(0.39999995F));
            event.setMovement(new Vec3d(event.getMovement().getX(), mc.player.getVelocity().getY(), event.getMovement().getZ()));
            this.moveSpeed *= 2.149;
            this.stage = 2;
         } else if (this.stage == 2) {
            this.moveSpeed = this.lastSpeed - 0.66 * (this.lastSpeed - MovementUtils.applySpeedEffects(0.2873));
            this.stage = 3;
         } else {
            ClientWorld world = mc.world;
            ClientPlayerEntity player = mc.player;
            Box boundingBox = mc.player.getBoundingBox();
            double d = mc.player.getVelocity().y;
            if (!world.getEntityCollisions(player, boundingBox.offset(0.0, d, 0.0)).isEmpty() || mc.player.verticalCollision) {
               this.stage = 1;
            }

            this.moveSpeed = this.lastSpeed - this.lastSpeed / 159.0;
         }

         this.moveSpeed = Math.max(this.moveSpeed, MovementUtils.applySpeedEffects(0.2873));
         double d2 = MovementUtils.applySpeedEffects(
            !Objects.equals("StrafeStrict".toUpperCase(), this.mode.getValue().toUpperCase()) && !(mc.player.input.movementForward < 1.0F)
               ? 0.576
               : 0.465
         );
         double d3 = MovementUtils.applySpeedEffects(
            !Objects.equals("StrafeStrict".toUpperCase(), this.mode.getValue().toUpperCase()) && !(mc.player.input.movementForward < 1.0F)
               ? 0.57
               : 0.44
         );
         this.moveSpeed = Math.min(this.moveSpeed, this.timerTicks > 25 ? d2 : d3);
         if (this.timerTicks++ > 50) {
            this.timerTicks = 0;
         }

         Vector2d vector2d = MovementUtils.getDirectionalInput(this.moveSpeed);
         event.setMovement(new Vec3d(vector2d.x, event.getMovement().getY(), event.getMovement().getZ()));
         event.setMovement(new Vec3d(event.getMovement().getX(), event.getMovement().getY(), vector2d.y));
         this.lastMoveForward = mc.player.input.movementForward;
         event.setCancelled(true);
      }
   }

   @Override
   public void onEnable() {
      this.stage = 1;
      this.timerTicks = 0;
   }

   @Override
   public String getSuffix() {
      return this.mode.getValue();
   }
}
