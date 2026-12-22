package me.ggboy.modules.combat;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.EntityAddEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.world.HoleUtils;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class PearlCatcher extends Module {
   public ModeSetting switchMode = new ModeSetting(
      "Switch", "The mode that will be used for automatically switching to necessary items.", "Silent", HotbarUtils.SWITCH_MODES
   );
   public BooleanSetting rotate = new BooleanSetting("Rotate", "Sends a packet rotation whenever placing a block.", true);
   public NumberSetting range = new NumberSetting("Range", "The maximum range at which the blocks will be placed at.", 5.0, 0.0, 12.0);
   public NumberSetting enemyRange = new NumberSetting("EnemyRange", "The maximum distance at which the target should be at.", 8.0F, 0.0F, 16.0F);
   public NumberSetting distance = new NumberSetting("Distance", "The distance at which the obisidan block will be placed from the player.", 4.0F, 3.0F, 6.0F);
   public BooleanSetting holeCheck = new BooleanSetting("HoleCheck", "Only self traps whenever you are in a hole.", false);
   public BooleanSetting whileEating = new BooleanSetting("WhileEating", "Places blocks normally while eating.", true);
   public BooleanSetting itemDisable = new BooleanSetting("ItemDisable", "Toggles off the module whenever you run out of items to place with.", true);
   public BooleanSetting render = new BooleanSetting("Render", "Whether or not to render the place position.", true);

   public PearlCatcher() {
      super("PearlCatcher", "Places obsidian in the air to stop players pearls from reaching their destination.", ModuleCategory.COMBAT);
   }

   @EventHandler
   public void onEntityAdd(EntityAddEvent event) {
      if (event.getEntity() instanceof EnderPearlEntity arg && (this.whileEating.getValue() || !mc.player.isUsingItem())) {
         if (arg.getOwner() instanceof PlayerEntity arg2 && this.isValidTarget(arg2)) {
            this.warnNoBlocks(arg2);
         }
      }
   }

   private boolean isValidTarget(Object obj) {
      if ((PlayerEntity)obj == mc.player) {
         return false;
      } else if (mc.player.squaredDistanceTo((PlayerEntity)obj) > MathHelper.square(this.enemyRange.getValue().doubleValue())) {
         return false;
      } else {
         return GGBoyClient.friendManager.isFriend(((PlayerEntity)obj).getName().getString())
            ? false
            : !this.holeCheck.getValue() || HoleUtils.isInHole((PlayerEntity)obj);
      }
   }

   private void warnNoBlocks(Object obj) {
      if (Objects.equals("None".toUpperCase(), this.switchMode.getValue().toUpperCase()) && !(mc.player.getMainHandStack().getItem() instanceof BlockItem)
         )
       {
         if (this.itemDisable.getValue()) {
            GGBoyClient.chatManager.addTaggedMessage("You are currently not holding any blocks.", this.getName());
            this.setEnabled(false);
         }
      } else {
         int i = HotbarUtils.findHardestBlockSlot(
            0,
            !Objects.equals("AltSwap".toUpperCase(), this.switchMode.getValue().toUpperCase())
                  && !Objects.equals("AltPickup".toUpperCase(), this.switchMode.getValue().toUpperCase())
               ? 8
               : 35
         );
         int i2 = mc.player.getInventory().selectedSlot;
         if (i == -1) {
            if (this.itemDisable.getValue()) {
               GGBoyClient.chatManager.addTaggedMessage("No blocks could be found in your hotbar.", this.getName());
               this.setEnabled(false);
            }
         } else if (((PlayerEntity)obj).raycast(this.distance.getValue().floatValue(), 0.0F, false) instanceof BlockHitResult hitResult) {
            BlockPos blockPos = hitResult.getBlockPos();
            if (!(mc.player.squaredDistanceTo(Vec3d.ofCenter(blockPos)) > MathHelper.square(this.range.getValue().doubleValue()))) {
               if (mc.world.getBlockState(blockPos).getBlock().equals(Blocks.AIR)) {
                  HotbarUtils.selectSlot(this.switchMode.getValue(), i, i2);
                  WorldUtils.interactBlockWithHand(blockPos, WorldUtils.findPlaceDirectionVisible(blockPos, false), Hand.MAIN_HAND, this.rotate.getValue(), false, this.render.getValue());
                  HotbarUtils.restoreSlot(this.switchMode.getValue(), i, i2);
               }
            }
         }
      }
   }
}
