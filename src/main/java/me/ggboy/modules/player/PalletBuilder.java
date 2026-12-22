package me.ggboy.modules.player;

import java.lang.Thread.State;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.managers.PathManagerProvider;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.PalletBuilderMode;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.misc.RegistryUtils;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.enums.SlabType;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class PalletBuilder extends Module {
   public BooleanSetting auto = new BooleanSetting("Auto", "自动搭建", false);
   public BooleanSetting supply = new BooleanSetting("Supply", "自动补给", new BooleanVisibility(this.auto, true), false);
   public NumberSetting openBoxDelay = new NumberSetting("OpenBoxDelay", "开箱补给延迟", new BooleanVisibility(this.auto, true), 5, 1, 30);
   public NumberSetting clickTimes = new NumberSetting("ClickTimes", "开箱点击次数", new BooleanVisibility(this.auto, true), 100, 1, 100);
   public NumberSetting boxRange = new NumberSetting("BoxRange", "补给箱检测范围", new BooleanVisibility(this.supply, true), 5, 1, 6);
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西时停止", true);
   public BooleanSetting onlyBottom = new BooleanSetting("only-bottom", "只搭建脚下那一层", true);
   public BooleanSetting positionLimit = new BooleanSetting("PositionLimit", "坐标限制", false);
   public NumberSetting pointX1 = new NumberSetting("PointX1", "X1轴限制", new BooleanVisibility(this.positionLimit, true), 0, -30000000, 30000000);
   public NumberSetting pointY = new NumberSetting("PointY", "Y轴限制", new BooleanVisibility(this.positionLimit, true), 0, -600, 600);
   public NumberSetting pointZ1 = new NumberSetting("PointZ1", "Z1轴限制", new BooleanVisibility(this.positionLimit, true), 0, -30000000, 30000000);
   public NumberSetting pointX2 = new NumberSetting("PointX2", "X2轴限制", new BooleanVisibility(this.positionLimit, true), 0, -30000000, 30000000);
   public NumberSetting pointZ2 = new NumberSetting("PointZ2", "Z2轴限制", new BooleanVisibility(this.positionLimit, true), 0, -30000000, 30000000);
   public BooleanSetting setTaget = new BooleanSetting("setTaget", "快捷设置坐标,设置好后请关闭此选项", new BooleanVisibility(this.positionLimit, true), false);
   public BooleanSetting setTagetAsPoint1 = new BooleanSetting("setTagetAsPoint1", "把看向的目标方块设置为坐标1", new BooleanVisibility(this.setTaget, true), false);
   public BooleanSetting setTagetAsPoint2 = new BooleanSetting("setTagetAsPoint2", "把看向的目标方块设置为坐标2", new BooleanVisibility(this.setTaget, true), false);
   public NumberSetting range = new NumberSetting("range", "范围", 4.0F, 1.0F, 6.0F);
   public ModeSetting blockType;
   public RegistryListSetting registryListSetting;
   public NumberSetting blocksPer;
   public NumberSetting delay;
   public BooleanSetting cache;
   public NumberSetting cacheDelay;
   public BooleanSetting render;
   public ColorSetting sideColor;
   public ColorSetting lineColor;
   private List<BlockPos> positions;
   private final Stopwatch stopwatch;
   public int placedThisTick;
   private Thread thread;
   private float savedYaw;
   private float savedPitch;
   private BlockPos pos;
   private BlockPos supplyStandPos;
   private int openBoxTicks;
   private boolean scanStarted;
   private boolean outOfBlocks;
   private boolean needSupply;
   private boolean supplyOpened;
   private boolean readyToPlace;
   public ConcurrentHashMap<BlockPos, Stopwatch> stopwatches;
   private List list;
   private List<BlockPos> pendingPositions;
   private List allowedBlockItems;

   public Block getTargetBlock() {
      return this.registryListSetting.getEntryIds().isEmpty() ? Blocks.STONE : RegistryUtils.getBlock((String)this.registryListSetting.getEntryIds().getFirst());
   }

   private boolean hasSupportFace(Object obj) {
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;

      while (true) {
         if (i2 >= i) {
            return false;
         }

         Direction direction = values[i2];
         if (direction != Direction.DOWN && direction != Direction.UP) {
            if (Objects.equals(PalletBuilderMode.UPSLAP.displayName, this.blockType.getValue())
               && mc.world.getBlockState(((BlockPos)obj).offset(direction)).getBlock() instanceof SlabBlock slabBlock) {
               ClientWorld world = mc.world;
               BlockPos pos = ((BlockPos)obj).offset(direction);
               if (world.getBlockState(pos).get(Properties.SLAB_TYPE) == SlabType.TOP) {
                  return true;
               }
            }

            if (Objects.equals(PalletBuilderMode.DOWNSLAP.displayName, this.blockType.getValue())
               && mc.world.getBlockState(((BlockPos)obj).offset(direction)).getBlock() instanceof SlabBlock slabBlock2) {
               if (mc.world.getBlockState(((BlockPos)obj).offset(direction)).get(Properties.SLAB_TYPE) == SlabType.BOTTOM) {
                  break;
               }

               BlockState state = mc.world.getBlockState(((BlockPos)obj).offset(direction));
               EnumProperty SLAB_TYPE = Properties.SLAB_TYPE;
               if (state.get(SLAB_TYPE) == SlabType.DOUBLE) {
                  break;
               }
            }

            if (this.registryListSetting.contains(mc.world.getBlockState(((BlockPos)obj).offset(direction)).getBlock())) {
               String value = this.blockType.getValue();
               if (!Objects.equals(PalletBuilderMode.DOWNSLAP.displayName, value) && !this.blockType.getValue().equals(PalletBuilderMode.UPSLAP.displayName)) {
                  return true;
               }
            }
         }

         i2++;
      }

      return true;
   }

   @Override
   public void onDisable() {
      if (PathManagerProvider.getPathManager().isPathing()) {
         PathManagerProvider.getPathManager().cancelPathing();
      }

      if (this.isInWorld()) {
         mc.options.forwardKey.setPressed(false);
      }

      this.stopwatches.clear();
   }

   private void tryPlaceAt(Object obj) {
      if ((BlockPos)obj != null) {
         if (!this.positionLimit.getValue() || !this.isOutsideBounds((BlockPos)obj)) {
            if (!this.positions.contains((BlockPos)obj)) {
               if (this.placedThisTick < this.blocksPer.getValue().intValue()) {
                  if (!(MathHelper.sqrt((float)MiningUtils.getEyePos().squaredDistanceTo(((BlockPos)obj).toCenterPos())) > this.range.getValue().floatValue())
                     )
                   {
                     int i;
                     if (!this.blockType.getValue().equals(PalletBuilderMode.DOWNSLAP.displayName) && !this.blockType.getValue().equals(PalletBuilderMode.UPSLAP.displayName)) {
                        i = InventoryUtils.indexOfItem(this.getTargetBlock().asItem());
                     } else {
                        i = InventoryUtils.findContainerSlotByClass(SlabBlock.class);
                     }

                     if (i != -1) {
                        BlockPos pos = (BlockPos)obj;
                        this.positions.add(pos);
                        this.pos = ((BlockPos)obj).up();
                        InventoryUtils.swapWithSelectedSlot(i);
                        if (this.cache.getValue()
                           && (
                              this.blockType.getValue().equals(PalletBuilderMode.DOWNSLAP.displayName)
                                 || this.blockType.getValue().equals(PalletBuilderMode.UPSLAP.displayName)
                           )) {
                           this.stopwatches.put((BlockPos)obj, new Stopwatch());
                        }

                        if (this.blockType.getValue().equals(PalletBuilderMode.UPSLAP.displayName)) {
                           PlacementUtils.placeExcludingUp((BlockPos)obj, true, true);
                        } else if (Objects.equals(PalletBuilderMode.DOWNSLAP.displayName, this.blockType.getValue())) {
                           PlacementUtils.placeExcludingDown((BlockPos)obj, true, true);
                        } else {
                           PlacementUtils.canPlaceAt((BlockPos)obj, true, true);
                        }

                        InventoryUtils.swapWithSelectedSlot(i);
                        InventoryUtils.closeHandledScreen();
                        this.stopwatch.reset();
                        this.placedThisTick++;
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (mc.player.isUsingItem() && this.pauseOnUse.getValue()) {
            mc.options.forwardKey.setPressed(false);
         } else {
            if (this.supplyStandPos == null && this.auto.getValue() && this.supply.getValue()) {
               this.supplyStandPos = mc.player.getBlockPos();
               this.scanNearbyChests();
               if (PathManagerProvider.getPathManager().isPathing()) {
                  PathManagerProvider.getPathManager().cancelPathing();
               }
            }

            if (this.setTaget.getValue()) {
               if (this.setTagetAsPoint1.getValue() && mc.crosshairTarget instanceof BlockHitResult hitResult) {
                  this.setTagetAsPoint1.setValue(false);
                  this.pointX1.setValue(hitResult.getBlockPos().getX());
                  NumberSetting pointY = this.pointY;
                  Integer integer = hitResult.getBlockPos().getY();
                  pointY.setValue(integer);
                  pointY = this.pointZ1;
                  Integer integer2 = hitResult.getBlockPos().getZ();
                  pointY.setValue(integer2);
               }

               if (this.setTagetAsPoint2.getValue() && mc.crosshairTarget instanceof BlockHitResult hitResult2) {
                  this.setTagetAsPoint2.setValue(false);
                  this.pointX2.setValue(hitResult2.getBlockPos().getX());
                  this.pointZ2.setValue(hitResult2.getBlockPos().getZ());
               }
            } else {
               String value = this.blockType.getValue();
               int i;
               if (!Objects.equals(PalletBuilderMode.DOWNSLAP.displayName, value) && !this.blockType.getValue().equals(PalletBuilderMode.UPSLAP.displayName) && !this.registryListSetting.getEntryIds().isEmpty()) {
                  i = InventoryUtils.indexOfItem(this.getTargetBlock().asItem());
               } else {
                  i = InventoryUtils.findContainerSlotByClass(SlabBlock.class);
               }

               if (i == -1 || this.outOfBlocks && InventoryUtils.findItems(Items.AIR).slot() < 36) {
                  if (this.auto.getValue()) {
                     if (this.supply.getValue()) {
                        if (this.supplyStandPos != null) {
                           if (!this.list.isEmpty()) {
                              if (!this.outOfBlocks) {
                                 PathManagerProvider.getPathManager().pathTo(this.supplyStandPos);
                                 this.pendingPositions.clear();
                                 this.pendingPositions.addAll(this.list);
                                 this.needSupply = true;
                                 this.outOfBlocks = true;
                                 this.pos = null;
                                 this.readyToPlace = false;
                              } else if (this.needSupply) {
                                 if (!PathManagerProvider.getPathManager().isPathing()) {
                                    if (mc.player.getBlockPos().getSquaredDistance(this.supplyStandPos.toCenterPos()) < 1.5
                                       && mc.player.getBlockPos().getSquaredDistance(this.supplyStandPos.toCenterPos()) >= 0.2) {
                                       this.savedYaw = mc.player.getYaw();
                                       this.savedPitch = mc.player.getPitch();
                                       float f = (float)AngleUtils.getYawTo(this.supplyStandPos);
                                       float f2 = (float)AngleUtils.getPitchTo(this.supplyStandPos);
                                       mc.player.setYaw(f);
                                       mc.player.setPitch(f2);
                                       mc.options.forwardKey.setPressed(true);
                                    } else if (mc.player.getBlockPos().getSquaredDistance(this.supplyStandPos.toCenterPos()) < 0.2) {
                                       this.needSupply = false;
                                       mc.options.forwardKey.setPressed(false);
                                    } else {
                                       PathManagerProvider.getPathManager().pathTo(this.supplyStandPos);
                                    }
                                 }
                              } else if (mc.currentScreen instanceof GenericContainerScreen || mc.currentScreen instanceof ShulkerBoxScreen) {
                                 Item item = null;
                                 int i2 = 0;
                                 if (!this.blockType.getValue().equals(PalletBuilderMode.DOWNSLAP.displayName)
                                    && !this.blockType.getValue().equals(PalletBuilderMode.UPSLAP.displayName)) {
                                    item = this.getTargetBlock().asItem();
                                 }

                                 for (int i3 = 0; i3 < mc.player.currentScreenHandler.slots.size() - 36; i3++) {
                                    if (i2 > this.clickTimes.getValue().intValue() || InventoryUtils.findItems(Items.AIR).slot() > 35) {
                                       return;
                                    }

                                    if (mc.player.currentScreenHandler.slots.get(i3).getStack().getItem() == item) {
                                       InventoryUtils.quickMoveClick().click(i3);
                                       i2++;
                                    } else if ((
                                          Objects.equals(PalletBuilderMode.DOWNSLAP.displayName, this.blockType.getValue())
                                             || this.blockType.getValue().equals(PalletBuilderMode.UPSLAP.displayName)
                                       )
                                       && mc.player.currentScreenHandler.slots.get(i3).getStack().getItem() instanceof BlockItem arg
                                       && arg.getBlock() instanceof SlabBlock) {
                                       InventoryUtils.quickMoveClick().click(i3);
                                       i2++;
                                    }
                                 }

                                 mc.player.closeHandledScreen();
                              } else if (this.openBoxTicks <= this.openBoxDelay.getValue().intValue()) {
                                 this.openBoxTicks++;
                              } else {
                                 this.openBoxTicks = 0;
                                 if (!this.pendingPositions.isEmpty()) {
                                    BlockPos pos = (BlockPos)this.pendingPositions.get(0);
                                    GGBoyClient.rotationPacketSender
                                       .sendRotation(new Rotation((float)AngleUtils.getYawTo(pos), (float)AngleUtils.getPitchTo(pos)).setPriority(10));
                                    mc.interactionManager
                                       .interactBlock(
                                          mc.player,
                                          Hand.MAIN_HAND,
                                          new BlockHitResult(new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5), Direction.UP, pos, true)
                                       );
                                    GGBoyClient.rotationPacketSender.syncRotation();
                                    this.pendingPositions.remove(0);
                                 } else {
                                    this.outOfBlocks = false;
                                    value = this.blockType.getValue();
                                    if (!Objects.equals(PalletBuilderMode.DOWNSLAP.displayName, value) && !this.blockType.getValue().equals(PalletBuilderMode.UPSLAP.displayName)) {
                                       i = InventoryUtils.indexOfItem(this.getTargetBlock().asItem());
                                    } else {
                                       i = InventoryUtils.findContainerSlotByClass(SlabBlock.class);
                                    }

                                    if (i == -1) {
                                       this.sendInfoMessage("补给失败！");
                                       this.setEnabled(false);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               } else {
                  if ((mc.currentScreen instanceof GenericContainerScreen || mc.currentScreen instanceof ShulkerBoxScreen) && this.auto.getValue()
                     )
                   {
                     mc.player.closeHandledScreen();
                  }

                  this.positions.clear();
                  this.placedThisTick = 0;
                  if (this.outOfBlocks) {
                     if (this.pos == null && this.auto.getValue() && !this.scanStarted) {
                        this.startScanThread();
                        this.scanStarted = true;
                     }

                     if (this.pos != null) {
                        this.supplyOpened = true;
                        PathManagerProvider.getPathManager().pathTo(this.pos);
                        this.outOfBlocks = false;
                     }
                  } else if (this.supplyOpened) {
                     BlockPos blockPos = mc.player.getBlockPos();
                     if (!PathManagerProvider.getPathManager().isPathing()) {
                        this.supplyOpened = false;
                     }
                  } else {
                     if (this.auto.getValue() && this.pos != null && !this.readyToPlace) {
                        this.savedYaw = mc.player.getYaw();
                        this.savedPitch = mc.player.getPitch();
                        float f3 = (float)AngleUtils.getYawTo(this.pos);
                        float f4 = (float)AngleUtils.getPitchTo(this.pos);
                        mc.player.setYaw(f3);
                        mc.player.setPitch(f4);
                        mc.options.forwardKey.setPressed(true);
                     } else if (this.pos != null && this.readyToPlace && this.auto.getValue()) {
                        if (!PathManagerProvider.getPathManager().isPathing()) {
                           PathManagerProvider.getPathManager().pathTo(this.pos);
                           return;
                        }

                        if (mc.player.getBlockPos().getSquaredDistance(this.pos) < 1.5) {
                           this.readyToPlace = false;
                           PathManagerProvider.getPathManager().cancelPathing();
                        }

                        return;
                     }

                     if (!this.stopwatches.isEmpty()) {
                        for (BlockPos pos2 : this.stopwatches.keySet()) {
                           if (((Stopwatch)this.stopwatches.get(pos2)).hasPassed(this.cacheDelay.getValue().intValue() * 100L)) {
                              this.stopwatches.remove(pos2);
                           }
                        }
                     }

                     if (this.stopwatch.hasElapsed(this.delay.getValue().intValue() * 100L)) {
                        this.stopwatch.reset();

                        for (BlockPos pos3 : (Iterable<BlockPos>) (MiningUtils.getBlocksInRange(this.range.getValue().floatValue())
                           .stream()
                           .sorted(Comparator.comparingDouble(arg2 -> ((BlockPos) arg2).getSquaredDistance(mc.player.getPos())))
                           .toList())) {
                           if (!this.cache.getValue() || !this.stopwatches.containsKey(pos3)) {
                              value = this.blockType.getValue();
                              if (Objects.equals(PalletBuilderMode.DOWNSLAP.displayName, value)) {
                                 if (PlacementUtils.findSupportSideAvoiding(pos3, true, Direction.DOWN) != null) {
                                    Direction direction = PlacementUtils.getPlaceDirection(pos3, true);
                                    if (MiningUtils.hasLineOfSight(pos3, direction)
                                       && mc.world.getBlockState(pos3).getBlock().asItem() == Items.AIR
                                       && this.hasSupportFace(pos3)
                                       && this.onlyBottom.getValue()
                                       && pos3.getY() == mc.player.getBlockPos().getY()) {
                                       this.tryPlaceAt(pos3);
                                    }
                                 }
                              } else if (MiningUtils.canPlaceObsidianStrict(pos3, true)
                                 && PlacementUtils.hasPlaceDirection(pos3, true)
                                 && this.hasSupportFace(pos3)
                                 && this.onlyBottom.getValue()
                                 && pos3.getY() == Math.round(mc.player.getY()) - 1L
                                 && !Objects.equals(PalletBuilderMode.DOWNSLAP.displayName, this.blockType.getValue())
                                 && mc.world.getBlockState(pos3).getBlock().asItem() == Items.AIR
                                 && (!this.blockType.getValue().equals(PalletBuilderMode.UPSLAP.displayName) || PlacementUtils.findSupportSideAvoiding(pos3, true, Direction.UP) != null)
                                 )
                               {
                                 this.tryPlaceAt(pos3);
                              }
                           }
                        }

                        if (this.pos == null
                           && this.auto.getValue()
                           && (!this.scanStarted || this.thread != null && this.thread.getState() == State.TERMINATED)) {
                           this.startScanThread();
                           this.scanStarted = true;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.savedYaw = -999.0F;
      this.savedPitch = -999.0F;
      this.pos = null;
      this.scanStarted = false;
      this.outOfBlocks = false;
      if (this.isInWorld()) {
         this.supplyStandPos = mc.player.getBlockPos();
         if (this.auto.getValue() && this.supply.getValue()) {
            this.scanNearbyChests();
         }

         if (PathManagerProvider.getPathManager().isPathing()) {
            PathManagerProvider.getPathManager().cancelPathing();
         }
      }

      this.needSupply = false;
      this.supplyOpened = false;
      this.readyToPlace = true;
      this.openBoxTicks = 0;
      this.stopwatches.clear();
      this.thread = null;
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue()) {
         if (this.positions.size() > 0
            && (
               InventoryUtils.findItems(this.getTargetBlock().asItem()).isFound()
                  || (
                        Objects.equals(PalletBuilderMode.DOWNSLAP.displayName, this.blockType.getValue())
                           || this.blockType.getValue().equals(PalletBuilderMode.UPSLAP.displayName)
                     )
                     && InventoryUtils.findContainerSlotByClass(SlabBlock.class) != -1
            )) {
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

         if (this.auto.getValue() && this.positionLimit.getValue()) {
            Box box = new Box(
               this.pointX1.getValue().intValue(),
               this.pointY.getValue().intValue(),
               this.pointZ1.getValue().intValue(),
               this.pointX1.getValue().intValue() + 1,
               this.pointY.getValue().intValue() + 1,
               this.pointZ1.getValue().intValue() + 1
            );
            Box box2 = new Box(
               this.pointX2.getValue().intValue(),
               this.pointY.getValue().intValue(),
               this.pointZ2.getValue().intValue(),
               this.pointX2.getValue().intValue() + 1,
               this.pointY.getValue().intValue() + 1,
               this.pointZ2.getValue().intValue() + 1
            );
            RenderUtils.queueBoxOutline(event.getMatrices(), box, this.lineColor.getColor());
            RenderUtils.queueFilledBox(event.getMatrices(), box, this.sideColor.getColor());
            RenderUtils.queueBoxOutline(event.getMatrices(), box2, this.lineColor.getColor());
            RenderUtils.queueFilledBox(event.getMatrices(), box2, this.sideColor.getColor());
         }
      }
   }

   public boolean isOutsideBounds(BlockPos pos) {
      if (pos.getX() < this.pointX1.getValue().intValue() && pos.getX() < this.pointX2.getValue().intValue()) {
         return true;
      } else if (pos.getX() > this.pointX1.getValue().intValue() && pos.getX() > this.pointX2.getValue().intValue()) {
         return true;
      } else if (pos.getZ() < this.pointZ1.getValue().intValue() && pos.getZ() < this.pointZ2.getValue().intValue()) {
         return true;
      } else {
         return pos.getZ() > this.pointZ1.getValue().intValue() && pos.getZ() > this.pointZ2.getValue().intValue()
            ? true
            : pos.getY() != this.pointY.getValue().intValue();
      }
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
               )
            && this.auto.getValue()) {
            mc.options.forwardKey.setPressed(false);
            this.pos = null;
         }
      }
   }

   public void scanNearbyChests() {
      this.list.clear();

      for (BlockPos pos : (Iterable<BlockPos>) (MiningUtils.getBlocksInRange(this.boxRange.getValue().floatValue())
         .stream()
         .sorted(Comparator.comparingDouble(arg -> ((BlockPos) arg).getSquaredDistance(mc.player.getPos())))
         .toList())) {
         if (mc.world.getBlockState(pos).getBlock().equals(Blocks.CHEST) || mc.world.getBlockState(pos).getBlock() instanceof ShulkerBoxBlock) {
            this.list.add(pos);
         }
      }
   }

   public PalletBuilder() {
      super("PalletBuilder", "平台搭建", ModuleCategory.PLAYER);
      String displayName = PalletBuilderMode.BlOCKS.displayName;
      Stream stream = Arrays.stream(PalletBuilderMode.values()).map(PalletBuilderMode::getDisplayName);
      IntFunction intFunction = String[]::new;
      this.blockType = new ModeSetting("blockType", "方块类型", displayName, (String[])stream.toArray(intFunction));
      this.registryListSetting = new RegistryListSetting("Block", "选择方块", new ModeVisibility(this.blockType, PalletBuilderMode.BlOCKS.displayName), RegistryKind.BLOCKS).setWhitelist(true);
      this.blocksPer = new NumberSetting("blocksPer", "每tick放置方块数量", 1, 1, 6);
      this.delay = new NumberSetting("delay", "延迟", 0, 0, 10);
      this.cache = new BooleanSetting("cache", "缓存", false);
      this.cacheDelay = new NumberSetting("cacheDelay", "缓存延迟", 1, 1, 10);
      this.render = new BooleanSetting("render", "渲染", false);
      this.sideColor = new ColorSetting("sideColor", "侧面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
      this.lineColor = new ColorSetting("lineColor", "边框线颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
      this.positions = new ArrayList();
      this.stopwatch = new Stopwatch();
      this.placedThisTick = 0;
      this.savedYaw = -999.0F;
      this.savedPitch = -999.0F;
      this.pos = null;
      this.supplyStandPos = null;
      this.openBoxTicks = 0;
      this.scanStarted = false;
      this.outOfBlocks = false;
      this.needSupply = false;
      this.supplyOpened = false;
      this.readyToPlace = true;
      this.stopwatches = new ConcurrentHashMap();
      this.list = new ArrayList();
      this.pendingPositions = new ArrayList();
      this.allowedBlockItems = Arrays.asList(
         Items.ACACIA_PLANKS,
         Items.BIRCH_PLANKS,
         Items.DARK_OAK_PLANKS,
         Items.JUNGLE_PLANKS,
         Items.OAK_PLANKS,
         Items.SPRUCE_PLANKS,
         Items.CHERRY_PLANKS,
         Items.PALE_OAK_PLANKS,
         Items.MANGROVE_PLANKS,
         Items.BAMBOO_PLANKS,
         Items.CRIMSON_PLANKS,
         Items.WARPED_PLANKS
      );
      this.setDescription("平台搭建");
   }

   public void startScanThread() {
      this.thread = new Thread(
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
                  BlockPos pos = new BlockPos(
                     i, this.positionLimit.getValue() ? this.pointY.getValue().intValue() : mc.player.getBlockPos().getY() - 1, j
                  );
                  if (this.hasSupportFace(pos)
                     && !this.blockType.getValue().equals(PalletBuilderMode.DOWNSLAP.displayName)
                     && mc.world.getBlockState(pos).getBlock().asItem() == Items.AIR) {
                     list.add(pos);
                  }
               }
            }

            if (list.size() > 0) {
               this.pos = ((BlockPos)list.stream()
                     .sorted(Comparator.comparingDouble(arg -> ((BlockPos) arg).getSquaredDistance(mc.player.getPos())))
                     .toList()
                     .get(0))
                  .up();
            }

            this.scanStarted = false;
         }
      );
      this.thread.start();
   }
}
