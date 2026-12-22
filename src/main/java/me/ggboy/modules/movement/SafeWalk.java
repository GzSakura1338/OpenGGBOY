package me.ggboy.modules.movement;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.utils.world.MiningUtils;
import net.minecraft.block.SlabBlock;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
public class SafeWalk extends Module {
   private BooleanSetting withSneak = new BooleanSetting("WithSneak", "自动下蹲", false);
   private boolean active = false;

   @Override
   public void onEnable() {
      this.active = false;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.withSneak.getValue()) {
            BlockPos down = mc.player.getBlockPos().down();
            if ((mc.world.getBlockState(down).getBlock().asItem() == Items.AIR || mc.world.getBlockState(down).isReplaceable())
               && !mc.player.isInLava()
               && !mc.player.isSwimming()
               && !mc.player.isTouchingWater()
               && mc.player.isOnGround()
               && !(mc.world.getBlockState(mc.player.getBlockPos()).getBlock() instanceof SlabBlock)
               && !MiningUtils.isFullBlock(mc.player.getBlockPos())) {
               mc.options.sneakKey.setPressed(true);
               if (!this.active) {
                  this.active = true;
               }
            } else if (this.active) {
               this.active = false;
               mc.options.sneakKey.setPressed(false);
            }
         }
      }
   }

   public SafeWalk() {
      super("SafeWalk", "Prevents you from falling off blocks.", ModuleCategory.MOVEMENT);
      this.setDescription("安全行走");
   }
}
