package me.ggboy.modules.player;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.litematica.world.WorldSchematic;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.managers.PathManagerProvider;
import me.ggboy.managers.PlayerTracker;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.MapPrinterMode;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import me.ggboy.utils.world.SchematicBlockState;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.chunk.WorldChunk;
public class MapPrinter extends Module {
   public BooleanSetting clickFire = new BooleanSetting("ClickFire", "敲到火把", false);
   public BooleanSetting swapBack = new BooleanSetting("SwapBack", "放置后切换回原手持物品", false);
   public BooleanSetting dropElse = new BooleanSetting("DropElse", "补给前丢掉其他的地毯", true);
   public NumberSetting boxRange = new NumberSetting("BoxRange", "补给箱检测范围", 5, 1, 10);
   public NumberSetting openBoxDelay = new NumberSetting("OpenBoxDelay", "开箱补给延迟", 5, 1, 30);
   public NumberSetting clickTimes = new NumberSetting("ClickTimes", "开箱点击次数", 100, 1, 100);
   public NumberSetting pointX1 = new NumberSetting("PointX1", "X1轴限制", 0, -30000000, 30000000);
   public NumberSetting pointY = new NumberSetting("PointY", "Y轴限制", 0, -600, 600);
   public NumberSetting pointZ1 = new NumberSetting("PointZ1", "Z1轴限制", 0, -30000000, 30000000);
   public NumberSetting pointX2 = new NumberSetting("PointX2", "X2轴限制", 0, -30000000, 30000000);
   public NumberSetting pointZ2 = new NumberSetting("PointZ2", "Z2轴限制", 0, -30000000, 30000000);
   public ModeSetting placeMode = new ModeSetting(
      "placeMode", "放置模式", "STRICT", (String[])Arrays.stream(MapPrinterMode.values()).map(MapPrinterMode::getDisplayName).toArray(String[]::new)
   );
   public NumberSetting range = new NumberSetting("range", "范围", 4.0F, 1.0F, 6.0F);
   public NumberSetting delay = new NumberSetting("delay", "延迟", 0, 0, 10);
   public BooleanSetting dynamicDelay = new BooleanSetting("DynamicDelay", "动态放置延迟", false);
   public NumberSetting dynamicPlaceDelay = new NumberSetting("DynamicPlaceDelay", "当背包中只有一种地毯时的放置延迟", new BooleanVisibility(this.dynamicDelay, true), 0, 0, 10);
   public NumberSetting placeNums = new NumberSetting("placeNums", "每tick放置方块数量", 1, 1, 6);
   public BooleanSetting setTaget = new BooleanSetting("setTaget", "快捷设置坐标,设置好后请关闭此选项", false);
   public BooleanSetting setTagetAsPoint1 = new BooleanSetting("setTagetAsPoint1", "把目标方块设置为坐标1", new BooleanVisibility(this.setTaget, true), false);
   public BooleanSetting setTagetAsPoint2 = new BooleanSetting("setTagetAsPoint2", "把目标方块设置为坐标2", new BooleanVisibility(this.setTaget, true), false);
   public BooleanSetting lagWait = new BooleanSetting("LagWait", "拉回等待", false);
   public NumberSetting lagNums = new NumberSetting("LagNums", "被拉回多少次开始等待", new BooleanVisibility(this.lagWait, true), 1, 0, 20);
   public NumberSetting waitTime = new NumberSetting("WaitTime", "等待时间", new BooleanVisibility(this.lagWait, true), 1, 1, 20);
   public BooleanSetting render = new BooleanSetting("render", "渲染", false);
   public ColorSetting sideColor = new ColorSetting("sideColor", "侧面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting lineColor = new ColorSetting("lineColor", "边框线颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   private List<BlockPos> positions = new ArrayList<>();
   private Map<Object, BlockState> states = new HashMap<>();
   private int placeDelayTicks = 0;
   private int openBoxTicks = 0;
   private BlockPos pos = null;
   private BlockPos supplyBoxPos = null;
   private List list = new ArrayList();
   private List<BlockPos> pendingPositions = new ArrayList<>();
   private float savedYaw = -999.0F;
   private float savedPitch = -999.0F;
   private Stopwatch stopwatch = new Stopwatch();
   private boolean lagWaiting = false;
   private boolean needScan = false;
   private boolean outOfBox = false;
   private boolean emptyReported = false;
   private boolean scanRequested = false;
   private boolean boxOpened = false;
   private boolean needReturn = false;
   private boolean active = true;
   private HashMap<Item, Integer> map = new HashMap<>();
   private List buildableItems = Arrays.asList(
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
   private Item item = null;
   private ArrayList presentItems = new ArrayList();
   private ArrayList missingItems = new ArrayList();
   private int lagTicks = 0;
   private Stopwatch scanTimer = new Stopwatch();

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.lagWait.getValue() && this.lagWaiting) {
            Stopwatch stopwatch = this.stopwatch;
            long l = this.waitTime.getValue().intValue() * 1000;
            if (!stopwatch.hasPassed(l)) {
               mc.options.forwardKey.setPressed(false);
               return;
            }
         }

         this.lagWaiting = false;
         WorldSchematic schematicWorld = SchematicWorldHandler.getSchematicWorld();
         if (schematicWorld != null) {
            if (mc.player.isUsingItem()) {
               mc.options.forwardKey.setPressed(false);
            } else if (this.setTaget.getValue()) {
               if (this.setTagetAsPoint1.getValue() && mc.crosshairTarget instanceof BlockHitResult hitResult) {
                  this.setTagetAsPoint1.setValue(false);
                  NumberSetting pointX1 = this.pointX1;
                  Integer integer = hitResult.getBlockPos().getX();
                  pointX1.setValue(integer);
                  this.pointY.setValue(hitResult.getBlockPos().getY());
                  this.pointZ1.setValue(hitResult.getBlockPos().getZ());
               }

               if (this.setTagetAsPoint2.getValue() && mc.crosshairTarget instanceof BlockHitResult hitResult2) {
                  this.setTagetAsPoint2.setValue(false);
                  this.pointX2.setValue(hitResult2.getBlockPos().getX());
                  this.pointZ2.setValue(hitResult2.getBlockPos().getZ());
               }
            } else if (this.outOfBox) {
               this.active = false;
               if (this.supplyBoxPos != null) {
                  if (!this.scanRequested) {
                     if (this.map.isEmpty() && !this.emptyReported) {
                        this.emptyReported = true;
                        this.item = null;
                        this.presentItems.clear();
                        this.startSupplyScanThread();
                        if (this.dropElse.getValue()) {
                           int i = 0;
                           if (this.buildableItems.contains(mc.player.getInventory().getStack(i).getItem())) {
                              InventoryUtils.throwClick().quickClickSlot(i);
                           }

                           i++;

                           do {
                              if (this.buildableItems.contains(mc.player.getInventory().getStack(i).getItem())) {
                                 InventoryUtils.throwClick().quickClickSlot(i);
                              }
                           } while (++i < 36);
                        }

                        return;
                     }

                     if (!this.map.isEmpty()) {
                        int i2 = 0;
                        int i3 = 0;

                        for (Item item : this.map.keySet()) {
                           this.presentItems.add(item);
                           i3 += this.map.get(item);
                           if ((Integer)this.map.get(item) > i2) {
                              i2 = (Integer)this.map.get(item);
                              this.item = item;
                           }
                        }

                        this.scanRequested = true;
                        this.boxOpened = false;
                        this.presentItems.remove(this.item);
                        this.sendInfoMessage("当前进度:" + (1.0F - i3 / 16384.0F) * 100.0F + "%");
                        return;
                     }
                  }

                  if (this.item != null) {
                     if (!this.boxOpened) {
                        if (!PathManagerProvider.getPathManager().isPathing()) {
                           if (mc.player.getBlockPos().getSquaredDistance(this.supplyBoxPos.toCenterPos()) < 1.5
                              && mc.player.getBlockPos().getSquaredDistance(this.supplyBoxPos.toCenterPos()) >= 0.2) {
                              this.savedYaw = mc.player.getYaw();
                              this.savedPitch = mc.player.getPitch();
                              float f = (float)AngleUtils.getYawTo(this.supplyBoxPos);
                              float f2 = (float)AngleUtils.getPitchTo(this.supplyBoxPos);
                              mc.player.setYaw(f);
                              mc.player.setPitch(f2);
                              mc.options.forwardKey.setPressed(true);
                           } else if (mc.player.getBlockPos().getSquaredDistance(this.supplyBoxPos.toCenterPos()) < 0.2) {
                              this.boxOpened = true;
                              this.pendingPositions.clear();
                              this.pendingPositions.addAll(this.list);
                              this.needReturn = false;
                              this.missingItems.clear();
                              this.missingItems.add(this.item);
                              mc.options.forwardKey.setPressed(false);
                           } else {
                              PathManagerProvider.getPathManager().pathTo(this.supplyBoxPos);
                           }
                        }
                     } else if (this.needReturn) {
                        if (this.pos == null && !this.needScan) {
                           this.startPlaceScanThread();
                        } else {
                           if (this.pos != null && !PathManagerProvider.getPathManager().isPathing()) {
                              if (mc.player.getBlockPos().getSquaredDistance(this.pos) < 1.5) {
                                 this.outOfBox = false;
                              } else {
                                 PathManagerProvider.getPathManager().pathTo(this.pos);
                              }
                           }
                        }
                     } else if (mc.currentScreen instanceof GenericContainerScreen) {
                        int i4 = 0;

                        for (int i5 = mc.player.currentScreenHandler.slots.size() - 36;
                           i5 < mc.player.currentScreenHandler.slots.size();
                           i5++
                        ) {
                           if (i4 > this.clickTimes.getValue().intValue()) {
                              return;
                           }

                           Item item2 = mc.player.currentScreenHandler.slots.get(i5).getStack().getItem();
                           if (mc.player.currentScreenHandler.slots.get(i5).getStack().getItem() != this.item
                              && this.buildableItems.contains(item2)
                              && !this.missingItems.contains(item2)) {
                              InventoryUtils.quickMoveClick().click(i5);
                              i4++;
                           }
                        }

                        for (int j = 0; j < mc.player.currentScreenHandler.slots.size() - 36; j++) {
                           if (InventoryUtils.findItems(this.item).count() >= (Integer)this.map.get(this.item)) {
                              if (InventoryUtils.findItems(Items.AIR).slot() < 36 && !this.presentItems.isEmpty()) {
                                 int i6 = 0;

                                 for (Item item3 : this.map.keySet()) {
                                    if ((Integer)this.map.get(item3) > i6 && this.presentItems.contains(item3)) {
                                       i6 = (Integer)this.map.get(item3);
                                       this.item = item3;
                                    }
                                 }

                                 this.presentItems.remove(this.item);
                                 this.missingItems.add(this.item);
                                 this.pendingPositions.clear();
                                 this.pendingPositions.addAll(this.list);
                              } else {
                                 this.needReturn = true;
                              }
                              break;
                           }

                           if (i4 > this.clickTimes.getValue().intValue()) {
                              return;
                           }

                           if (InventoryUtils.findItems(Items.AIR).slot() > 35) {
                              this.needReturn = true;
                              break;
                           }

                           if (mc.player.currentScreenHandler.slots.get(j).getStack().getItem() == this.item) {
                              InventoryUtils.quickMoveClick().click(j);
                              i4++;
                           }
                        }

                        mc.player.closeHandledScreen();
                     } else {
                        int i7 = InventoryUtils.indexOfItem(this.item);
                        if (this.pendingPositions.isEmpty()) {
                           if (i7 != -1) {
                              if (InventoryUtils.findItems(Items.AIR).slot() < 36 && !this.presentItems.isEmpty()) {
                                 int i8 = 0;

                                 for (Item item4 : this.map.keySet()) {
                                    if ((Integer)this.map.get(item4) > i8 && this.presentItems.contains(item4)) {
                                       i8 = (Integer)this.map.get(item4);
                                       this.item = item4;
                                    }
                                 }

                                 this.presentItems.remove(this.item);
                                 this.missingItems.add(this.item);
                                 this.pendingPositions.clear();
                                 this.pendingPositions.addAll(this.list);
                              } else {
                                 this.needReturn = true;
                              }
                           } else {
                              if (this.presentItems.isEmpty()) {
                                 this.sendInfoMessage("补给失败！未找到:" + this.item.getName().getString());
                                 this.setEnabled(false);
                              } else {
                                 int i9 = 0;
                                 this.sendInfoMessage("缺少材料：" + this.item.getName().getString() + " " + this.map.get(this.item));

                                 for (Item item5 : this.map.keySet()) {
                                    if ((Integer)this.map.get(item5) > i9 && this.presentItems.contains(item5)) {
                                       i9 = (Integer)this.map.get(item5);
                                       this.item = item5;
                                    }
                                 }

                                 this.presentItems.remove(this.item);
                                 this.pendingPositions.addAll(this.list);
                              }
                           }
                        } else if (this.openBoxTicks <= this.openBoxDelay.getValue().intValue()) {
                           this.openBoxTicks++;
                        } else {
                           this.openBoxTicks = 0;
                           BlockPos pos = (BlockPos)this.pendingPositions.get(0);
                           GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(pos), (float)AngleUtils.getPitchTo(pos)).setPriority(10));
                           PlacementUtils.interactBlock(pos, this.getClosestFace(pos), true, Hand.MAIN_HAND, SwingMode.All);
                           GGBoyClient.rotationPacketSender.syncRotation();
                           this.pendingPositions.remove(0);
                        }
                     }
                  }
               }
            } else if (this.pos != null && this.active) {
               if (!PathManagerProvider.getPathManager().isPathing()) {
                  if (mc.player.getBlockPos().getSquaredDistance(this.pos) < 1.5) {
                     this.active = false;
                     return;
                  }

                  PathManagerProvider.getPathManager().pathTo(this.pos);
               }
            } else {
               if (this.pos != null) {
                  this.savedYaw = mc.player.getYaw();
                  this.savedPitch = mc.player.getPitch();
                  float f3 = (float)AngleUtils.getYawTo(this.pos);
                  float f4 = (float)AngleUtils.getPitchTo(this.pos);
                  mc.player.setYaw(f3);
                  mc.player.setPitch(f4);
                  if (!mc.options.forwardKey.isPressed()) {
                     mc.options.forwardKey.setPressed(true);
                  }
               }

               if (this.pos == null && !this.needScan) {
                  this.startPlaceScanThread();
               }

               if (this.placeDelayTicks < this.getDynamicDelay()) {
                  this.placeDelayTicks++;
               } else {
                  this.placeDelayTicks = 0;
                  this.collectPlacementTargets();
                  if (this.positions.size() != 0) {
                     if (mc.currentScreen instanceof GenericContainerScreen) {
                        mc.player.closeHandledScreen();
                     }

                     List list = this.positions
                        .stream()
                        .sorted(Comparator.comparingDouble(arg -> arg.getSquaredDistance(mc.player.getPos())))
                        .toList();
                     int i10 = Math.min(this.placeNums.getValue().intValue(), list.size());

                     for (int k = 0; k < i10; k++) {
                        BlockPos pos2 = (BlockPos)list.get(k);
                        BlockState state = (BlockState)this.states.get(pos2);
                        if (mc.player.currentScreenHandler instanceof Generic3x3ContainerScreenHandler) {
                           mc.player.closeHandledScreen();
                        }

                        if (pos2.equals(mc.player.getBlockPos()) && mc.world.getBlockState(pos2).isReplaceable()) {
                           mc.player.jump();
                        }

                        int i11 = InventoryUtils.indexOfItem(state.getBlock().asItem());
                        int i12 = mc.player.getInventory().selectedSlot;
                        if (i11 != -1) {
                           if (i11 > 35 && i12 != i11) {
                              InventoryUtils.selectHotbarSlot(i11 - 36);
                           } else {
                              InventoryUtils.swapWithSelectedSlot(i11);
                           }

                           this.pos = pos2;
                           PlacementUtils.canPlaceAt(pos2, true, true);
                           if (this.swapBack.getValue()) {
                              if (i11 > 35 && i12 != i11) {
                                 InventoryUtils.selectHotbarSlot(i12);
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i11);
                              }
                           }

                           InventoryUtils.closeHandledScreen();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public boolean canPlaceSchematicBlock(WorldSchematic worldSchematic, BlockPos pos) {
      SchematicBlockState schematicBlockState = new SchematicBlockState(mc.player.getWorld(), worldSchematic, pos);
      Item asItem = schematicBlockState.targetState.getBlock().asItem();
      if (asItem == Items.AIR) {
         return false;
      } else {
         return !this.buildableItems.contains(asItem) ? false : InventoryUtils.indexOfItem(asItem) != -1;
      }
   }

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

   public List collectPlacementTargets() {
      WorldSchematic schematicWorld = SchematicWorldHandler.getSchematicWorld();
      ArrayList list = MiningUtils.getBlocksInRange(this.range.getValue().floatValue());
      this.positions.clear();
      this.states.clear();

      for (BlockPos pos : (Iterable<BlockPos>) (list)) {
         SchematicBlockState schematicBlockState = new SchematicBlockState(mc.player.getWorld(), schematicWorld, pos);
         if (this.clickFire.getValue() && mc.world.getBlockState(pos).getBlock() == Blocks.TORCH) {
            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos, Direction.UP));
            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.UP));
         }

         if ((
               this.placeMode.getValue().equals(MapPrinterMode.LEGIT.displayName)
                  ? MiningUtils.canPlaceBlockHere(pos, this.range.getValue().floatValue(), true)
                  : PlacementUtils.getPlaceDirection(pos, true) != null
            )
            && schematicBlockState.targetState.getBlock() != Blocks.AIR
            && schematicBlockState.targetState.getBlock() != schematicBlockState.currentState.getBlock()
            && pos.getY() <= DataManager.getRenderLayerRange().getLayerMax()
            && schematicBlockState.targetState.getBlock().asItem() != Items.AIR
            && InventoryUtils.findItems(schematicBlockState.targetState.getBlock().asItem()).isFound()
            && this.buildableItems.contains(schematicBlockState.targetState.getBlock().asItem())) {
            if (schematicBlockState.targetState.getBlock() != schematicBlockState.currentState.getBlock() && schematicBlockState.currentState.getBlock() != Blocks.AIR) {
               mc.player.setYaw((float)AngleUtils.getYawTo(pos));
               mc.player.setPitch((float)AngleUtils.getPitchTo(pos));
               mc.player.swingHand(Hand.MAIN_HAND);
               mc.interactionManager.updateBlockBreakingProgress(pos, PlayerUtils.getClosestFacing(pos));
               return this.positions;
            }

            if (schematicBlockState.targetState.getBlock() != schematicBlockState.currentState.getBlock()
               && ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()
               && schematicBlockState.currentState.getBlock() != Blocks.AIR
               && ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).packetMineTask == null) {
               mc.interactionManager.attackBlock(pos, Direction.UP);
            }

            if (!this.positions.contains(pos)) {
               this.positions.add(pos);
               this.states.put(pos, schematicBlockState.targetState);
            }
         }
      }

      return this.positions;
   }

   @Override
   public void onEnable() {
      this.placeDelayTicks = 0;
      this.savedYaw = -999.0F;
      this.savedPitch = -999.0F;
      this.pos = null;
      this.needScan = false;
      this.outOfBox = false;
      this.map.clear();
      this.emptyReported = false;
      this.item = null;
      this.presentItems.clear();
      this.scanRequested = false;
      this.boxOpened = false;
      this.stopwatch.reset();
      this.lagWaiting = false;
      if (this.isInWorld()) {
         this.supplyBoxPos = mc.player.getBlockPos();
         this.scanNearbyContainers();
         if (PathManagerProvider.getPathManager().isPathing()) {
            PathManagerProvider.getPathManager().cancelPathing();
         }
      }

      this.active = true;
   }

   public MapPrinter() {
      super("MapPrinter", "自动打印地图画", ModuleCategory.PLAYER);
      this.setDescription("自动打印地图画");
   }

   public int getDynamicDelay() {
      if (this.dynamicDelay.getValue()) {
         int i = 0;
         Item item;
         if (this.buildableItems.contains(mc.player.getInventory().getStack(i).getItem())) {
            item = mc.player.getInventory().getStack(i).getItem();
            i++;
         } else {
            do {
               if (++i >= 45) {
                  return this.dynamicPlaceDelay.getValue().intValue();
               }
            } while (!this.buildableItems.contains(mc.player.getInventory().getStack(i).getItem()));

            item = mc.player.getInventory().getStack(i).getItem();
            if (++i >= 45) {
               return this.dynamicPlaceDelay.getValue().intValue();
            }
         }

         do {
            if (this.buildableItems.contains(mc.player.getInventory().getStack(i).getItem())) {
               if (item == null) {
                  item = mc.player.getInventory().getStack(i).getItem();
               } else if (item != mc.player.getInventory().getStack(i).getItem()) {
                  return this.delay.getValue().intValue();
               }
            }
         } while (++i < 45);

         return this.dynamicPlaceDelay.getValue().intValue();
      } else {
         return this.delay.getValue().intValue();
      }
   }

   public void startPlaceScanThread() {
      new Thread(
            () -> {
               ArrayList list = new ArrayList();
               WorldSchematic schematicWorld = SchematicWorldHandler.getSchematicWorld();

               for (int i = Math.min(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue());
                  i <= Math.max(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue());
                  i++
               ) {
                  for (int j = Math.min(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue());
                     j <= Math.max(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue());
                     j++
                  ) {
                     BlockPos pos = new BlockPos(i, this.pointY.getValue().intValue(), j);
                     SchematicBlockState schematicBlockState = new SchematicBlockState(mc.player.getWorld(), schematicWorld, pos);
                     if ((
                           mc.world.getBlockState(pos).getBlock().asItem() == Items.AIR
                              || schematicBlockState.targetState.getBlock() != schematicBlockState.currentState.getBlock() && this.buildableItems.contains(schematicBlockState.targetState.getBlock().asItem())
                        )
                        && this.canPlaceSchematicBlock(schematicWorld, pos)) {
                        ((List)list).add(pos);
                     }
                  }
               }

               if (list.size() > 0) {
                  this.pos = (BlockPos)list.stream()
                     .sorted(Comparator.comparingDouble(arg -> ((BlockPos) arg).getSquaredDistance(mc.player.getPos())))
                     .toList()
                     .get(0);
               } else {
                  this.outOfBox = true;
                  this.scanRequested = false;
                  this.map.clear();
                  this.pos = null;
               }

               this.needScan = false;
            }
         )
         .start();
   }

   @Override
   public void onDisable() {
      mc.options.forwardKey.setPressed(false);
      if (PathManagerProvider.getPathManager().isPathing()) {
         PathManagerProvider.getPathManager().cancelPathing();
      }
   }

   public void scanNearbyContainers() {
      this.list.clear();
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();

      for (WorldChunk worldChunk : (Iterable<WorldChunk>) (getLoadedChunks())) {
         list2.addAll(worldChunk.getBlockEntities().values());
      }

      Iterator iterator = list2.iterator();

      while (iterator.hasNext()) {
         BlockEntity blockEntity = (BlockEntity)iterator.next();
         BlockState state = mc.world.getBlockState(blockEntity.getPos());
         if (blockEntity instanceof ChestBlockEntity && PlayerUtils.distanceTo(blockEntity.getPos()) < this.boxRange.getValue().floatValue()) {
            EnumProperty CHEST_TYPE = ChestBlock.CHEST_TYPE;
            if (state.get(CHEST_TYPE) == ChestType.SINGLE || state.get(ChestBlock.CHEST_TYPE) == ChestType.LEFT) {
               list.add(blockEntity.getPos());
            }
         }
      }

      Stream stream = list.stream().sorted(Comparator.comparingInt(Vec3i::getY));
      Consumer consumer = this.list::add;
      stream.forEach(consumer);
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof ClientCommandC2SPacket arg && (arg.getMode() == Mode.RELEASE_SHIFT_KEY || arg.getMode() == Mode.PRESS_SHIFT_KEY)) {
         this.lagWaiting = false;
      }
   }

   public void startSupplyScanThread() {
      new Thread(
            () -> {
               WorldSchematic schematicWorld = SchematicWorldHandler.getSchematicWorld();

               for (int i = Math.min(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue());
                  i <= Math.max(this.pointX1.getValue().intValue(), this.pointX2.getValue().intValue());
                  i++
               ) {
                  for (int j = Math.min(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue());
                     j <= Math.max(this.pointZ1.getValue().intValue(), this.pointZ2.getValue().intValue());
                     j++
                  ) {
                     BlockPos pos = new BlockPos(i, this.pointY.getValue().intValue(), j);
                     SchematicBlockState schematicBlockState = new SchematicBlockState(mc.player.getWorld(), schematicWorld, pos);
                     if (schematicBlockState.targetState.getBlock() != Blocks.AIR
                        && (
                           mc.world.getBlockState(pos).getBlock().asItem() == Items.AIR
                              || schematicBlockState.targetState.getBlock() != schematicBlockState.currentState.getBlock() && this.buildableItems.contains(schematicBlockState.targetState.getBlock().asItem())
                        )) {
                        Item asItem = schematicBlockState.targetState.getBlock().asItem();
                        if (this.map.containsKey(asItem)) {
                           this.map.put(asItem, (Integer)this.map.get(asItem) + 1);
                        } else {
                           this.map.put(asItem, 1);
                        }
                     }
                  }
               }

               this.emptyReported = false;
            }
         )
         .start();
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (!this.isOutOfWorld()) {
         if (this.lagWait.getValue()) {
            if (event.getPacket() instanceof PlayerPositionLookS2CPacket arg && !PlayerTracker.sneakPacketSent && !this.lagWaiting) {
               if (this.scanTimer.hasPassed(1000L)) {
                  this.lagTicks = 0;
               }

               if (this.lagTicks < this.lagNums.getValue().intValue()) {
                  this.lagTicks++;
                  this.scanTimer.reset();
                  return;
               }

               this.lagTicks = 0;
               this.stopwatch.reset();
               this.sendInfoMessage("服务器拉回，等待中.....");
               this.lagWaiting = true;
            }
         }
      }
   }

   public static List getLoadedChunks() {
      ArrayList list = new ArrayList();
      int i = mc.options.getViewDistance().getValue();

      for (int i2 = -i; i2 <= i; i2++) {
         for (int j = -i; j <= i; j++) {
            ClientChunkManager chunkManager = mc.world.getChunkManager();
            int i3 = (int)mc.player.getX() / 16 + i2;
            int i4 = (int)mc.player.getZ() / 16 + j;
            int i5 = i3;
            WorldChunk worldChunk = chunkManager.getWorldChunk(i5, i4);
            if (worldChunk != null) {
               list.add(worldChunk);
            }
         }
      }

      return list;
   }

   public Direction getClosestFace(BlockPos pos) {
      Vec3d eyePos = mc.player.getEyePos();
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (i2 < i) {
         Direction direction = values[i2];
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
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue()) {
         if (this.positions.size() > 0) {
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

         if (this.pos != null) {
            RenderUtils.queueBoxOutline(
               event.getMatrices(),
               new Box(
                  this.pos.getX(),
                  this.pos.getY(),
                  this.pos.getZ(),
                  this.pos.getX() + 1,
                  this.pos.getY() + 1,
                  this.pos.getZ() + 1
               ),
               this.lineColor.getColor()
            );
            RenderUtils.queueFilledBox(
               event.getMatrices(),
               new Box(
                  this.pos.getX(),
                  this.pos.getY(),
                  this.pos.getZ(),
                  this.pos.getX() + 1,
                  this.pos.getY() + 1,
                  this.pos.getZ() + 1
               ),
               this.sideColor.getColor()
            );
         }

         if (this.pendingPositions.size() != 0) {
            for (int j = 0; j < this.pendingPositions.size(); j++) {
               double d7 = ((BlockPos)this.pendingPositions.get(j)).getX();
               double d8 = ((BlockPos)this.pendingPositions.get(j)).getY();
               double d9 = ((BlockPos)this.pendingPositions.get(j)).getZ();
               double d10 = ((BlockPos)this.pendingPositions.get(j)).getX() + 1;
               double d11 = ((BlockPos)this.pendingPositions.get(j)).getY() + 1;
               double d12 = ((BlockPos)this.pendingPositions.get(j)).getZ() + 1;
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.lineColor.getColor());
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.sideColor.getColor());
            }
         }
      }
   }
}
