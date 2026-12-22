package me.ggboy.modules.player;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.BlockPlaceEvent;
import me.ggboy.events.impl.BreakBlockGhostCheckEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
public class NoGhostBlocks extends Module {
   public BooleanSetting breaking = new BooleanSetting("breaking", "破坏", true);
   public BooleanSetting placing = new BooleanSetting("placing", "放置", true);

   @EventHandler
   public void onBreakBlockGhostCheck(BreakBlockGhostCheckEvent event) {
      if (this.isInWorld()) {
         if (!mc.isInSingleplayer() && this.breaking.getValue()) {
            event.setCancelled(true);
            BlockState state = mc.world.getBlockState(event.pos);
            Block block = state.getBlock();
            ClientPlayerEntity player = mc.player;
            BlockPos pos = event.pos;
            ClientWorld world = mc.world;
            block.onBreak(world, pos, state, player);
         }
      }
   }

   @EventHandler
   public void onBlockPlace(BlockPlaceEvent event) {
      if (this.placing.getValue()) {
         event.setCancelled(true);
      }
   }

   public NoGhostBlocks() {
      super("NoGhostBlocks", "NoGhostBlocks", ModuleCategory.PLAYER);
   }
}
