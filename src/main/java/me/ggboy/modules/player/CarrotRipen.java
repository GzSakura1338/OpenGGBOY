package me.ggboy.modules.player;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.CarrotRipenType;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class CarrotRipen extends Module {
   public NumberSetting range = new NumberSetting("Range", "耕种距离", 4.0F, 2.0F, 6.0F);
   public NumberSetting times = new NumberSetting("Times", "每tick交互次数", 4, 1, 30);
   public BooleanSetting ripen = new BooleanSetting("Ripen", "骨粉催熟", true);
   public BooleanSetting trueClick = new BooleanSetting("TrueClick", "真实敲击", false);
   public ModeSetting type = new ModeSetting("Type", "种植类型", CarrotRipenType.CARROT.name(), (String[])Arrays.stream(CarrotRipenType.values()).map(Enum::name).toArray(String[]::new));
   public int useCount = 0;
   public List list = Arrays.asList("CARROT", "POTATO", "WHEAT");
   public List list2 = Arrays.asList("Birch", "JUNGLE", "CHERRY", "SPRUCE", "OAK");

   public Block getCropBlock(String s) {
      switch (s) {
         case "JUNGLE":
               return Blocks.JUNGLE_SAPLING;
            
         case "POTATO":
               return Blocks.POTATOES;
            
         case "SPRUCE":
               return Blocks.SPRUCE_SAPLING;
            
         case "OAK":
               return Blocks.OAK_SAPLING;
            
         case "Birch":
               return Blocks.BIRCH_SAPLING;
            
         case "WHEAT":
               return Blocks.WHEAT;
            
         case "NEATHERWART":
               return Blocks.NETHER_WART;
            
         case "SEAGRASS":
               return Blocks.SEAGRASS;
            
         case "CARROT":
               return Blocks.CARROTS;
            
         case "CHERRY":
               return Blocks.CHERRY_SAPLING;
            
      }

      return Blocks.CARROTS;
   }

   public CarrotRipen() {
      super("CarrotRipen", "自动种植并催熟", ModuleCategory.PLAYER);
      this.setDescription("自动种植并催熟");
   }

   public Item getCropItem(String s) {
      switch (s) {
         case "JUNGLE":
               return Items.JUNGLE_SAPLING;
            
         case "POTATO":
               return Items.POTATO;
            
         case "SPRUCE":
               return Items.SPRUCE_SAPLING;
            
         case "OAK":
               return Items.OAK_SAPLING;
            
         case "Birch":
               return Items.BIRCH_SAPLING;
            
         case "WHEAT":
               return Items.WHEAT_SEEDS;
            
         case "NEATHERWART":
               return Items.NETHER_WART;
            
         case "SEAGRASS":
               return Items.SEAGRASS;
            
         case "CARROT":
               return Items.CARROT;
            
         case "CHERRY":
               return Items.CHERRY_SAPLING;
            
      }

      return Items.CARROT;
   }

   public Direction getClosestFace(BlockPos pos) {
      Vec3d eyePos = mc.player.getEyePos();
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (0 < i) {
         Direction direction = values[0];
         Vec3d toCenterPos = pos.offset(direction).toCenterPos();
         double d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);

         outerLoop:
         while (true) {
            Double doubleValue = d;

            do {
               if (++i2 >= i) {
                  return mc.player.getHorizontalFacing().getOpposite();
               }

               direction = values[i2];
               toCenterPos = pos.offset(direction).toCenterPos();
               d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);
               if (doubleValue == null) {
                  continue outerLoop;
               }
            } while (!(d < doubleValue));

            outerLoop2:
            while (true) {
               doubleValue = d;
               Direction direction2 = direction;

               while (++i2 < i) {
                  direction = values[i2];
                  toCenterPos = pos.offset(direction).toCenterPos();
                  d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);
                  if (doubleValue == null) {
                     doubleValue = d;
                  } else if (d < doubleValue) {
                     continue outerLoop2;
                  }
               }

               if (direction2 != null) {
                  return direction2;
               }

               return mc.player.getHorizontalFacing().getOpposite();
            }
         }
      } else {
         return mc.player.getHorizontalFacing().getOpposite();
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         for (BlockPos pos : (Iterable<BlockPos>) (MiningUtils.getBlocksInRange(this.range.getValue().floatValue()))) {
            if (this.useCount > this.times.getValue().intValue()) {
               this.useCount = 0;
               return;
            }

            if (this.type.getValue().equals(CarrotRipenType.SEAGRASS.name())) {
               if (mc.world.getBlockState(pos).getBlock() == Blocks.SEAGRASS) {
                  int i = InventoryUtils.indexOfItem(Items.SHEARS);
                  if (i != -1) {
                     InventoryUtils.swapWithSelectedSlot(i);
                     if (this.trueClick.getValue()) {
                        mc.interactionManager.updateBlockBreakingProgress(pos, PlayerUtils.getClosestFacing(pos));
                        mc.player.swingHand(Hand.MAIN_HAND);
                     } else {
                        mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos, PlayerUtils.getClosestFacing(pos.up())));
                        mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, PlayerUtils.getClosestFacing(pos.up())));
                     }

                     InventoryUtils.swapWithSelectedSlot(i);
                     this.useCount++;
                  }
               } else if (mc.world.getBlockState(pos).getBlock() == Blocks.WATER
                  && mc.world.getBlockState(pos.down()).isFullCube(mc.world, pos.down())
                  && this.ripen.getValue()) {
                  int i2 = InventoryUtils.indexOfItem(Items.BONE_MEAL);
                  if (i2 != -1) {
                     InventoryUtils.swapWithSelectedSlot(i2);
                     PlacementUtils.interactBlock(pos.down(), this.getClosestFace(pos.down()), true, Hand.MAIN_HAND, SwingMode.All);
                     InventoryUtils.swapWithSelectedSlot(i2);
                     this.useCount++;
                  }
               }
            } else if ((mc.world.getBlockState(pos).getBlock() != Blocks.FARMLAND || !this.list.contains(this.type.getValue()))
               && (!this.type.getValue().equals(CarrotRipenType.NEATHERWART.name()) || mc.world.getBlockState(pos).getBlock() != Blocks.SOUL_SAND)) {
               if (this.list2.contains(this.type.getValue())
                  && (mc.world.getBlockState(pos).getBlock() == Blocks.DIRT || mc.world.getBlockState(pos).getBlock() == Blocks.GRASS_BLOCK)) {
                  ClientWorld world = mc.world;
                  BlockPos pos2 = pos.up();
                  if (world.getBlockState(pos2).getBlock() == Blocks.AIR) {
                     int i3 = InventoryUtils.indexOfItem(this.getCropItem(this.type.getValue()));
                     if (i3 != -1) {
                        InventoryUtils.swapWithSelectedSlot(i3);
                        PlacementUtils.interactBlock(pos, Direction.UP, true, Hand.MAIN_HAND, SwingMode.All);
                        InventoryUtils.swapWithSelectedSlot(i3);
                        this.useCount++;
                     }
                  } else {
                     Block block = mc.world.getBlockState(pos.up()).getBlock();
                     String value = this.type.getValue();
                     if (block == this.getCropBlock(value) && this.ripen.getValue()) {
                        int i4 = InventoryUtils.indexOfItem(Items.BONE_MEAL);
                        if (i4 != -1) {
                           InventoryUtils.swapWithSelectedSlot(i4);
                           PlacementUtils.interactBlock(pos.up(), this.getClosestFace(pos.up()), true, Hand.MAIN_HAND, SwingMode.All);
                           InventoryUtils.swapWithSelectedSlot(i4);
                           this.useCount++;
                        }
                     }
                  }
               }
            } else if (mc.world.getBlockState(pos.up()).getBlock() == Blocks.AIR) {
               int i5 = InventoryUtils.indexOfItem(this.getCropItem(this.type.getValue()));
               if (i5 != -1) {
                  InventoryUtils.swapWithSelectedSlot(i5);
                  PlacementUtils.interactBlock(pos, Direction.UP, true, Hand.MAIN_HAND, SwingMode.All);
                  InventoryUtils.swapWithSelectedSlot(i5);
                  this.useCount++;
               }
            } else {
               Block block2 = mc.world.getBlockState(pos.up()).getBlock();
               String value2 = this.type.getValue();
               if (block2 == this.getCropBlock(value2)) {
                  BlockState state = mc.world.getBlockState(pos.up());
                  IntProperty AGE_7 = this.type.getValue().equals(CarrotRipenType.NEATHERWART.name()) ? Properties.AGE_3 : Properties.AGE_7;
                  int i6 = (Integer)state.get(AGE_7);
                  if (i6 < 7 && !this.type.getValue().equals(CarrotRipenType.NEATHERWART.name()) && this.ripen.getValue()) {
                     int i7 = InventoryUtils.indexOfItem(Items.BONE_MEAL);
                     if (i7 != -1) {
                        InventoryUtils.swapWithSelectedSlot(i7);
                        BlockPos pos3;
                        PlacementUtils.interactBlock(pos3 = pos.up(), this.getClosestFace(pos3), true, Hand.MAIN_HAND, SwingMode.All);
                        InventoryUtils.swapWithSelectedSlot(i7);
                        this.useCount++;
                     }
                  } else if (!this.type.getValue().equals(CarrotRipenType.NEATHERWART.name()) || i6 == 3) {
                     if (this.trueClick.getValue()) {
                        mc.interactionManager.updateBlockBreakingProgress(pos.up(), PlayerUtils.getClosestFacing(pos.up()));
                        mc.player.swingHand(Hand.MAIN_HAND);
                     } else {
                        mc.player
                           .networkHandler
                           .sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos.up(), PlayerUtils.getClosestFacing(pos.up())));
                        mc.player
                           .networkHandler
                           .sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos.up(), PlayerUtils.getClosestFacing(pos.up())));
                     }

                     this.useCount++;
                  }
               }
            }
         }
      }
   }
}
