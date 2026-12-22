package me.ggboy.modules.movement;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.MouseButtonEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.KeyBind;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class Scaffold extends Module {
   public RegistryListSetting blocks = new RegistryListSetting("Blocks", "The list of  blocks.", RegistryKind.BLOCKS);
   public BooleanSetting toggleOnRelease = new BooleanSetting("ToggleOnRelease", "Toggle on release", false);
   public BooleanSetting strict = new BooleanSetting("Strict", "", false);
   public GroupSetting toggle = new GroupSetting("Toggle", "The category for settings related to attack prediction.");
   public BooleanSetting fly = new BooleanSetting("Fly", "飞行中关闭", new GroupExpandedVisibility(this.toggle), true);
   public BooleanSetting death = new BooleanSetting("death", "死亡后关闭", new GroupExpandedVisibility(this.toggle), false);

   @EventHandler
   public void onMouseButton(MouseButtonEvent event) {
      if (this.getBindKey() != KeyBind.createDefault().getValue() && this.toggleOnRelease.getValue()) {
         if (-(event.getButton() + 1) == this.getBindKey() && KeyAction.fromId(event.getAction()).equals(KeyAction.Release)) {
            this.setEnabled(false);
         }
      }
   }

   public Scaffold() {
      super("Scaffold", "自动搭路", ModuleCategory.MOVEMENT);
      this.setDescription("自动搭路");
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.getBindKey() != KeyBind.createDefault().getValue() && this.toggleOnRelease.getValue()) {
         if (event.getKey() == this.getBindKey() && KeyAction.fromId(event.getAction()).equals(KeyAction.Release)) {
            this.setEnabled(false);
         }
      }
   }

   public BlockPos findPlacePos() {
      BlockPos down = mc.player.getBlockPos().down();
      if (mc.world.getBlockState(down).isReplaceable() && PlacementUtils.hasPlaceDirection(down, this.strict.getValue()) && MiningUtils.canPlaceObsidian(down)) {
         return mc.player.getBlockPos().down();
      } else {
         for (Direction direction : Direction.values()) {
            if (!direction.equals(Direction.UP)
               && mc.world.getBlockState(down.offset(direction)).isReplaceable()
               && PlacementUtils.hasPlaceDirection(down.offset(direction), this.strict.getValue())
               && MiningUtils.canPlaceObsidian(down.offset(direction))) {
               return down.offset(direction);
            }
         }

         return null;
      }
   }

   public int findBlockSlot() {
      int i = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() instanceof BlockItem arg
            && arg.getBlock().getDefaultState().isFullCube(mc.world, mc.player.getBlockPos())
            && this.blocks.contains(arg.getBlock())) {
            return i;
         }
      } while (++i < 36);

      return -1;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.fly.getValue() && mc.player.isGliding()) {
            this.setEnabled(false);
         } else if (this.death.getValue() && mc.player.isDead()) {
            this.setEnabled(false);
         } else {
            if (mc.world.getBlockState(mc.player.getBlockPos().down()).getBlock().asItem().equals(Items.AIR)) {
               BlockPos findPlacePos2 = this.findPlacePos();
               if (findPlacePos2 == null) {
                  return;
               }

               int i = this.findBlockSlot();
               if (i == -1) {
                  return;
               }

               int i2 = mc.player.getInventory().selectedSlot;
               if (i == i2) {
                  PlacementUtils.canPlaceAt(findPlacePos2, this.strict.getValue(), true);
               } else if (i < 9) {
                  InventoryUtils.selectHotbarSlot(i);
                  PlacementUtils.canPlaceAt(findPlacePos2, this.strict.getValue(), true);
                  InventoryUtils.selectHotbarSlot(i2);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
                  PlacementUtils.canPlaceAt(findPlacePos2, this.strict.getValue(), true);
                  InventoryUtils.swapWithSelectedSlot(i);
               }
            }
         }
      }
   }
}
