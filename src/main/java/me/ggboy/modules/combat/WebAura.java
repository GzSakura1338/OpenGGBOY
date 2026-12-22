package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.WebAuraMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.movement.HoleSnap;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.SlotResult;
import me.ggboy.utils.world.PlacementUtils;
import me.ggboy.utils.world.VerticalDirection;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public class WebAura extends Module {
   public ModeSetting mode = new ModeSetting("Mode", "模式选择", WebAuraMode.NORMAL.name(), (String[])Arrays.stream(WebAuraMode.values()).map(Enum::name).toArray(String[]::new));
   public NumberSetting targetRange = new NumberSetting("TargetRange", "目标距离", 6.0F, 0, 8.0F);
   public NumberSetting placeRange = new NumberSetting("PlaceRange", "放置距离", 4.0F, 1.0F, 8.0F);
   public NumberSetting delay = new NumberSetting("Delay", "延迟", 0, 0, 20);
   public NumberSetting placeNums = new NumberSetting("PlaceNums", "放置数量", 1, 1, 8);
   public NumberSetting checkTime = new NumberSetting("CheckTime", "检测飞行时间", new ModeVisibility(this.mode, WebAuraMode.ANTIFLY.name()), 10, 1, 20);
   public BooleanSetting pauseOnFly = new BooleanSetting("PauseOnFly", " 飞行时暂停", new ModeVisibility(this.mode, WebAuraMode.ANTIFLY.name()), false);
   private VerticalDirection verticalDirection = VerticalDirection.UP;
   private Hashtable lastPlaceTime = new Hashtable();

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.isInWorld()) {
         if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            Class<HoleSnap> classValue = HoleSnap.class;
            if (!((HoleSnap)GGBoyClient.moduleManager.getModule(classValue)).isEnabled() || PlayerUtils.isSurrounded(mc.player)) {
               if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()) {
                  Class<FlyOnFirstTime> classValue2 = FlyOnFirstTime.class;
                  if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(classValue2)).armorFly.getValue() && PlayerUtils.isInSolidBlock(mc.player)) {
                     return;
                  }
               }

               if (!this.mode.getValue().equals(WebAuraMode.ANTIFLY.name()) || !this.pauseOnFly.getValue() || !mc.player.isGliding()) {
                  SlotResult slotResult = InventoryUtils.findItems(Items.COBWEB);
                  if (slotResult.isFound()) {
                     if (this.mode.getValue().equals(WebAuraMode.NORMAL.name())) {
                        for (Entity entity : mc.world.getPlayers()) {
                           if (entity.isAlive()
                              && entity.distanceTo(mc.player) < this.targetRange.getValue().floatValue()
                              && entity != mc.player
                              && !GGBoyClient.friendManager.isFriend(entity.getName().getString())) {
                              PlayerEntity player = (PlayerEntity)entity;
                              if (!player.isDead()) {
                                 ClientWorld world = mc.world;
                                 BlockPos blockPos = player.getBlockPos();
                                 if (world.getBlockState(blockPos).getBlock() != Blocks.COBWEB) {
                                    world = mc.world;
                                    BlockPos pos = player.getBlockPos().up();
                                    if (world.getBlockState(pos).getBlock() != Blocks.COBWEB) {
                                       if (mc.world.getBlockState(player.getBlockPos()).getBlock().asItem() == Items.AIR
                                          && PlacementUtils.hasPlaceDirection(player.getBlockPos(), true)
                                          && this.verticalDirection == VerticalDirection.UP) {
                                          if (mc.player.getMainHandStack().getItem() == Items.COBWEB) {
                                             PlacementUtils.canPlaceAt(player.getBlockPos(), true, true);
                                             this.verticalDirection = VerticalDirection.DOWN;
                                             return;
                                          }

                                          if ((slotResult = InventoryUtils.findItemSlot(false, Items.COBWEB)).isFound()) {
                                             InventoryUtils.selectHotbarAndSave(slotResult.slot(), true);
                                             CloseHandledScreenC2SPacket closeHandledScreenC2SPacket = new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId);
                                             mc.getNetworkHandler().sendPacket(closeHandledScreenC2SPacket);
                                             PlacementUtils.canPlaceAt(player.getBlockPos(), true, true);
                                             InventoryUtils.restoreHotbarSlot();
                                             this.verticalDirection = VerticalDirection.DOWN;
                                             return;
                                          }

                                          int i = InventoryUtils.findSlotIncludingOffhand(Items.COBWEB);
                                          if (i != -1) {
                                             InventoryUtils.swapWithSelectedSlot(i);
                                             CloseHandledScreenC2SPacket closeHandledScreenC2SPacket2 = new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId);
                                             mc.getNetworkHandler().sendPacket(closeHandledScreenC2SPacket2);
                                             PlacementUtils.canPlaceAt(player.getBlockPos(), true, true);
                                             InventoryUtils.swapWithSelectedSlot(i);
                                             this.verticalDirection = VerticalDirection.DOWN;
                                             return;
                                          }
                                       } else {
                                          this.verticalDirection = VerticalDirection.DOWN;
                                       }

                                       if (mc.world.getBlockState(player.getBlockPos().up()).getBlock().asItem() == Items.AIR
                                          && PlacementUtils.hasPlaceDirection(player.getBlockPos().up(), true)
                                          && this.verticalDirection == VerticalDirection.DOWN) {
                                          if (mc.player.getMainHandStack().getItem() == Items.COBWEB) {
                                             PlacementUtils.canPlaceAt(player.getBlockPos().up(), true, true);
                                             this.verticalDirection = VerticalDirection.UP;
                                             return;
                                          }

                                          if ((slotResult = InventoryUtils.findItemSlot(false, Items.COBWEB)).isFound()) {
                                             InventoryUtils.selectHotbarAndSave(slotResult.slot(), true);
                                             mc.getNetworkHandler()
                                                .sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
                                             PlacementUtils.canPlaceAt(player.getBlockPos().up(), true, true);
                                             InventoryUtils.restoreHotbarSlot();
                                             this.verticalDirection = VerticalDirection.UP;
                                             return;
                                          }

                                          int i2 = InventoryUtils.findSlotIncludingOffhand(Items.COBWEB);
                                          if (i2 != -1) {
                                             InventoryUtils.swapWithSelectedSlot(i2);
                                             mc.getNetworkHandler()
                                                .sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
                                             PlacementUtils.canPlaceAt(player.getBlockPos().up(), true, true);
                                             InventoryUtils.swapWithSelectedSlot(i2);
                                             this.verticalDirection = VerticalDirection.UP;
                                             return;
                                          }
                                       } else {
                                          this.verticalDirection = VerticalDirection.UP;
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }

                     if (this.mode.getValue().equals(WebAuraMode.ANTIFLY.name())) {
                        for (PlayerEntity player2 : mc.world.getPlayers()) {
                           if (player2.isAlive()) {
                              ClientPlayerEntity player3 = mc.player;
                              if (player2.distanceTo(player3) < this.targetRange.getValue().floatValue()
                                 && player2 != mc.player
                                 && !GGBoyClient.friendManager.isFriend(player2.getName().getString())
                                 && (player2.isGliding() || player2.getInventory().armor.get(2).getItem().equals(Items.ELYTRA))) {
                                 if (this.lastPlaceTime.containsKey(player2)) {
                                    ((Stopwatch)this.lastPlaceTime.get(player2)).reset();
                                 } else {
                                    this.lastPlaceTime.put(player2, new Stopwatch());
                                 }
                              }
                           }
                        }

                        Set keySet = this.lastPlaceTime.keySet();
                        CopyOnWriteArraySet copyOnWriteArraySet = new CopyOnWriteArraySet(keySet);
                        int i3 = 0;
                        ArrayList list = new ArrayList();
                        Iterator iterator = copyOnWriteArraySet.iterator();

                        while (iterator.hasNext()) {
                           PlayerEntity player4 = (PlayerEntity)iterator.next();
                           if (this.lastPlaceTime.get(player4) != null
                              && ((Stopwatch)this.lastPlaceTime.get(player4)).hasPassed(this.checkTime.getValue().intValue() * 50)) {
                              this.lastPlaceTime.remove(player4);
                           } else {
                              double d = player4.getPos().x - player4.prevX;
                              double d2 = player4.getPos().z - player4.prevZ;
                              double d3 = player4.getPos().y - player4.prevY;
                              BlockPos blockPos2 = player4.getBlockPos();
                              if (PlacementUtils.hasPlaceDirection(blockPos2, true) && !list.contains(blockPos2) && mc.world.getBlockState(blockPos2).isReplaceable()) {
                                 list.add(blockPos2);
                              }

                              if (PlacementUtils.hasPlaceDirection(blockPos2.up(), true) && !list.contains(blockPos2.up()) && mc.world.getBlockState(blockPos2.up()).isReplaceable()
                                 )
                               {
                                 list.add(blockPos2.up());
                              }

                              if (d3 < 0.0
                                 && PlacementUtils.hasPlaceDirection(blockPos2.down(), true)
                                 && !list.contains(blockPos2.down())
                                 && mc.world.getBlockState(blockPos2.down()).isReplaceable()) {
                                 list.add(blockPos2.down());
                              }

                              if (d3 > 0.0 && PlacementUtils.hasPlaceDirection(blockPos2.up().up(), true)) {
                                 BlockPos pos2 = blockPos2.up().up();
                                 if (!((List)list).contains(pos2) && mc.world.getBlockState(blockPos2.up().up()).isReplaceable()) {
                                    list.add(blockPos2.up().up());
                                 }
                              }

                              if (d2 < 0.0 && PlacementUtils.hasPlaceDirection(blockPos2.north(), true)) {
                                 BlockPos north = blockPos2.north();
                                 if (!((List)list).contains(north) && mc.world.getBlockState(blockPos2.north()).isReplaceable()) {
                                    list.add(blockPos2.north());
                                 }
                              }

                              if (d2 > 0.0 && PlacementUtils.hasPlaceDirection(blockPos2.south(), true)) {
                                 BlockPos south = blockPos2.south();
                                 if (!((List)list).contains(south) && mc.world.getBlockState(blockPos2.south()).isReplaceable()) {
                                    list.add(blockPos2.south());
                                 }
                              }

                              if (d < 0.0 && PlacementUtils.hasPlaceDirection(blockPos2.west(), true) && !list.contains(blockPos2.west())) {
                                 ClientWorld world2 = mc.world;
                                 BlockPos west = blockPos2.west();
                                 if (world2.getBlockState(west).isReplaceable()) {
                                    list.add(blockPos2.west());
                                 }
                              }

                              if (d > 0.0 && PlacementUtils.hasPlaceDirection(blockPos2.east(), true)) {
                                 BlockPos east = blockPos2.east();
                                 if (!((List)list).contains(east) && mc.world.getBlockState(blockPos2.east()).isReplaceable()) {
                                    BlockPos east2 = blockPos2.east();
                                    ((List)list).add(east2);
                                 }
                              }

                              if (d < 0.0
                                 && d2 < 0.0
                                 && PlacementUtils.hasPlaceDirection(blockPos2.north().west(), true)
                                 && !list.contains(blockPos2.north().west())
                                 && mc.world.getBlockState(blockPos2.north().west()).isReplaceable()) {
                                 list.add(blockPos2.north().west());
                              }

                              if (d < 0.0
                                 && d2 > 0.0
                                 && PlacementUtils.hasPlaceDirection(blockPos2.west().south(), true)
                                 && !list.contains(blockPos2.west().south())
                                 && mc.world.getBlockState(blockPos2.west().south()).isReplaceable()) {
                                 list.add(blockPos2.west().south());
                              }

                              if (d > 0.0 && d2 < 0.0 && PlacementUtils.hasPlaceDirection(blockPos2.east().north(), true) && !list.contains(blockPos2.east().north())) {
                                 ClientWorld world3 = mc.world;
                                 BlockPos north2 = blockPos2.east().north();
                                 if (world3.getBlockState(north2).isReplaceable()) {
                                    list.add(blockPos2.east().north());
                                 }
                              }

                              if (d > 0.0 && d2 > 0.0 && PlacementUtils.hasPlaceDirection(blockPos2.east().south(), true)) {
                                 BlockPos south2 = blockPos2.east().south();
                                 if (!((List)list).contains(south2) && mc.world.getBlockState(blockPos2.east().south()).isReplaceable()) {
                                    list.add(blockPos2.east().south());
                                 }
                              }
                           }
                        }

                        if (list.size() == 0) {
                           return;
                        }

                        Comparator comparator = Comparator.comparingDouble(arg -> PlayerUtils.distanceTo(((BlockPos) arg)));
                        ((List)list).sort(comparator);

                        for (int i4 = 0; i4 < list.size(); i4++) {
                           if (!(PlayerUtils.distanceTo((BlockPos)((List)list).get(i4)) > this.placeRange.getValue().floatValue())
                              && !mc.player.getBoundingBox().intersects(new Box((BlockPos)list.get(i4)))) {
                              if (i3 > this.placeNums.getValue().intValue()) {
                                 break;
                              }

                              if (mc.player.getMainHandStack().getItem() == Items.COBWEB) {
                                 PlacementUtils.canPlaceAt((BlockPos)list.get(i4), true, true);
                                 i3++;
                              } else if ((slotResult = InventoryUtils.findItemSlot(false, Items.COBWEB)).isFound()) {
                                 InventoryUtils.selectHotbarAndSave(slotResult.slot(), true);
                                 mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
                                 PlacementUtils.canPlaceAt((BlockPos)list.get(i4), true, true);
                                 InventoryUtils.restoreHotbarSlot();
                                 i3++;
                              } else {
                                 int i5 = InventoryUtils.findSlotIncludingOffhand(Items.COBWEB);
                                 if (i5 != -1) {
                                    InventoryUtils.swapWithSelectedSlot(i5);
                                    CloseHandledScreenC2SPacket closeHandledScreenC2SPacket3 = new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId);
                                    mc.getNetworkHandler().sendPacket(closeHandledScreenC2SPacket3);
                                    PlacementUtils.canPlaceAt((BlockPos)((List)list).get(i4), true, true);
                                    InventoryUtils.swapWithSelectedSlot(i5);
                                    i3++;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.lastPlaceTime.clear();
   }

   @Override
   public void onEnable() {
      this.lastPlaceTime.clear();
   }

   public void placeWebAt(BlockPos pos) {
      SlotResult slotResult = InventoryUtils.findItems(Items.COBWEB);
      if (mc.player.getMainHandStack().getItem() == Items.COBWEB) {
         PlacementUtils.canPlaceAt(pos, true, true);
      } else if ((slotResult = InventoryUtils.findItemSlot(false, Items.COBWEB)).isFound()) {
         InventoryUtils.selectHotbarAndSave(slotResult.slot(), true);
         mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
         PlacementUtils.canPlaceAt(pos, true, true);
         InventoryUtils.restoreHotbarSlot();
      } else {
         int i = InventoryUtils.findSlotIncludingOffhand(Items.COBWEB);
         if (i != -1) {
            InventoryUtils.swapWithSelectedSlot(i);
            mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
            PlacementUtils.canPlaceAt(pos, true, true);
            InventoryUtils.swapWithSelectedSlot(i);
         }
      }
   }

   public WebAura() {
      super("WebAura", "自动放置蜘蛛网", ModuleCategory.COMBAT);
      this.setDescription("蜘蛛网光环");
   }
}
