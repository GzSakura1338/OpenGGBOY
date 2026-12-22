package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.managers.KitManager;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.ShulkerSupplyMode;
import me.ggboy.modules.modes.SupplyMode;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.ArmorSlot;
import me.ggboy.utils.player.ContainerSlotUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.SlotResult;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import me.ggboy.utils.world.RaycastUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BundleItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class ShulkerSupply extends Module {
   public NumberSetting delay = new NumberSetting("delay", "延迟", 50, 0, 500);
   public NumberSetting clickTimes = new NumberSetting("clickTimes", "每次交换次数", 1, 1, 36);
   public NumberSetting openWait = new NumberSetting("OpenWait", "开盒等待", 1, 0, 20);
   public BooleanSetting place = new BooleanSetting("place", "自动放置", true);
   public NumberSetting range = new NumberSetting("range", "放置距离", new BooleanVisibility(this.place, true), 1.0F, 1.0F, 8.0F);
   public BooleanSetting frustumVisible = new BooleanSetting("frustumVisible", "优先放置在视野范围内", new BooleanVisibility(this.place, true), true);
   public BooleanSetting sort = new BooleanSetting("sort", "优先在近距离放置", new BooleanVisibility(this.place, true), true);
   public BooleanSetting crossTargetFirst = new BooleanSetting("crossTargetFirst", "优先在指针处放置", new BooleanVisibility(this.place, true), true);
   public BooleanSetting stayAEmptySlot = new BooleanSetting("StayAEmptySlot", "当背包中只有一个空格时不进行补给", new BooleanVisibility(this.place, true), true);
   public BooleanSetting autoMine = new BooleanSetting("AutoMine", "自动挖掘放下的潜影盒", true);
   public ModeSetting mineSwap = new ModeSetting(
      "MineSwap",
      "挖掘切稿",
      new BooleanVisibility(this.autoMine, true),
      ShulkerSupplyMode.NORMAL.name(),
      (String[])Arrays.stream(SupplyMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public BooleanSetting grimV3 = new BooleanSetting("GrimV3", "自动挖掘放下的潜影盒", new BooleanVisibility(this.autoMine, true), false);
   public NumberSetting mineWait = new NumberSetting("MineWait", "", new BooleanVisibility(this.grimV3, true), 0, 0, 20);
   public BooleanSetting resetMine = new BooleanSetting("ResetMine", "重置挖掘", new BooleanVisibility(this.grimV3, true), false);
   public NumberSetting stopTimes = new NumberSetting("StopTimes", "重置挖掘延迟", new BooleanVisibility(this.resetMine, true), 1, 1, 20);
   public NumberSetting rMDelay = new NumberSetting("RMDelay", "重置挖掘延迟", new BooleanVisibility(this.resetMine, true), 0, 0, 20);
   public BooleanSetting hotBarSort = new BooleanSetting("HotBarSort", "快捷栏整理,用来确保你的快捷栏有黑曜石，水晶，和稿子", true);
   public BooleanSetting pauseUse = new BooleanSetting("PauseUse", "停止进食", false);
   public GroupSetting invSort = new GroupSetting("InvSort", "背包整理");
   public BooleanSetting startInvSort = new BooleanSetting("StartInvSort", "补给前进行背包整理", new GroupExpandedVisibility(this.invSort), true);
   public BooleanSetting endInvSort = new BooleanSetting("EndInvSort", "补给后进行背包整理", new GroupExpandedVisibility(this.invSort), true);
   public BooleanSetting mergeInc = new BooleanSetting("MergeInc", "背包合并", new GroupExpandedVisibility(this.invSort), true);
   public BooleanSetting putBack = new BooleanSetting("PutBack", "补给结束进行非kit放回", true);
   public BooleanSetting putBackMore = new BooleanSetting("PutBackMore", "超出kit部分放回", new BooleanVisibility(this.putBack, true), true);
   public BooleanSetting hotBar = new BooleanSetting("HotBar", "超出kit部分放回,算上快捷栏", new BooleanVisibility(this.putBackMore, true), false);
   public BooleanSetting armor = new BooleanSetting("Armor", "盔甲补给", false);
   public BooleanSetting autoTooggle = new BooleanSetting("AutoTooggle", "如果没找到合适的位置放置潜影盒就自动关闭。", false);
   public Stopwatch stopwatch = new Stopwatch();
   public int supplyCount = 0;
   public int transferIndex = 0;
   public BlockPos pos = null;
   public boolean boxPlaced = false;
   public boolean boxOpened = false;
   public ArrayList list = new ArrayList();
   public ArrayList<Integer> list2 = new ArrayList<>();
   public boolean mineStarted = false;
   public boolean grimV3WaitActive = false;
   public int savedSlot = -1;
   public int stopTicks = 0;
   public int mineWaitTicks = 0;
   public boolean sortStarted = false;
   public Stopwatch stopwatch2 = null;
   public Stopwatch stopwatch3 = new Stopwatch();

   public void deduplicateAndCollect() {
      HashMap map = new HashMap();
      int i = 0;
      if (mc.player.getInventory().getStack(i).getItem() != Items.AIR) {
         label78:
         if (map.containsKey(mc.player.getInventory().getStack(i).getItem())) {
            SlotResult slotResult = InventoryUtils.findItemsInHandOrHotbar(Items.OBSIDIAN);
            if (!slotResult.isFound()) {
               SlotResult slotResult2 = InventoryUtils.findInMainInventory(Items.OBSIDIAN);
               if (slotResult2.isFound()) {
                  InventoryUtils.swapSlotWithHotbar(slotResult2.slot(), i);
                  break label78;
               }
            }

            slotResult = InventoryUtils.findItemsInHandOrHotbar(Items.END_CRYSTAL);
            if (!slotResult.isFound()) {
               SlotResult slotResult3 = InventoryUtils.findInMainInventory(Items.END_CRYSTAL);
               if (slotResult3.isFound()) {
                  InventoryUtils.swapSlotWithHotbar(slotResult3.slot(), i);
                  break label78;
               }
            }

            slotResult = InventoryUtils.findItemsInHandOrHotbar(Items.DIAMOND_PICKAXE);
            if (!slotResult.isFound()) {
               SlotResult slotResult4 = InventoryUtils.findInMainInventory(Items.DIAMOND_PICKAXE);
               if (slotResult4.isFound()) {
                  InventoryUtils.swapSlotWithHotbar(slotResult4.slot(), i);
               }
            }
         } else {
            map.put(mc.player.getInventory().getStack(i).getItem(), i);
         }
      }

      i++;

      do {
         if (mc.player.getInventory().getStack(i).getItem() != Items.AIR) {
            if (map.containsKey(mc.player.getInventory().getStack(i).getItem())) {
               SlotResult slotResult5 = InventoryUtils.findItemsInHandOrHotbar(Items.OBSIDIAN);
               if (!slotResult5.isFound()) {
                  SlotResult slotResult6 = InventoryUtils.findInMainInventory(Items.OBSIDIAN);
                  if (slotResult6.isFound()) {
                     InventoryUtils.swapSlotWithHotbar(slotResult6.slot(), i);
                     continue;
                  }
               }

               slotResult5 = InventoryUtils.findItemsInHandOrHotbar(Items.END_CRYSTAL);
               if (!slotResult5.isFound()) {
                  SlotResult slotResult7 = InventoryUtils.findInMainInventory(Items.END_CRYSTAL);
                  if (slotResult7.isFound()) {
                     InventoryUtils.swapSlotWithHotbar(slotResult7.slot(), i);
                     continue;
                  }
               }

               slotResult5 = InventoryUtils.findItemsInHandOrHotbar(Items.DIAMOND_PICKAXE);
               if (!slotResult5.isFound()) {
                  SlotResult slotResult8 = InventoryUtils.findInMainInventory(Items.DIAMOND_PICKAXE);
                  if (slotResult8.isFound()) {
                     InventoryUtils.swapSlotWithHotbar(slotResult8.slot(), i);
                  }
               }
            } else {
               map.put(mc.player.getInventory().getStack(i).getItem(), i);
            }
         }
      } while (++i < 9);

      SlotResult slotResult9 = InventoryUtils.findItemsInHandOrHotbar(Items.OBSIDIAN);
      if (!slotResult9.isFound()) {
         SlotResult slotResult10 = InventoryUtils.findInMainInventory(Items.OBSIDIAN);
         SlotResult slotResult11 = InventoryUtils.findItemsInHandOrHotbar(Items.AIR);
         if (slotResult10.isFound() && slotResult11.isFound()) {
            InventoryUtils.swapSlotWithHotbar(slotResult10.slot(), slotResult11.slot());
         }
      }

      SlotResult slotResult12 = InventoryUtils.findItemsInHandOrHotbar(Items.END_CRYSTAL);
      if (!slotResult12.isFound()) {
         SlotResult slotResult13 = InventoryUtils.findInMainInventory(Items.END_CRYSTAL);
         SlotResult slotResult14 = InventoryUtils.findItemsInHandOrHotbar(Items.AIR);
         if (slotResult13.isFound() && slotResult14.isFound()) {
            InventoryUtils.swapSlotWithHotbar(slotResult13.slot(), slotResult14.slot());
         }
      }
   }

   public String getPotionSlotName(ItemStack stack) {
      Item item = stack.getItem();
      String string = item.getName().getString();
      if (item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION) {
         List list = InventoryUtils.getPotionEffects(stack);
         if (list.size() > 0) {
            Iterator iterator = list.iterator();

            while (iterator.hasNext()) {
               StatusEffectInstance statusEffectInstance = (StatusEffectInstance)iterator.next();
               string = string + "-" + statusEffectInstance.getEffectType().value().getName().getString() + "-" + (statusEffectInstance.getAmplifier() + 1);
            }
         }
      }

      return string;
   }

   public Direction getClosestFace(BlockPos pos) {
      Direction direction = null;
      Vec3d eyePos = mc.player.getEyePos();
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (i2 < i) {
         Direction direction2 = values[i2];
         Vec3d toCenterPos = pos.offset(direction2).toCenterPos();
         double d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);

         outerLoop:
         while (true) {
            Double doubleValue = d;
            direction = direction2;

            while (++i2 < i) {
               direction2 = values[i2];
               toCenterPos = pos.offset(direction2).toCenterPos();
               d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);
               if (doubleValue == null) {
                  continue outerLoop;
               }

               if (d < doubleValue) {
                  doubleValue = d;
                  direction = direction2;
               }
            }

            return direction;
         }
      } else {
         return direction;
      }
   }

   public void findShulkerBoxSlot() {
      label303: {
         int i = 0;
         ItemStack stack = mc.player.getInventory().getStack(0);
         int i2;
         if (stack.getItem() instanceof BlockItem arg && arg.getBlock() instanceof ShulkerBoxBlock) {
            ArrayList list = new ArrayList();
            ArrayList list2 = new ArrayList();

            for (BlockPos pos : (Iterable<BlockPos>) (MiningUtils.getBlocksInRange(this.range.getValue().floatValue()))) {
               if (PlacementUtils.hasPlaceDirection(pos, true)
                  && MiningUtils.canPlaceObsidian(pos)
                  && this.isAdjacentAir(pos)
                  && mc.world.getBlockState(pos).isReplaceable()
                  && PlacementUtils.findSolidSupportSide(pos, true) != null) {
                  list.add(pos);
                  if (isBoxVisible(new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1))) {
                     list2.add(pos);
                  }
               }
            }

            if (list.size() == 0) {
               return;
            }

            if (((List)list2).size() != 0 && this.frustumVisible.getValue()) {
               if (this.sort.getValue()) {
                  this.pos = (BlockPos)((List)list2.stream()
                        .sorted(Comparator.comparing(arg2 -> mc.player.getEyePos().distanceTo(((BlockPos) arg2).toCenterPos())))
                        .collect(Collectors.toList()))
                     .get(0);
               } else {
                  this.pos = (BlockPos)((List)list2).get(0);
               }
            } else if (this.sort.getValue()) {
               this.pos = (BlockPos)((List)((List)list)
                     .stream()
                     .sorted(Comparator.comparing(arg2 -> mc.player.getEyePos().distanceTo(((BlockPos) arg2).toCenterPos())))
                     .collect(Collectors.toList()))
                  .get(0);
            } else {
               this.pos = (BlockPos)((List)list).get(0);
            }

            if (mc.crosshairTarget instanceof BlockHitResult arg3 && this.crossTargetFirst.getValue()) {
               for (Direction direction : Direction.values()) {
                  if (list.contains(arg3.getBlockPos().offset(direction))
                     && RaycastUtils.canSeeBlock(mc.player, arg3.getBlockPos().offset(direction), this.range.getValue().floatValue())) {
                     this.pos = arg3.getBlockPos().offset(direction);
                     break;
                  }
               }
            }

            i2 = mc.player.getInventory().selectedSlot;
            InventoryUtils.selectHotbarSlot(0);

            for (Direction direction2 : Direction.values()) {
               if (mc.world.getBlockState(this.pos.offset(direction2)).getBlock().asItem() == Items.AIR
                  && mc.world.getBlockState(this.pos.offset(direction2)).isReplaceable()) {
                  PlacementUtils.canPlaceOnSolid(this.pos, true, true);
                  break;
               }
            }
         } else {
            stack = mc.player.getInventory().getStack(++i);
            if (stack.getItem() instanceof BlockItem arg4 && arg4.getBlock() instanceof ShulkerBoxBlock) {
               ArrayList list3 = new ArrayList();
               ArrayList list4 = new ArrayList();

               for (BlockPos pos2 : (Iterable<BlockPos>) (MiningUtils.getBlocksInRange(this.range.getValue().floatValue()))) {
                  if (PlacementUtils.hasPlaceDirection(pos2, true)
                     && MiningUtils.canPlaceObsidian(pos2)
                     && this.isAdjacentAir(pos2)
                     && mc.world.getBlockState(pos2).isReplaceable()
                     && PlacementUtils.findSolidSupportSide(pos2, true) != null) {
                     list3.add(pos2);
                     if (isBoxVisible(new Box(pos2.getX(), pos2.getY(), pos2.getZ(), pos2.getX() + 1, pos2.getY() + 1, pos2.getZ() + 1))) {
                        list4.add(pos2);
                     }
                  }
               }

               if (list3.size() == 0) {
                  return;
               }

               if (((List)list4).size() != 0 && this.frustumVisible.getValue()) {
                  if (this.sort.getValue()) {
                     this.pos = (BlockPos)((List)list4.stream()
                           .sorted(Comparator.comparing(arg2 -> mc.player.getEyePos().distanceTo(((BlockPos) arg2).toCenterPos())))
                           .collect(Collectors.toList()))
                        .get(0);
                  } else {
                     this.pos = (BlockPos)((List)list4).get(0);
                  }
               } else if (this.sort.getValue()) {
                  this.pos = (BlockPos)((List)((List)list3)
                        .stream()
                        .sorted(Comparator.comparing(arg2 -> mc.player.getEyePos().distanceTo(((BlockPos) arg2).toCenterPos())))
                        .collect(Collectors.toList()))
                     .get(0);
               } else {
                  this.pos = (BlockPos)((List)list3).get(0);
               }

               if (mc.crosshairTarget instanceof BlockHitResult arg5 && this.crossTargetFirst.getValue()) {
                  for (Direction direction3 : Direction.values()) {
                     if (list3.contains(arg5.getBlockPos().offset(direction3))
                        && RaycastUtils.canSeeBlock(mc.player, arg5.getBlockPos().offset(direction3), this.range.getValue().floatValue())) {
                        this.pos = arg5.getBlockPos().offset(direction3);
                        break;
                     }
                  }
               }

               i2 = mc.player.getInventory().selectedSlot;
               InventoryUtils.selectHotbarSlot(i);

               for (Direction direction4 : Direction.values()) {
                  if (mc.world.getBlockState(this.pos.offset(direction4)).getBlock().asItem() == Items.AIR
                     && mc.world.getBlockState(this.pos.offset(direction4)).isReplaceable()) {
                     PlacementUtils.canPlaceOnSolid(this.pos, true, true);
                     break;
                  }
               }
            } else {
               do {
                  if (++i >= 36) {
                     return;
                  }

                  stack = mc.player.getInventory().getStack(i);
               } while (!(stack.getItem() instanceof BlockItem arg6 && arg6.getBlock() instanceof ShulkerBoxBlock));

               if (i == -1) {
                  return;
               }

               ArrayList list5 = new ArrayList();
               ArrayList list6 = new ArrayList();

               for (BlockPos pos3 : (Iterable<BlockPos>) (MiningUtils.getBlocksInRange(this.range.getValue().floatValue()))) {
                  if (PlacementUtils.hasPlaceDirection(pos3, true)
                     && MiningUtils.canPlaceObsidian(pos3)
                     && this.isAdjacentAir(pos3)
                     && mc.world.getBlockState(pos3).isReplaceable()
                     && PlacementUtils.findSolidSupportSide(pos3, true) != null) {
                     list5.add(pos3);
                     if (isBoxVisible(new Box(pos3.getX(), pos3.getY(), pos3.getZ(), pos3.getX() + 1, pos3.getY() + 1, pos3.getZ() + 1))) {
                        list6.add(pos3);
                     }
                  }
               }

               if (list5.size() == 0) {
                  return;
               }

               if (((List)list6).size() != 0 && this.frustumVisible.getValue()) {
                  if (this.sort.getValue()) {
                     this.pos = (BlockPos)((List)list6.stream()
                           .sorted(Comparator.comparing(arg2 -> mc.player.getEyePos().distanceTo(((BlockPos) arg2).toCenterPos())))
                           .collect(Collectors.toList()))
                        .get(0);
                  } else {
                     this.pos = (BlockPos)((List)list6).get(0);
                  }
               } else if (this.sort.getValue()) {
                  this.pos = (BlockPos)((List)((List)list5)
                        .stream()
                        .sorted(Comparator.comparing(arg2 -> mc.player.getEyePos().distanceTo(((BlockPos) arg2).toCenterPos())))
                        .collect(Collectors.toList()))
                     .get(0);
               } else {
                  this.pos = (BlockPos)((List)list5).get(0);
               }

               if (mc.crosshairTarget instanceof BlockHitResult arg7 && this.crossTargetFirst.getValue()) {
                  for (Direction direction5 : Direction.values()) {
                     if (list5.contains(arg7.getBlockPos().offset(direction5))
                        && RaycastUtils.canSeeBlock(mc.player, arg7.getBlockPos().offset(direction5), this.range.getValue().floatValue())) {
                        this.pos = arg7.getBlockPos().offset(direction5);
                        break;
                     }
                  }
               }

               i2 = mc.player.getInventory().selectedSlot;
               if (i < 9) {
                  InventoryUtils.selectHotbarSlot(i);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
               }

               for (Direction direction6 : Direction.values()) {
                  if (mc.world.getBlockState(this.pos.offset(direction6)).getBlock().asItem() == Items.AIR
                     && mc.world.getBlockState(this.pos.offset(direction6)).isReplaceable()) {
                     PlacementUtils.canPlaceOnSolid(this.pos, true, true);
                     break;
                  }
               }

               if (i >= 9) {
                  InventoryUtils.swapWithSelectedSlot(i);
                  break label303;
               }
            }
         }

         InventoryUtils.selectHotbarSlot(i2);
      }

      mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
      PlacementUtils.interactBlock(this.pos, this.getClosestFace(this.pos), true, Hand.MAIN_HAND, SwingMode.All);
   }

   public boolean hasEmptySlot() {
      if (!this.stayAEmptySlot.getValue()) {
         return true;
      } else {
         int i = 0;
         int i2 = 0;

         do {
            if (mc.player.getInventory().getStack(i2).isEmpty()) {
               i++;
            }
         } while (++i2 < 36);

         return i > 1;
      }
   }

   public ShulkerSupply() {
      super("ShulkerSupply", "潜影盒补给", ModuleCategory.COMBAT);
      this.setDescription("潜影盒补给");
   }

   @Override
   public void onEnable() {
      if (KitManager.map.isEmpty()) {
         this.sendInfoMessage("请先用kit load指令加载一个kit");
      } else if (this.isInWorld()) {
         if (this.pauseUse.getValue()) {
            mc.options.useKey.setPressed(false);
            mc.player.consumeItem();
         }

         if (this.startInvSort.getValue()) {
            this.mergeInventoryStacks();
         }

         this.mineStarted = false;
         this.grimV3WaitActive = false;
         this.stopwatch2 = null;
         this.stopTicks = 0;
         mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.PRESS_SHIFT_KEY));
         mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
         if (this.hotBarSort.getValue() && mc.currentScreen == null) {
            HashSet set = new HashSet();
            int i = 0;
            if (mc.player.getInventory().getStack(i).getItem() != Items.AIR
               && mc.player.getInventory().getStack(i).getCount() < mc.player.getInventory().getStack(i).getMaxCount()) {
               set.add(mc.player.getInventory().getStack(i).getItem());
            }

            i++;

            do {
               if (mc.player.getInventory().getStack(i).getItem() != Items.AIR
                  && mc.player.getInventory().getStack(i).getCount() < mc.player.getInventory().getStack(i).getMaxCount()) {
                  set.add(mc.player.getInventory().getStack(i).getItem());
               }
            } while (++i < 9);

            label139: {
               int i2;
               label158: {
                  i = 35;
                  if (mc.player.getInventory().getStack(i).getItem() != Items.AIR) {
                     Item item = mc.player.getInventory().getStack(i).getItem();
                     if (((Set)set).contains(item)) {
                        i2 = 0;
                        if (mc.player.getInventory().getStack(i2).getItem() == mc.player.getInventory().getStack(i).getItem()
                           && mc.player.getInventory().getStack(i2).getCount() < mc.player.getInventory().getStack(i2).getMaxCount()) {
                           mc.interactionManager
                              .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                           mc.interactionManager
                              .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                           ClientPlayerInteractionManager interactionManager = mc.interactionManager;
                           int i3 = mc.player.currentScreenHandler.syncId;
                           int i4 = ContainerSlotUtils.getContainerSlot(i);
                           ClientPlayerEntity player = mc.player;
                           SlotActionType PICKUP = SlotActionType.PICKUP;
                           int i5 = i4;
                           int i6 = i3;
                           interactionManager.clickSlot(i6, i5, 0, PICKUP, player);
                        }

                        i2++;
                        break label158;
                     }
                  }

                  if (--i <= 8) {
                     break label139;
                  }

                  while (mc.player.getInventory().getStack(i).getItem() == Items.AIR) {
                     if (--i <= 8) {
                        break label139;
                     }
                  }

                  while (true) {
                     Item item2 = mc.player.getInventory().getStack(i).getItem();
                     if (((Set)set).contains(item2)) {
                        i2 = 0;
                        break;
                     }

                     do {
                        if (--i <= 8) {
                           break label139;
                        }
                     } while (mc.player.getInventory().getStack(i).getItem() == Items.AIR);
                  }
               }

               outerLoop2:
               while (true) {
                  if (mc.player.getInventory().getStack(i2).getItem() == mc.player.getInventory().getStack(i).getItem()
                     && mc.player.getInventory().getStack(i2).getCount() < mc.player.getInventory().getStack(i2).getMaxCount()) {
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                     ClientPlayerInteractionManager interactionManager2 = mc.interactionManager;
                     int i7 = mc.player.currentScreenHandler.syncId;
                     int i8 = ContainerSlotUtils.getContainerSlot(i);
                     ClientPlayerEntity player2 = mc.player;
                     SlotActionType PICKUP2 = SlotActionType.PICKUP;
                     int i9 = i8;
                     int i10 = i7;
                     interactionManager2.clickSlot(i10, i9, 0, PICKUP2, player2);
                  }

                  if (++i2 >= 9) {
                     while (true) {
                        if (--i <= 8) {
                           break outerLoop2;
                        }

                        if (mc.player.getInventory().getStack(i).getItem() != Items.AIR) {
                           Item item3 = mc.player.getInventory().getStack(i).getItem();
                           if (((Set)set).contains(item3)) {
                              i2 = 0;
                              break;
                           }
                        }
                     }
                  }
               }
            }

            this.deduplicateAndCollect();
         }

         this.pos = null;
         this.boxPlaced = false;
         if (this.place.getValue() && this.isInWorld()) {
            this.findShulkerBoxSlot();
         }

         this.boxOpened = false;
         this.list.clear();
         if (this.isInWorld() && this.armor.getValue()) {
            if (mc.player.getInventory().getArmorStack(0).isEmpty()) {
               this.boxOpened = true;
               this.list.add(0);
            }

            if (mc.player.getInventory().getArmorStack(1).isEmpty()) {
               this.boxOpened = true;
               ArrayList list = this.list;
               Integer integer = 1;
               list.add(integer);
            }

            if (mc.player.getInventory().getArmorStack(2).isEmpty()
               || mc.player.getInventory().getArmorStack(2).getItem().equals(Items.ELYTRA) && !this.findBestArmorSlot()) {
               this.boxOpened = true;
               this.list.add(2);
            }

            if (mc.player.getInventory().getArmorStack(3).isEmpty()) {
               this.boxOpened = true;
               this.list.add(3);
            }

            this.list2 = new ArrayList(this.list);
         }

         this.supplyCount = 0;
         this.transferIndex = 0;
         this.sortStarted = false;
         return;
      }

      this.setEnabled(false);
   }

   public void mergeInventoryStacks() {
      int i = 9;
      ItemStack stack = mc.player.getInventory().getStack(i);
      if (!stack.isEmpty()) {
         int i2 = 10;
         ItemStack stack2 = mc.player.getInventory().getStack(i2);
         if (stack2.getItem().equals(stack.getItem())
            && this.mergeInc.getValue()
            && stack.getCount() < stack.getMaxCount()
            && stack.getCount() + stack2.getCount() <= stack.getMaxCount()) {
            mc.interactionManager
               .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager
               .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
         }

         while (++i2 < 36) {
            stack2 = mc.player.getInventory().getStack(i2);
            if (stack2.getItem().equals(stack.getItem())) {
               if (i2 == 10) {
                  if (this.mergeInc.getValue() && stack.getCount() < stack.getMaxCount() && stack.getCount() + stack2.getCount() <= stack.getMaxCount()) {
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                  }
               } else {
                  ClientPlayerInteractionManager clientPlayerInteractionManager;
                  int i3;
                  int i4;
                  label115: {
                     byte b;
                     SlotActionType slotActionType;
                     ClientPlayerEntity player;
                     if (this.mergeInc.getValue() && stack.getCount() < stack.getMaxCount()) {
                        if (stack.getCount() + stack2.getCount() <= stack.getMaxCount()) {
                           mc.interactionManager
                              .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                           clientPlayerInteractionManager = mc.interactionManager;
                           i3 = mc.player.currentScreenHandler.syncId;
                           i4 = i;
                           break label115;
                        }

                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                        clientPlayerInteractionManager = mc.interactionManager;
                        i3 = mc.player.currentScreenHandler.syncId;
                        i4 = ContainerSlotUtils.getContainerSlot(10);
                        b = 0;
                        slotActionType = SlotActionType.PICKUP;
                        player = mc.player;
                     } else {
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                        clientPlayerInteractionManager = mc.interactionManager;
                        i3 = mc.player.currentScreenHandler.syncId;
                        i4 = ContainerSlotUtils.getContainerSlot(10);
                        ClientPlayerEntity player2 = mc.player;
                        SlotActionType PICKUP = SlotActionType.PICKUP;
                        int i5 = i4;
                        int i6 = i3;
                        i3 = i6;
                        i4 = i5;
                        b = 0;
                        slotActionType = PICKUP;
                        player = player2;
                     }

                     clientPlayerInteractionManager.clickSlot(i3, i4, b, slotActionType, player);
                     clientPlayerInteractionManager = mc.interactionManager;
                     i3 = mc.player.currentScreenHandler.syncId;
                     i4 = i2;
                  }

                  clientPlayerInteractionManager.clickSlot(i3, ContainerSlotUtils.getContainerSlot(i4), 0, SlotActionType.PICKUP, mc.player);
               }
            }
         }
      }

      i++;

      do {
         stack = mc.player.getInventory().getStack(i);
         if (!stack.isEmpty()) {
            for (int i7 = i + 1; i7 < 36; i7++) {
               ItemStack stack3 = mc.player.getInventory().getStack(i7);
               if (stack3.getItem().equals(stack.getItem())) {
                  if (i7 == i + 1) {
                     if (this.mergeInc.getValue() && stack.getCount() < stack.getMaxCount() && stack.getCount() + stack3.getCount() <= stack.getMaxCount()) {
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i7), 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                     }
                  } else {
                     ClientPlayerInteractionManager clientPlayerInteractionManager2;
                     int i8;
                     int i9;
                     label116: {
                        byte b2;
                        SlotActionType slotActionType2;
                        ClientPlayerEntity player3;
                        if (this.mergeInc.getValue() && stack.getCount() < stack.getMaxCount()) {
                           if (stack.getCount() + stack3.getCount() <= stack.getMaxCount()) {
                              mc.interactionManager
                                 .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i7), 0, SlotActionType.PICKUP, mc.player);
                              clientPlayerInteractionManager2 = mc.interactionManager;
                              i8 = mc.player.currentScreenHandler.syncId;
                              i9 = i;
                              break label116;
                           }

                           mc.interactionManager
                              .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i7), 0, SlotActionType.PICKUP, mc.player);
                           mc.interactionManager
                              .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                           clientPlayerInteractionManager2 = mc.interactionManager;
                           i8 = mc.player.currentScreenHandler.syncId;
                           i9 = ContainerSlotUtils.getContainerSlot(i + 1);
                           b2 = 0;
                           slotActionType2 = SlotActionType.PICKUP;
                           player3 = mc.player;
                        } else {
                           mc.interactionManager
                              .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i7), 0, SlotActionType.PICKUP, mc.player);
                           clientPlayerInteractionManager2 = mc.interactionManager;
                           i8 = mc.player.currentScreenHandler.syncId;
                           i9 = ContainerSlotUtils.getContainerSlot(i + 1);
                           ClientPlayerEntity player4 = mc.player;
                           SlotActionType PICKUP2 = SlotActionType.PICKUP;
                           int i10 = i9;
                           int i11 = i8;
                           i8 = i11;
                           i9 = i10;
                           b2 = 0;
                           slotActionType2 = PICKUP2;
                           player3 = player4;
                        }

                        clientPlayerInteractionManager2.clickSlot(i8, i9, b2, slotActionType2, player3);
                        clientPlayerInteractionManager2 = mc.interactionManager;
                        i8 = mc.player.currentScreenHandler.syncId;
                        i9 = i7;
                     }

                     clientPlayerInteractionManager2.clickSlot(i8, ContainerSlotUtils.getContainerSlot(i9), 0, SlotActionType.PICKUP, mc.player);
                  }
               }
            }
         }
      } while (++i < 36);
   }

   private boolean isAdjacentAir(Object obj) {
      for (Direction direction : Direction.values()) {
         if (mc.world.getBlockState(((BlockPos)obj).offset(direction)).getBlock().asItem() == Items.AIR) {
            return true;
         }
      }

      return false;
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.stopwatch.hasPassed(this.delay.getValue().intValue()) && this.isInWorld() && !KitManager.map.isEmpty()) {
         if (this.savedSlot != -1 && this.savedSlot != mc.player.getInventory().selectedSlot) {
            InventoryUtils.selectHotbarSlot(this.savedSlot);
         }

         this.savedSlot = -1;
         this.stopwatch.reset();
         if (this.pos == null) {
            if (this.autoTooggle.getValue()) {
               this.sendInfoMessage("§e§l未找到合适的位置放置潜影盒子！");
               this.setEnabled(false);
               return;
            }

            this.findShulkerBoxSlot();
         }

         label671: {
            if (mc.currentScreen instanceof ShulkerBoxScreen shulkerBoxScreen) {
               if (!this.sortStarted) {
                  this.sortStarted = true;
                  this.stopwatch3.reset();
               }

               if (this.sortStarted && !this.stopwatch3.hasPassed(this.openWait.getValue().intValue() * 50L)) {
                  return;
               }

               int i = mc.player.currentScreenHandler.slots.size();
               if (this.armor.getValue() && this.boxOpened) {
                  for (int i2 = 0; i2 < i - 36 && !this.list2.isEmpty(); i2++) {
                     if (!mc.player.currentScreenHandler.slots.get(i2).getStack().isEmpty()) {
                        ItemStack stack = mc.player.currentScreenHandler.slots.get(i2).getStack();
                        Item item = stack.getItem();
                        if (item instanceof ArmorItem && !this.list.isEmpty()) {
                           int i3 = this.getEquipmentSlotIndex(stack);

                           for (int j = 0; j < this.list2.size(); j++) {
                              if (i3 == (Integer)this.list2.get(j)) {
                                 if (!this.putBack.getValue()) {
                                    if (this.hasEmptySlot()) {
                                       mc.interactionManager
                                          .clickSlot(mc.player.currentScreenHandler.syncId, i2, 0, SlotActionType.QUICK_MOVE, mc.player);
                                       this.supplyCount++;
                                    }
                                 } else {
                                    label676: {
                                       int i4 = 27;

                                       SlotActionType slotActionType;
                                       byte b;
                                       int i5;
                                       int i6;
                                       ClientPlayerInteractionManager clientPlayerInteractionManager;
                                       while (true) {
                                          if (i4 >= i) {
                                             break label676;
                                          }

                                          ItemStack stack2 = mc.player.currentScreenHandler.slots.get(i4).getStack();
                                          if (stack2.isEmpty()) {
                                             if (!this.hasEmptySlot()) {
                                                break label676;
                                             }

                                             slotActionType = SlotActionType.QUICK_MOVE;
                                             b = 0;
                                             i5 = i2;
                                             i6 = mc.player.currentScreenHandler.syncId;
                                             clientPlayerInteractionManager = mc.interactionManager;
                                             break;
                                          }

                                          label732: {
                                             HashMap map = KitManager.map;
                                             String s = this.getPotionSlotName(stack2);
                                             ClientPlayerEntity player;
                                             if (!map.containsKey(s) && this.isBlockItemInShulker(stack2.getItem())) {
                                                if (this.armor.getValue()
                                                   && this.boxOpened
                                                   && !this.list.isEmpty()
                                                   && stack2.getItem() instanceof ArmorItem
                                                   && this.list.contains(this.getEquipmentSlotIndex(stack2))) {
                                                   break label732;
                                                }

                                                mc.interactionManager
                                                   .clickSlot(mc.player.currentScreenHandler.syncId, i2, 0, SlotActionType.PICKUP, mc.player);
                                                ClientPlayerEntity player2 = mc.player;
                                                SlotActionType PICKUP = SlotActionType.PICKUP;
                                                int i7 = mc.player.currentScreenHandler.syncId;
                                                ClientPlayerInteractionManager interactionManager = mc.interactionManager;
                                                player = player2;
                                                slotActionType = PICKUP;
                                                b = 0;
                                                i5 = i4;
                                                i6 = i7;
                                                clientPlayerInteractionManager = interactionManager;
                                             } else {
                                                if (!this.putBackMore.getValue()
                                                   || !KitManager.map.containsKey(this.getPotionSlotName(stack2))
                                                   || InventoryUtils.findItems(stack2.getItem()).count() <= (Integer)KitManager.map.get(this.getPotionSlotName(stack2))
                                                   || InventoryUtils.findItems(stack2.getItem()).count() == stack2.getCount()) {
                                                   break label732;
                                                }

                                                int i8 = i4;

                                                for (int k = i4; k < i; k++) {
                                                   if (mc.player.currentScreenHandler.slots.get(k).getStack().getItem().equals(stack2.getItem())
                                                      && mc.player.currentScreenHandler.slots.get(k).getStack().getCount()
                                                         < mc.player.currentScreenHandler.slots.get(i8).getStack().getCount()) {
                                                      i8 = k;
                                                   }
                                                }

                                                mc.interactionManager
                                                   .clickSlot(mc.player.currentScreenHandler.syncId, i2, 0, SlotActionType.PICKUP, mc.player);
                                                ClientPlayerEntity player3 = mc.player;
                                                SlotActionType PICKUP2 = SlotActionType.PICKUP;
                                                int i9 = mc.player.currentScreenHandler.syncId;
                                                ClientPlayerInteractionManager interactionManager2 = mc.interactionManager;
                                                player = player3;
                                                slotActionType = PICKUP2;
                                                b = 0;
                                                i5 = i8;
                                                i6 = i9;
                                                clientPlayerInteractionManager = interactionManager2;
                                             }

                                             clientPlayerInteractionManager.clickSlot(i6, i5, b, slotActionType, player);
                                             slotActionType = SlotActionType.PICKUP;
                                             b = 0;
                                             i5 = i2;
                                             i6 = mc.player.currentScreenHandler.syncId;
                                             clientPlayerInteractionManager = mc.interactionManager;
                                             break;
                                          }

                                          i4++;
                                       }

                                       clientPlayerInteractionManager.clickSlot(i6, i5, b, slotActionType, mc.player);
                                       this.supplyCount++;
                                    }
                                 }

                                 this.list2.remove(j);
                                 break;
                              }
                           }
                        }
                     }
                  }
               }

               for (int l = this.transferIndex; l < i - 36; l++) {
                  if (this.supplyCount >= this.clickTimes.getValue().intValue()) {
                     this.transferIndex = l;
                     this.supplyCount = 0;
                     return;
                  }

                  if (!mc.player.currentScreenHandler.slots.get(l).getStack().isEmpty()) {
                     SlotActionType slotActionType2;
                     byte b2;
                     int i10;
                     int i11;
                     ClientPlayerInteractionManager clientPlayerInteractionManager2;
                     ClientPlayerEntity player4;
                     label587: {
                        label586: {
                           label743: {
                              label583: {
                                 label582: {
                                    int i12;
                                    label733: {
                                       ItemStack stack3 = mc.player.currentScreenHandler.slots.get(l).getStack();
                                       Item item2 = stack3.getItem();
                                       String string = item2.getName().getString();
                                       int i13 = InventoryUtils.findItems(item2).count();
                                       if (item2 != Items.POTION && item2 != Items.SPLASH_POTION && item2 != Items.LINGERING_POTION) {
                                          if (!KitManager.map.containsKey(string) || (Integer)KitManager.map.get(string) - i13 <= 0) {
                                             continue;
                                          }

                                          if (i13 <= 0) {
                                             if (!this.putBack.getValue()) {
                                                if (!this.hasEmptySlot()) {
                                                   continue;
                                                }

                                                ClientPlayerEntity player5 = mc.player;
                                                SlotActionType QUICK_MOVE = SlotActionType.QUICK_MOVE;
                                                int i14 = mc.player.currentScreenHandler.syncId;
                                                ClientPlayerInteractionManager interactionManager3 = mc.interactionManager;
                                                player4 = player5;
                                                slotActionType2 = QUICK_MOVE;
                                                b2 = 0;
                                                i10 = l;
                                                i11 = i14;
                                                clientPlayerInteractionManager2 = interactionManager3;
                                                break label587;
                                             }

                                             for (i12 = 27; i12 < i; i12++) {
                                                ItemStack stack4 = mc.player.currentScreenHandler.slots.get(i12).getStack();
                                                if (stack4.isEmpty()) {
                                                   if (this.hasEmptySlot()) {
                                                      ClientPlayerEntity player6 = mc.player;
                                                      SlotActionType QUICK_MOVE2 = SlotActionType.QUICK_MOVE;
                                                      int i15 = mc.player.currentScreenHandler.syncId;
                                                      ClientPlayerInteractionManager interactionManager4 = mc.interactionManager;
                                                      player4 = player6;
                                                      slotActionType2 = QUICK_MOVE2;
                                                      b2 = 0;
                                                      i10 = l;
                                                      i11 = i15;
                                                      clientPlayerInteractionManager2 = interactionManager4;
                                                      break label587;
                                                   }
                                                } else {
                                                   if (!KitManager.map.containsKey(this.getPotionSlotName(stack4))) {
                                                      Item item3 = stack4.getItem();
                                                      if (this.isBlockItemInShulker(item3)) {
                                                         if (!this.armor.getValue()
                                                            || !this.boxOpened
                                                            || this.list.isEmpty()
                                                            || !(stack4.getItem() instanceof ArmorItem)
                                                            || !this.list.contains(this.getEquipmentSlotIndex(stack4))) {
                                                            break label733;
                                                         }
                                                         continue;
                                                      }
                                                   }

                                                   if (this.putBackMore.getValue()
                                                      && KitManager.map.containsKey(this.getPotionSlotName(stack4))
                                                      && InventoryUtils.findItems(stack4.getItem()).count()
                                                         > (Integer)KitManager.map.get(this.getPotionSlotName(stack4))
                                                      && InventoryUtils.findItems(stack4.getItem()).count() != stack4.getCount()) {
                                                      int i16 = i12;

                                                      for (int m = i12; m < i; m++) {
                                                         if (mc.player
                                                               .currentScreenHandler
                                                               .slots
                                                               .get(m)
                                                               .getStack()
                                                               .getItem()
                                                               .equals(stack4.getItem())
                                                            && mc.player.currentScreenHandler.slots.get(m).getStack().getCount()
                                                               < mc.player.currentScreenHandler.slots.get(i16).getStack().getCount()) {
                                                            i16 = m;
                                                         }
                                                      }

                                                      mc.interactionManager
                                                         .clickSlot(
                                                            mc.player.currentScreenHandler.syncId, l, 0, SlotActionType.PICKUP, mc.player
                                                         );
                                                      mc.interactionManager
                                                         .clickSlot(
                                                            mc.player.currentScreenHandler.syncId, i16, 0, SlotActionType.PICKUP, mc.player
                                                         );
                                                      ClientPlayerEntity player7 = mc.player;
                                                      SlotActionType PICKUP3 = SlotActionType.PICKUP;
                                                      int i17 = mc.player.currentScreenHandler.syncId;
                                                      ClientPlayerInteractionManager interactionManager5 = mc.interactionManager;
                                                      player4 = player7;
                                                      slotActionType2 = PICKUP3;
                                                      b2 = 0;
                                                      i10 = l;
                                                      i11 = i17;
                                                      clientPlayerInteractionManager2 = interactionManager5;
                                                      break label587;
                                                   }
                                                }
                                             }
                                             continue;
                                          }

                                          if (i13 % stack3.getMaxCount() != 0) {
                                             for (int n = 27; n < i; n++) {
                                                ItemStack stack5 = mc.player.currentScreenHandler.slots.get(n).getStack();
                                                if (stack5.getItem().equals(item2) && stack5.getCount() < stack5.getMaxCount()) {
                                                   ClientPlayerEntity player8 = mc.player;
                                                   SlotActionType PICKUP4 = SlotActionType.PICKUP;
                                                   int i18 = mc.player.currentScreenHandler.syncId;
                                                   mc.interactionManager.clickSlot(i18, l, 0, PICKUP4, player8);
                                                   mc.interactionManager
                                                      .clickSlot(mc.player.currentScreenHandler.syncId, n, 0, SlotActionType.PICKUP, mc.player);
                                                   ClientPlayerEntity player9 = mc.player;
                                                   SlotActionType PICKUP5 = SlotActionType.PICKUP;
                                                   int i19 = mc.player.currentScreenHandler.syncId;
                                                   ClientPlayerInteractionManager interactionManager6 = mc.interactionManager;
                                                   player4 = player9;
                                                   slotActionType2 = PICKUP5;
                                                   b2 = 0;
                                                   i10 = l;
                                                   i11 = i19;
                                                   clientPlayerInteractionManager2 = interactionManager6;
                                                   break label587;
                                                }
                                             }
                                             continue;
                                          }

                                          if (this.putBack.getValue()) {
                                             for (i12 = 27; i12 < i; i12++) {
                                                ItemStack stack6 = mc.player.currentScreenHandler.slots.get(i12).getStack();
                                                if (stack6.isEmpty()) {
                                                   if (this.hasEmptySlot()) {
                                                      break label743;
                                                   }
                                                } else {
                                                   if (!KitManager.map.containsKey(this.getPotionSlotName(stack6))) {
                                                      Item item4 = stack6.getItem();
                                                      if (this.isBlockItemInShulker(item4)) {
                                                         if (!this.armor.getValue()
                                                            || !this.boxOpened
                                                            || this.list.isEmpty()
                                                            || !(stack6.getItem() instanceof ArmorItem)
                                                            || !this.list.contains(this.getEquipmentSlotIndex(stack6))) {
                                                            break label733;
                                                         }
                                                         continue;
                                                      }
                                                   }

                                                   if (this.putBackMore.getValue()
                                                      && KitManager.map.containsKey(this.getPotionSlotName(stack6))
                                                      && InventoryUtils.findItems(stack6.getItem()).count()
                                                         > (Integer)KitManager.map.get(this.getPotionSlotName(stack6))
                                                      && InventoryUtils.findItems(stack6.getItem()).count() != stack6.getCount()) {
                                                      int i20 = i12;

                                                      for (int idx = i12; idx < i; idx++) {
                                                         if (mc.player
                                                               .currentScreenHandler
                                                               .slots
                                                               .get(idx)
                                                               .getStack()
                                                               .getItem()
                                                               .equals(stack6.getItem())
                                                            && mc.player.currentScreenHandler.slots.get(idx).getStack().getCount()
                                                               < mc.player.currentScreenHandler.slots.get(i20).getStack().getCount()) {
                                                            i20 = idx;
                                                         }
                                                      }

                                                      mc.interactionManager
                                                         .clickSlot(
                                                            mc.player.currentScreenHandler.syncId, l, 0, SlotActionType.PICKUP, mc.player
                                                         );
                                                      i10 = i20;
                                                      i11 = mc.player.currentScreenHandler.syncId;
                                                      clientPlayerInteractionManager2 = mc.interactionManager;
                                                      break label582;
                                                   }
                                                }
                                             }
                                             continue;
                                          }
                                       } else {
                                          List list = InventoryUtils.getPotionEffects(stack3);
                                          if (list.size() > 0) {
                                             Iterator iterator = list.iterator();

                                             while (iterator.hasNext()) {
                                                StatusEffectInstance statusEffectInstance = (StatusEffectInstance)iterator.next();
                                                string = string
                                                   + "-"
                                                   + statusEffectInstance.getEffectType().value().getName().getString()
                                                   + "-"
                                                   + (statusEffectInstance.getAmplifier() + 1);
                                             }
                                          }

                                          if (!KitManager.map.containsKey(string)) {
                                             continue;
                                          }

                                          int i21;
                                          label734: {
                                             i21 = 0;
                                             int i22 = 0;
                                             ItemStack stack7 = mc.player.getInventory().getStack(i22);
                                             Item item5 = stack7.getItem();
                                             if (item5 != Items.POTION && item5 != Items.SPLASH_POTION && item5 != Items.LINGERING_POTION) {
                                                i22++;
                                             } else {
                                                if (InventoryUtils.getPotionEffects(stack7).equals(list)) {
                                                   i21++;
                                                }

                                                if (++i22 >= 36) {
                                                   break label734;
                                                }
                                             }

                                             do {
                                                stack7 = mc.player.getInventory().getStack(i22);
                                                item5 = stack7.getItem();
                                                if ((item5 == Items.POTION || item5 == Items.SPLASH_POTION || item5 == Items.LINGERING_POTION)
                                                   && InventoryUtils.getPotionEffects(stack7).equals(list)) {
                                                   i21++;
                                                }
                                             } while (++i22 < 36);
                                          }

                                          if (i21 >= (Integer)KitManager.map.get(string)) {
                                             continue;
                                          }

                                          if (this.putBack.getValue()) {
                                             for (int idx2 = 27; idx2 < i; idx2++) {
                                                ItemStack stack8 = mc.player.currentScreenHandler.slots.get(idx2).getStack();
                                                if (stack8.isEmpty()) {
                                                   if (this.hasEmptySlot()) {
                                                      ClientPlayerEntity player10 = mc.player;
                                                      SlotActionType QUICK_MOVE3 = SlotActionType.QUICK_MOVE;
                                                      int i23 = mc.player.currentScreenHandler.syncId;
                                                      ClientPlayerInteractionManager interactionManager7 = mc.interactionManager;
                                                      player4 = player10;
                                                      slotActionType2 = QUICK_MOVE3;
                                                      b2 = 0;
                                                      i10 = l;
                                                      i11 = i23;
                                                      clientPlayerInteractionManager2 = interactionManager7;
                                                      break label587;
                                                   }
                                                } else if (!KitManager.map.containsKey(this.getPotionSlotName(stack8)) && this.isBlockItemInShulker(stack8.getItem())) {
                                                   if (!this.armor.getValue()
                                                      || !this.boxOpened
                                                      || this.list.isEmpty()
                                                      || !(stack8.getItem() instanceof ArmorItem)
                                                      || !this.list.contains(this.getEquipmentSlotIndex(stack8))) {
                                                      ClientPlayerEntity player11 = mc.player;
                                                      SlotActionType PICKUP6 = SlotActionType.PICKUP;
                                                      int i24 = mc.player.currentScreenHandler.syncId;
                                                      mc.interactionManager.clickSlot(i24, l, 0, PICKUP6, player11);
                                                      ClientPlayerEntity player12 = mc.player;
                                                      SlotActionType PICKUP7 = SlotActionType.PICKUP;
                                                      int i25 = mc.player.currentScreenHandler.syncId;
                                                      ClientPlayerInteractionManager interactionManager8 = mc.interactionManager;
                                                      player4 = player12;
                                                      slotActionType2 = PICKUP7;
                                                      b2 = 0;
                                                      i10 = idx2;
                                                      i11 = i25;
                                                      clientPlayerInteractionManager2 = interactionManager8;
                                                      break label583;
                                                   }
                                                } else if (this.putBackMore.getValue()
                                                   && KitManager.map.containsKey(this.getPotionSlotName(stack8))
                                                   && this.countPotionByName(this.getPotionSlotName(stack8)) > (Integer)KitManager.map.get(this.getPotionSlotName(stack8))
                                                   && this.countPotionByName(this.getPotionSlotName(stack8)) != stack8.getCount()) {
                                                   int i26 = idx2;

                                                   for (int idx3 = idx2; idx3 < i; idx3++) {
                                                      if (mc.player.currentScreenHandler.slots.get(idx3).getStack().getItem().equals(stack8.getItem())
                                                         && mc.player.currentScreenHandler.slots.get(idx3).getStack().getCount()
                                                            < mc.player.currentScreenHandler.slots.get(i26).getStack().getCount()) {
                                                         i26 = idx3;
                                                      }
                                                   }

                                                   mc.interactionManager
                                                      .clickSlot(mc.player.currentScreenHandler.syncId, l, 0, SlotActionType.PICKUP, mc.player);
                                                   i10 = i26;
                                                   i11 = mc.player.currentScreenHandler.syncId;
                                                   clientPlayerInteractionManager2 = mc.interactionManager;
                                                   break label582;
                                                }
                                             }
                                             continue;
                                          }
                                       }

                                       if (!this.hasEmptySlot()) {
                                          continue;
                                       }
                                       break label743;
                                    }

                                    mc.interactionManager
                                       .clickSlot(mc.player.currentScreenHandler.syncId, l, 0, SlotActionType.PICKUP, mc.player);
                                    i10 = i12;
                                    i11 = mc.player.currentScreenHandler.syncId;
                                    clientPlayerInteractionManager2 = mc.interactionManager;
                                 }

                                 player4 = mc.player;
                                 slotActionType2 = SlotActionType.PICKUP;
                                 b2 = 0;
                              }

                              clientPlayerInteractionManager2.clickSlot(i11, i10, b2, slotActionType2, player4);
                              slotActionType2 = SlotActionType.PICKUP;
                              b2 = 0;
                              i10 = l;
                              i11 = mc.player.currentScreenHandler.syncId;
                              clientPlayerInteractionManager2 = mc.interactionManager;
                              break label586;
                           }

                           slotActionType2 = SlotActionType.QUICK_MOVE;
                           b2 = 0;
                           i10 = l;
                           i11 = mc.player.currentScreenHandler.syncId;
                           clientPlayerInteractionManager2 = mc.interactionManager;
                        }

                        player4 = mc.player;
                     }

                     clientPlayerInteractionManager2.clickSlot(i11, i10, b2, slotActionType2, player4);
                     this.supplyCount++;
                  }
               }

               if (this.putBack.getValue()) {
                  outerLoop3:
                  for (int idx4 = 27; idx4 < i; idx4++) {
                     ItemStack stack9 = mc.player.currentScreenHandler.slots.get(idx4).getStack();
                     Item item6 = stack9.getItem();
                     String string2 = item6.getName().getString();
                     if (!this.armor.getValue()
                        || !this.boxOpened
                        || this.list.isEmpty()
                        || !(item6 instanceof ArmorItem)
                        || !this.list.contains(this.getEquipmentSlotIndex(stack9))) {
                        if (item6 == Items.POTION || item6 == Items.SPLASH_POTION || item6 == Items.LINGERING_POTION) {
                           List list2 = InventoryUtils.getPotionEffects(stack9);
                           if (list2.size() > 0) {
                              Iterator iterator2 = list2.iterator();

                              while (iterator2.hasNext()) {
                                 StatusEffectInstance statusEffectInstance2 = (StatusEffectInstance)iterator2.next();
                                 string2 = string2 + "-" + statusEffectInstance2.getEffectType().value().getName().getString() + "-" + (statusEffectInstance2.getAmplifier() + 1);
                              }
                           }
                        }

                        int i27;
                        int i28;
                        ClientPlayerInteractionManager clientPlayerInteractionManager3;
                        label740: {
                           if (stack9.getItem() == Items.AIR || KitManager.map.containsKey(string2)) {
                              if (!this.putBackMore.getValue() || !KitManager.map.containsKey(string2)) {
                                 continue;
                              }

                              int i29 = (Integer)KitManager.map.get(string2);
                              String s2 = string2;
                              int i30 = InventoryUtils.findStack(arg -> {
                                 Item item7 = ((ItemStack) arg).getItem();
                                 String string3 = item7.getName().getString();
                                 if (item7 != Items.POTION && item7 != Items.SPLASH_POTION && item7 != Items.LINGERING_POTION) {
                                    return Item.getRawId(((ItemStack) arg).getItem()) == Item.getRawId(item6);
                                 } else {
                                    List list3 = InventoryUtils.getPotionEffects(((ItemStack) ((ItemStack) arg)));
                                    if (list3.size() > 0) {
                                       for (StatusEffectInstance statusEffectInstance3 : (Iterable<StatusEffectInstance>) (list3)) {
                                          string3 = string3 + "-" + statusEffectInstance3.getEffectType().value().getName().getString() + "-" + (statusEffectInstance3.getAmplifier() + 1);
                                       }
                                    }

                                    return string3.equals(s2);
                                 }
                              }).count();
                              int i31 = stack9.getCount();
                              if (i30 <= i29 || Math.ceil(i30 / (stack9.getMaxCount() * 1.0F)) == Math.ceil(i29 / (stack9.getMaxCount() * 1.0F))) {
                                 continue;
                              }

                              int i32 = idx4 + 1;

                              while (true) {
                                 boolean flag = this.hotBar.getValue();
                                 int i33;
                                 byte b3;
                                 if (flag) {
                                    b3 = 0;
                                    i28 = i;
                                    i33 = i32;
                                 } else {
                                    b3 = 9;
                                    i28 = i;
                                    i33 = i32;
                                 }

                                 if (i33 >= i28 - b3) {
                                    continue outerLoop3;
                                 }

                                 ItemStack stack10 = mc.player.currentScreenHandler.slots.get(i32).getStack();
                                 if (stack10.getItem().equals(item6)) {
                                    int i34 = stack10.getCount();
                                    if (i34 + i31 < stack9.getMaxCount()) {
                                       mc.interactionManager
                                          .clickSlot(mc.player.currentScreenHandler.syncId, i32, 0, SlotActionType.PICKUP, mc.player);
                                       ClientPlayerEntity player13 = mc.player;
                                       SlotActionType PICKUP8 = SlotActionType.PICKUP;
                                       int i35 = mc.player.currentScreenHandler.syncId;
                                       mc.interactionManager.clickSlot(i35, idx4, 0, PICKUP8, player13);
                                       continue outerLoop3;
                                    }

                                    if (i34 == stack10.getMaxCount()) {
                                       break;
                                    }

                                    if (i34 + i31 > stack9.getMaxCount()) {
                                       mc.interactionManager
                                          .clickSlot(mc.player.currentScreenHandler.syncId, i32, 0, SlotActionType.PICKUP, mc.player);
                                       mc.interactionManager
                                          .clickSlot(mc.player.currentScreenHandler.syncId, idx4, 0, SlotActionType.PICKUP, mc.player);
                                       mc.interactionManager
                                          .clickSlot(mc.player.currentScreenHandler.syncId, i32, 0, SlotActionType.PICKUP, mc.player);
                                       i27 = i32;
                                       i28 = mc.player.currentScreenHandler.syncId;
                                       clientPlayerInteractionManager3 = mc.interactionManager;
                                       break label740;
                                    }
                                 }

                                 i32++;
                              }
                           }

                           i27 = idx4;
                           i28 = mc.player.currentScreenHandler.syncId;
                           clientPlayerInteractionManager3 = mc.interactionManager;
                        }

                        clientPlayerInteractionManager3.clickSlot(i28, i27, 0, SlotActionType.QUICK_MOVE, mc.player);
                     }
                  }
               }

               mc.player.closeHandledScreen();
               this.boxPlaced = true;
               if (!this.autoMine.getValue()) {
                  break label671;
               }
            } else if (this.pos != null && mc.world.getBlockState(this.pos).getBlock() instanceof ShulkerBoxBlock && !this.boxPlaced) {
               mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
               PlacementUtils.interactBlock(this.pos, this.getClosestFace(this.pos), true, Hand.MAIN_HAND, SwingMode.All);
               this.transferIndex = 0;
            }

            if (!this.boxPlaced || !this.autoMine.getValue()) {
               return;
            }

            if (this.pos != null && mc.world.getBlockState(this.pos).getBlock() instanceof ShulkerBoxBlock) {
               int i36 = this.findFastestToolSlot(mc.world.getBlockState(this.pos));
               int i37 = mc.player.getInventory().selectedSlot;
               if (i36 != -1 && i36 != i37) {
                  label337: {
                     if (mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING) {
                        String value = this.mineSwap.getValue();
                        if (!Objects.equals(ShulkerSupplyMode.SILENT.name(), value)) {
                           break label337;
                        }
                     }

                     this.savedSlot = i37;
                  }

                  InventoryUtils.selectHotbarSlot(i36);
               }

               Direction direction = Direction.UP;
               if (this.grimV3.getValue()) {
                  direction = PlayerUtils.getClosestFacing(this.pos);
                  if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()) {
                     Class<PacketMine> classValue = PacketMine.class;
                     ((PacketMine)GGBoyClient.moduleManager.getModule(classValue)).abortPrimaryTask();
                  }
               }

               if (!this.mineStarted) {
                  if (this.grimV3.getValue()) {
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
                     mc.player.swingHand(Hand.MAIN_HAND);
                     ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
                     PlayerActionC2SPacket playerActionC2SPacket = new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.pos, direction);
                     networkHandler.sendPacket(playerActionC2SPacket);
                  } else {
                     mc.player.swingHand(Hand.MAIN_HAND);
                     mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction));
                     mc.player.swingHand(Hand.MAIN_HAND);
                     mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, this.pos, direction));
                     mc.player.swingHand(Hand.MAIN_HAND);
                     mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction));
                  }

                  this.mineStarted = true;
                  this.grimV3WaitActive = false;
                  this.mineWaitTicks = 0;
               } else {
                  mc.player.swingHand(Hand.MAIN_HAND);
                  if (this.grimV3.getValue() && this.mineWaitTicks < this.mineWait.getValue().intValue()) {
                     this.mineWaitTicks++;
                  } else if (this.grimV3.getValue() && !this.grimV3WaitActive) {
                     this.grimV3WaitActive = true;
                     mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.pos, direction));
                     this.mineWaitTicks = 0;
                  } else {
                     if (this.stopwatch2 == null) {
                        this.stopwatch2 = new Stopwatch();
                     }

                     if (this.grimV3.getValue()) {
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
                        if (this.resetMine.getValue()) {
                           if (this.stopTicks < this.stopTimes.getValue().intValue()) {
                              mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction));
                              this.stopTicks++;
                           }
                        } else {
                           ClientPlayNetworkHandler networkHandler2 = mc.player.networkHandler;
                           PlayerActionC2SPacket playerActionC2SPacket2 = new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction);
                           networkHandler2.sendPacket(playerActionC2SPacket2);
                        }
                     } else {
                        ClientPlayNetworkHandler networkHandler3 = mc.player.networkHandler;
                        PlayerActionC2SPacket playerActionC2SPacket3 = new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, direction);
                        networkHandler3.sendPacket(playerActionC2SPacket3);
                     }

                     if (this.resetMine.getValue() && this.grimV3.getValue() && this.stopwatch2.hasElapsed(this.rMDelay.getValue().intValue() * 100L)) {
                        this.mineStarted = false;
                        this.stopTicks = 0;
                        this.stopwatch2 = null;
                        mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.pos, direction));
                     }
                  }
               }

               if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()) {
                  ((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).abortPrimaryTask();
               }

               return;
            }
         }

         this.setEnabled(false);
      }
   }

   public boolean isBlockItemInShulker(Item item) {
      return item instanceof BlockItem arg && arg.getBlock() instanceof ShulkerBoxBlock ? false : !(item instanceof BundleItem);
   }

   private int getEquipmentSlotIndex(Object obj) {
      ItemStack stack = (ItemStack)obj;
      ComponentType GLIDER = DataComponentTypes.GLIDER;
      if (stack.contains(GLIDER)) {
         return -1;
      } else {
         EquippableComponent equippableComponent = ((ItemStack)obj).get(DataComponentTypes.EQUIPPABLE);
         return equippableComponent == null ? -1 : equippableComponent.slot().getEntitySlotId();
      }
   }

   public void equipArmorFromShulker() {
      int i = 0;

      do {
         if (mc.player.getInventory().getStack(i).getItem() instanceof ArmorItem) {
            int i2 = this.getEquipmentSlotIndex(mc.player.getInventory().getStack(i));
            if (mc.player.getInventory().getArmorStack(i2).isEmpty()) {
               HotbarUtils.equipArmor(i, ArmorSlot.fromSlotIndex(i2), true);
            }
         }
      } while (++i < 36);
   }

   @Override
   public void onDisable() {
      if (this.pos != null && mc.world.getBlockState(this.pos).getBlock() instanceof ShulkerBoxBlock && this.mineStarted) {
         mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.pos, PlayerUtils.getClosestFacing(this.pos)));
         mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, this.pos, PlayerUtils.getClosestFacing(this.pos)));
         if (this.grimV3.getValue()) {
            sendSequencedPacket(
               arg -> new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, BlockPos.ofFloored(mc.player.getPos()).withY(11451), Direction.DOWN, arg)
            );
         }
      }

      this.pos = null;
      this.transferIndex = 0;
      this.stopwatch.reset();
      this.stopTicks = 0;
      this.stopwatch2 = null;
      if (this.isInWorld()) {
         if (this.savedSlot != -1 && this.savedSlot != mc.player.getInventory().selectedSlot) {
            InventoryUtils.selectHotbarSlot(this.savedSlot);
            this.savedSlot = -1;
         }

         if (this.armor.getValue() && this.boxOpened) {
            this.equipArmorFromShulker();
            this.boxOpened = false;
            this.list.clear();
         }

         if (this.endInvSort.getValue()) {
            this.mergeInventoryStacks();
         }
      }

      this.sortStarted = false;
   }

   public int countPotionByName(String s) {
      int i = 0;
      int i2 = 0;
      if (this.getPotionSlotName(mc.player.getInventory().getStack(i2)).equals(s)) {
         i += mc.player.getInventory().getStack(i2).getCount();
         i2++;
      } else if (++i2 >= 36) {
         return i;
      }

      do {
         if (this.getPotionSlotName(mc.player.getInventory().getStack(i2)).equals(s)) {
            i += mc.player.getInventory().getStack(i2).getCount();
         }
      } while (++i2 < 36);

      return i;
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

   private boolean findBestArmorSlot() {
      List list = HotbarUtils.findSlotsByClass(ArmorItem.class);
      if (list.size() == 0) {
         return false;
      } else {
         ArrayList list2 = new ArrayList();

         for (int i = 0; i < list.size(); i++) {
            if (mc.player.getInventory().getStack((Integer)list.get(i)).getItem() instanceof ArmorItem
               && this.getEquipmentSlotIndex(mc.player.getInventory().getStack((Integer)list.get(i))) == 2) {
               list2.add((Integer)list.get(i));
            }
         }

         return ((List)list2).size() != 0;
      }
   }
}
