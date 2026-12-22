package me.ggboy.modules.player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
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
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction.Axis;
public class AutoPlaceStep extends Module {
   public NumberSetting range = new NumberSetting("range", "范围", 4.0F, 1.0F, 6.0F);
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西时停止", false);
   public ModeSetting blocks = new ModeSetting("blocks", "方块类型", "SLAB", new String[]{"SLAB", "TRAPDOOR", "BUTTON", "RAIL"});
   public NumberSetting delay = new NumberSetting("delay", "延迟", 0, 0, 10);
   public NumberSetting placeNums = new NumberSetting("placeNums", "每tick放置方块数量", 1, 1, 6);
   public BooleanSetting cache = new BooleanSetting("cache", "缓存", false);
   public NumberSetting cacheDelay = new NumberSetting("cacheDelay", "缓存延迟", 1, 1, 10);
   public BooleanSetting render = new BooleanSetting("render", "渲染", false);
   public ColorSetting sideColor = new ColorSetting("sideColor", "侧面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting lineColor = new ColorSetting("lineColor", "边框线颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   private final List<BlockPos> positions = new ArrayList<>();
   private boolean resetPending;
   private int placeDelayTicks;
   private boolean initialized = false;
   public ConcurrentHashMap<BlockPos, Stopwatch> stopwatches = new ConcurrentHashMap<>();

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue() && this.positions.size() > 0 && this.findMatchingBlockSlot() != -1) {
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

   public Class getTargetBlockClass(String s) {
      switch (s) {
         case "RAIL":
               return AbstractRailBlock.class;
            
         case "SLAB":
               return SlabBlock.class;
            
         case "BUTTON":
               return ButtonBlock.class;
            
         case "TRAPDOOR":
               return TrapdoorBlock.class;
            
      }

      return SlabBlock.class;
   }

   public int findMatchingBlockSlot() {
      int i = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack != ItemStack.EMPTY) {
            if (this.getTargetBlockClass(this.blocks.getValue()).isInstance(stack.getItem())) {
               return i;
            }

            if (stack.getItem() instanceof BlockItem) {
               String value = this.blocks.getValue();
               if (this.getTargetBlockClass(value).isInstance(((BlockItem)stack.getItem()).getBlock())) {
                  return i;
               }
            }
         }
      } while (++i < 36);

      return -1;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.pauseOnUse.getValue()) {
            if (mc.player.isUsingItem()
               || mc.options.useKey.isPressed() && mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) != null) {
               return;
            }

            ComponentMap components = mc.player.getOffHandStack().getItem().getComponents();
            ComponentType FOOD = DataComponentTypes.FOOD;
            if (components.get(FOOD) != null) {
               return;
            }
         }

         if (this.placeDelayTicks < this.delay.getValue().intValue()) {
            this.placeDelayTicks++;
         } else {
            this.placeDelayTicks = 0;
            if (!this.stopwatches.isEmpty()) {
               for (BlockPos pos : this.stopwatches.keySet()) {
                  if (((Stopwatch)this.stopwatches.get(pos)).hasPassed(this.cacheDelay.getValue().intValue() * 100L)) {
                     this.stopwatches.remove(pos);
                  }
               }
            }

            this.scanValidPositions();
            if (this.positions.size() != 0) {
               int i = this.findMatchingBlockSlot();
               if (i != -1) {
                  int i2 = 0;
                  int i3 = mc.player.getInventory().selectedSlot;

                  for (int i4 = 0; i4 < this.positions.size() && i2 <= this.placeNums.getValue().intValue(); i4++) {
                     if (!this.isStepLikeBlock(mc.world.getBlockState((BlockPos)this.positions.get(i4)).getBlock())) {
                        if (this.cache.getValue() && !this.stopwatches.isEmpty()) {
                           ConcurrentHashMap stopwatches = this.stopwatches;
                           Object obj = this.positions.get(i4);
                           if (stopwatches.containsKey(obj)) {
                              continue;
                           }
                        }

                        if (i < 9) {
                           InventoryUtils.selectHotbarSlot(i);
                        } else {
                           InventoryUtils.swapWithSelectedSlot(i);
                        }

                        if (PlacementUtils.canPlaceAt((BlockPos)this.positions.get(i4), true, true)) {
                           i2++;
                           if (this.cache.getValue()) {
                              ConcurrentHashMap stopwatches2 = this.stopwatches;
                              BlockPos pos2 = (BlockPos)this.positions.get(i4);
                              Stopwatch stopwatch = new Stopwatch();
                              BlockPos pos3 = pos2;
                              stopwatches2.put(pos3, stopwatch);
                           }
                        }

                        if (i < 9) {
                           InventoryUtils.selectHotbarSlot(i3);
                        } else {
                           InventoryUtils.swapWithSelectedSlot(i);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void scanValidPositions() {
      this.positions.clear();
      Iterator iterator = MiningUtils.getBlocksInRange(this.range.getValue().floatValue()).iterator();

      while (iterator.hasNext()) {
         BlockPos pos = (BlockPos)iterator.next();
         if (!mc.world.getBlockState(pos.down()).isFullCube(mc.world, pos.down())
            || MiningUtils.CONTAINER_BLOCKS.contains(mc.world.getBlockState(pos.down()).getBlock())
            || !mc.world.getBlockState(pos.up()).isAir()
            || mc.world.getBlockState(pos).getBlock() == Blocks.WATER
            || mc.world.getBlockState(pos).getBlock() == Blocks.LAVA
            || this.isStepLikeBlock(mc.world.getBlockState(pos).getBlock())
            || !PlacementUtils.hasPlaceDirection(pos, true)
            || !MiningUtils.canPlaceObsidian(pos)) {
            if (!(1.0 > mc.world.getBlockState(pos.down()).getCollisionShape(mc.world, pos.down()).getMax(Axis.Y))
               || !(mc.world.getBlockState(pos.down()).getCollisionShape(mc.world, pos.down()).getMax(Axis.Y) > 0.8)
               || !MiningUtils.canPlaceObsidian(pos)) {
               continue;
            }

            List CONTAINER_BLOCKS = MiningUtils.CONTAINER_BLOCKS;
            ClientWorld world = mc.world;
            BlockPos down = pos.down();
            if (CONTAINER_BLOCKS.contains(world.getBlockState(down).getBlock())) {
               continue;
            }
         }

         this.positions.add(pos);
      }
   }

   private boolean isStepLikeBlock(Object obj) {
      return (Block)obj instanceof SlabBlock
         || (Block)obj instanceof TrapdoorBlock
         || (Block)obj instanceof AbstractRailBlock
         || (Block)obj instanceof ButtonBlock;
   }

   @Override
   public void onEnable() {
      if (!this.positions.isEmpty()) {
         this.positions.clear();
      }

      this.placeDelayTicks = 0;
      this.resetPending = false;
      this.stopwatches.clear();
   }

   public AutoPlaceStep() {
      super("AutoPlaceStep", "铺半砖防刷怪", ModuleCategory.PLAYER);
      String s = "自动放半砖";
      this.setDescription(s);
   }
}
