package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.managers.KitManager;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.ContainerSlotUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.chunk.WorldChunk;
public class ShulkerSteal extends Module {
   public NumberSetting range = new NumberSetting("Range", "检测距离", 6.0F, 1.0F, 8.0F);
   public GroupSetting invSort = new GroupSetting("InvSort", "背包整理");
   public BooleanSetting startInvSort = new BooleanSetting("StartInvSort", "补给前进行背包整理", new GroupExpandedVisibility(this.invSort), true);
   public BooleanSetting endInvSort = new BooleanSetting("EndInvSort", "补给后进行背包整理", new GroupExpandedVisibility(this.invSort), true);
   public BooleanSetting mergeInc = new BooleanSetting("MergeInc", "背包合并", new GroupExpandedVisibility(this.invSort), true);
   public BooleanSetting throwOther = new BooleanSetting("ThrowOther", "丢弃其它", true);
   public NumberSetting resetDelay = new NumberSetting("ResetDelay", "重置延迟", 10, 0, 100);
   public NumberSetting openWait = new NumberSetting("OpenWait", "开箱等待", 1, 0, 20);
   public GroupSetting render = new GroupSetting("Render", "Contains all of the settings relating to target rendering.");
   public BooleanSetting enable = new BooleanSetting("Enable", "开启渲染", new GroupExpandedVisibility(this.render), false);
   public ColorSetting fillColor = new ColorSetting("FillColor", "面渲染", new GroupExpandedVisibility(this.render), ColorUtil.getLightBlue40());
   public ColorSetting outlineColor = new ColorSetting("OutlineColor", "线条渲染", new GroupExpandedVisibility(this.render), ColorUtil.getLightBlue120());
   public static BlockPos pos = null;
   public int openWaitTicks = 0;
   public Stopwatch stopwatch = new Stopwatch();
   public boolean sortStarted = false;
   public ConcurrentHashMap<BlockPos, Stopwatch> stopwatches = new ConcurrentHashMap<>();

   public static List getLoadedChunks() {
      ArrayList list = new ArrayList();
      int i = -30;

      do {
         for (int i2 = -30; i2 <= 30; i2++) {
            WorldChunk worldChunk = mc.world.getChunkManager().getWorldChunk((int)mc.player.getX() / 16 + i, (int)mc.player.getZ() / 16 + i2);
            if (worldChunk != null) {
               list.add(worldChunk);
            }
         }
      } while (++i <= 30);

      return list;
   }

   public void mergeInventoryStacks() {
      int i = 9;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (!stack.isEmpty()) {
            for (int i2 = i + 1; i2 < 36; i2++) {
               ItemStack stack2 = mc.player.getInventory().getStack(i2);
               if (stack2.getItem().equals(stack.getItem())) {
                  if (i2 == i + 1) {
                     if (this.mergeInc.getValue() && stack.getCount() < stack.getMaxCount() && stack.getCount() + stack2.getCount() <= stack.getMaxCount()) {
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                     }
                  } else if (!this.mergeInc.getValue() || stack.getCount() >= stack.getMaxCount()) {
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i + 1), 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                  } else if (stack.getCount() + stack2.getCount() <= stack.getMaxCount()) {
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                  } else {
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i + 1), 0, SlotActionType.PICKUP, mc.player);
                     ClientPlayerInteractionManager interactionManager = mc.interactionManager;
                     int i3 = mc.player.currentScreenHandler.syncId;
                     int i4 = ContainerSlotUtils.getContainerSlot(i2);
                     ClientPlayerEntity player = mc.player;
                     SlotActionType PICKUP = SlotActionType.PICKUP;
                     byte b = 0;
                     int i5 = i4;
                     int i6 = i3;
                     interactionManager.clickSlot(i6, i5, b, PICKUP, player);
                  }
               }
            }
         }
      } while (++i < 36);
   }

   @EventHandler(priority = -1)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld() && !((ShulkerSupply)GGBoyClient.moduleManager.getModule(ShulkerSupply.class)).isEnabled()) {
         if (KitManager.map.isEmpty()) {
            pos = null;
            this.sendInfoMessage("请先用kit指令保存一套kit");
            this.setEnabled(false);
            return;
         }

         if (pos != null && PlayerUtils.eyeDistanceTo(pos) > this.range.getValue().floatValue()) {
            pos = null;
            return;
         }

         if (!this.stopwatches.isEmpty()) {
            Iterator iterator = this.stopwatches.keySet().iterator();

            while (iterator.hasNext()) {
               BlockPos pos2 = (BlockPos)iterator.next();
               if (((Stopwatch)this.stopwatches.get(pos2)).hasPassed(this.resetDelay.getValue().longValue() * 500L)) {
                  this.stopwatches.remove(pos2);
               }
            }
         }

         if (pos == null) {
            ArrayList list = new ArrayList();
            Iterator iterator2 = getLoadedChunks().iterator();

            while (iterator2.hasNext()) {
               WorldChunk worldChunk = (WorldChunk)iterator2.next();
               list.addAll(worldChunk.getBlockEntities().values());
            }

            for (BlockEntity blockEntity : (Iterable<BlockEntity>) (list)) {
               if (blockEntity instanceof ShulkerBoxBlockEntity
                  && PlayerUtils.eyeDistanceTo(blockEntity.getPos()) < this.range.getValue().floatValue()
                  && !this.stopwatches.containsKey(blockEntity.getPos())) {
                  BlockPos pos3 = blockEntity.getPos();
                  if (this.isShulkerOpenable(pos3)) {
                     pos = blockEntity.getPos();
                     break;
                  }
               }
            }
         }

         if (pos == null) {
            this.sortStarted = false;
            return;
         }

         if (mc.currentScreen instanceof ShulkerBoxScreen) {
            if (this.openWaitTicks < this.openWait.getValue().intValue()) {
               this.openWaitTicks++;
               return;
            }

            int i;
            int i2;
            this.sortStarted = false;
            i2 = mc.player.currentScreenHandler.slots.size();
            this.stopwatches.put(pos, new Stopwatch());
            pos = null;
            i = 26;
            label332:
            if (!mc.player.currentScreenHandler.slots.get(i).getStack().isEmpty()) {
               SlotActionType slotActionType;
               byte b;
               int i3;
               int i4;
               ClientPlayerInteractionManager clientPlayerInteractionManager;
               label466: {
                  label546: {
                     ItemStack stack = mc.player.currentScreenHandler.slots.get(i).getStack();
                     Item item = stack.getItem();
                     String string = item.getName().getString();
                     int i5 = InventoryUtils.findItems(item).count();
                     if (item != Items.POTION && item != Items.SPLASH_POTION && item != Items.LINGERING_POTION) {
                        if (KitManager.map.containsKey(string) && (Integer)KitManager.map.get(string) - i5 > 0) {
                           if (i5 % stack.getMaxCount() == 0) {
                              if (this.hasEmptyInventorySlot()) {
                                 break label546;
                              }
                           } else {
                              ItemStack stack2;
                              int i6;
                              int i7;
                              if (i5 + stack.getCount() > (Integer)KitManager.map.get(string)) {
                                 int i8 = 27;
                                 if (27 >= i2) {
                                    break label332;
                                 }

                                 label422: {
                                    if (mc.player.currentScreenHandler.slots.get(27).getStack().getItem() == item) {
                                       i7 = mc.player.currentScreenHandler.slots.get(27).getStack().getCount();
                                       i6 = 27;
                                       if (++i8 >= i2) {
                                          break label422;
                                       }

                                       if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == item
                                          && mc.player.currentScreenHandler.slots.get(i8).getStack().getCount() < i7) {
                                          i7 = mc.player.currentScreenHandler.slots.get(i8).getStack().getCount();
                                          i6 = i8;

                                          do {
                                             if (++i8 >= i2) {
                                                break label422;
                                             }
                                          } while (
                                             mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() != item
                                                || mc.player.currentScreenHandler.slots.get(i8).getStack().getCount() >= i7
                                          );
                                       } else {
                                          do {
                                             if (++i8 >= i2) {
                                                break label422;
                                             }
                                          } while (
                                             mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() != item
                                                || mc.player.currentScreenHandler.slots.get(i8).getStack().getCount() >= i7
                                          );
                                       }
                                    } else {
                                       do {
                                          if (++i8 >= i2) {
                                             break label332;
                                          }
                                       } while (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() != item);
                                    }

                                    outerLoop:
                                    while (true) {
                                       i7 = mc.player.currentScreenHandler.slots.get(i8).getStack().getCount();
                                       i6 = i8;

                                       while (++i8 < i2) {
                                          if (mc.player.currentScreenHandler.slots.get(i8).getStack().getItem() == item
                                             && (i6 == -1 || mc.player.currentScreenHandler.slots.get(i8).getStack().getCount() < i7)) {
                                             continue outerLoop;
                                          }
                                       }

                                       if (i6 == -1) {
                                          break label332;
                                       }
                                       break;
                                    }
                                 }

                                 stack2 = stack;
                              } else {
                                 if (this.hasEmptyInventorySlot()) {
                                    break label546;
                                 }

                                 int i9 = 27;
                                 if (i9 >= i2) {
                                    break label332;
                                 }

                                 label451: {
                                    if (mc.player.currentScreenHandler.slots.get(i9).getStack().getItem() == item) {
                                       i7 = mc.player.currentScreenHandler.slots.get(i9).getStack().getCount();
                                       i6 = i9;

                                       do {
                                          if (++i9 >= i2) {
                                             break label451;
                                          }
                                       } while (
                                          mc.player.currentScreenHandler.slots.get(i9).getStack().getItem() != item
                                             || mc.player.currentScreenHandler.slots.get(i9).getStack().getCount() >= i7
                                       );
                                    } else {
                                       do {
                                          if (++i9 >= i2) {
                                             break label332;
                                          }
                                       } while (mc.player.currentScreenHandler.slots.get(i9).getStack().getItem() != item);
                                    }

                                    outerLoop2:
                                    while (true) {
                                       i7 = mc.player.currentScreenHandler.slots.get(i9).getStack().getCount();
                                       i6 = i9;

                                       while (++i9 < i2) {
                                          if (mc.player.currentScreenHandler.slots.get(i9).getStack().getItem() == item
                                             && (i6 == -1 || mc.player.currentScreenHandler.slots.get(i9).getStack().getCount() < i7)) {
                                             continue outerLoop2;
                                          }
                                       }

                                       if (i6 == -1) {
                                          break label332;
                                       }
                                       break;
                                    }
                                 }

                                 stack2 = stack;
                              }

                              if (stack2.getCount() + i7 <= stack.getMaxCount()) {
                                 break label546;
                              }

                              mc.interactionManager
                                 .clickSlot(mc.player.currentScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                              mc.interactionManager
                                 .clickSlot(mc.player.currentScreenHandler.syncId, i6, 0, SlotActionType.PICKUP, mc.player);
                              mc.interactionManager
                                 .clickSlot(mc.player.currentScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                              if (!this.throwOther.getValue()) {
                                 break label332;
                              }
                           }
                        }
                     } else {
                        List list2 = InventoryUtils.getPotionEffects(stack);
                        if (list2.size() > 0) {
                           for (StatusEffectInstance statusEffectInstance : (Iterable<StatusEffectInstance>) (list2)) {
                              string = string + "-" + statusEffectInstance.getEffectType().value().getName().getString() + "-" + (statusEffectInstance.getAmplifier() + 1);
                           }
                        }

                        if (!KitManager.map.containsKey(string)) {
                           break label332;
                        }

                        int i10;
                        label369: {
                           i10 = 0;
                           int i11 = 0;
                           ItemStack stack3 = mc.player.getInventory().getStack(i11);
                           Item item2 = stack3.getItem();
                           if (item2 != Items.POTION && item2 != Items.SPLASH_POTION && item2 != Items.LINGERING_POTION) {
                              stack3 = mc.player.getInventory().getStack(++i11);
                              item2 = stack3.getItem();
                              if (item2 != Items.POTION && item2 != Items.SPLASH_POTION && item2 != Items.LINGERING_POTION) {
                                 do {
                                    if (++i11 >= 36) {
                                       break label369;
                                    }

                                    stack3 = mc.player.getInventory().getStack(i11);
                                    item2 = stack3.getItem();
                                 } while (item2 != Items.POTION && item2 != Items.SPLASH_POTION && item2 != Items.LINGERING_POTION);
                              }
                           }

                           outerLoop3:
                           while (true) {
                              if (InventoryUtils.getPotionEffects(stack3).equals(list2)) {
                                 i10++;
                              }

                              do {
                                 if (++i11 >= 36) {
                                    break outerLoop3;
                                 }

                                 stack3 = mc.player.getInventory().getStack(i11);
                                 item2 = stack3.getItem();
                              } while (item2 != Items.POTION && item2 != Items.SPLASH_POTION && item2 != Items.LINGERING_POTION);
                           }
                        }

                        if (i10 < (Integer)KitManager.map.get(string)) {
                           if (!this.hasEmptyInventorySlot()) {
                              break label332;
                           }
                           break label546;
                        }
                     }

                     slotActionType = SlotActionType.THROW;
                     b = 1;
                     i3 = i;
                     i4 = mc.player.currentScreenHandler.syncId;
                     clientPlayerInteractionManager = mc.interactionManager;
                     break label466;
                  }

                  slotActionType = SlotActionType.QUICK_MOVE;
                  b = 0;
                  i3 = i;
                  i4 = mc.player.currentScreenHandler.syncId;
                  clientPlayerInteractionManager = mc.interactionManager;
               }

               clientPlayerInteractionManager.clickSlot(i4, i3, b, slotActionType, mc.player);
            }

            i--;

            outerLoop4:
            do {
               if (!mc.player.currentScreenHandler.slots.get(i).getStack().isEmpty()) {
                  SlotActionType slotActionType2;
                  byte b2;
                  int i12;
                  int i13;
                  ClientPlayerInteractionManager clientPlayerInteractionManager2;
                  label315: {
                     label547: {
                        ItemStack stack4 = mc.player.currentScreenHandler.slots.get(i).getStack();
                        Item item3 = stack4.getItem();
                        String string2 = item3.getName().getString();
                        int i14 = InventoryUtils.findItems(item3).count();
                        if (item3 != Items.POTION && item3 != Items.SPLASH_POTION && item3 != Items.LINGERING_POTION) {
                           if (KitManager.map.containsKey(string2) && (Integer)KitManager.map.get(string2) - i14 > 0) {
                              if (i14 % stack4.getMaxCount() == 0) {
                                 if (this.hasEmptyInventorySlot()) {
                                    break label547;
                                 }
                              } else {
                                 int i15;
                                 int i16;
                                 ItemStack stack5;
                                 if (i14 + stack4.getCount() > (Integer)KitManager.map.get(string2)) {
                                    int i17 = 27;
                                    if (27 >= i2) {
                                       continue;
                                    }

                                    label286: {
                                       if (mc.player.currentScreenHandler.slots.get(27).getStack().getItem() == item3) {
                                          i16 = mc.player.currentScreenHandler.slots.get(27).getStack().getCount();
                                          i15 = 27;

                                          do {
                                             if (++i17 >= i2) {
                                                break label286;
                                             }
                                          } while (
                                             mc.player.currentScreenHandler.slots.get(i17).getStack().getItem() != item3
                                                || mc.player.currentScreenHandler.slots.get(i17).getStack().getCount() >= i16
                                          );
                                       } else {
                                          do {
                                             if (++i17 >= i2) {
                                                continue outerLoop4;
                                             }
                                          } while (mc.player.currentScreenHandler.slots.get(i17).getStack().getItem() != item3);
                                       }

                                       outerLoop5:
                                       while (true) {
                                          i16 = mc.player.currentScreenHandler.slots.get(i17).getStack().getCount();
                                          i15 = i17;

                                          while (++i17 < i2) {
                                             if (mc.player.currentScreenHandler.slots.get(i17).getStack().getItem() == item3
                                                && (i15 == -1 || mc.player.currentScreenHandler.slots.get(i17).getStack().getCount() < i16)) {
                                                continue outerLoop5;
                                             }
                                          }

                                          if (i15 == -1) {
                                             continue outerLoop4;
                                          }
                                          break;
                                       }
                                    }

                                    stack5 = stack4;
                                 } else {
                                    label535: {
                                       if (this.hasEmptyInventorySlot()) {
                                          break label547;
                                       }

                                       for (int i18 = 27; i18 < i2; i18++) {
                                          if (mc.player.currentScreenHandler.slots.get(i18).getStack().getItem() == item3) {
                                             outerLoop6:
                                             while (true) {
                                                i16 = mc.player.currentScreenHandler.slots.get(i18).getStack().getCount();
                                                i15 = i18;

                                                while (++i18 < i2) {
                                                   if (mc.player.currentScreenHandler.slots.get(i18).getStack().getItem() == item3
                                                      && (i15 == -1 || mc.player.currentScreenHandler.slots.get(i18).getStack().getCount() < i16)) {
                                                      continue outerLoop6;
                                                   }
                                                }

                                                if (i15 == -1) {
                                                   continue outerLoop4;
                                                }

                                                stack5 = stack4;
                                                break label535;
                                             }
                                          }
                                       }
                                       continue;
                                    }
                                 }

                                 if (stack5.getCount() + i16 <= stack4.getMaxCount()) {
                                    break label547;
                                 }

                                 mc.interactionManager
                                    .clickSlot(mc.player.currentScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                                 mc.interactionManager
                                    .clickSlot(mc.player.currentScreenHandler.syncId, i15, 0, SlotActionType.PICKUP, mc.player);
                                 mc.interactionManager
                                    .clickSlot(mc.player.currentScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                                 if (!this.throwOther.getValue()) {
                                    continue;
                                 }
                              }
                           }
                        } else {
                           List list3 = InventoryUtils.getPotionEffects(stack4);
                           if (list3.size() > 0) {
                              for (StatusEffectInstance statusEffectInstance2 : (Iterable<StatusEffectInstance>) (list3)) {
                                 string2 = string2 + "-" + statusEffectInstance2.getEffectType().value().getName().getString() + "-" + (statusEffectInstance2.getAmplifier() + 1);
                              }
                           }

                           if (!KitManager.map.containsKey(string2)) {
                              continue;
                           }

                           int i19 = 0;
                           int i20 = 0;

                           do {
                              ItemStack stack6 = mc.player.getInventory().getStack(i20);
                              Item item4 = stack6.getItem();
                              if ((item4 == Items.POTION || item4 == Items.SPLASH_POTION || item4 == Items.LINGERING_POTION)
                                 && InventoryUtils.getPotionEffects(stack6).equals(list3)) {
                                 i19++;
                              }
                           } while (++i20 < 36);

                           if (i19 < (Integer)KitManager.map.get(string2)) {
                              if (!this.hasEmptyInventorySlot()) {
                                 continue;
                              }
                              break label547;
                           }
                        }

                        slotActionType2 = SlotActionType.THROW;
                        b2 = 1;
                        i12 = i;
                        i13 = mc.player.currentScreenHandler.syncId;
                        clientPlayerInteractionManager2 = mc.interactionManager;
                        break label315;
                     }

                     slotActionType2 = SlotActionType.QUICK_MOVE;
                     b2 = 0;
                     i12 = i;
                     i13 = mc.player.currentScreenHandler.syncId;
                     clientPlayerInteractionManager2 = mc.interactionManager;
                  }

                  clientPlayerInteractionManager2.clickSlot(i13, i12, b2, slotActionType2, mc.player);
               }
            } while (--i >= 0);

            if (this.endInvSort.getValue()) {
               this.mergeInventoryStacks();
            }

            mc.currentScreen.close();
         } else if (pos != null && mc.world.getBlockState(pos).getBlock() instanceof ShulkerBoxBlock) {
            PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.PRESS_SHIFT_KEY));
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
            PlacementUtils.interactBlock(pos, PlayerUtils.getClosestFacing(pos), true, Hand.MAIN_HAND, SwingMode.All);
            if (this.startInvSort.getValue() && !this.sortStarted) {
               this.sortStarted = true;
               this.mergeInventoryStacks();
            }

            this.openWaitTicks = 0;
         } else {
            pos = null;
         }
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         ;
      }
   }

   public ShulkerSteal() {
      super("ShulkerSteal", "从别人放置的潜影盒拿取物资", ModuleCategory.COMBAT);
      String s = "潜影盒偷窃";
      this.setDescription(s);
   }

   public boolean isShulkerOpenable(BlockPos pos2) {
      BlockState state = mc.world.getBlockState(pos2);
      if (!(state.getBlock() instanceof ShulkerBoxBlock)) {
         return false;
      } else {
         Direction direction = state.get(ShulkerBoxBlock.FACING);
         return mc.world.getBlockState(pos2.offset(direction)).getBlock().asItem() == Items.AIR
            && mc.world.getBlockState(pos2.offset(direction)).isReplaceable();
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.enable.getValue() && pos != null) {
         RenderUtils.queueFilledBox(event.getMatrices(), new Box(pos), this.fillColor.getColor());
         RenderUtils.queueBoxOutline(event.getMatrices(), new Box(pos), this.outlineColor.getColor());
      }
   }

   public boolean hasEmptyInventorySlot() {
      int i = 0;

      while (!mc.player.getInventory().getStack(i).isEmpty()) {
         if (++i >= 36) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void onEnable() {
      pos = null;
      this.stopwatch.reset();
      this.openWaitTicks = 0;
      this.sortStarted = false;
   }
}
