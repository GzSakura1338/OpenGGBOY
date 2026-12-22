package me.ggboy.managers;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.GoalGetToBlock;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.utils.Rotation;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Field;
import java.util.function.Predicate;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.utils.baritone.ClientBaritoneProcess;
import me.ggboy.utils.baritone.CustomGoalXZ;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
public class BaritonePathManager implements PathManager, MinecraftAccess {
   private final VarHandle targetRotationHandle;
   private CustomGoalXZ customGoalXZ;
   public boolean initialized;

   @Override
   public void resumePathing() {
      this.initialized = false;
   }

   public BaritonePathManager() {
      GGBoyClient.EVENT_BUS.subscribe(this);
      Class classValue = BaritoneAPI.getProvider().getPrimaryBaritone().getLookBehavior().getClass();
      VarHandle varHandle = null;

      for (Field reflectField : classValue.getDeclaredFields()) {
         if (reflectField.getType() == Rotation.class) {
            VarHandle varHandle2;
            try {
               varHandle2 = MethodHandles.lookup().unreflectVarHandle(reflectField);
            } catch (IllegalAccessException e) {
               throw new RuntimeException(e);
            }

            varHandle = varHandle2;
            break;
         }
      }

      this.targetRotationHandle = varHandle;
      BaritoneAPI.getProvider().getPrimaryBaritone().getPathingControlManager().registerProcess(new ClientBaritoneProcess(this));
   }

   @Override
   public String getName() {
      return "Baritone";
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.customGoalXZ != null) {
         if (this.customGoalXZ != BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().getGoal()) {
            this.customGoalXZ = null;
         } else {
            this.customGoalXZ.recalculate();
         }
      }
   }

   @Override
   public void pausePathing() {
      this.initialized = true;
   }

   @Override
   public void pathTo(BlockPos pos, boolean flag) {
      if (flag) {
         BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalXZ(pos.getX(), pos.getZ()));
      } else {
         BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalGetToBlock(pos));
      }
   }

   @Override
   public boolean isPathing() {
      return BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().isPathing();
   }

   @Override
   public void cancelPathing() {
      BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
   }

   @Override
   public float getYaw() {
      Rotation rotation = (Rotation)this.targetRotationHandle.get(BaritoneAPI.getProvider().getPrimaryBaritone().getLookBehavior());
      return rotation == null ? 0.0F : rotation.getYaw();
   }

   @Override
   public void follow(Predicate predicate) {
      BaritoneAPI.getProvider().getPrimaryBaritone().getFollowProcess().follow(predicate);
   }

   @Override
   public void mine(Block... value) {
      BaritoneAPI.getProvider().getPrimaryBaritone().getMineProcess().mine(value);
   }

   @Override
   public float getPitch() {
      Rotation rotation = (Rotation)this.targetRotationHandle.get(BaritoneAPI.getProvider().getPrimaryBaritone().getLookBehavior());
      return rotation == null ? 0.0F : rotation.getPitch();
   }

   @Override
   public void pathInDirection(float f) {
      this.customGoalXZ = new CustomGoalXZ(f);
      BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(this.customGoalXZ);
   }
}
