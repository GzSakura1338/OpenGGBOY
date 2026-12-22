package me.ggboy.modules.player;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
public class AutoTorch extends Module {
   public AutoTorch() {
      super("AutoTorch", "自动插火把", ModuleCategory.PLAYER);
      this.setDescription("自动插火把");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         int i = InventoryUtils.indexOfItem(Items.TORCH);
         if (i != -1 && mc.world.getLightLevel(LightType.BLOCK, mc.player.getBlockPos()) == 0) {
            ClientWorld world = mc.world;
            BlockPos blockPos = mc.player.getBlockPos();
            if (world.getBlockState(blockPos).getBlock().asItem() == Items.AIR) {
               InventoryUtils.swapWithSelectedSlot(i);
               PlacementUtils.canPlaceAt(mc.player.getBlockPos());
               InventoryUtils.swapWithSelectedSlot(i);
            }
         }
      }
   }
}
