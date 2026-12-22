package me.ggboy.modules.player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.managers.PathManagerProvider;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
public class AutoPlaceEmitter2 extends Module {
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西时停止", true);
   public NumberSetting range = new NumberSetting("Range", "放置.", 6.0F, 1.0F, 6.0F);
   public NumberSetting boxRange = new NumberSetting("BoxRange", "补给箱检测范围", 5, 1, 6);
   public NumberSetting shouBoxDelay = new NumberSetting("ShouBoxDelay", "显示发射器弹窗delay", 5, 1, 30);
   public NumberSetting openBoxDelay = new NumberSetting("OpenBoxDelay", "开箱补给延迟", 5, 1, 30);
   public NumberSetting clickTimes = new NumberSetting("ClickTimes", "开箱点击次数", 100, 1, 100);
   public NumberSetting pointX1 = new NumberSetting("PointX1", "X1轴限制", 0, -30000000, 30000000);
   public NumberSetting pointY = new NumberSetting("PointY", "Y轴限制", 0, -600, 600);
   public NumberSetting pointZ1 = new NumberSetting("PointZ1", "Z1轴限制", 0, -30000000, 30000000);
   public NumberSetting pointX2 = new NumberSetting("PointX2", "X2轴限制", 0, -30000000, 30000000);
   public NumberSetting pointZ2 = new NumberSetting("PointZ2", "Z2轴限制", 0, -30000000, 30000000);
   public BooleanSetting render = new BooleanSetting("Render", "渲染", true);
   public ColorSetting sideColor = new ColorSetting("sideColor", "面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting lineColor = new ColorSetting("lineColor", "边框线颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public List<Vec3i> vectors = new ArrayList<>();
   private float savedYaw = -999.0F;
   private float savedPitch = -999.0F;
   private int openBoxTicks = 0;
   private int closeBoxTicks = 0;
   public BlockPos pos;
   private List list = new ArrayList();
   private List<BlockPos> positions = new ArrayList<>();
   public boolean outOfItems = false;
   public boolean checkedBoxes = false;
   public boolean refillRequested = false;
   public boolean boxReady = true;

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.savedYaw != -999.0F) {
            mc.player.setYaw(this.savedYaw);
            this.savedYaw = -999.0F;
         }

         if (this.savedPitch != -999.0F) {
            mc.player.setPitch(this.savedPitch);
            this.savedPitch = -999.0F;
         }

         if (this.vectors.size() != 0
            && mc.player.getBlockPos().getSquaredDistance((Vec3i)this.vectors.get(0)) < this.range.getValue().floatValue()) {
            mc.options.forwardKey.setPressed(false);
         }
      }
   }

   public AutoPlaceEmitter2() {
      super("AutoPlaceEmitter", "自动往指定范围内的发射器里放置水桶", ModuleCategory.PLAYER);
      String s = "自动往发射器放水桶";
      this.setDescription(s);
   }

   @Override
   public void onEnable() {
      this.vectors.clear();
      this.savedPitch = -999.0F;
      this.savedYaw = -999.0F;
      if (!this.isInWorld()) {
         this.setEnabled(false);
      } else {
         this.scanEmitterArea();
         this.pos = mc.player.getBlockPos();
         this.scanNearbyChests();
         if (PathManagerProvider.getPathManager().isPathing()) {
            PathManagerProvider.getPathManager().cancelPathing();
         }
      }

      this.outOfItems = false;
      this.checkedBoxes = false;
      this.refillRequested = false;
      this.boxReady = true;
      this.openBoxTicks = 0;
      this.closeBoxTicks = 0;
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

      while (true) {
         List vectors = this.vectors;
         BlockPos pos6 = pos.add(i * 16, 0, i2 * 16);
         vectors.add(pos6);
         this.vectors.add(pos2.add(i * 16, 0, i2 * 16));
         this.vectors.add(pos3.add(i * 16, 0, i2 * 16));
         this.vectors.add(pos4.add(i * 16, 0, i2 * 16));
         this.vectors.add(pos5.add(i * 16, 0, i2 * 16));
         i2++;

         while (i2 >= 8) {
            if (++i >= 8) {
               ArrayList list = new ArrayList();

               for (int i3 = 0; i3 < this.vectors.size(); i3++) {
                  ClientWorld world = mc.world;
                  BlockPos pos7 = (BlockPos)this.vectors.get(i3);
                  if (world.getBlockState(pos7).getBlock() == Blocks.DISPENSER) {
                     list.add((BlockPos)this.vectors.get(i3));
                  }
               }

               if (list.size() != 0) {
                  List list2 = ((List)list).stream().sorted(Comparator.comparingDouble(arg -> ((BlockPos) arg).getSquaredDistance(mc.player.getPos()))).toList();
                  this.vectors.clear();
                  this.vectors.addAll(list2);
               }

               return;
            }

            i2 = 0;
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (mc.player.isUsingItem() && this.pauseOnUse.getValue()) {
            mc.options.forwardKey.setPressed(false);
         } else {
            int i = InventoryUtils.indexOfItem(Items.WATER_BUCKET);
            if (this.vectors.size() == 0) {
               this.sendInfoMessage("未找到需要放置水桶的发射器！");
               this.setEnabled(false);
            } else {
               List list = this.vectors.stream().sorted(Comparator.comparingDouble(arg -> arg.getSquaredDistance(mc.player.getPos()))).toList();
               this.vectors.clear();
               this.vectors.addAll(list);
               if (i == -1 && !this.outOfItems) {
                  mc.options.forwardKey.setPressed(false);
                  this.outOfItems = true;
                  this.checkedBoxes = false;
                  this.refillRequested = false;
               }

               if (this.outOfItems) {
                  if (!this.checkedBoxes) {
                     if (!PathManagerProvider.getPathManager().isPathing()) {
                        if (PlayerUtils.distanceTo(this.pos) < 1.5) {
                           this.checkedBoxes = true;
                           this.refillRequested = true;
                           this.positions.clear();
                           this.positions.addAll(this.list);
                        } else {
                           PathManagerProvider.getPathManager().pathTo(this.pos);
                        }
                     }

                     return;
                  }

                  if (this.refillRequested) {
                     if (!(mc.currentScreen instanceof GenericContainerScreen)) {
                        int i2 = InventoryUtils.indexOfItem(Items.WATER_BUCKET);
                        if (this.positions.isEmpty()) {
                           if (i2 == -1) {
                              this.sendInfoMessage("补给失败！未找到水桶");
                              boolean flag = false;
                              this.setEnabled(flag);
                              return;
                           }

                           this.outOfItems = false;
                           this.boxReady = true;
                        }

                        if (InventoryUtils.findItems(Items.AIR).slot() > 36) {
                           if (InventoryUtils.findItems(Items.WATER_BUCKET).slot() == -1) {
                              this.sendInfoMessage("背包以满,补给失败!");
                              boolean flag2 = false;
                              this.setEnabled(flag2);
                              return;
                           }

                           this.outOfItems = false;
                           this.boxReady = true;
                           return;
                        }

                        if (this.openBoxTicks <= this.openBoxDelay.getValue().intValue()) {
                           this.openBoxTicks++;
                           return;
                        }

                        this.openBoxTicks = 0;
                        BlockPos pos = (BlockPos)this.positions.get(0);
                        GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(pos), (float)AngleUtils.getPitchTo(pos)).setPriority(10));
                        mc.interactionManager
                           .interactBlock(
                              mc.player,
                              Hand.MAIN_HAND,
                              new BlockHitResult(new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5), Direction.UP, pos, true)
                           );
                        GGBoyClient.rotationPacketSender.syncRotation();
                        this.positions.remove(0);
                        return;
                     }

                     int i3 = 0;

                     for (int i4 = 0; i4 < mc.player.currentScreenHandler.slots.size() - 36; i4++) {
                        if (i3 > this.clickTimes.getValue().intValue()) {
                           return;
                        }

                        if (InventoryUtils.findItems(Items.AIR).slot() > 35) {
                           int i5 = InventoryUtils.indexOfItem(Items.WATER_BUCKET);
                           if (i5 == -1) {
                              this.sendInfoMessage("补给失败!背包无空位置补给水桶！！");
                              mc.currentScreen.close();
                              this.outOfItems = false;
                              this.setEnabled(false);
                              return;
                           }

                           this.outOfItems = false;
                           this.boxReady = true;
                           break;
                        }

                        if (mc.player.currentScreenHandler.slots.get(i4).getStack().getItem() == Items.WATER_BUCKET) {
                           InventoryUtils.quickMoveClick().click(i4);
                           i3++;
                        }
                     }

                     mc.currentScreen.close();
                     return;
                  }
               }

               if (this.vectors.size() != 0 && this.boxReady) {
                  if (!PathManagerProvider.getPathManager().isPathing()) {
                     byte b = 0;
                     if (PlayerUtils.distanceTo(((BlockPos)this.vectors.get(b)).up()) < 1.5) {
                        this.boxReady = false;
                        return;
                     }

                     PathManagerProvider.getPathManager().pathTo(((BlockPos)this.vectors.get(0)).up());
                  }
               } else {
                  if (PlayerUtils.distanceTo((BlockPos)this.vectors.get(0)) > 1.5) {
                     this.savedYaw = mc.player.getYaw();
                     this.savedPitch = mc.player.getPitch();
                     byte b2 = 0;
                     float f = (float)AngleUtils.getYawTo((BlockPos)this.vectors.get(b2));
                     float f2 = (float)AngleUtils.getPitchTo((BlockPos)this.vectors.get(0));
                     mc.player.setYaw(f);
                     mc.player.setPitch(f2);
                     mc.options.forwardKey.setPressed(true);
                  } else {
                     mc.options.forwardKey.setPressed(false);
                     if (mc.player.currentScreenHandler instanceof Generic3x3ContainerScreenHandler) {
                        for (int j = 0; j < mc.player.currentScreenHandler.slots.size() - 36; j++) {
                           if (mc.player.currentScreenHandler.slots.get(j).getStack().getItem() == Items.WATER_BUCKET) {
                              mc.currentScreen.close();
                              this.vectors.remove(0);
                              return;
                           }
                        }

                        for (int k = mc.player.currentScreenHandler.slots.size() - 36;
                           k < mc.player.currentScreenHandler.slots.size();
                           k++
                        ) {
                           if (mc.player.currentScreenHandler.slots.get(k).getStack().getItem() == Items.WATER_BUCKET) {
                              InventoryUtils.quickMoveClick().click(k);
                              break;
                           }
                        }

                        if (this.closeBoxTicks < this.shouBoxDelay.getValue().intValue()) {
                           this.closeBoxTicks++;
                           return;
                        }

                        mc.currentScreen.close();
                        this.vectors.remove(0);
                     } else {
                        byte b3 = 0;
                        PlacementUtils.interactBlock((BlockPos)this.vectors.get(b3), Direction.UP, true, Hand.MAIN_HAND, SwingMode.All);
                        this.closeBoxTicks = 0;
                     }
                  }
               }
            }
         }
      }
   }

   public void scanNearbyChests() {
      this.list.clear();

      for (BlockPos pos : (Iterable<BlockPos>) (MiningUtils.getBlocksInRange(this.boxRange.getValue().floatValue())
         .stream()
         .sorted(Comparator.comparingDouble(arg -> ((BlockPos) arg).getSquaredDistance(mc.player.getPos())))
         .toList())) {
         if (mc.world.getBlockState(pos).getBlock().equals(Blocks.CHEST)) {
            this.list.add(pos);
         }
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.isInWorld()) {
         if (this.vectors != null && this.vectors.size() != 0) {
            ArrayList list = new ArrayList();
            list.addAll(this.vectors);
            if (this.render.getValue() && list.size() > 0) {
               Iterator iterator = list.iterator();

               while (iterator.hasNext()) {
                  BlockPos pos = (BlockPos)iterator.next();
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
}
