package me.ggboy.modules.player;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.litematica.world.WorldSchematic;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.PrinterMode;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import me.ggboy.utils.world.SchematicBlockState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.CrafterBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallBannerBlock;
import net.minecraft.block.WallRedstoneTorchBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.ChestType;
import net.minecraft.block.enums.Orientation;
import net.minecraft.block.enums.SlabType;
import net.minecraft.item.Items;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.math.Direction;
public class Printer extends Module {
   public ModeSetting placeMode = new ModeSetting(
      "placeMode", "放置模式", "STRICT", (String[])Arrays.stream(PrinterMode.values()).map(PrinterMode::getDisplayName).toArray(String[]::new)
   );
   public NumberSetting range = new NumberSetting("range", "范围", 4.0F, 1.0F, 6.0F);
   public NumberSetting delay = new NumberSetting("delay", "延迟", 0, 0, 10);
   public NumberSetting placeNums = new NumberSetting("placeNums", "每tick放置方块数量", 1, 1, 6);
   public BooleanSetting onlyBottom = new BooleanSetting("OnlyBottom", "只在Y值低于你脚的地方放置方块", false);
   public BooleanSetting cache = new BooleanSetting("cache", "缓存", false);
   public NumberSetting cacheDelay = new NumberSetting("cacheDelay", "缓存延迟", 1, 1, 10);
   public BooleanSetting render = new BooleanSetting("render", "渲染", false);
   public ColorSetting sideColor = new ColorSetting("sideColor", "侧面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting lineColor = new ColorSetting("lineColor", "边框线颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   private ArrayList<BlockPos> positions = new ArrayList<>();
   private Map<Object, BlockState> states = new HashMap<>();
   private int placeDelayTicks = 0;
   public List list = Arrays.asList(Blocks.OBSERVER);
   public ConcurrentHashMap map = new ConcurrentHashMap();

   public ArrayList collectSchematicBlocks() {
      WorldSchematic schematicWorld = SchematicWorldHandler.getSchematicWorld();
      ArrayList list = MiningUtils.getBlocksInRange(this.range.getValue().floatValue());
      this.positions.clear();
      this.states.clear();

      for (BlockPos pos : (Iterable<BlockPos>) (list)) {
         if (!this.cache.getValue() || !this.map.containsKey(pos)) {
            SchematicBlockState schematicBlockState = new SchematicBlockState(mc.player.getWorld(), schematicWorld, pos);
            if ((
                  this.placeMode.getValue().equals(PrinterMode.LEGIT.displayName)
                     ? MiningUtils.canPlaceBlockHere(pos, this.range.getValue().floatValue(), true)
                     : PlacementUtils.getPlaceDirection(pos, true) != null
               )
               && schematicBlockState.targetState.getBlock() != Blocks.AIR
               && schematicBlockState.targetState.getBlock() != schematicBlockState.currentState.getBlock()
               && pos.getY() <= DataManager.getRenderLayerRange().getLayerMax()
               && schematicBlockState.targetState.getBlock().asItem() != Items.AIR
               && InventoryUtils.findItems(schematicBlockState.targetState.getBlock().asItem()).isFound()
               && (!this.onlyBottom.getValue() || pos.getY() == mc.player.getBlockY() - 1)
               && mc.world.getBlockState(pos).isReplaceable()
               && !this.positions.contains(pos)) {
               this.positions.add(pos);
               this.states.put(pos, schematicBlockState.targetState);
            }
         }
      }

      return this.positions;
   }

   public Direction rotateClockwise(Direction direction) {
      switch (direction) {
         case NORTH:
            return Direction.EAST;
         case SOUTH:
            return Direction.WEST;
         case EAST:
            return Direction.SOUTH;
         case WEST:
            return Direction.NORTH;
         default:
            return direction;
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue() && this.positions.size() > 0) {
         for (int i = 0; i < this.positions.size(); i++) {
            double d = ((BlockPos)this.positions.get(i)).getX();
            double d2 = ((BlockPos)this.positions.get(i)).getY();
            double d3 = ((BlockPos)this.positions.get(i)).getZ();
            double d4 = ((BlockPos)this.positions.get(i)).getX() + 1;
            double d5 = ((BlockPos)this.positions.get(i)).getY() + 1;
            double d6 = ((BlockPos)this.positions.get(i)).getZ() + 1;
            RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.lineColor.getColor());
            RenderUtils.queueFilledBox(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.sideColor.getColor());
         }
      }
   }

   public Direction rotateCounterClockwise(Direction direction) {
      switch (direction) {
         case NORTH:
            return Direction.WEST;
         case SOUTH:
            return Direction.EAST;
         case EAST:
            return Direction.NORTH;
         case WEST:
            return Direction.SOUTH;
         default:
            return direction;
      }
   }

   private boolean isSpecialPlacementBlock(Object obj) {
      if (this.list.contains((Block)obj)) {
         return true;
      } else {
         return (Block)obj instanceof StairsBlock ? true : (Block)obj instanceof FenceGateBlock;
      }
   }

   @Override
   public void onEnable() {
      this.map.clear();
      this.placeDelayTicks = 0;
   }

   public Printer() {
      super("Printer", "投影打印机", ModuleCategory.PLAYER);
      this.setDescription("投影打印机");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         WorldSchematic schematicWorld = SchematicWorldHandler.getSchematicWorld();
         if (mc.player != null) {
            if (schematicWorld != null) {
               if (this.placeDelayTicks < this.delay.getValue().intValue()) {
                  this.placeDelayTicks++;
               } else {
                  this.placeDelayTicks = 0;
                  this.collectSchematicBlocks();
                  if (this.positions.size() != 0) {
                     List list = this.positions
                        .stream()
                        .sorted(Comparator.comparingDouble(arg -> arg.getSquaredDistance(mc.player.getPos())))
                        .toList();
                     int i = Math.min(this.placeNums.getValue().intValue(), list.size());
                     int i2 = 0;

                     for (int i3 = 0; i2 < list.size() && i3 <= i; i2++) {
                        BlockPos pos = (BlockPos)list.get(i2);
                        BlockState state = (BlockState)this.states.get(pos);
                        int i4 = InventoryUtils.indexOfItem(state.getBlock().asItem());
                        if (i4 != -1) {
                           if (this.cache.getValue() && state.getBlock() instanceof SlabBlock) {
                              ConcurrentHashMap map = this.map;
                              Stopwatch stopwatch = new Stopwatch();
                              map.put(pos, stopwatch);
                           }

                           if (state.getBlock() instanceof ChestBlock) {
                              ChestType chestType = state.get(ChestBlock.CHEST_TYPE);
                              Direction direction = state.get(Properties.HORIZONTAL_FACING);
                              if (chestType == ChestType.SINGLE) {
                                 InventoryUtils.swapWithSelectedSlot(i4);
                                 Block block = state.getBlock();
                                 if (PlacementUtils.placeWithFacing(pos, true, true, this.isSpecialPlacementBlock(block) ? direction : direction.getOpposite())) {
                                    i3++;
                                 }
                              } else if (mc.world
                                 .getBlockState(pos.offset(chestType == ChestType.LEFT ? this.rotateClockwise(direction) : this.rotateCounterClockwise(direction)))
                                 .getBlock() instanceof ChestBlock) {
                                 InventoryUtils.swapWithSelectedSlot(i4);
                                 if (PlacementUtils.canPlaceFacing(pos, true, true, chestType == ChestType.LEFT ? this.rotateClockwise(direction) : this.rotateCounterClockwise(direction))) {
                                    i3++;
                                 }
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i4);
                                 if (PlacementUtils.placeWithFacing(pos, true, true, this.isSpecialPlacementBlock(state.getBlock()) ? direction : direction.getOpposite())) {
                                    i3++;
                                 }
                              }
                           } else if (state.getBlock() instanceof ButtonBlock || state.getBlock() instanceof LeverBlock) {
                              BlockFace blockFace = state.get(Properties.BLOCK_FACE);
                              if (blockFace == BlockFace.CEILING) {
                                 Direction direction2 = state.get(Properties.HORIZONTAL_FACING);
                                 InventoryUtils.swapWithSelectedSlot(i4);
                                 if (PlacementUtils.placeAvoidingSideWithFacing(pos, true, true, Direction.UP, direction2)) {
                                    i3++;
                                 }
                              } else if (blockFace == BlockFace.FLOOR) {
                                 Direction direction3 = state.get(Properties.HORIZONTAL_FACING);
                                 InventoryUtils.swapWithSelectedSlot(i4);
                                 if (PlacementUtils.placeAvoidingSideWithFacing(pos, true, true, Direction.DOWN, direction3)) {
                                    i3++;
                                 }
                              } else if (blockFace == BlockFace.WALL) {
                                 Direction direction4 = state.get(Properties.HORIZONTAL_FACING);
                                 InventoryUtils.swapWithSelectedSlot(i4);
                                 if (PlacementUtils.canPlaceFacing(pos, true, true, direction4.getOpposite())) {
                                    i3++;
                                 }
                              }
                           } else if (state.getBlock() instanceof WallSignBlock
                              || state.getBlock() instanceof WallTorchBlock
                              || state.getBlock() instanceof WallRedstoneTorchBlock
                              || state.getBlock() instanceof WallBannerBlock) {
                              Direction direction5 = state.get(Properties.HORIZONTAL_FACING);
                              InventoryUtils.swapWithSelectedSlot(i4);
                              if (PlacementUtils.canPlaceFacing(pos, true, true, direction5.getOpposite())) {
                                 i3++;
                              }
                           } else if (state.getBlock() instanceof TrapdoorBlock) {
                              Direction direction6 = state.get(Properties.HORIZONTAL_FACING);
                              EnumProperty<BlockHalf> BLOCK_HALF = Properties.BLOCK_HALF;
                              BlockHalf blockHalf = state.get(BLOCK_HALF);
                              boolean flag = (Boolean)state.get(Properties.OPEN);
                              InventoryUtils.swapWithSelectedSlot(i4);
                              if (PlacementUtils.placeDirectionalHalf(pos, true, true, direction6.getOpposite(), blockHalf)) {
                                 i3++;
                                 if (flag) {
                                    PlacementUtils.interactBlock(pos, Direction.UP, true, Hand.MAIN_HAND, SwingMode.All);
                                 }
                              }
                           } else if (state.getBlock() == Blocks.HOPPER) {
                              Direction direction7 = state.get(Properties.HOPPER_FACING);
                              InventoryUtils.swapWithSelectedSlot(i4);
                              if (PlacementUtils.canPlaceFacing(pos, true, true, direction7)) {
                                 i3++;
                              }
                           } else if (state.getBlock() instanceof SlabBlock && state.get(Properties.SLAB_TYPE) == SlabType.TOP) {
                              InventoryUtils.swapWithSelectedSlot(i4);
                              if (PlacementUtils.placeExcludingUp(pos, true, true)) {
                                 i3++;
                              }
                           } else if (state.getBlock() instanceof SlabBlock && state.get(Properties.SLAB_TYPE) == SlabType.BOTTOM) {
                              InventoryUtils.swapWithSelectedSlot(i4);
                              if (PlacementUtils.placeExcludingDown(pos, true, true)) {
                                 i3++;
                              }
                           } else if (state.getBlock() instanceof StairsBlock) {
                              Direction direction8 = state.get(Properties.HORIZONTAL_FACING);
                              BlockHalf blockHalf2 = state.get(Properties.BLOCK_HALF);
                              InventoryUtils.swapWithSelectedSlot(i4);
                              if (PlacementUtils.placeDirectionalHalf(pos, true, true, direction8, blockHalf2)) {
                                 i3++;
                              }
                           } else if (state.getBlock() instanceof CrafterBlock) {
                              Direction facing = ((Orientation)state.get(Properties.ORIENTATION)).getFacing();
                              Direction rotation = ((Orientation)state.get(Properties.ORIENTATION)).getRotation();
                              InventoryUtils.swapWithSelectedSlot(i4);
                              if (PlacementUtils.placeWithDualFacing(pos, true, true, facing.getOpposite(), facing == Direction.DOWN ? rotation.getOpposite() : rotation)) {
                                 i3++;
                              }
                           } else if (state.getProperties().contains(Properties.FACING)) {
                              Direction direction9 = state.get(Properties.FACING);
                              InventoryUtils.swapWithSelectedSlot(i4);
                              if (PlacementUtils.placeWithFacing(pos, true, true, this.isSpecialPlacementBlock(state.getBlock()) ? direction9 : direction9.getOpposite())) {
                                 i3++;
                              }
                           } else if (state.getProperties().contains(Properties.HOPPER_FACING)) {
                              Direction direction10 = state.get(Properties.HOPPER_FACING);
                              InventoryUtils.swapWithSelectedSlot(i4);
                              if (PlacementUtils.placeWithFacing(pos, true, true, direction10.getOpposite())) {
                                 i3++;
                              }
                           } else {
                              Collection properties = state.getProperties();
                              EnumProperty HORIZONTAL_FACING = Properties.HORIZONTAL_FACING;
                              if (properties.contains(HORIZONTAL_FACING)) {
                                 Direction direction11 = state.get(Properties.HORIZONTAL_FACING);
                                 if (direction11 == Direction.UP || direction11 == Direction.DOWN) {
                                    continue;
                                 }

                                 InventoryUtils.swapWithSelectedSlot(i4);
                                 if (PlacementUtils.placeWithFacing(pos, true, true, this.isSpecialPlacementBlock(state.getBlock()) ? direction11 : direction11.getOpposite())) {
                                    BooleanProperty OPEN = Properties.OPEN;
                                    if (state.contains(OPEN) && (Boolean)state.get(Properties.OPEN)) {
                                       PlacementUtils.interactBlock(pos, Direction.UP, true, Hand.MAIN_HAND, SwingMode.All);
                                    }

                                    i3++;
                                 }
                              } else if (state.getProperties().contains(Properties.AXIS)) {
                                 InventoryUtils.swapWithSelectedSlot(i4);
                                 EnumProperty AXIS = Properties.AXIS;
                                 if (PlacementUtils.canPlaceFacing(pos, true, true, ((Axis)state.get(AXIS)).getPositiveDirection())
                                    || PlacementUtils.canPlaceFacing(pos, true, true, ((Axis)state.get(Properties.AXIS)).getNegativeDirection())) {
                                    i3++;
                                 }
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i4);
                                 if (PlacementUtils.canPlaceAt(pos, true, true)) {
                                    i3++;
                                 }
                              }
                           }

                           InventoryUtils.swapWithSelectedSlot(i4);
                           InventoryUtils.closeHandledScreen();
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
