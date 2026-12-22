package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.managers.FriendManager;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.PistonCrystalMode;
import me.ggboy.modules.modes.SupplyMode;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.movement.HoleSnap;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.PistonCrystalPlan;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class PistonCrystal extends Module {
   public NumberSetting targetRange = new NumberSetting("TargetRange", "目标距离", 6.0F, 1.0F, 8.0F);
   public NumberSetting placeRange = new NumberSetting("PlaceRange", "放置距离", 6.0F, 1.0F, 8.0F);
   public NumberSetting breakCrystalRange = new NumberSetting("BreakCrystalRange", "水晶敲击距离", 4.0F, 1.0F, 6.0F);
   public NumberSetting pistonRange = new NumberSetting("PistonRange", "活塞距离", 6.0F, 1.0F, 8.0F);
   public NumberSetting waitTick = new NumberSetting("WaitTick", "活塞修正tick", 3, 0, 30);
   public BooleanSetting breakExtraCryStal = new BooleanSetting("BreakExtraCryStal", "破坏额外水晶", true);
   public NumberSetting extraCrystalAge = new NumberSetting("ExtraCrystalAge", "破坏tick", 5, 0, 20);
   public NumberSetting breakCrystalDelay = new NumberSetting("BreakCrystalDelay", "破坏延迟", 0, 0, 10);
   public BooleanSetting autoMine = new BooleanSetting("AutoMine", "自动挖掘", true);
   public NumberSetting mineDelay = new NumberSetting("MineDelay", "挖掘延迟", new BooleanVisibility(this.autoMine, true), 0, 0, 10);
   public BooleanSetting grimV3 = new BooleanSetting("GrimV3", "修改挖掘方式", new BooleanVisibility(this.autoMine, true), false);
   public ModeSetting swapMode = new ModeSetting(
      "SwapMode",
      "交换方式",
      new BooleanVisibility(this.autoMine, true),
      PistonCrystalMode.NORMAL.name(),
      (String[])Arrays.stream(PistonCrystalMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public BooleanSetting crystalPosCheck = new BooleanSetting("CrystalPosCheck", "水晶放置检测", true);
   public BooleanSetting multi = new BooleanSetting("Multi", "", true);
   public BooleanSetting hitBoxFix = new BooleanSetting("HitBoxFix", "grim活塞推水晶有时会导致水晶碰撞箱少一半。这个用于修改敲击位置", false);
   public NumberSetting randomOffSet = new NumberSetting("RandomOffSet", "随机偏移", new BooleanVisibility(this.hitBoxFix, true), 0.5F, 0.01F, 1.0F);
   public BooleanSetting autoToggle = new BooleanSetting("AutoToggle", "自动关闭", true);
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西停止", false);
   public BooleanSetting onlyMainHand = new BooleanSetting("OnlyMainHand", "只有主手吃东西时才暂停", new BooleanVisibility(this.pauseOnUse, true), true);
   public BooleanSetting burrowCheck = new BooleanSetting("BurrowCheck", "对方burrow时不放置活塞水晶", true);
   public BooleanSetting searchBestPos = new BooleanSetting("SearchBestPos", "寻找最优位置", false);
   public BooleanSetting pauseOnFly = new BooleanSetting("PauseOnFly", "飞行时停止", true);
   public BooleanSetting invSwap = new BooleanSetting("InvSwap", "背包鬼手", false);
   public BooleanSetting render = new BooleanSetting("Render", "渲染", true);
   public ColorSetting pistonSideColor = new ColorSetting("PistonSideColor", "活塞面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting pistonlineColor = new ColorSetting("PistonlineColor", "活塞边框颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting redStoneSideColor = new ColorSetting("RedStoneSideColor", "红石面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting redStoneLineColor = new ColorSetting("RedStoneLineColor", "红石边框颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   private int stageTicks = 0;
   private int placeTicks = 0;
   private Random random = new Random();
   public BlockPos pos = null;
   public BlockPos pistonBasePos = null;
   public BlockPos pistonPos = null;
   public Direction direction = null;
   private BlockPos redstonePos = null;
   private EntityPose lastPose = null;
   private Stopwatch stopwatch = new Stopwatch();
   public BlockPos crystalPos = null;
   public BlockPos anchorTargetPos = null;
   public Stopwatch stopwatch2 = new Stopwatch();
   public BlockPos pos2 = null;
   public int savedSlot = -1;
   private Set set = new HashSet();

   public List getPistonCandidates(BlockPos pos, Direction direction) {
      ArrayList list = new ArrayList();
      BlockPos pos2 = pos.offset(direction);
      list.add(pos2);
      ArrayList list2 = new ArrayList();

      for (Direction direction2 : Direction.values()) {
         if (direction2 != Direction.UP && direction2 != Direction.DOWN && direction2 != direction.getOpposite() && direction2 != direction) {
            list2.add(direction2);
         }
      }

      for (Direction direction3 : (Iterable<Direction>) (list2)) {
         list.add(pos2.offset(direction3));
         list.add(pos.offset(direction3));
      }

      ArrayList list3 = new ArrayList();
      list3.addAll(list);
      Iterator iterator = ((List)list).iterator();

      while (iterator.hasNext()) {
         BlockPos pos3 = (BlockPos)iterator.next();
         BlockPos pos4 = pos3.offset(direction);
         ((List)list3).add(pos4);
      }

      list3 = new ArrayList();

      for (BlockPos pos5 : (Iterable<BlockPos>) (list3)) {
         list3.add(pos5.up());
      }

      list3.addAll(list3);
      list3.add(pos.up());
      return (List)list3.stream().distinct().collect(Collectors.toList());
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.pos2 != null
            && (
               mc.world.getBlockState(this.pos2).getBlock() != Blocks.PISTON
                  || PlayerUtils.distanceTo(this.pos2) > this.pistonRange.getValue().floatValue()
            )) {
            this.pos2 = null;
         }

         if (this.savedSlot != -1 && this.savedSlot != mc.player.getInventory().selectedSlot) {
            InventoryUtils.selectHotbarSlot(this.savedSlot);
         }

         this.savedSlot = -1;
         if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            if (!((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).isEnabled() || PlayerUtils.isSurrounded(mc.player)) {
               if (!this.pauseOnUse.getValue()
                  || this.onlyMainHand.getValue()
                  || !mc.player.isUsingItem()
                     && (
                        !mc.options.useKey.isPressed()
                           || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                     )
                     && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null) {
                  if (!this.pauseOnUse.getValue()
                     || !this.onlyMainHand.getValue()
                     || !mc.player.isUsingItem()
                     || !mc.player.getActiveHand().equals(Hand.MAIN_HAND)) {
                     if (this.pauseOnFly.getValue()) {
                        if (mc.player.isGliding()) {
                           return;
                        }

                        Class<FlyOnFirstTime> classValue = FlyOnFirstTime.class;
                        if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()
                           && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()) {
                           return;
                        }
                     }

                     if (!((GrimCrystalAura)GGBoyClient.moduleManager.getModule(GrimCrystalAura.class)).isEnabled()
                        || ((GrimCrystalAura)GGBoyClient.moduleManager.getModule(GrimCrystalAura.class)).pendingCrystalPlacement == null) {
                        ArrayList list = new ArrayList();

                        for (Entity entity : mc.world.getEntities()) {
                           if (entity instanceof PlayerEntity arg
                              && arg.distanceTo(mc.player) < this.targetRange.getValue().floatValue()
                              && !mc.player.equals(arg)
                              && !arg.isDead()
                              && !arg.getBlockPos().equals(mc.player.getBlockPos())) {
                              FriendManager friendManager = GGBoyClient.friendManager;
                              String string = arg.getName().getString();
                              if (!friendManager.isFriend(string)) {
                                 if (!mc.world.getBlockState(arg.getBlockPos()).getBlock().asItem().equals(Items.AIR)
                                    && !mc.world.getBlockState(arg.getBlockPos()).getBlock().asItem().equals(Items.COBWEB)) {
                                    ClientWorld world = mc.world;
                                    BlockPos blockPos = arg.getBlockPos();
                                    if (world.getBlockState(blockPos).isFullCube(mc.world, arg.getBlockPos())
                                       && (this.burrowCheck.getValue() || !this.isTargetHeadBlocked(arg))) {
                                       continue;
                                    }
                                 }

                                 list.add(arg);
                              }
                           }
                        }

                        list.sort(Comparator.comparingDouble(arg2 -> {
                           ClientPlayerEntity player = mc.player;
                           return ((PlayerEntity) arg2).distanceTo(player);
                        }));
                        if (list.size() == 0) {
                           this.resetState();
                        } else {
                           for (PlayerEntity player2 : (Iterable<PlayerEntity>) (list)) {
                              List list2 = (List)PlayerUtils.getOccupiedPositions(player2).stream().map(arg2 -> ((BlockPos) arg2).up()).collect(Collectors.toList());
                              List list3 = (List)PlayerUtils.getOccupiedPositions(player2).stream().map(arg2 -> ((BlockPos) arg2).up().up()).collect(Collectors.toList());
                              if (!(this.stageTicks >= this.breakCrystalDelay.getValue().floatValue())) {
                                 this.stageTicks++;
                                 return;
                              }

                              for (Entity entity2 : mc.world.getEntities()) {
                                 if (entity2 instanceof EndCrystalEntity endCrystalEntity) {
                                    ClientPlayerEntity player3 = mc.player;
                                    if (endCrystalEntity.distanceTo(player3) <= this.breakCrystalRange.getValue().floatValue()) {
                                       if (player2.getPose() == EntityPose.SWIMMING && list2.contains(endCrystalEntity.getBlockPos())) {
                                          this.attackCrystal(endCrystalEntity);
                                          this.placeTicks = 0;
                                          return;
                                       }

                                       if (endCrystalEntity.getY() - player2.getY() < 2.5) {
                                          BlockPos blockPos2 = endCrystalEntity.getBlockPos();
                                          if (list3.contains(blockPos2) || list2.contains(endCrystalEntity.getBlockPos())) {
                                             this.attackCrystal(endCrystalEntity);
                                             this.placeTicks = 0;
                                             return;
                                          }
                                       }

                                       if (this.pos != null
                                          && endCrystalEntity.getY() - player2.getY() < 2.5
                                          && (
                                             endCrystalEntity.getBoundingBox().intersects(new Box(this.pos))
                                                || endCrystalEntity.getBoundingBox().intersects(new Box(player2.getBlockPos().up().up()))
                                          )
                                          && this.breakExtraCryStal.getValue()
                                          && endCrystalEntity.age >= this.extraCrystalAge.getValue().intValue()) {
                                          this.attackCrystal(endCrystalEntity);
                                          this.placeTicks = 0;
                                          return;
                                       }
                                    }
                                 }
                              }

                              if (this.checkMaterialAndPrepare(player2)) {
                                 if (player2 != null) {
                                    if (!InventoryUtils.findItems(Items.REDSTONE).isFound() && !InventoryUtils.findItems(Items.PISTON).isFound()) {
                                       this.resetState();
                                       return;
                                    }

                                    if (this.redstonePos == null) {
                                       this.redstonePos = player2.getBlockPos();
                                       this.lastPose = player2.getPose();
                                    } else if (this.redstonePos != player2.getBlockPos() || this.lastPose != player2.getPose()) {
                                       this.redstonePos = player2.getBlockPos();
                                       this.lastPose = player2.getPose();
                                       this.resetState();
                                    }

                                    if (this.set.size() > 0) {
                                       Set set = this.set;
                                       Predicate predicate = arg2 -> !PlacementUtils.hasBlockingEntity(((BlockPos) arg2));
                                       set.removeIf(predicate);
                                    }

                                    if (this.placeTicks <= this.waitTick.getValue().intValue()) {
                                       this.placeTicks++;
                                       return;
                                    }

                                    if (this.pos != null && this.pistonPos != null && this.pistonBasePos != null && this.direction != null) {
                                       label582: {
                                          label581: {
                                             label726: {
                                                label578: {
                                                   label736: {
                                                      label575: {
                                                         label737: {
                                                            label690: {
                                                               label691: {
                                                                  label570: {
                                                                     label712: {
                                                                        if (!PlacementUtils.hasBlockingEntity(this.pos)) {
                                                                           if (mc.world.getBlockState(this.pistonPos).getBlock().equals(Blocks.PISTON)
                                                                              && mc.world.getBlockState(this.pistonBasePos).getBlock().asItem() == Items.AIR) {
                                                                              BlockState state = mc.world.getBlockState(this.pistonPos);
                                                                              EnumProperty FACING = Properties.FACING;
                                                                              if (state.get(FACING) != this.direction.getOpposite()) {
                                                                                 Stopwatch stopwatch = this.stopwatch;
                                                                                 long l = this.mineDelay.getValue().intValue() * 1000;
                                                                                 if (stopwatch.hasPassed(l)) {
                                                                                    break label582;
                                                                                 }
                                                                              }

                                                                              state = mc.world.getBlockState(this.pistonPos);
                                                                              BooleanProperty EXTENDED = Properties.EXTENDED;
                                                                              if ((Boolean)state.get(EXTENDED)) {
                                                                                 for (Direction direction : Direction.values()) {
                                                                                    if (mc.world
                                                                                       .getBlockState(this.pistonPos.offset(direction))
                                                                                       .getBlock()
                                                                                       .equals(Blocks.REDSTONE_BLOCK)) {
                                                                                       Stopwatch stopwatch2 = this.stopwatch;
                                                                                       long l2 = this.mineDelay.getValue().intValue() * 1000;
                                                                                       if (stopwatch2.hasPassed(l2)) {
                                                                                          break label581;
                                                                                       }
                                                                                    }
                                                                                 }
                                                                              }

                                                                              int i = HotbarUtils.findLastHotbarItemSlot(Items.REDSTONE_BLOCK);
                                                                              if (this.invSwap.getValue() && i == -1) {
                                                                                 i = HotbarUtils.findLastStorageItemSlot(Items.REDSTONE_BLOCK);
                                                                              }

                                                                              if (i == -1 && this.autoToggle.getValue()) {
                                                                                 break label726;
                                                                              }

                                                                              if (PlayerUtils.eyeDistanceTo(this.pistonBasePos)
                                                                                    > this.placeRange.getValue().floatValue()
                                                                                 || !PlacementUtils.hasPlaceDirection(this.pistonBasePos, true)) {
                                                                                 break label578;
                                                                              }

                                                                              if (!PlacementUtils.hasPlaceDirection(this.pistonBasePos, true)
                                                                                 || !mc.world
                                                                                    .getBlockState(this.pistonBasePos)
                                                                                    .getBlock()
                                                                                    .asItem()
                                                                                    .equals(Items.AIR)
                                                                                 || !(
                                                                                    PlayerUtils.eyeDistanceTo(this.pistonBasePos)
                                                                                       <= this.placeRange.getValue().floatValue()
                                                                                 )
                                                                                 || i == -1) {
                                                                                 Direction[] values = Direction.values();
                                                                                 int i2 = values.length;
                                                                                 int i3 = 0;

                                                                                 while (true) {
                                                                                    if (i3 >= i2) {
                                                                                       break label712;
                                                                                    }

                                                                                    Direction direction2 = values[i3];
                                                                                    if (direction2 != this.direction.getOpposite()
                                                                                       && PlacementUtils.hasPlaceDirection(this.pistonPos.offset(direction2), true)
                                                                                       && mc.world
                                                                                          .getBlockState(this.pistonPos.offset(direction2))
                                                                                          .getBlock()
                                                                                          .asItem()
                                                                                          .equals(Items.AIR)
                                                                                       && PlayerUtils.eyeDistanceTo(this.pistonPos.offset(direction2))
                                                                                          <= this.pistonRange.getValue().floatValue()
                                                                                       && i != -1) {
                                                                                       this.pistonBasePos = this.pistonPos.offset(direction2);
                                                                                       int i4 = mc.player.getInventory().selectedSlot;
                                                                                       if (i < 9) {
                                                                                          InventoryUtils.selectHotbarSlot(i);
                                                                                       } else {
                                                                                          InventoryUtils.swapWithSelectedSlot(i);
                                                                                       }

                                                                                       PlacementUtils.canPlaceAt(this.pistonBasePos, true, true);
                                                                                       this.crystalPos = this.pistonBasePos;
                                                                                       this.stopwatch2.reset();
                                                                                       if (i < 9) {
                                                                                          InventoryUtils.selectHotbarSlot(i4);
                                                                                       } else {
                                                                                          InventoryUtils.swapWithSelectedSlot(i);
                                                                                       }
                                                                                    }

                                                                                    i3++;
                                                                                 }
                                                                              }

                                                                              int i5 = mc.player.getInventory().selectedSlot;
                                                                              if (i < 9) {
                                                                                 InventoryUtils.selectHotbarSlot(i);
                                                                              } else {
                                                                                 InventoryUtils.swapWithSelectedSlot(i);
                                                                              }

                                                                              PlacementUtils.canPlaceAt(this.pistonBasePos, true, true);
                                                                              this.crystalPos = this.pistonBasePos;
                                                                              this.stopwatch2.reset();
                                                                              if (i < 9) {
                                                                                 InventoryUtils.selectHotbarSlot(i5);
                                                                              } else {
                                                                                 InventoryUtils.swapWithSelectedSlot(i);
                                                                              }
                                                                              break label712;
                                                                           }

                                                                           if (mc.world.getBlockState(this.pistonPos).getBlock().asItem() != Items.AIR
                                                                              || !mc.world
                                                                                 .getBlockState(this.pistonBasePos)
                                                                                 .getBlock()
                                                                                 .equals(Blocks.REDSTONE_BLOCK)) {
                                                                              if (mc.world.getBlockState(this.pistonPos).getBlock().asItem() == Items.AIR
                                                                                 && mc.world.getBlockState(this.pistonBasePos).getBlock().asItem()
                                                                                    == Items.AIR) {
                                                                                 int i6 = HotbarUtils.findLastHotbarItemSlot(Items.PISTON);
                                                                                 if (this.invSwap.getValue() && i6 == -1) {
                                                                                    i6 = HotbarUtils.findLastStorageItemSlot(Items.PISTON);
                                                                                 }

                                                                                 if (i6 == -1 && this.autoToggle.getValue()) {
                                                                                    break label736;
                                                                                 }

                                                                                 if (PlayerUtils.eyeDistanceTo(this.pistonPos)
                                                                                    > this.pistonRange.getValue().floatValue()) {
                                                                                    break label575;
                                                                                 }

                                                                                 if (i6 != -1
                                                                                    && mc.world
                                                                                       .getBlockState(this.pistonPos)
                                                                                       .getBlock()
                                                                                       .asItem()
                                                                                       .equals(Items.AIR)
                                                                                    && PlayerUtils.eyeDistanceTo(this.pistonPos)
                                                                                       <= this.pistonRange.getValue().floatValue()
                                                                                    && PlacementUtils.hasPlaceDirection(this.pistonPos, true)) {
                                                                                    int i7 = mc.player.getInventory().selectedSlot;
                                                                                    if (i6 < 9) {
                                                                                       InventoryUtils.selectHotbarSlot(i6);
                                                                                    } else {
                                                                                       InventoryUtils.swapWithSelectedSlot(i6);
                                                                                    }

                                                                                    PlacementUtils.placeWithFacing(this.pistonPos, true, true, this.direction);
                                                                                    this.anchorTargetPos = this.pistonPos;
                                                                                    this.stopwatch2.reset();
                                                                                    if (i6 < 9) {
                                                                                       InventoryUtils.selectHotbarSlot(i7);
                                                                                    } else {
                                                                                       InventoryUtils.swapWithSelectedSlot(i6);
                                                                                    }

                                                                                    if (!this.multi.getValue()) {
                                                                                       return;
                                                                                    }

                                                                                    i7 = HotbarUtils.findLastHotbarItemSlot(Items.REDSTONE_BLOCK);
                                                                                    if (this.invSwap.getValue() && i7 == -1) {
                                                                                       i7 = HotbarUtils.findLastStorageItemSlot(Items.REDSTONE_BLOCK);
                                                                                    }

                                                                                    if (i7 == -1 && this.autoToggle.getValue()) {
                                                                                       break label737;
                                                                                    }

                                                                                    if (PlayerUtils.eyeDistanceTo(this.pistonBasePos)
                                                                                          > this.placeRange.getValue().floatValue()
                                                                                       || !PlacementUtils.hasPlaceDirection(this.pistonBasePos, true)) {
                                                                                       break label690;
                                                                                    }

                                                                                    if (PlacementUtils.hasPlaceDirection(this.pistonBasePos, true)) {
                                                                                       BlockPos pistonBasePos = this.pistonBasePos;
                                                                                       if (mc.world
                                                                                             .getBlockState(pistonBasePos)
                                                                                             .getBlock()
                                                                                             .asItem()
                                                                                             .equals(Items.AIR)
                                                                                          && PlayerUtils.eyeDistanceTo(this.pistonBasePos)
                                                                                             <= this.placeRange.getValue().floatValue()
                                                                                          && i7 != -1) {
                                                                                          int i8 = mc.player.getInventory().selectedSlot;
                                                                                          if (i7 < 9) {
                                                                                             InventoryUtils.selectHotbarSlot(i7);
                                                                                          } else {
                                                                                             InventoryUtils.swapWithSelectedSlot(i7);
                                                                                          }

                                                                                          PlacementUtils.canPlaceAt(this.pistonBasePos, true, true);
                                                                                          this.crystalPos = this.pistonBasePos;
                                                                                          this.stopwatch2.reset();
                                                                                          if (i7 < 9) {
                                                                                             InventoryUtils.selectHotbarSlot(i8);
                                                                                          } else {
                                                                                             InventoryUtils.swapWithSelectedSlot(i7);
                                                                                          }

                                                                                          if (!this.multi.getValue()) {
                                                                                             return;
                                                                                          }

                                                                                          this.placeCrystal();
                                                                                          this.stageTicks = 0;
                                                                                       }
                                                                                    }
                                                                                    break label691;
                                                                                 }

                                                                                 int i9 = HotbarUtils.findLastHotbarItemSlot(Items.REDSTONE_BLOCK);
                                                                                 if (this.invSwap.getValue() && i9 == -1) {
                                                                                    i9 = HotbarUtils.findLastStorageItemSlot(Items.REDSTONE_BLOCK);
                                                                                 }

                                                                                 if (i9 == -1 && this.autoToggle.getValue()) {
                                                                                    break label737;
                                                                                 }

                                                                                 if (PlayerUtils.eyeDistanceTo(this.pistonBasePos)
                                                                                       > this.placeRange.getValue().floatValue()
                                                                                    || !PlacementUtils.hasPlaceDirection(this.pistonBasePos, true)) {
                                                                                    break label690;
                                                                                 }

                                                                                 if (PlacementUtils.hasPlaceDirection(this.pistonBasePos, true)) {
                                                                                    BlockPos pistonBasePos2 = this.pistonBasePos;
                                                                                    if (mc.world
                                                                                          .getBlockState(pistonBasePos2)
                                                                                          .getBlock()
                                                                                          .asItem()
                                                                                          .equals(Items.AIR)
                                                                                       && PlayerUtils.eyeDistanceTo(this.pistonBasePos)
                                                                                          <= this.placeRange.getValue().floatValue()
                                                                                       && i9 != -1) {
                                                                                       int i10 = mc.player.getInventory().selectedSlot;
                                                                                       if (i9 < 9) {
                                                                                          InventoryUtils.selectHotbarSlot(i9);
                                                                                       } else {
                                                                                          InventoryUtils.swapWithSelectedSlot(i9);
                                                                                       }

                                                                                       PlacementUtils.canPlaceAt(this.pistonBasePos, true, true);
                                                                                       this.crystalPos = this.pistonBasePos;
                                                                                       this.stopwatch2.reset();
                                                                                       if (i9 < 9) {
                                                                                          InventoryUtils.selectHotbarSlot(i10);
                                                                                       } else {
                                                                                          InventoryUtils.swapWithSelectedSlot(i9);
                                                                                       }

                                                                                       if (!this.multi.getValue()) {
                                                                                          return;
                                                                                       }
                                                                                    }
                                                                                 }
                                                                                 break label691;
                                                                              }
                                                                              break label570;
                                                                           }
                                                                        } else {
                                                                           if (this.crystalPosCheck.getValue()) {
                                                                              BlockPos pos = this.pos;
                                                                              this.resetState();
                                                                              this.set.add(pos);
                                                                              return;
                                                                           }

                                                                           if (mc.world.getBlockState(this.pistonPos).getBlock().equals(Blocks.PISTON)
                                                                              && mc.world.getBlockState(this.pistonBasePos).getBlock().asItem() == Items.AIR) {
                                                                              BlockState state2 = mc.world.getBlockState(this.pistonPos);
                                                                              EnumProperty FACING2 = Properties.FACING;
                                                                              if (state2.get(FACING2) != this.direction.getOpposite()) {
                                                                                 Stopwatch stopwatch3 = this.stopwatch;
                                                                                 long l3 = this.mineDelay.getValue().intValue() * 1000;
                                                                                 if (stopwatch3.hasPassed(l3)) {
                                                                                    break label582;
                                                                                 }
                                                                              }

                                                                              state2 = mc.world.getBlockState(this.pistonPos);
                                                                              BooleanProperty EXTENDED2 = Properties.EXTENDED;
                                                                              if ((Boolean)state2.get(EXTENDED2)) {
                                                                                 for (Direction direction3 : Direction.values()) {
                                                                                    if (mc.world
                                                                                       .getBlockState(this.pistonPos.offset(direction3))
                                                                                       .getBlock()
                                                                                       .equals(Blocks.REDSTONE_BLOCK)) {
                                                                                       Stopwatch stopwatch4 = this.stopwatch;
                                                                                       long l4 = this.mineDelay.getValue().intValue() * 1000;
                                                                                       if (stopwatch4.hasPassed(l4)) {
                                                                                          break label581;
                                                                                       }
                                                                                    }
                                                                                 }
                                                                              }

                                                                              int i11 = HotbarUtils.findLastHotbarItemSlot(Items.REDSTONE_BLOCK);
                                                                              if (this.invSwap.getValue() && i11 == -1) {
                                                                                 i11 = HotbarUtils.findLastStorageItemSlot(Items.REDSTONE_BLOCK);
                                                                              }

                                                                              if (i11 == -1 && this.autoToggle.getValue()) {
                                                                                 break label726;
                                                                              }

                                                                              if (PlayerUtils.eyeDistanceTo(this.pistonBasePos)
                                                                                    > this.placeRange.getValue().floatValue()
                                                                                 || !PlacementUtils.hasPlaceDirection(this.pistonBasePos, true)) {
                                                                                 break label578;
                                                                              }

                                                                              if (PlacementUtils.hasPlaceDirection(this.pistonBasePos, true)
                                                                                 && mc.world
                                                                                    .getBlockState(this.pistonBasePos)
                                                                                    .getBlock()
                                                                                    .asItem()
                                                                                    .equals(Items.AIR)
                                                                                 && PlayerUtils.eyeDistanceTo(this.pistonBasePos)
                                                                                    <= this.placeRange.getValue().floatValue()) {
                                                                              }

                                                                              Direction[] values2 = Direction.values();
                                                                              int i12 = values2.length;
                                                                              int i13 = 0;

                                                                              while (true) {
                                                                                 if (i13 >= i12) {
                                                                                    break label712;
                                                                                 }

                                                                                 Direction direction4 = values2[i13];
                                                                                 if (direction4 != this.direction.getOpposite()
                                                                                    && PlacementUtils.hasPlaceDirection(this.pistonPos.offset(direction4), true)
                                                                                    && mc.world
                                                                                       .getBlockState(this.pistonPos.offset(direction4))
                                                                                       .getBlock()
                                                                                       .asItem()
                                                                                       .equals(Items.AIR)
                                                                                    && PlayerUtils.eyeDistanceTo(this.pistonPos.offset(direction4))
                                                                                       <= this.pistonRange.getValue().floatValue()) {
                                                                                 }

                                                                                 i13++;
                                                                              }
                                                                           }

                                                                           if (mc.world.getBlockState(this.pistonPos).getBlock().asItem() != Items.AIR
                                                                              || !mc.world
                                                                                 .getBlockState(this.pistonBasePos)
                                                                                 .getBlock()
                                                                                 .equals(Blocks.REDSTONE_BLOCK)) {
                                                                              if (mc.world.getBlockState(this.pistonPos).getBlock().asItem() == Items.AIR
                                                                                 && mc.world.getBlockState(this.pistonBasePos).getBlock().asItem()
                                                                                    == Items.AIR) {
                                                                                 int i14 = HotbarUtils.findLastHotbarItemSlot(Items.PISTON);
                                                                                 if (this.invSwap.getValue() && i14 == -1) {
                                                                                    i14 = HotbarUtils.findLastStorageItemSlot(Items.PISTON);
                                                                                 }

                                                                                 if (i14 == -1 && this.autoToggle.getValue()) {
                                                                                    break label736;
                                                                                 }

                                                                                 if (PlayerUtils.eyeDistanceTo(this.pistonPos)
                                                                                    > this.pistonRange.getValue().floatValue()) {
                                                                                    break label575;
                                                                                 }

                                                                                 if (i14 != -1
                                                                                    && mc.world
                                                                                       .getBlockState(this.pistonPos)
                                                                                       .getBlock()
                                                                                       .asItem()
                                                                                       .equals(Items.AIR)
                                                                                    && PlayerUtils.eyeDistanceTo(this.pistonPos)
                                                                                       <= this.pistonRange.getValue().floatValue()
                                                                                    && PlacementUtils.hasPlaceDirection(this.pistonPos, true)) {
                                                                                    int i15 = mc.player.getInventory().selectedSlot;
                                                                                    if (i14 < 9) {
                                                                                       InventoryUtils.selectHotbarSlot(i14);
                                                                                    } else {
                                                                                       InventoryUtils.swapWithSelectedSlot(i14);
                                                                                    }

                                                                                    PlacementUtils.placeWithFacing(this.pistonPos, true, true, this.direction);
                                                                                    this.anchorTargetPos = this.pistonPos;
                                                                                    this.stopwatch2.reset();
                                                                                    if (i14 < 9) {
                                                                                       InventoryUtils.selectHotbarSlot(i15);
                                                                                    } else {
                                                                                       InventoryUtils.swapWithSelectedSlot(i14);
                                                                                    }

                                                                                    if (!this.multi.getValue()) {
                                                                                       return;
                                                                                    }
                                                                                 }

                                                                                 int i16 = HotbarUtils.findLastHotbarItemSlot(Items.REDSTONE_BLOCK);
                                                                                 if (this.invSwap.getValue() && i16 == -1) {
                                                                                    i16 = HotbarUtils.findLastStorageItemSlot(Items.REDSTONE_BLOCK);
                                                                                 }

                                                                                 if (i16 == -1 && this.autoToggle.getValue()) {
                                                                                    break label737;
                                                                                 }

                                                                                 if (PlayerUtils.eyeDistanceTo(this.pistonBasePos)
                                                                                       > this.placeRange.getValue().floatValue()
                                                                                    || !PlacementUtils.hasPlaceDirection(this.pistonBasePos, true)) {
                                                                                    break label690;
                                                                                 }

                                                                                 if (PlacementUtils.hasPlaceDirection(this.pistonBasePos, true)) {
                                                                                    BlockPos pistonBasePos3 = this.pistonBasePos;
                                                                                    if (mc.world
                                                                                          .getBlockState(pistonBasePos3)
                                                                                          .getBlock()
                                                                                          .asItem()
                                                                                          .equals(Items.AIR)
                                                                                       && PlayerUtils.eyeDistanceTo(this.pistonBasePos)
                                                                                          <= this.placeRange.getValue().floatValue()) {
                                                                                    }
                                                                                 }
                                                                                 break label691;
                                                                              }
                                                                              break label570;
                                                                           }
                                                                        }

                                                                        int i17 = HotbarUtils.findLastHotbarItemSlot(Items.PISTON);
                                                                        if (this.invSwap.getValue() && i17 == -1) {
                                                                           i17 = HotbarUtils.findLastStorageItemSlot(Items.PISTON);
                                                                        }

                                                                        if (i17 == -1 && this.autoToggle.getValue()) {
                                                                           this.sendInfoMessage("Piston not found");
                                                                           this.setEnabled(false);
                                                                           return;
                                                                        }

                                                                        if (!PlacementUtils.hasPlaceDirection(this.pistonPos, true)
                                                                           || PlayerUtils.eyeDistanceTo(this.pistonPos) > this.pistonRange.getValue().floatValue()) {
                                                                           this.resetState();
                                                                           return;
                                                                        }

                                                                        if (i17 != -1
                                                                           && mc.world.getBlockState(this.pistonPos).getBlock().asItem().equals(Items.AIR)
                                                                           && PlayerUtils.eyeDistanceTo(this.pistonPos) <= this.pistonRange.getValue().floatValue()
                                                                           && PlacementUtils.hasPlaceDirection(this.pistonPos, true)) {
                                                                           int i18 = mc.player.getInventory().selectedSlot;
                                                                           if (i17 < 9) {
                                                                              InventoryUtils.selectHotbarSlot(i17);
                                                                           } else {
                                                                              InventoryUtils.swapWithSelectedSlot(i17);
                                                                           }

                                                                           PlacementUtils.placeWithFacing(this.pistonPos, true, true, this.direction);
                                                                           this.anchorTargetPos = this.pistonPos;
                                                                           this.stopwatch2.reset();
                                                                           if (i17 < 9) {
                                                                              InventoryUtils.selectHotbarSlot(i18);
                                                                           } else {
                                                                              InventoryUtils.swapWithSelectedSlot(i17);
                                                                           }
                                                                        }

                                                                        this.placeCrystal();
                                                                        this.stageTicks = 0;
                                                                        break label691;
                                                                     }

                                                                     this.placeCrystal();
                                                                     this.stageTicks = 0;
                                                                     break label691;
                                                                  }

                                                                  if (mc.world.getBlockState(this.pistonPos).getBlock().equals(Blocks.PISTON)
                                                                     && mc.world.getBlockState(this.pistonBasePos).getBlock().equals(Blocks.REDSTONE_BLOCK)
                                                                     && this.stopwatch.hasPassed(this.mineDelay.getValue().intValue() * 1000)) {
                                                                     this.mineBlock(this.pistonPos);
                                                                     return;
                                                                  }

                                                                  this.resetState();
                                                                  return;
                                                               }

                                                               if (PlayerUtils.eyeDistanceTo(this.pos) > this.placeRange.getValue().floatValue()) {
                                                                  this.resetState();
                                                               }

                                                               return;
                                                            }

                                                            this.resetState();
                                                            return;
                                                         }

                                                         String s = "Redstone not found";
                                                         this.sendInfoMessage(s);
                                                         this.setEnabled(false);
                                                         return;
                                                      }

                                                      this.resetState();
                                                      return;
                                                   }

                                                   this.sendInfoMessage("Piston not found");
                                                   this.setEnabled(false);
                                                   return;
                                                }

                                                this.resetState();
                                                return;
                                             }

                                             this.sendInfoMessage("Redstone not found");
                                             this.setEnabled(false);
                                             return;
                                          }

                                          this.mineBlock(this.pistonPos);
                                          return;
                                       }

                                       this.mineBlock(this.pistonPos);
                                       return;
                                    }

                                    this.checkMaterialAndPrepare(player2);
                                    return;
                                 }
                                 break;
                              }
                           }

                           this.resetState();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void placeCrystal() {
      if (this.pos != null) {
         int i = HotbarUtils.findLastHotbarItemSlot(Items.END_CRYSTAL);
         if (i == -1 && this.invSwap.getValue()) {
            i = HotbarUtils.findLastStorageItemSlot(Items.END_CRYSTAL);
         }

         if (i == -1 && this.autoToggle.getValue()) {
            this.sendInfoMessage("Crystal not found");
            this.setEnabled(false);
         } else {
            if (i != -1
               && PlayerUtils.eyeDistanceTo(this.pos) <= this.placeRange.getValue().floatValue()
               && mc.world.getBlockState(this.pos).getBlock().asItem().equals(Items.AIR)) {
               if (mc.world.getBlockState(this.pos).getBlock() == Blocks.FIRE) {
                  mc.interactionManager.attackBlock(this.pos, Direction.UP);
               }

               Direction direction = this.getClosestFace(this.pos.down());
               int i2 = mc.player.getInventory().selectedSlot;
               if (i < 9) {
                  InventoryUtils.selectHotbarSlot(i);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
               }

               PlacementUtils.interactBlock(this.pos.down(), direction, true, Hand.MAIN_HAND, SwingMode.All);
               if (i < 9) {
                  InventoryUtils.selectHotbarSlot(i2);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.isInWorld()) {
         if (this.savedSlot != -1 && this.savedSlot != mc.player.getInventory().selectedSlot) {
            InventoryUtils.selectHotbarSlot(this.savedSlot);
         }

         this.savedSlot = -1;
      }
   }

   public PistonCrystalPlan buildPlan(BlockPos pos, Direction direction) {
      List list = this.getPistonCandidates(pos, direction);
      PistonCrystalPlan pistonCrystalPlan = new PistonCrystalPlan(this);

      for (BlockPos pos2 : (Iterable<BlockPos>) (list)) {
         if ((mc.world.getBlockState(pos2).getBlock().asItem().equals(Items.AIR) || mc.world.getBlockState(pos2).getBlock().equals(Blocks.PISTON))
            && !mc.player.getBoundingBox().intersects(new Box(pos2))
            && PlayerUtils.eyeDistanceTo(pos2) <= this.pistonRange.getValue().floatValue()
            && mc.world.getBlockState(pos2.offset(direction.getOpposite())).getBlock().asItem().equals(Items.AIR)
            && mc.world.getBlockState(pos2.offset(direction.getOpposite())).isReplaceable()) {
            for (Direction direction2 : Direction.values()) {
               if (direction2 != direction.getOpposite()) {
                  if (PlacementUtils.hasPlaceDirection(pos2, true)) {
                     if ((
                           mc.world.getBlockState(pos2.offset(direction2)).getBlock().equals(Blocks.REDSTONE_BLOCK)
                              || mc.world.getBlockState(pos2.offset(direction2)).getBlock().asItem().equals(Items.AIR)
                        )
                        && (PlacementUtils.hasPlaceDirection(pos2.offset(direction2), true) || PlacementUtils.hasSupportSideIncluding(pos2.offset(direction2), true, direction2.getOpposite()))
                        && !mc.player.getBoundingBox().intersects(new Box(pos2.offset(direction2)))
                        && PlayerUtils.eyeDistanceTo(pos2.offset(direction2)) <= this.placeRange.getValue().floatValue()
                        && !pos.equals(pos2.offset(direction2))) {
                        pistonCrystalPlan.setValid(true).setAnchorPos(pos2).setPistonPos(pos2.offset(direction2)).setRedstonePos(pos).setFacing(direction);

                        for (Direction direction3 : Direction.values()) {
                           if (direction3 != direction.getOpposite()
                              && mc.world.getBlockState(pos2.offset(direction3)).getBlock().equals(Blocks.REDSTONE_BLOCK)
                              && PlacementUtils.hasPlaceDirection(pos2, true)) {
                              BlockPos pos3 = pos2.offset(direction3);
                              pistonCrystalPlan.setPistonPos(pos3);
                           }
                        }

                        return pistonCrystalPlan;
                     }
                  } else if ((
                        mc.world.getBlockState(pos2.offset(direction2)).getBlock().equals(Blocks.REDSTONE_BLOCK)
                           || mc.world.getBlockState(pos2.offset(direction2)).getBlock().asItem().equals(Items.AIR)
                     )
                     && PlacementUtils.hasPlaceDirection(pos2.offset(direction2), true)
                     && PlacementUtils.hasSupportSideIncluding(pos2, true, direction2)
                     && !mc.player.getBoundingBox().intersects(new Box(pos2.offset(direction2)))
                     && PlayerUtils.eyeDistanceTo(pos2.offset(direction2)) <= this.placeRange.getValue().floatValue()
                     && !pos.equals(pos2.offset(direction2))) {
                     pistonCrystalPlan.setValid(true).setAnchorPos(pos2).setPistonPos(pos2.offset(direction2)).setRedstonePos(pos).setFacing(direction);

                     for (Direction direction4 : Direction.values()) {
                        if (direction4 != direction.getOpposite()
                           && mc.world.getBlockState(pos2.offset(direction4)).getBlock().equals(Blocks.REDSTONE_BLOCK)
                           && PlacementUtils.hasPlaceDirection(pos2, true)) {
                           pistonCrystalPlan.setPistonPos(pos2.offset(direction4));
                        }
                     }

                     return pistonCrystalPlan;
                  }
               }
            }
         }
      }

      return pistonCrystalPlan;
   }

   public boolean isObsidianOrBedrock(BlockPos pos) {
      return mc.world.getBlockState(pos).getBlock().equals(Blocks.OBSIDIAN) || mc.world.getBlockState(pos).getBlock().equals(Blocks.BEDROCK);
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

   @Override
   public void onEnable() {
      this.resetState();
      this.redstonePos = null;
      this.lastPose = null;
      this.stageTicks = 0;
      this.set.clear();
      this.placeTicks = 0;
      this.stopwatch.reset();
      this.savedSlot = -1;
   }

   public void attackCrystal(EndCrystalEntity endCrystalEntity) {
      if (endCrystalEntity != null) {
         BlockPos blockPos = endCrystalEntity.getBlockPos();
         Box boundingBox = endCrystalEntity.getBoundingBox();
         if (!this.hitBoxFix.getValue()) {
            GGBoyClient.rotationPacketSender
               .sendRotation(
                  new Rotation((float)AngleUtils.getYawTo(endCrystalEntity.getBoundingBox().getCenter()), (float)AngleUtils.getPitchTo(endCrystalEntity.getBoundingBox().getCenter()))
                     .setPriority(10)
               );
         } else {
            if (this.direction != null) {
               switch (this.direction) {
                  case NORTH:
                     boundingBox = new Box(boundingBox.minX, boundingBox.minY, boundingBox.minZ, boundingBox.maxX, boundingBox.maxY, boundingBox.minZ + 1.0);
                     break;
                  case SOUTH:
                     boundingBox = new Box(boundingBox.minX, boundingBox.minY, boundingBox.maxZ - 1.0, boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ);
                     break;
                  case WEST:
                     boundingBox = new Box(boundingBox.minX, boundingBox.minY, boundingBox.minZ, boundingBox.minX + 1.0, boundingBox.maxY, boundingBox.maxZ);
                     break;
                  case EAST:
                     boundingBox = new Box(boundingBox.maxX - 1.0, boundingBox.minY, boundingBox.minZ, boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ);
               }
            }

            Box box = new Box(boundingBox.minX + 0.1, boundingBox.minY + 0.1, boundingBox.minZ + 0.1, boundingBox.maxX - 0.1, boundingBox.maxY - 0.1, boundingBox.maxZ - 0.1);
            Vec3d vec = PlacementUtils.clampToBox(mc.player.getEyePos(), box);
            GGBoyClient.rotationPacketSender
               .sendRotation(
                  new Rotation(
                        (float)AngleUtils.getYawTo(vec) + this.random.nextFloat(this.randomOffSet.getValue().floatValue()),
                        (float)AngleUtils.getPitchTo(vec) + this.random.nextFloat(this.randomOffSet.getValue().floatValue())
                     )
                     .setPriority(10)
               );
         }

         ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
         PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.attack(endCrystalEntity, mc.player.isSneaking());
         networkHandler.sendPacket(playerInteractEntityC2SPacket);
         PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
         this.stopwatch.reset();
         GGBoyClient.rotationPacketSender.syncRotation();
      }
   }

   public boolean isTargetHeadBlocked(PlayerEntity player) {
      BlockPos blockPos = player.getBlockPos();
      return player.getPose() != EntityPose.SWIMMING && !this.isObsidianOrBedrock(blockPos.up()) ? true : player.getPose() == EntityPose.SWIMMING && !this.isObsidianOrBedrock(blockPos);
   }

   public boolean checkMaterialAndPrepare(PlayerEntity player) {
      if (player != null && !player.isDead()) {
         if (this.invSwap.getValue() || InventoryUtils.findItemsInHandOrHotbar(Items.REDSTONE_BLOCK).isFound() && InventoryUtils.findItemsInHandOrHotbar(Items.PISTON).isFound()) {
            if (!this.invSwap.getValue() || InventoryUtils.findItems(Items.REDSTONE_BLOCK).isFound() && InventoryUtils.findItems(Items.PISTON).isFound()) {
               ArrayList list = new ArrayList();

               for (BlockPos pos : (Iterable<BlockPos>) (PlayerUtils.getOccupiedPositions(player))) {
                  if (!this.isObsidianOrBedrock(pos)) {
                     for (Direction direction : Direction.values()) {
                        if (!direction.equals(Direction.UP) && !direction.equals(Direction.DOWN)) {
                           if (player.getPose() != EntityPose.SWIMMING) {
                              BlockPos pos2 = pos.up().offset(direction);
                              PistonCrystalPlan pistonCrystalPlan = this.buildPlan(pos2, direction);
                              if (mc.world.getBlockState(pos2).getBlock() != Blocks.AIR
                                 || PlayerUtils.eyeDistanceTo(pos2) > this.placeRange.getValue().floatValue()
                                 || mc.world.getBlockState(pos2.down()).getBlock() != Blocks.OBSIDIAN
                                    && mc.world.getBlockState(pos2.down()).getBlock() != Blocks.BEDROCK
                                 || this.set.contains(pos2)) {
                                 pos2 = pos.up().up().offset(direction);
                                 if (mc.world.getBlockState(pos2).getBlock() == Blocks.AIR
                                    && !(PlayerUtils.eyeDistanceTo(pos2) > this.placeRange.getValue().floatValue())) {
                                    ClientWorld world = mc.world;
                                    BlockPos down = pos2.down();
                                    if ((
                                          world.getBlockState(down).getBlock() == Blocks.OBSIDIAN
                                             || mc.world.getBlockState(pos2.down()).getBlock() == Blocks.BEDROCK
                                       )
                                       && !this.set.contains(pos2)) {
                                       BlockPos pos3 = pos.up();
                                       if (!this.isObsidianOrBedrock(pos3)) {
                                          pistonCrystalPlan = this.buildPlan(pos2, direction);
                                          if (pistonCrystalPlan.isValid()) {
                                             ((List)list).add(pistonCrystalPlan);
                                          }
                                       }
                                    }
                                 }
                              } else if (pistonCrystalPlan.isValid()) {
                                 list.add(pistonCrystalPlan);
                              }
                           } else {
                              BlockPos pos4 = pos.up().offset(direction);
                              PistonCrystalPlan pistonCrystalPlan2 = this.buildPlan(pos4, direction);
                              if (mc.world.getBlockState(pos4).getBlock() == Blocks.AIR
                                 && !(PlayerUtils.eyeDistanceTo(pos4) > this.placeRange.getValue().floatValue())
                                 && (
                                    mc.world.getBlockState(pos4.down()).getBlock() == Blocks.OBSIDIAN
                                       || mc.world.getBlockState(pos4.down()).getBlock() == Blocks.BEDROCK
                                 )
                                 && !this.set.contains(pos4)) {
                                 if (pistonCrystalPlan2.isValid()) {
                                    list.add(pistonCrystalPlan2);
                                 }
                              } else if (!this.isObsidianOrBedrock(pos.up())) {
                                 pos4 = pos.up().up().offset(direction);
                                 if (mc.world.getBlockState(pos4).getBlock() == Blocks.AIR
                                    && !(PlayerUtils.eyeDistanceTo(pos4) > this.placeRange.getValue().floatValue())
                                    && (
                                       mc.world.getBlockState(pos4.down()).getBlock() == Blocks.OBSIDIAN
                                          || mc.world.getBlockState(pos4.down()).getBlock() == Blocks.BEDROCK
                                    )
                                    && !this.set.contains(pos4)) {
                                    pistonCrystalPlan2 = this.buildPlan(pos4, direction);
                                    if (pistonCrystalPlan2.isValid()) {
                                       list.add(pistonCrystalPlan2);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (((List)list).isEmpty()) {
                  return false;
               } else {
                  if (list.size() != 1 && this.searchBestPos.getValue()) {
                     PistonCrystalPlan pistonCrystalPlan3 = null;
                     Iterator iterator = list.iterator();
                     if (iterator.hasNext()) {
                        PistonCrystalPlan pistonCrystalPlan4 = (PistonCrystalPlan)iterator.next();

                        outerLoop3:
                        while (true) {
                           pistonCrystalPlan3 = pistonCrystalPlan4;
                           int i = this.getPlanStage(pistonCrystalPlan4);
                           if (i == 4) {
                              break;
                           }

                           while (true) {
                              if (!iterator.hasNext()) {
                                 break outerLoop3;
                              }

                              pistonCrystalPlan4 = (PistonCrystalPlan)iterator.next();
                              if (pistonCrystalPlan3 == null) {
                                 break;
                              }

                              if (this.getPlanStage(pistonCrystalPlan4) > i) {
                                 i = this.getPlanStage(pistonCrystalPlan4);
                                 pistonCrystalPlan3 = pistonCrystalPlan4;
                                 if (i == 4) {
                                    break outerLoop3;
                                 }
                              }
                           }
                        }
                     }

                     this.pistonPos = pistonCrystalPlan3.getPos();
                     this.pistonBasePos = pistonCrystalPlan3.getPistonPos();
                     this.pos = pistonCrystalPlan3.getRedstonePos();
                     this.direction = pistonCrystalPlan3.getDirection();
                  } else {
                     this.pistonPos = ((PistonCrystalPlan)list.get(0)).getPos();
                     this.pistonBasePos = ((PistonCrystalPlan)((List)list).get(0)).getPistonPos();
                     this.pos = ((PistonCrystalPlan)list.get(0)).getRedstonePos();
                     this.direction = ((PistonCrystalPlan)list.get(0)).getDirection();
                  }

                  return true;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void resetState() {
      this.pos = null;
      this.pistonBasePos = null;
      this.pistonPos = null;
      this.direction = null;
      this.set.clear();
   }

   public PistonCrystal() {
      super("PistonCrystal", "活塞水晶", ModuleCategory.COMBAT);
      String s = "活塞水晶";
      this.setDescription(s);
   }

   public int getPlanStage(PistonCrystalPlan pistonCrystalPlan) {
      if (mc.world.getBlockState(pistonCrystalPlan.getPistonPos()).getBlock() == Blocks.REDSTONE_BLOCK
         && mc.world.getBlockState(pistonCrystalPlan.getPos()).getBlock().asItem() == Items.AIR) {
         return 4;
      } else if (mc.world.getBlockState(pistonCrystalPlan.getPistonPos()).getBlock().asItem() == Items.AIR
         && mc.world.getBlockState(pistonCrystalPlan.getPos()).getBlock() == Blocks.PISTON) {
         return 3;
      } else {
         ClientWorld world = mc.world;
         BlockPos pistonPos = pistonCrystalPlan.getPistonPos();
         if (world.getBlockState(pistonPos).getBlock().asItem() == Items.AIR) {
            world = mc.world;
            BlockPos pos = pistonCrystalPlan.getPos();
            if (world.getBlockState(pos).getBlock().asItem() == Items.AIR) {
               return 2;
            }
         }

         return 1;
      }
   }

   public int findFastestToolSlot(BlockState state) {
      double d = -1.0;
      int i = -1;
      int i2 = 0;

      do {
         double d2 = mc.player.getInventory().getStack(i2).getMiningSpeedMultiplier(state);
         if (d2 > d) {
            d = d2;
            i = i2;
         }
      } while (++i2 < 9);

      Item item = mc.player.getInventory().getStack(i).getItem();
      return !(item instanceof PickaxeItem) && !(item instanceof AxeItem) && !(item instanceof ShovelItem) && !(item instanceof SwordItem) ? -1 : i;
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue()) {
         if (!((GrimCrystalAura)GGBoyClient.moduleManager.getModule(GrimCrystalAura.class)).isEnabled()
            || ((GrimCrystalAura)GGBoyClient.moduleManager.getModule(GrimCrystalAura.class)).pendingCrystalPlacement == null) {
            if (this.anchorTargetPos != null) {
               double d = this.anchorTargetPos.getX();
               double d2 = this.anchorTargetPos.getY();
               double d3 = this.anchorTargetPos.getZ();
               double d4 = this.anchorTargetPos.getX() + 1;
               double d5 = this.anchorTargetPos.getY() + 1;
               double d6 = this.anchorTargetPos.getZ() + 1;
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.pistonlineColor.getColor());
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.pistonSideColor.getColor());
            }

            if (this.crystalPos != null) {
               double d7 = this.crystalPos.getX();
               double d8 = this.crystalPos.getY();
               double d9 = this.crystalPos.getZ();
               double d10 = this.crystalPos.getX() + 1;
               double d11 = this.crystalPos.getY() + 1;
               double d12 = this.crystalPos.getZ() + 1;
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.redStoneLineColor.getColor());
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.redStoneSideColor.getColor());
            }

            if (this.stopwatch2.hasPassed(1000L)) {
               this.anchorTargetPos = null;
               this.crystalPos = null;
            }
         }
      }
   }

   public void mineBlock(BlockPos pos) {
      if (this.autoMine.getValue()) {
         int i = this.findFastestToolSlot(mc.world.getBlockState(pos));
         int i2 = mc.player.getInventory().selectedSlot;
         if (i == -1 && this.autoToggle.getValue()) {
            this.sendInfoMessage("cannot mine piston or redstone!!! due   to no pickaxe");
            this.setEnabled(false);
         } else {
            if (i != -1 && i != i2) {
               if (mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING || this.swapMode.getValue().equals(SupplyMode.SILENT.name())) {
                  this.savedSlot = i2;
               }

               InventoryUtils.selectHotbarSlot(i);
            }

            if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()) {
               ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).abortPrimaryTask();
            }

            if (this.grimV3.getValue()) {
               mc.player.swingHand(Hand.MAIN_HAND);
               mc.getNetworkHandler()
                  .sendPacket(
                     new Full(
                        mc.player.getX(),
                        mc.player.getY() + 1.0E-9,
                        mc.player.getZ(),
                        mc.player.getYaw(),
                        mc.player.getPitch(),
                        true,
                        true
                     )
                  );
               mc.player.setOnGround(true);
               if (this.pos2 == null) {
                  this.pos2 = pos;
                  sendSequencedPacket(arg -> new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, pos, PlayerUtils.getClosestFacing(pos), arg));
                  sendSequencedPacket(arg -> new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos, PlayerUtils.getClosestFacing(pos), arg));
               } else if (!this.pos2.equals(pos)) {
                  sendSequencedPacket(arg -> new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.pos2, PlayerUtils.getClosestFacing(this.pos2), arg));
                  sendSequencedPacket(arg -> new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos, PlayerUtils.getClosestFacing(pos), arg));
                  this.pos2 = null;
               } else {
                  this.pos2 = null;
                  sendSequencedPacket(arg -> new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, PlayerUtils.getClosestFacing(pos), arg));
               }

               this.stopwatch.reset();
            } else {
               mc.player.swingHand(Hand.MAIN_HAND);
               mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.UP));
               mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos, Direction.UP));
               mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.UP));
            }
         }
      }
   }
}
