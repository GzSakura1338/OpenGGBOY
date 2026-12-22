package me.ggboy.managers;

import java.util.HashMap;
import java.util.concurrent.PriorityBlockingQueue;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.EntityJumpEvent;
import me.ggboy.events.impl.EntityJumpPostEvent;
import me.ggboy.events.impl.EntityRotationVectorEvent;
import me.ggboy.events.impl.KeyboardInputEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerTickPostEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.events.impl.PlayerTickablesEvent;
import me.ggboy.events.impl.PlayerTravelEvent;
import me.ggboy.events.impl.PlayerTravelPostEvent;
import me.ggboy.events.impl.UpdateVelocityEvent;
import me.ggboy.mixins.accessors.EntityAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.core.Rotations;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.movement.FlyTrack;
import me.ggboy.render.anim.AnimationUtils;
import me.ggboy.utils.math.MathUtils;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.MathHelper;
public class RotationManager implements MinecraftAccess {
   private final PriorityBlockingQueue<RotationRequest> rotationQueue = new PriorityBlockingQueue<>(
      11,
      (arg, arg2) -> arg.getPriority() == arg2.getPriority()
         ? -Long.compare(arg.getTimestamp(), arg2.getTimestamp())
         : -Integer.compare(arg.getPriority(), arg2.getPriority())
   );
   private RotationRequest rotationRequest = null;
   private float savedYaw;
   private float savedPitch;
   private float tempYaw;
   private float tempPitch;
   private float serverYaw;
   private float serverPitch;
   private float renderYaw;
   private float renderPitch;
   private long lastRotationTime = 0L;
   private static final HashMap<Object, Integer> map = new HashMap<>();

   public void submitRotationArray(float[] floats, Module module, int i) {
      float f = floats[0];
      float f2 = floats[1];
      float f3 = f;
      this.submitRotation(f3, f2, module, i);
   }

   public void submitPriorityRotationArray(float[] floats, int i) {
      this.submitPriorityRotation(floats[0], floats[1], i);
   }

   @Generated
   public RotationRequest getRotationRequest() {
      return this.rotationRequest;
   }

   public RotationManager() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   @EventHandler
   public void onEntityJump(EntityJumpEvent event) {
      if (mc.player != null && mc.world != null && !mc.player.isRiding()) {
         if (((Rotations)GGBoyClient.moduleManager.getModule(Rotations.class)).movementFix.getValue()) {
            if (event.entity == mc.player) {
               if (this.rotationRequest != null) {
                  this.savedYaw = mc.player.getYaw();
                  ClientPlayerEntity player = mc.player;
                  float f = this.rotationRequest.getYaw();
                  player.setYaw(f);
               }
            }
         }
      }
   }

   @EventHandler(priority = Integer.MAX_VALUE)
   public void onPlayerTickPost(PlayerTickPostEvent event) {
      if (this.rotationRequest != null) {
         this.tempYaw = mc.player.getYaw();
         this.tempPitch = mc.player.getPitch();
         mc.player.setYaw(this.rotationRequest.getYaw());
         mc.player.setPitch(this.rotationRequest.getPitch());
      }
   }

   public void sendRotationPacket(float[] floats) {
      this.sendAnglesIfChanged(floats[0], floats[1]);
   }

   @EventHandler
   public void onKeyboardInput(KeyboardInputEvent event) {
      if (mc.player != null && mc.world != null && !mc.player.isRiding()) {
         if (((Rotations)GGBoyClient.moduleManager.getModule(Rotations.class)).movementFix.getValue()) {
            if (this.rotationRequest != null) {
               float f = event.getForward();
               float f2 = event.getSideways();
               float f3 = (mc.player.getYaw() - this.rotationRequest.getYaw()) * (float) (Math.PI / 180.0);
               float f4 = MathHelper.cos(f3);
               float f5 = MathHelper.sin(f3);
               float f6 = Math.round(f * f4 + f2 * f5);
               event.setForward(f6);
               event.setSideways(Math.round(f2 * f4 - f * f5));
               event.setCancelled(true);
            }
         }
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (mc.player != null) {
         if (event.getPacket() instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
            if (!playerMoveC2SPacket.changesLook()) {
               return;
            }

            this.serverYaw = playerMoveC2SPacket.getYaw(mc.player.getYaw());
            this.serverPitch = playerMoveC2SPacket.getPitch(mc.player.getPitch());
         }
      }
   }

   @EventHandler
   public void onEntityJumpPost(EntityJumpPostEvent event) {
      if (mc.player != null && mc.world != null && !mc.player.isRiding()) {
         if (((Rotations)GGBoyClient.moduleManager.getModule(Rotations.class)).movementFix.getValue()) {
            if (event.entity == mc.player) {
               if (this.rotationRequest != null) {
                  mc.player.setYaw(this.savedYaw);
               }
            }
         }
      }
   }

   public void submitModuleRotationArray(float[] floats, Module module) {
      this.submitModuleRotation(floats[0], floats[1], module);
   }

   @EventHandler(priority = Integer.MIN_VALUE)
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      this.rotationQueue.removeIf(arg -> System.currentTimeMillis() - arg.getTimestamp() > 100L);
      this.rotationRequest = (RotationRequest)this.rotationQueue.peek();
      if (this.rotationRequest != null) {
         this.lastRotationTime = System.currentTimeMillis();
      }
   }

   public boolean shouldFixMovement() {
      return ((Rotations)GGBoyClient.moduleManager.getModule(Rotations.class)).movementFix.getValue()
         || ((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).isEnabled()
         || ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
            && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue();
   }

   @EventHandler
   public void onUpdateVelocity(UpdateVelocityEvent event) {
      if (mc.player != null) {
         Class<Rotations> classValue = Rotations.class;
         if (((Rotations)GGBoyClient.moduleManager.getModule(classValue)).movementFix.getValue()) {
            if (this.rotationRequest != null) {
               event.setVec(EntityAccessor.invokeMovementInputToVelocity(event.getMovementInput(), event.getSpeed(), this.rotationRequest.getYaw()));
               event.setCancelled(true);
            }
         }
      }
   }

   public float[] getSmoothedRenderRotation() {
      float f = MathUtils.wrapAngle(this.renderYaw);
      float f2 = MathUtils.wrapAngle(this.rotationRequest == null ? mc.player.getYaw() : this.getServerYaw());
      float f3 = f2 - f;
      if (f3 > 180.0F) {
         f3 -= 380.0F;
      } else if (f3 < -180.0F) {
         f3 += 360.0F;
      }

      float f4 = MathHelper.lerp(AnimationUtils.getProgress(this.lastRotationTime, 1000), f, f + f3);
      float f5 = MathHelper.lerp(
         AnimationUtils.getProgress(this.lastRotationTime, 1000), this.renderPitch, this.rotationRequest == null ? mc.player.getPitch() : this.getServerPitch()
      );
      this.renderYaw = f4;
      this.renderPitch = f5;
      return new float[]{f4, f5};
   }

   public int getModulePriority(Module module) {
      HashMap map2 = map;
      String name = module.getName();
      Integer integer = 0;
      String s = name;
      return (Integer)map2.getOrDefault(s, integer);
   }

   public void submitRotation(float f, float f2, Module module, int i) {
      this.rotationQueue.removeIf(arg -> arg.getModule() == module);
      this.rotationQueue.add(new RotationRequest(f, f2, module, i));
   }

   public void submitModuleRotation(float f, float f2, Module module) {
      this.rotationQueue.removeIf(arg -> arg.getModule() == module);
      this.rotationQueue.add(new RotationRequest(f, f2, module, this.getModulePriority(module)));
   }

   @EventHandler
   public void onPlayerTravel(PlayerTravelEvent event) {
      if (mc.player != null && mc.world != null && !mc.player.isRiding()) {
         if (((Rotations)GGBoyClient.moduleManager.getModule(Rotations.class)).movementFix.getValue()) {
            if (this.rotationRequest != null) {
               this.savedYaw = mc.player.getYaw();
               this.savedPitch = mc.player.getPitch();
               ClientPlayerEntity player = mc.player;
               float f = this.rotationRequest.getYaw();
               player.setYaw(f);
               mc.player.setPitch(this.rotationRequest.getPitch());
            }
         }
      }
   }

   @Generated
   public float getServerPitch() {
      return this.serverPitch;
   }

   @EventHandler(priority = Integer.MIN_VALUE)
   public void onPlayerTickables(PlayerTickablesEvent event) {
      if (this.rotationRequest != null) {
         mc.player.setYaw(this.tempYaw);
         mc.player.setPitch(this.tempPitch);
      }
   }

   @EventHandler
   public void onPlayerTravelPost(PlayerTravelPostEvent event) {
      if (mc.player != null && mc.world != null && !mc.player.isRiding()) {
         if (((Rotations)GGBoyClient.moduleManager.getModule(Rotations.class)).movementFix.getValue()) {
            if (this.rotationRequest != null) {
               mc.player.setYaw(this.savedYaw);
               mc.player.setPitch(this.savedPitch);
            }
         }
      }
   }

   public void submitPriorityRotation(float f, float f2, int i) {
      this.rotationQueue.removeIf(arg -> arg.getModule() == null && arg.getPriority() == i);
      this.rotationQueue.add(new RotationRequest(f, f2, i));
   }

   @EventHandler
   public void onEntityRotationVector(EntityRotationVectorEvent event) {
      if (mc.player != null && mc.world != null && !mc.player.isRiding()) {
         Class<Rotations> classValue = Rotations.class;
         if (((Rotations)GGBoyClient.moduleManager.getModule(classValue)).movementFix.getValue()) {
            if (this.rotationRequest != null) {
               if (event.entity == mc.player) {
                  event.yaw = this.rotationRequest.getYaw();
                  event.pitch = this.rotationRequest.getPitch();
                  event.setCancelled(true);
               }
            }
         }
      }
   }

   @Generated
   public float getServerYaw() {
      return this.serverYaw;
   }

   static {
      map.put("KillAura", 1);
      map.put("AutoCrystal", 2);
      map.put("SpeedMine", 3);
      map.put("SelfFill", 4);
   }

   public boolean isRotationActive() {
      return System.currentTimeMillis() - this.lastRotationTime < 1000L;
   }

   public void sendAnglesIfChanged(float f, float f2) {
      if (this.serverYaw != f || this.serverPitch != f2) {
         mc.getNetworkHandler()
            .sendPacket(
               new Full(
                  GGBoyClient.playerStateTracker.getServerX(),
                  GGBoyClient.playerStateTracker.getServerY(),
                  GGBoyClient.playerStateTracker.getServerZ(),
                  f,
                  f2,
                  GGBoyClient.playerStateTracker.isServerOnGround(),
                  mc.player.horizontalCollision
               )
            );
      }
   }
}
