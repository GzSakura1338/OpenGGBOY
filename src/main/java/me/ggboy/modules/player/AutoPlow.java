package me.ggboy.modules.player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.AutoPlowMode;
import me.ggboy.modules.modes.PlowCrop;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.Blocks;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class AutoPlow extends Module {
   private final List list = Arrays.asList(Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.GRASS_BLOCK, Blocks.ROOTED_DIRT, Blocks.DIRT_PATH);
   public NumberSetting range = new NumberSetting("range", "耕种距离", 4.0F, 2.0F, 6.0F);
   public NumberSetting placeNums = new NumberSetting("placeNums", "一次耕种数量", 2, 0, 30);
   public NumberSetting delay = new NumberSetting("delay", "延迟", 2, 1, 6);
   public ModeSetting mode;
   public ModeSetting seedType;
   private List<BlockPos> positions;
   private List<BlockPos> plantablePositions;
   public Stopwatch stopwatch;

   public void plantSeeds() {
      this.getClass();
      int i = InventoryUtils.indexOfItem(this.getSeedItem(this.seedType.getValue()));
      if (i != -1) {
         this.scanPlantablePositions();
         if (!this.plantablePositions.isEmpty()) {
            int i2 = Math.min(this.placeNums.getValue().intValue(), this.plantablePositions.size());

            for (int i3 = 0; i3 < i2; i3++) {
               InventoryUtils.swapWithSelectedSlot(i);
               PlacementUtils.interactBlock((BlockPos)this.plantablePositions.get(i3), Direction.UP, true, Hand.MAIN_HAND, SwingMode.All);
               InventoryUtils.swapWithSelectedSlot(i);
            }
         }
      }
   }

   public void scanPlantablePositions() {
      this.plantablePositions.clear();
      Iterator iterator = MiningUtils.getBlocksInRange(this.range.getValue().floatValue()).iterator();

      while (iterator.hasNext()) {
         BlockPos pos = (BlockPos)iterator.next();
         if (this.seedType.getValue().equals(PlowCrop.SUGARCANE.name())) {
            if (mc.world.getBlockState(pos.up()).getBlock() == Blocks.AIR
               && (
                  mc.world.getBlockState(pos).getBlock() == Blocks.DIRT
                     || mc.world.getBlockState(pos).getBlock() == Blocks.GRASS_BLOCK
                     || mc.world.getBlockState(pos).getBlock() == Blocks.SAND
               )) {
               for (Direction direction : Direction.values()) {
                  if (!direction.equals(Direction.UP) && mc.world.getBlockState(pos.offset(direction)).getBlock() == Blocks.WATER) {
                     this.plantablePositions.add(pos);
                     break;
                  }
               }
            }
         } else if (mc.world.getBlockState(pos.up()).getBlock() == Blocks.AIR
            && (
               mc.world.getBlockState(pos).getBlock() == Blocks.FARMLAND
                  || (
                        mc.world.getBlockState(pos).getBlock() == Blocks.DIRT
                           || mc.world.getBlockState(pos).getBlock() == Blocks.GRASS_BLOCK
                           || mc.world.getBlockState(pos).getBlock() == Blocks.NETHERRACK
                           || mc.world.getBlockState(pos).getBlock() == Blocks.SOUL_SAND
                     )
                     && Objects.equals("NETHERWART", this.seedType.getValue())
            )) {
            this.plantablePositions.add(pos);
         }
      }
   }

   public AutoPlow() {
      super("AutoPlow", "自动耕种", ModuleCategory.PLAYER);
      String displayName = AutoPlowMode.PLOWANDPLANT.displayName;
      Stream stream = Arrays.stream(AutoPlowMode.values()).map(AutoPlowMode::getDisplayName);
      IntFunction intFunction = String[]::new;
      this.mode = new ModeSetting("mode", "耕种模式", displayName, (String[])stream.toArray(intFunction));
      this.seedType = new ModeSetting(
         "seedType",
         "种子类型",
         new ModeVisibility(this.mode, "PLANT", "PLOWANDPLANT"),
         "WHEAT",
         new String[]{"BEETROOT", "CARROT", "POTATO", "WHEAT", "MELON", "PUMPKIN", "WITHERROSE", "SUGARCANE", "NETHERWART"}
      );
      this.positions = new ArrayList();
      this.plantablePositions = new ArrayList();
      this.stopwatch = new Stopwatch();
      String s = "自动耕种";
      this.setDescription(s);
   }

   private int findSeedSlot() {
      return InventoryUtils.indexOfItem(this.getSeedItem(this.seedType.getValue()));
   }

   public void scanTillablePositions() {
      this.positions.clear();

      for (BlockPos pos : (Iterable<BlockPos>) (MiningUtils.getBlocksInRange(this.range.getValue().floatValue()))) {
         if (mc.world.getBlockState(pos.up()).getBlock() == Blocks.AIR && this.list.contains(mc.world.getBlockState(pos).getBlock())) {
            this.positions.add(pos);
         }
      }
   }

   public void tillSoil() {
      int i = InventoryUtils.findContainerSlotByClass(HoeItem.class);
      if (i != -1) {
         this.scanTillablePositions();
         if (!this.positions.isEmpty()) {
            int i2 = Math.min(this.placeNums.getValue().intValue(), this.positions.size());

            for (int i3 = 0; i3 < i2; i3++) {
               InventoryUtils.swapWithSelectedSlot(i);
               PlacementUtils.interactBlock((BlockPos)this.positions.get(i3), Direction.UP, true, Hand.MAIN_HAND, SwingMode.All);
               InventoryUtils.swapWithSelectedSlot(i);
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.stopwatch.hasPassed(this.delay.getValue().intValue() * 100)) {
            if (this.mode.getValue().equals(AutoPlowMode.PLOWANDPLANT.displayName)) {
               this.tillSoil();
               this.plantSeeds();
            }

            if (this.mode.getValue().equals(AutoPlowMode.PLOW.displayName)) {
               this.tillSoil();
            }

            if (this.mode.getValue().equals(AutoPlowMode.PLANT.displayName)) {
               this.plantSeeds();
            }

            this.stopwatch.reset();
         }
      }
   }

   public Item getSeedItem(String s) {
      switch (s) {
         case "BEETROOT":
               return PlowCrop.BEETROOT.getItem();
            
         case "POTATO":
               return PlowCrop.POTATO.getItem();
            
         case "SUGARCANE":
               return PlowCrop.SUGARCANE.getItem();
            
         case "WITHERROSE":
               return PlowCrop.WITHERROSE.getItem();
            
         case "NETHERWART":
               return PlowCrop.NETHERWART.getItem();
            
         case "MELON":
               return PlowCrop.MELON.getItem();
            
         case "WHEAT":
               return PlowCrop.WHEAT.getItem();
            
         case "PUMPKIN":
               return PlowCrop.PUMPKIN.getItem();
            
         case "CARROT":
               return PlowCrop.CARROT.getItem();
            
      }

      return PlowCrop.WHEAT.getItem();
   }
}
