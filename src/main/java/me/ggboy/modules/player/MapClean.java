package me.ggboy.modules.player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.managers.PathManagerProvider;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.world.MiningUtils;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class MapClean extends Module {
   public NumberSetting breakNums = new NumberSetting("BreakNums", "一次性清理数量", 10, 1, 10);
   public NumberSetting delay = new NumberSetting("Delay", "延迟", 10, 1, 30);
   public NumberSetting breakRange = new NumberSetting("BreakRange", "敲击范围", 4.0F, 1.0F, 6.0F);
   public NumberSetting pointX1 = new NumberSetting("PointX1", "X1轴限制", 0, -30000000, 30000000);
   public NumberSetting pointY = new NumberSetting("PointY", "Y轴限制", 0, -600, 600);
   public NumberSetting pointZ1 = new NumberSetting("PointZ1", "Z1轴限制", 0, -30000000, 30000000);
   public NumberSetting pointX2 = new NumberSetting("PointX2", "X2轴限制", 0, -30000000, 30000000);
   public NumberSetting pointZ2 = new NumberSetting("PointZ2", "Z2轴限制", 0, -30000000, 30000000);
   private BlockPos pos = null;
   private BlockPos lastTargetPos = null;
   private boolean scanReady = true;
   private boolean clearing = false;
   private float savedYaw = -999.0F;
   private float savedPitch = -999.0F;
   private int cleanTicks = 0;
   private List list = new ArrayList();
   private List carpetItems = Arrays.asList(
      Items.BLACK_CARPET,
      Items.BLUE_CARPET,
      Items.BROWN_CARPET,
      Items.CYAN_CARPET,
      Items.GRAY_CARPET,
      Items.GREEN_CARPET,
      Items.LIGHT_BLUE_CARPET,
      Items.LIGHT_GRAY_CARPET,
      Items.LIME_CARPET,
      Items.MAGENTA_CARPET,
      Items.ORANGE_CARPET,
      Items.PINK_CARPET,
      Items.PURPLE_CARPET,
      Items.RED_CARPET,
      Items.WHITE_CARPET,
      Items.YELLOW_CARPET
   );

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.savedYaw != -999.0F) {
            mc.player.setYaw(this.savedYaw);
            this.savedYaw = -999.0F;
         }

         if (this.savedPitch != -999.0F) {
            float f = this.savedPitch;
            mc.player.setPitch(f);
            this.savedPitch = -999.0F;
         }

         if (this.pos != null
            && mc.player
               .getBoundingBox()
               .intersects(
                  new Box(
                     this.pos.getX() + 0.25,
                     this.pos.getY() + 0.25,
                     this.pos.getZ() + 0.25,
                     this.pos.getX() + 0.75,
                     this.pos.getY() + 0.75,
                     this.pos.getZ() + 0.75
                  )
               )) {
            mc.options.forwardKey.setPressed(false);
            this.pos = null;
         }
      }
   }

   public MapClean() {
      super("MapClean", "自动清理地图画", ModuleCategory.PLAYER);
      this.setDescription("自动清理地图画");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (mc.player.isUsingItem()) {
            mc.options.forwardKey.setPressed(false);
         } else if (this.pos != null && this.scanReady) {
            if (!PathManagerProvider.getPathManager().isPathing()) {
               if (mc.player.getBlockPos().getSquaredDistance(this.pos) < 1.5) {
                  this.scanReady = false;
                  return;
               }

               PathManagerProvider.getPathManager().pathTo(this.pos);
            }
         } else {
            if (this.pos != null && this.pos != this.lastTargetPos) {
               this.savedYaw = mc.player.getYaw();
               this.savedPitch = mc.player.getPitch();
               float f = (float)AngleUtils.getYawTo(this.pos);
               float f2 = (float)AngleUtils.getPitchTo(this.pos);
               mc.player.setYaw(f);
               mc.player.setPitch(f2);
               mc.options.forwardKey.setPressed(true);
            }

            if (this.pos == null && !this.clearing) {
               this.startScanThread();
            }

            ArrayList list = MiningUtils.getBlocksInRange(this.breakRange.getValue().floatValue());
            ArrayList list2 = new ArrayList();

            for (BlockPos pos : (Iterable<BlockPos>) (list)) {
               if (this.isWithinBounds(pos) && this.carpetItems.contains(mc.world.getBlockState(pos).getBlock().asItem())) {
                  list2.add(pos);
               }
            }

            if (list2.size() != 0) {
               if (this.cleanTicks < this.delay.getValue().intValue()) {
                  this.cleanTicks++;
               } else {
                  this.cleanTicks = 0;
                  Stream stream = list2.stream();
                  Comparator comparator = Comparator.comparingDouble(arg -> mc.player.getPos().distanceTo(((BlockPos) arg).toCenterPos()));
                  List list3 = (List)stream.sorted(comparator).collect(Collectors.toList());
                  int i = Math.min(list2.size(), this.breakNums.getValue().intValue());
                  if (this.pos != null) {
                     this.lastTargetPos = this.pos;
                  }

                  this.pos = (BlockPos)list3.get(0);
                  ArrayList list4 = new ArrayList();

                  for (int i2 = 0; i2 < i; i2++) {
                     BlockPos pos2 = new BlockPos(((BlockPos)list3.get(i2)).getX(), ((BlockPos)list3.get(i2)).getY(), ((BlockPos)list3.get(i2)).getZ());
                     if (this.list.contains(pos2)) {
                        mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos2, Direction.UP));
                     } else {
                        list4.add(pos2);
                        mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, pos2, Direction.UP));
                        ClientPlayNetworkHandler networkHandler = mc.getNetworkHandler();
                        PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos2, Direction.UP);
                        networkHandler.sendPacket(playerActionC2SPacket);
                        mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos2, Direction.UP));
                        mc.player.swingHand(Hand.MAIN_HAND);
                        mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos2, Direction.UP));
                     }
                  }

                  this.list = list4;
               }
            }
         }
      }
   }

   public void startScanThread() {
      new Thread(
            () -> {
               ArrayList list = new ArrayList();

               for (int i = Math.min(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue());
                  i <= Math.max(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue());
                  i++
               ) {
                  for (int j = Math.min(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue());
                     j <= Math.max(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue());
                     j++
                  ) {
                     BlockPos pos = new BlockPos(i, this.pointY.getValue().intValue(), j);
                     if (this.carpetItems.contains(mc.world.getBlockState(pos).getBlock().asItem())) {
                        list.add(pos);
                     }
                  }
               }

               if (list.size() > 0) {
                  this.pos = (BlockPos)list.stream()
                     .sorted(Comparator.comparingDouble(arg -> ((BlockPos) arg).getSquaredDistance(mc.player.getPos())))
                     .toList()
                     .get(0);
               } else {
                  this.pos = null;
               }

               this.clearing = false;
            }
         )
         .start();
   }

   public boolean isWithinBounds(BlockPos pos) {
      if (pos.getX() < this.pointX1.getValue().intValue() && pos.getX() < this.pointX2.getValue().intValue()) {
         return false;
      } else if (pos.getX() > this.pointX1.getValue().intValue() && pos.getX() > this.pointX2.getValue().intValue()) {
         return false;
      } else if (pos.getZ() < this.pointZ1.getValue().intValue() && pos.getZ() < this.pointZ2.getValue().intValue()) {
         return false;
      } else {
         return pos.getZ() > this.pointZ1.getValue().intValue() && pos.getZ() > this.pointZ2.getValue().intValue()
            ? false
            : pos.getY() == this.pointY.getValue().intValue();
      }
   }

   @Override
   public void onEnable() {
      this.pos = null;
      this.lastTargetPos = null;
      this.scanReady = true;
      this.clearing = false;
      this.savedYaw = -999.0F;
      this.savedPitch = -999.0F;
      if (this.isInWorld()) {
         mc.options.forwardKey.setPressed(false);
         if (PathManagerProvider.getPathManager().isPathing()) {
            PathManagerProvider.getPathManager().cancelPathing();
         }
      }

      this.list.clear();
   }
}
