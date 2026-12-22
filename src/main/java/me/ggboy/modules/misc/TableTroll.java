package me.ggboy.modules.misc;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.Blocks;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
public class TableTroll extends Module {
   public NumberSetting limit = new NumberSetting("Limit", "The maximum number of blocks that can be placed each group.", 4, 1, 20);
   public NumberSetting delay = new NumberSetting("Delay", "The delay in ticks between each group of placements.", 0, 0, 20);
   private int delayTicks = 0;

   public TableTroll() {
      super("TableTroll", "Those who know", ModuleCategory.MISCELLANEOUS);
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.delayTicks < this.delay.getValue().intValue()) {
         this.delayTicks++;
      } else {
         int i = 0;

         for (int i2 = 0; i2 < GGBoyClient.playerTracker.lookupReach(5.0) && i <= this.limit.getValue().intValue(); i2++) {
            BlockPos pos = mc.player.getBlockPos().add(GGBoyClient.playerTracker.getOffsetVector(i2));
            if (WorldUtils.canPlaceAt(pos)
               && !mc.world.getBlockState(pos.down()).isReplaceable()
               && mc.world.getBlockState(pos.down()).getBlock() != Blocks.ENDER_CHEST) {
               WorldUtils.interactBlockNoSwing(pos, WorldUtils.findPlaceDirectionVisible(pos, false), Hand.MAIN_HAND, false, false);
               this.delayTicks = this.delay.getValue().intValue();
               i++;
            }
         }
      }
   }
}
