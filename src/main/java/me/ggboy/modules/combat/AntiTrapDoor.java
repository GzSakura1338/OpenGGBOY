package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.List;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.item.Items;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
public class AntiTrapDoor extends Module {
   public BooleanSetting useWeb = new BooleanSetting("UseWeb", "使用线/蜘蛛网", false);
   public List<BlockPos> positions = new ArrayList<>();

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         this.positions = PlayerUtils.getOccupiedPositions(mc.player);

         for (BlockPos pos : this.positions) {
            BlockState state = mc.world.getBlockState(pos);
            if (state.getBlock() instanceof TrapdoorBlock) {
               BooleanProperty OPEN = Properties.OPEN;
               if (!(Boolean)state.get(OPEN) && state.getBlock() != Blocks.IRON_TRAPDOOR) {
                  PlacementUtils.interactBlock(pos, PlayerUtils.getClosestFacing(pos), true, Hand.MAIN_HAND, SwingMode.All);
               }
            }
         }

         if (this.useWeb.getValue()
            && mc.world.getBlockState(mc.player.getBlockPos().up()).getBlock() instanceof TrapdoorBlock
            && MiningUtils.canPlaceObsidianStrict(mc.player.getBlockPos(), false)) {
            int i = InventoryUtils.findItemsInHandOrHotbar(Items.STRING).slot();
            if (i == -1) {
               i = InventoryUtils.findInMainInventory(Items.STRING).slot();
               if (i == -1) {
                  i = InventoryUtils.findItemsInHandOrHotbar(Items.COBWEB).slot();
                  if (i == -1) {
                     i = InventoryUtils.findInMainInventory(Items.COBWEB).slot();
                  }
               }
            }

            if (i == -1) {
               return;
            }

            int i2 = mc.player.getInventory().selectedSlot;
            if (i < 9 && i != i2) {
               InventoryUtils.selectHotbarSlot(i);
            } else if (i >= 9) {
               InventoryUtils.swapWithSelectedSlot(i);
            }

            PlacementUtils.canPlaceAt(mc.player.getBlockPos());
            if (i < 9 && i != i2) {
               InventoryUtils.selectHotbarSlot(i2);
            } else if (i >= 9) {
               InventoryUtils.swapWithSelectedSlot(i);
            }
         }
      }
   }

   public AntiTrapDoor() {
      super("AntiTrapDoor", "反活版门", ModuleCategory.COMBAT);
      this.setDescription("反活版门");
   }
}
