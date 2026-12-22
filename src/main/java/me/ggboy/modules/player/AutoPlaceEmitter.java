package me.ggboy.modules.player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.managers.PathManagerProvider;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class AutoPlaceEmitter extends Module {
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西时停止", true);
   public BooleanSetting place = new BooleanSetting("Place", "开始放置", true);
   public BooleanSetting placeDown = new BooleanSetting("PlaceDown", "开始往发射器下放置实体方块", new BooleanVisibility(this.place, false), false);
   public NumberSetting range = new NumberSetting("Range", "放置.", 6.0F, 1.0F, 10.0F);
   public NumberSetting pointX1 = new NumberSetting("PointX1", "X1轴限制", 0, -30000000, 30000000);
   public NumberSetting pointY = new NumberSetting("PointY", "Y轴限制", 0, -600, 600);
   public NumberSetting pointZ1 = new NumberSetting("PointZ1", "Z1轴限制", 0, -30000000, 30000000);
   public NumberSetting pointX2 = new NumberSetting("PointX2", "X2轴限制", 0, -30000000, 30000000);
   public NumberSetting pointZ2 = new NumberSetting("PointZ2", "Z2轴限制", 0, -30000000, 30000000);
   public BooleanSetting render = new BooleanSetting("Render", "渲染", true);
   public ColorSetting sideColor = new ColorSetting("sideColor", "面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting lineColor = new ColorSetting("lineColor", "边框线颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public List<BlockPos> positions = new ArrayList<>();
   private float savedYaw = -999.0F;
   private float savedPitch = -999.0F;

   @Override
   public void onDisable() {
      this.positions.clear();
      this.savedPitch = -999.0F;
      this.savedYaw = -999.0F;
      PathManagerProvider.getPathManager().cancelPathing();
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.savedYaw != -999.0F) {
            float f = this.savedYaw;
            mc.player.setYaw(f);
            this.savedYaw = -999.0F;
         }

         if (this.savedPitch != -999.0F) {
            mc.player.setPitch(this.savedPitch);
            this.savedPitch = -999.0F;
         }

         if (this.positions.size() != 0 && PlayerUtils.distanceTo((BlockPos)this.positions.get(0)) < this.range.getValue().floatValue()) {
            mc.options.forwardKey.setPressed(false);
         }
      }
   }

   public AutoPlaceEmitter() {
      super("AutoPlaceEmitter", "自动放置发射器", ModuleCategory.PLAYER);
      this.setDescription("自动放置发射器");
   }

   @Override
   public void onEnable() {
      this.positions.clear();
      this.savedPitch = -999.0F;
      this.savedYaw = -999.0F;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()) {
            this.sendInfoMessage("请先打开PacketMine3C发包挖掘功能,关闭秒挖！");
            this.setEnabled(false);
         } else if (mc.player.isUsingItem() && this.pauseOnUse.getValue()) {
            mc.options.forwardKey.setPressed(false);
         } else {
            int i = InventoryUtils.indexOfItem(Items.DISPENSER);
            if (this.place.getValue() && i == -1) {
               this.sendInfoMessage("未找到发射器！");
               this.setEnabled(false);
            } else {
               Class<PacketMine> classValue = PacketMine.class;
               PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(classValue);
               this.positions.clear();
               this.scanEmitterArea();
               if (this.positions.size() != 0) {
                  if (PlayerUtils.distanceTo((BlockPos)this.positions.get(0)) < this.range.getValue().floatValue()) {
                     mc.options.forwardKey.setPressed(false);
                     if (this.placeDown.getValue()) {
                        PathManagerProvider.getPathManager().cancelPathing();
                     }

                     if (mc.world.getBlockState((BlockPos)this.positions.get(0)).getBlock() != Blocks.DISPENSER
                        && mc.world.getBlockState((BlockPos)this.positions.get(0)).getBlock() != Blocks.AIR
                        && this.place.getValue()) {
                        if (packetMine.secondaryTask == null && packetMine.packetMineTask == null) {
                           packetMine.handleMineDown((BlockPos)this.positions.get(0), PlayerUtils.getClosestFacing((BlockPos)this.positions.get(0)));
                        }

                        return;
                     }

                     if (mc.world.getBlockState((BlockPos)this.positions.get(0)).getBlock() == Blocks.AIR && this.place.getValue()) {
                        if (PlacementUtils.hasPlaceDirection((BlockPos)this.positions.get(0), true)
                           && mc.world.getBlockState((BlockPos)this.positions.get(0)).isReplaceable()) {
                           InventoryUtils.swapWithSelectedSlot(i);
                           PlacementUtils.placeWithFacing((BlockPos)this.positions.get(0), true, true, Direction.DOWN);
                           InventoryUtils.swapWithSelectedSlot(i);
                        }
                     } else if (this.placeDown.getValue()) {
                        i = InventoryUtils.indexOfItem(Items.COBBLESTONE);
                        InventoryUtils.swapWithSelectedSlot(i);
                        if (i != -1
                           && PlacementUtils.hasPlaceDirection((BlockPos)this.positions.get(0), true)
                           && mc.world.getBlockState((BlockPos)this.positions.get(0)).isReplaceable()) {
                           PlacementUtils.placeWithFacing((BlockPos)this.positions.get(0), true, true, Direction.DOWN);
                        }

                        if (i != -1 && PlacementUtils.hasPlaceDirection(((BlockPos)this.positions.get(0)).add(1, -1, 0), true)) {
                           ClientWorld world = mc.world;
                           BlockPos pos = ((BlockPos)this.positions.get(0)).add(1, -1, 0);
                           if (world.getBlockState(pos).isReplaceable()) {
                              PlacementUtils.canPlaceAt(((BlockPos)this.positions.get(0)).add(1, -1, 0));
                           }
                        }

                        if (i != -1
                           && PlacementUtils.hasPlaceDirection(((BlockPos)this.positions.get(0)).add(-1, -1, 0), true)
                           && mc.world.getBlockState(((BlockPos)this.positions.get(0)).add(-1, -1, 0)).isReplaceable()) {
                           PlacementUtils.canPlaceAt(((BlockPos)this.positions.get(0)).add(-1, -1, 0));
                        }

                        InventoryUtils.swapWithSelectedSlot(i);
                     }
                  } else if (!this.placeDown.getValue() || !(PlayerUtils.distanceTo((BlockPos)this.positions.get(0)) > this.range.getValue().floatValue())) {
                     this.savedYaw = mc.player.getYaw();
                     this.savedPitch = mc.player.getPitch();
                     float f = (float)AngleUtils.getYawTo((BlockPos)this.positions.get(0));
                     float f2 = (float)AngleUtils.getPitchTo((BlockPos)this.positions.get(0));
                     mc.player.setYaw(f);
                     mc.player.setPitch(f2);
                     mc.options.forwardKey.setPressed(true);
                  } else if (!PathManagerProvider.getPathManager().isPathing()) {
                     PathManagerProvider.getPathManager().pathTo((BlockPos)this.positions.get(0));
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.isInWorld()) {
         if (this.positions != null && this.positions.size() != 0) {
            ArrayList list = new ArrayList();
            list.addAll(this.positions);
            if (this.render.getValue() && ((List)list).size() > 0) {
               for (BlockPos pos : (Iterable<BlockPos>) (list)) {
                  RenderUtils.queueFilledBox(
                     event.getMatrices(),
                     new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1),
                     this.sideColor.getColor()
                  );
                  RenderUtils.queueBoxOutline(
                     event.getMatrices(),
                     new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1),
                     this.lineColor.getColor()
                  );
               }
            }
         }
      }
   }

   public void scanEmitterArea() {
      BlockPos pos = new BlockPos(
         Math.min(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue()) + 3,
         this.pointY.getValue().intValue(),
         Math.min(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue()) + 3
      );
      BlockPos pos2 = new BlockPos(
         Math.min(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue()) + 12,
         this.pointY.getValue().intValue(),
         Math.min(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue()) + 3
      );
      BlockPos pos3 = new BlockPos(
         Math.min(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue()) + 3,
         this.pointY.getValue().intValue(),
         Math.min(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue()) + 12
      );
      BlockPos pos4 = new BlockPos(
         Math.min(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue()) + 12,
         this.pointY.getValue().intValue(),
         Math.min(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue()) + 12
      );
      BlockPos pos5 = new BlockPos(
         Math.min(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue()) + 7,
         this.pointY.getValue().intValue(),
         Math.min(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue()) + 8
      );
      int i = 0;
      int i2 = 0;

      do {
         this.positions.add(pos.add(0, 0, i2 * 16));
         int i3 = i2 * 16;
         byte b = 0;
         this.positions.add(pos2.add(b, 0, i3));
         this.positions.add(pos3.add(0, 0, i2 * 16));
         List positions = this.positions;
         BlockPos pos6 = pos4.add(0, 0, i2 * 16);
         positions.add(pos6);
         int i4 = i2 * 16;
         byte b2 = 0;
         this.positions.add(pos5.add(b2, 0, i4));
      } while (++i2 < 8);

      i++;

      do {
         for (int i5 = 0; i5 < 8; i5++) {
            this.positions.add(pos.add(i * 16, 0, i5 * 16));
            int i6 = i * 16;
            int i7 = i5 * 16;
            int i8 = i6;
            this.positions.add(pos2.add(i8, 0, i7));
            this.positions.add(pos3.add(i * 16, 0, i5 * 16));
            List positions2 = this.positions;
            BlockPos pos7 = pos4.add(i * 16, 0, i5 * 16);
            positions2.add(pos7);
            i6 = i * 16;
            int i9 = i5 * 16;
            int i10 = i6;
            this.positions.add(pos5.add(i10, 0, i9));
         }
      } while (++i < 8);

      ArrayList list = new ArrayList();

      for (int j = 0; j < this.positions.size(); j++) {
         if (mc.world.getBlockState((BlockPos)this.positions.get(j)).getBlock() != Blocks.DISPENSER && this.place.getValue()) {
            list.add((BlockPos)this.positions.get(j));
         }

         ClientWorld world = mc.world;
         BlockPos down = ((BlockPos)this.positions.get(j)).down();
         if ((
               world.getBlockState(down).getBlock() == Blocks.AIR
                  || mc.world.getBlockState(((BlockPos)this.positions.get(j)).down().add(1, -1, 0)).getBlock() == Blocks.AIR
                  || mc.world.getBlockState(((BlockPos)this.positions.get(j)).down().add(-1, -1, 0)).getBlock() == Blocks.AIR
            )
            && this.placeDown.getValue()
            && !this.place.getValue()) {
            list.add(((BlockPos)this.positions.get(j)).down());
         }
      }

      this.positions.clear();
      if (list.size() != 0) {
         List list2 = list.stream().sorted(Comparator.comparingDouble(arg -> ((BlockPos) arg).getSquaredDistance(mc.player.getPos()))).toList();
         this.positions.addAll(list2);
      }
   }
}
