package me.ggboy.modules.misc;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.GoalXZ;
import baritone.process.ElytraProcess;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.SettingChangedEvent;
import me.ggboy.events.impl.TotemPopEvent;
import me.ggboy.managers.PathManagerProvider;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.BaritoneHelperItem;
import me.ggboy.modules.modes.BaritoneHelperState;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.movement.OffFireWork;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.network.PacketUtils;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.ArmorSlot;
import me.ggboy.utils.player.FoodType;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.NameUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.player.SlotResult;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
public class BaritoneHelper extends Module {
   public StringSetting seed = new StringSetting("Seed", "seed", "");
   public NumberSetting lockLook = new NumberSetting("LockLook", "起飞时的视角锁定时间", 0, 0, 10);
   public NumberSetting targetX = new NumberSetting("targetX", "目标X坐标", 0, -5000000, 5000000);
   public NumberSetting targetY = new NumberSetting("targetY", "目标Y坐标", 0, -500, 500);
   public NumberSetting targetZ = new NumberSetting("targetZ", "目标Z坐标", 0, -5000000, 5000000);
   public NumberSetting elytraDamage = new NumberSetting("ElytraDamage", "鞘翅低于此耐久度进行修补", 20, 5, 100);
   public NumberSetting fireWorkSlot = new NumberSetting("FireWorkSlot", "烟花槽位", 0, 0, 8);
   public NumberSetting foodSlot = new NumberSetting("FoodSlot", "食物槽位", 0, 0, 8);
   public GroupSetting fix = new GroupSetting("Fix", "修复设置");
   public BooleanSetting fixElytra = new BooleanSetting("FixElytra", "Enable", "修复鞘翅", new GroupExpandedVisibility(this.fix), true);
   public NumberSetting xPDelay = new NumberSetting("XPDelay", "经验瓶延迟", new GroupExpandedVisibility(this.fix), 0, 0, 60);
   public ModeSetting swingMode = new ModeSetting(
      "SwingMode", "挥手", new GroupExpandedVisibility(this.fix), SwingMode.All.name(), (String[])Arrays.stream(SwingMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public GroupSetting supply = new GroupSetting("Supply", "补给设置");
   public BooleanSetting supplyEnable = new BooleanSetting("SupplyEnable", "Enable", "", new GroupExpandedVisibility(this.supply), true);
   public NumberSetting openWait = new NumberSetting("openWait", "开箱等待", new GroupExpandedVisibility(this.supply), 5, 0, 50);
   public GroupSetting fireWorkCate = new GroupSetting("FireWorkCate", "烟花补给", new GroupExpandedVisibility(this.supply));
   public BooleanSetting fwSupplyEnable = new BooleanSetting("fwSupplyEnable", "Enable", "是否开启烟花补给", new GroupExpandedVisibility(this.fireWorkCate), true);
   public NumberSetting fireWorks = new NumberSetting("FireWorks", "烟花数量低于此值开始补给,为0则不补给", new GroupExpandedVisibility(this.fireWorkCate), 20, 10, 64);
   public NumberSetting supFireWorks = new NumberSetting("SupFireWorks", "烟花补给数量", new GroupExpandedVisibility(this.fireWorkCate), 640, 0, 2300);
   public GroupSetting xPCate = new GroupSetting("XPCate", "经验瓶补给", new GroupExpandedVisibility(this.supply));
   public BooleanSetting xpSupplyEnable = new BooleanSetting("xpSupplyEnable", "Enable", "是否开启XP补给", new GroupExpandedVisibility(this.xPCate), true);
   public NumberSetting xPS = new NumberSetting("XPS", "经验瓶数量低于此值开始补给,为0则不补给", new GroupExpandedVisibility(this.xPCate), 0, 0, 64);
   public NumberSetting supXps = new NumberSetting("SupXps", "XP补给数量", new GroupExpandedVisibility(this.xPCate), 128, 0, 2300);
   public GroupSetting totemCate = new GroupSetting("TotemCate", "图腾补给", new GroupExpandedVisibility(this.supply));
   public BooleanSetting ttSupplyEnable = new BooleanSetting("ttSupplyEnable", "Enable", "是否开启图腾补给", new GroupExpandedVisibility(this.totemCate), true);
   public NumberSetting totems = new NumberSetting("Totems", "图腾数量低于此值开始补给,为0则不补给", new GroupExpandedVisibility(this.totemCate), 3, 0, 10);
   public NumberSetting supTotems = new NumberSetting("SupTotems", "图腾补给数量", new GroupExpandedVisibility(this.totemCate), 3, 0, 36);
   public GroupSetting foodCate = new GroupSetting("FoodCate", "食物补给", new GroupExpandedVisibility(this.supply));
   public BooleanSetting fdSupplyEnable = new BooleanSetting("fdSupplyEnable", "Enable", "是否开启食物补给", new GroupExpandedVisibility(this.foodCate), true);
   public ModeSetting foodtypes = new ModeSetting(
      "Foodtypes",
      "食物类型",
      new GroupExpandedVisibility(this.foodCate),
      FoodType.Gcarrot.name(),
      (String[])Arrays.stream(FoodType.values()).map(Enum::name).toArray(String[]::new)
   );
   public NumberSetting foods = new NumberSetting("Foods", "食物数量低于此值开始补给", new GroupExpandedVisibility(this.foodCate), 0, 0, 64);
   public NumberSetting supFoods = new NumberSetting("SupFoods", "食物补给数量", new GroupExpandedVisibility(this.foodCate), 64, 0, 2300);
   public GroupSetting autoLog = new GroupSetting("AutoLog", "自动退出游戏");
   public BooleanSetting logEnable = new BooleanSetting("LogEnable", "Enable", "", new GroupExpandedVisibility(this.autoLog), true);
   public BooleanSetting pop = new BooleanSetting("Pop", "炸一个totem就log", new GroupExpandedVisibility(this.autoLog), true);
   public NumberSetting logFireWork = new NumberSetting("LogFireWork", "烟花数量低于此值退出游戏", new GroupExpandedVisibility(this.autoLog), 2, 0, 64);
   public NumberSetting logTotems = new NumberSetting("LogTotems", "图腾数量低于此值退出游戏", new GroupExpandedVisibility(this.autoLog), 2, 0, 10);
   public GroupSetting armorSwap = new GroupSetting("ArmorSwap", "盔甲切换设置");
   public BooleanSetting armorSwapEnable = new BooleanSetting("ArmorSwapEnable", "Enable", "启用盔甲切换", new GroupExpandedVisibility(this.armorSwap), false);
   public NumberSetting swapDelay = new NumberSetting("SwapDelay", "切换间隔", new GroupExpandedVisibility(this.armorSwap), 8, 0, 100);
   public BooleanSetting sneak = new BooleanSetting("Sneak", "下蹲", new GroupExpandedVisibility(this.armorSwap), false);
   public ElytraProcess elytraProcess;
   public BaritoneHelperState baritoneHelperState;
   public BaritoneHelperItem baritoneHelperItem;
   public boolean needStartPath = false;
   public boolean pathStarted = false;
   public boolean pathResetDone = false;
   public boolean needXpSupply = true;
   public boolean needFoodSupply = true;
   public boolean needFireworkSupply = true;
   public boolean needTotemSupply = true;
   public boolean needArmorSupply = true;
   public BlockPos pos = null;
   public boolean groundedForSupply = false;
   public int supplyBoxSlot = -1;
   public boolean supplyScreenOpen = false;
   public boolean boxPlaced = false;
   public Stopwatch stopwatch = new Stopwatch();
   public int xpThrowTicks = 0;
   public boolean supplyAnnounced = false;
   public Stopwatch stopwatch2 = new Stopwatch();
   public float savedPitch = -999.0F;
   public boolean elytraSwapPending = false;
   private final Object2IntMap map = new Object2IntOpenHashMap();
   public Stopwatch stopwatch3 = new Stopwatch();

   public void handleSupply(Item item) {
      if (!this.supplyAnnounced) {
         this.supplyAnnounced = true;
         this.sendMessage("补给:" + item.getName().getString());
      }

      if (this.supplyScreenOpen) {
         if (mc.currentScreen instanceof ShulkerBoxScreen || mc.currentScreen instanceof GenericContainerScreen) {
            mc.player.closeHandledScreen();
         }

         if (mc.world.getBlockState(this.pos).getBlock() == Blocks.AIR) {
            PathManagerProvider.getPathManager().cancelPathing();
            if (mc.player.isOnGround()) {
               boolean flag = true;
               Iterable entities = mc.world.getEntities();
               Iterator iterator = entities.iterator();

               while (iterator.hasNext()) {
                  Entity entity = (Entity)iterator.next();
                  if (entity instanceof ItemEntity arg
                     && !entity.isRemoved()
                     && PlayerUtils.distanceTo(entity) < 20.0
                     && (
                        arg.getStack().getItem() == Items.ENDER_CHEST
                           || arg.getStack().getItem() instanceof BlockItem arg2 && arg2.getBlock() instanceof ShulkerBoxBlock
                     )) {
                     flag = false;
                     BlockPos blockPos = entity.getBlockPos();
                     mc.player.setYaw((float)AngleUtils.getYawTo(blockPos));
                     mc.player.setPitch((float)AngleUtils.getPitchTo(blockPos));
                     mc.options.forwardKey.setPressed(true);
                     break;
                  }
               }

               if (flag) {
                  mc.options.forwardKey.setPressed(false);
                  this.resetSupplyState();
                  this.resetPathFlags();
                  this.baritoneHelperState = BaritoneHelperState.MOVE;
                  this.stopwatch2.reset();
                  this.supplyAnnounced = false;
                  PathManagerProvider.getPathManager().cancelPathing();
               }

               return;
            }
         } else if (!this.boxPlaced) {
            this.mineSupplyBox(this.pos);
         }
      } else if (mc.currentScreen instanceof ShulkerBoxScreen) {
         if (!this.stopwatch3.hasPassed(100L * this.openWait.getValue().intValue())) {
            return;
         }

         if (this.hasEmptyInventorySlot() && InventoryUtils.findItems(item).count() < this.getSupplyTargetCount(item)) {
            if (InventoryUtils.findItems(item).count() > this.getSupplyMinCount(item)) {
               this.supplyScreenOpen = true;
               mc.player.closeHandledScreen();
            } else {
               int i = 0;
               if (this.hasEmptyInventorySlot() && InventoryUtils.findItems(item).count() < this.getSupplyTargetCount(item)) {
                  if (mc.player.currentScreenHandler.slots.get(i).getStack().getItem() == item) {
                     mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                  }

                  i++;

                  while (this.hasEmptyInventorySlot() && InventoryUtils.findItems(item).count() < this.getSupplyTargetCount(item)) {
                     if (mc.player.currentScreenHandler.slots.get(i).getStack().getItem() == item) {
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                     }

                     if (++i >= 27) {
                        break;
                     }
                  }
               }
            }
         } else if (item == Items.EXPERIENCE_BOTTLE && InventoryUtils.findItems(item).count() > 0) {
            this.supplyScreenOpen = true;
            mc.player.closeHandledScreen();
         } else if (item == Items.FIREWORK_ROCKET && InventoryUtils.findItems(item).count() > this.fireWorks.getValue().intValue()) {
            this.supplyScreenOpen = true;
            mc.player.closeHandledScreen();
         } else if (item == Items.TOTEM_OF_UNDYING && InventoryUtils.findItems(item).count() > this.totems.getValue().intValue()) {
            this.supplyScreenOpen = true;
            mc.player.closeHandledScreen();
         } else {
            if (item != this.getFoodItem() || InventoryUtils.findItems(item).count() <= this.foods.getValue().intValue()) {
               String s = item.getName().getString() + "补给失败！";
               this.disconnect(s);
               return;
            }

            this.supplyScreenOpen = true;
            mc.player.closeHandledScreen();
         }
      } else if (mc.currentScreen instanceof GenericContainerScreen) {
         if (!this.stopwatch3.hasPassed(100L * this.openWait.getValue().intValue())) {
            return;
         }

         if (!this.hasItemInShulker(item)) {
            label499: {
               int i2;
               int i3;
               label424: {
                  int i4;
                  int i5;
                  label500: {
                     i2 = mc.player.currentScreenHandler.slots.size();
                     i5 = 0;
                     ItemStack stack = mc.player.currentScreenHandler.getSlot(0).getStack();
                     if (stack.getItem() instanceof BlockItem arg3 && arg3.getBlock() instanceof ShulkerBoxBlock) {
                        ContainerComponent containerComponent = stack.get(DataComponentTypes.CONTAINER);
                        i4 = 0;
                        Iterator iterator2 = containerComponent.stream().toList().iterator();
                        if (iterator2.hasNext()) {
                           ItemStack stack2 = (ItemStack)iterator2.next();
                           if (stack2.getItem() == item) {
                              outerLoop:
                              while (true) {
                                 i4 += stack2.getCount();

                                 while (iterator2.hasNext()) {
                                    stack2 = (ItemStack)iterator2.next();
                                    if (stack2.getItem() == item) {
                                       continue outerLoop;
                                    }
                                 }

                                 if (i4 != 0 && i4 > -1) {
                                    int i6 = i4;
                                    i3 = 0;
                                    stack = mc.player.currentScreenHandler.getSlot(++i5).getStack();
                                    if (stack.getItem() instanceof BlockItem arg4 && arg4.getBlock() instanceof ShulkerBoxBlock) {
                                       containerComponent = stack.get(DataComponentTypes.CONTAINER);
                                       i4 = 0;
                                       iterator2 = containerComponent.stream().toList().iterator();

                                       outerLoop2:
                                       while (iterator2.hasNext()) {
                                          stack2 = (ItemStack)iterator2.next();
                                          if (stack2.getItem() == item) {
                                             outerLoop3:
                                             while (true) {
                                                i4 += stack2.getCount();

                                                while (iterator2.hasNext()) {
                                                   stack2 = (ItemStack)iterator2.next();
                                                   if (stack2.getItem() == item) {
                                                      continue outerLoop3;
                                                   }
                                                }

                                                if (i4 != 0 && i4 > i4) {
                                                   i6 = i4;
                                                   i3 = i5++;

                                                   while (true) {
                                                      stack = mc.player.currentScreenHandler.getSlot(i5).getStack();
                                                      if (stack.getItem() instanceof BlockItem arg5 && arg5.getBlock() instanceof ShulkerBoxBlock) {
                                                         containerComponent = stack.get(DataComponentTypes.CONTAINER);
                                                         i4 = 0;
                                                         iterator2 = containerComponent.stream().toList().iterator();

                                                         outerLoop4:
                                                         while (iterator2.hasNext()) {
                                                            stack2 = (ItemStack)iterator2.next();
                                                            if (stack2.getItem() == item) {
                                                               outerLoop5:
                                                               while (true) {
                                                                  i4 += stack2.getCount();

                                                                  while (iterator2.hasNext()) {
                                                                     stack2 = (ItemStack)iterator2.next();
                                                                     if (stack2.getItem() == item) {
                                                                        continue outerLoop5;
                                                                     }
                                                                  }

                                                                  if (i4 != 0 && i4 > i6) {
                                                                     break label500;
                                                                  }
                                                                  break outerLoop4;
                                                               }
                                                            }
                                                         }
                                                      }

                                                      if (++i5 >= 27) {
                                                         break label424;
                                                      }
                                                   }
                                                }
                                                break outerLoop2;
                                             }
                                          }
                                       }
                                    }

                                    outerLoop6:
                                    while (true) {
                                       if (++i5 >= 27) {
                                          break label424;
                                       }

                                       stack = mc.player.currentScreenHandler.getSlot(i5).getStack();
                                       if (stack.getItem() instanceof BlockItem arg6 && arg6.getBlock() instanceof ShulkerBoxBlock) {
                                          containerComponent = stack.get(DataComponentTypes.CONTAINER);
                                          i4 = 0;
                                          iterator2 = containerComponent.stream().toList().iterator();

                                          while (iterator2.hasNext()) {
                                             stack2 = (ItemStack)iterator2.next();
                                             if (stack2.getItem() == item) {
                                                outerLoop7:
                                                while (true) {
                                                   i4 += stack2.getCount();

                                                   while (iterator2.hasNext()) {
                                                      stack2 = (ItemStack)iterator2.next();
                                                      if (stack2.getItem() == item) {
                                                         continue outerLoop7;
                                                      }
                                                   }

                                                   if (i4 != 0 && i4 > i6) {
                                                      break label500;
                                                   }
                                                   continue outerLoop6;
                                                }
                                             }
                                          }
                                       }
                                    }
                                 }
                                 break;
                              }
                           } else {
                              outerLoop8:
                              while (iterator2.hasNext()) {
                                 stack2 = (ItemStack)iterator2.next();
                                 if (stack2.getItem() == item) {
                                    outerLoop9:
                                    while (true) {
                                       i4 += stack2.getCount();

                                       while (iterator2.hasNext()) {
                                          stack2 = (ItemStack)iterator2.next();
                                          if (stack2.getItem() == item) {
                                             continue outerLoop9;
                                          }
                                       }

                                       if (i4 != 0 && i4 > -1) {
                                          break label500;
                                       }
                                       break outerLoop8;
                                    }
                                 }
                              }
                           }
                        }
                     }

                     i5++;

                     outerLoop10:
                     while (true) {
                        stack = mc.player.currentScreenHandler.getSlot(i5).getStack();
                        if (stack.getItem() instanceof BlockItem arg7 && arg7.getBlock() instanceof ShulkerBoxBlock) {
                           ContainerComponent containerComponent2 = stack.get(DataComponentTypes.CONTAINER);
                           i4 = 0;
                           Iterator iterator3 = containerComponent2.stream().toList().iterator();

                           outerLoop11:
                           while (iterator3.hasNext()) {
                              ItemStack stack3 = (ItemStack)iterator3.next();
                              if (stack3.getItem() == item) {
                                 outerLoop12:
                                 while (true) {
                                    i4 += stack3.getCount();

                                    while (iterator3.hasNext()) {
                                       stack3 = (ItemStack)iterator3.next();
                                       if (stack3.getItem() == item) {
                                          continue outerLoop12;
                                       }
                                    }

                                    if (i4 != 0 && i4 > -1) {
                                       break outerLoop10;
                                    }
                                    break outerLoop11;
                                 }
                              }
                           }
                        }

                        if (++i5 >= 27) {
                           break label499;
                        }
                     }
                  }

                  outerLoop13:
                  while (true) {
                     int i7 = i4;
                     i3 = i5;

                     outerLoop14:
                     while (++i5 < 27) {
                        ItemStack stack4 = mc.player.currentScreenHandler.getSlot(i5).getStack();
                        if (stack4.getItem() instanceof BlockItem arg8 && arg8.getBlock() instanceof ShulkerBoxBlock) {
                           ContainerComponent containerComponent3 = stack4.get(DataComponentTypes.CONTAINER);
                           i4 = 0;
                           Iterator iterator4 = containerComponent3.stream().toList().iterator();

                           while (iterator4.hasNext()) {
                              ItemStack stack5 = (ItemStack)iterator4.next();
                              if (stack5.getItem() == item) {
                                 outerLoop15:
                                 while (true) {
                                    i4 += stack5.getCount();

                                    while (iterator4.hasNext()) {
                                       stack5 = (ItemStack)iterator4.next();
                                       if (stack5.getItem() == item) {
                                          continue outerLoop15;
                                       }
                                    }

                                    if (i4 != 0 && i4 > i7) {
                                       continue outerLoop13;
                                    }
                                    continue outerLoop14;
                                 }
                              }
                           }
                        }
                     }

                     if (i3 == -1) {
                        break label499;
                     }
                     break;
                  }
               }

               int i8 = -1;

               for (int i9 = 27; i9 < i2; i9++) {
                  if (mc.player.currentScreenHandler.slots.get(i9).getStack().getItem() == Items.AIR) {
                     i8 = i9;
                     break;
                  }
               }

               if (i8 == -1) {
                  this.disconnect("未找到空位，补给失败！！！");
                  return;
               }

               mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i3, 0, SlotActionType.PICKUP, mc.player);
               ClientPlayerEntity player = mc.player;
               SlotActionType PICKUP = SlotActionType.PICKUP;
               int i10 = mc.player.currentScreenHandler.syncId;
               mc.interactionManager.clickSlot(i10, i8, 0, PICKUP, player);
               ClientPlayerEntity player2 = mc.player;
               SlotActionType PICKUP2 = SlotActionType.PICKUP;
               int i11 = mc.player.currentScreenHandler.syncId;
               mc.interactionManager.clickSlot(i11, i3, 0, PICKUP2, player2);
               return;
            }

            if (item == Items.EXPERIENCE_BOTTLE) {
               this.needXpSupply = false;
            } else if (item == Items.TOTEM_OF_UNDYING) {
               this.needTotemSupply = false;
            } else if (item == Items.FIREWORK_ROCKET) {
               this.needFireworkSupply = false;
            } else if (item == this.getFoodItem()) {
               this.needArmorSupply = false;
            }

            this.supplyScreenOpen = true;
            mc.player.closeHandledScreen();
            return;
         }

         this.supplyScreenOpen = true;
         mc.player.closeHandledScreen();
      } else {
         if (this.supplyBoxSlot == -1) {
            this.supplyBoxSlot = this.findSupplyShulkerSlot(item);
         }

         if (this.supplyBoxSlot == -1) {
            int i12 = InventoryUtils.findItems(Items.ENDER_CHEST).slot();
            if (i12 == -1) {
               if (item == Items.EXPERIENCE_BOTTLE) {
                  this.needXpSupply = false;
               } else if (item == Items.TOTEM_OF_UNDYING) {
                  this.needTotemSupply = false;
               } else if (item == Items.FIREWORK_ROCKET) {
                  this.needFireworkSupply = false;
               } else if (item == this.getFoodItem()) {
                  this.needArmorSupply = false;
               }

               if (this.hasReadyFlightGear()) {
                  this.resetSupplyState();
                  this.resetPathFlags();
                  this.baritoneHelperState = BaritoneHelperState.MOVE;
                  this.stopwatch2.reset();
                  this.supplyAnnounced = false;
                  return;
               }

               this.disconnect("未找到末影箱，补给失败！！！");
               return;
            }

            this.supplyBoxSlot = i12;
         } else if (mc.player.isOnGround() && !this.groundedForSupply) {
            if (this.pos == null) {
               this.pos = new BlockPos(mc.player.getBlockX(), (int)Math.round(mc.player.getY()), mc.player.getBlockZ());
            }

            mc.player.jump();
         } else if (this.groundedForSupply) {
            if (mc.player.getMainHandStack().getItem() == Items.FIREWORK_ROCKET
               || mc.player.getMainHandStack().getItem() == Items.EXPERIENCE_BOTTLE) {
               int i13 = 0;

               do {
                  ItemStack stack6 = mc.player.getInventory().getStack(i13);
                  if (stack6.getItem() != Items.FIREWORK_ROCKET && stack6.getItem() != Items.EXPERIENCE_BOTTLE) {
                     InventoryUtils.selectHotbarSlot(i13);
                     break;
                  }
               } while (++i13 < 9);
            }

            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
            PlacementUtils.interactBlock(this.pos, PlayerUtils.getClosestFacing(this.pos), true, Hand.MAIN_HAND, SwingMode.All);
            this.stopwatch3.reset();
         } else if (this.pos != null && this.supplyBoxSlot != -1) {
            this.placeSupplyBox(this.supplyBoxSlot, this.pos);
         }
      }
   }

   public void prepareRepairPitch() {
      if (mc.player.fallDistance > 0.0F) {
         this.savedPitch = mc.player.getPitch();
         mc.player.setPitch(-89.0F);
         if (this.lockLook.getValue().intValue() != 0) {
            BaritoneAPI.getSettings().elytraFreeLook.value = 0;
         }

         this.stopwatch.reset();
         mc.player.jump();
         mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
         mc.player.startGliding();
         if (this.elytraSwapPending) {
            this.elytraSwapPending = false;
            ((OffFireWork)GGBoyClient.moduleManager.getModule(OffFireWork.class)).useFirework();
         }

         if (this.armorSwapEnable.getValue()) {
            this.stopwatch2.reset();
         }
      } else if (mc.player.isOnGround()) {
         mc.player.jump();
         this.elytraSwapPending = true;
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.logEnable.getValue()) {
            int i = InventoryUtils.findItems(Items.FIREWORK_ROCKET).count();
            int i2 = InventoryUtils.findItems(Items.TOTEM_OF_UNDYING).count();
            if (i < this.logFireWork.getValue().intValue()) {
               this.disconnect("烟花数量低于" + this.logFireWork.getValue().intValue() + "!!!");
               return;
            }

            if (i2 < this.logTotems.getValue().intValue()) {
               this.disconnect("图腾数量低于" + this.logTotems.getValue().intValue() + "!!!");
               return;
            }
         }

         if (this.stopwatch.hasPassed(1000L * this.lockLook.getValue().intValue()) && !(Boolean)BaritoneAPI.getSettings().elytraFreeLook.value) {
            BaritoneAPI.getSettings().elytraFreeLook.value = 1;
         }

         if (this.baritoneHelperState == BaritoneHelperState.MOVE) {
            this.equipElytraIfNeeded();
         }

         if (this.needsElytraRepair() && this.baritoneHelperState == BaritoneHelperState.MOVE && this.fixElytra.getValue()) {
            this.baritoneHelperState = BaritoneHelperState.FIX;
         }

         BaritoneHelperItem nextNeededSupply = this.getNextNeededSupply();
         if (nextNeededSupply != null && this.baritoneHelperState == BaritoneHelperState.MOVE && this.supplyEnable.getValue()) {
            this.baritoneHelperState = BaritoneHelperState.SUPPLY;
            this.baritoneHelperItem = nextNeededSupply;
         }

         switch (this.baritoneHelperState) {
            case SUPPLY:
               if (mc.player.isOnGround()) {
                  this.needStartPath = true;
                  this.pathStarted = true;
               }

               if (!this.needStartPath) {
                  if (!this.pathStarted) {
                     this.pathStarted = true;
                     PathManagerProvider.getPathManager().cancelPathing();
                  } else {
                     if (!mc.player.isGliding()) {
                        this.prepareRepairPitch();
                     }

                     if (!this.pathResetDone) {
                        this.pathResetDone = true;
                        PathManagerProvider.getPathManager().cancelPathing();
                        this.elytraProcess.onLostControl();
                        this.startGoalXZ(this.elytraProcess, new GoalXZ(mc.player.getBlockPos().getX(), mc.player.getBlockPos().getZ()));
                     }
                  }

                  return;
               }

               if (mc.player.isInLava()) {
                  this.disconnect("当前处于岩浆中，不适合补给！！");
                  return;
               }

               if (this.baritoneHelperItem == null) {
                  this.baritoneHelperItem = this.getTotemSupplyType();
               }

               if (this.baritoneHelperItem == null) {
                  this.disconnect("未知补给！！");
                  return;
               }

               switch (this.baritoneHelperItem) {
                  case XP:
                     this.handleSupply(Items.EXPERIENCE_BOTTLE);
                     return;
                  case FIREWORK:
                     this.handleSupply(Items.FIREWORK_ROCKET);
                     return;
                  case Totem:
                     Item TOTEM_OF_UNDYING = Items.TOTEM_OF_UNDYING;
                     this.handleSupply(TOTEM_OF_UNDYING);
                     return;
                  case FOOD:
                     this.handleSupply(this.getFoodItem());
                     return;
                  default:
                     return;
               }
            case MOVE:
               this.baritoneHelperItem = null;
               if (!mc.player.isGliding()) {
                  this.prepareRepairPitch();
               } else {
                  if (this.armorSwapEnable.getValue()) {
                     if ((Boolean)BaritoneAPI.getSettings().elytraAllowEmergencyLand.value) {
                        BaritoneAPI.getSettings().elytraAllowEmergencyLand.value = 0;
                     }

                     if (this.stopwatch2.hasPassed(this.swapDelay.getValue().intValue() * 100L)) {
                        this.stopwatch2.reset();
                        int i3 = this.findBestArmorSlot();
                        HotbarUtils.equipArmor(i3, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                        HotbarUtils.equipArmor(i3, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                        mc.player.stopGliding();
                     }
                  }

                  BlockPos pos = new BlockPos(
                     this.targetX.getValue().intValue(), this.targetY.getValue().intValue(), this.targetZ.getValue().intValue()
                  );
                  if (!this.elytraProcess.isActive() || this.elytraProcess.currentDestination() != null && !this.elytraProcess.currentDestination().equals(pos)) {
                     this.startBlockPosPath(this.elytraProcess, pos);
                  }
               }
               break;
            case FIX:
               if (mc.player.isOnGround()) {
                  this.needStartPath = true;
                  this.pathStarted = true;
               }

               if (!this.needStartPath) {
                  if (!this.pathStarted) {
                     this.pathStarted = true;
                     PathManagerProvider.getPathManager().cancelPathing();
                     return;
                  }

                  if (!this.pathResetDone) {
                     this.pathResetDone = true;
                     PathManagerProvider.getPathManager().cancelPathing();
                     this.elytraProcess.onLostControl();
                     this.startGoalXZ(this.elytraProcess, new GoalXZ(mc.player.getBlockPos().getX(), mc.player.getBlockPos().getZ()));
                     return;
                  }
               } else {
                  if (!this.hasMending(mc.player.getInventory().getArmorStack(2))) {
                     int i4 = 0;

                     do {
                        ItemStack stack = mc.player.getInventory().getStack(i4);
                        if (stack.getItem() == Items.ELYTRA && this.hasMending(stack) && stack.getMaxDamage() - stack.getDamage() < stack.getMaxDamage()) {
                           HotbarUtils.equipArmor(i4, ArmorSlot.CHESTPLATE, true);
                           return;
                        }
                     } while (++i4 < 36);

                     i4 = this.findBestElytraSlot();
                     if (i4 == -1) {
                        this.disconnect("没有满足飞行条件的鞘翅!!! ");
                        this.resetPathFlags();
                        return;
                     }

                     ItemStack stack2 = mc.player.getInventory().getStack(i4);
                     if (this.getDurabilityPercent(stack2) < this.elytraDamage.getValue().intValue()) {
                        this.disconnect("没有满足飞行条件的鞘翅!!! ");
                        this.resetPathFlags();
                        return;
                     }

                     HotbarUtils.equipArmor(i4, ArmorSlot.CHESTPLATE, true);
                     this.baritoneHelperState = BaritoneHelperState.MOVE;
                     this.stopwatch2.reset();
                     this.resetPathFlags();
                     return;
                  }

                  if (!mc.player.isOnGround()) {
                     return;
                  }

                  int i5 = InventoryUtils.findItems(Items.EXPERIENCE_BOTTLE).slot();
                  if (mc.player.getInventory().getArmorStack(2).getMaxDamage() - mc.player.getInventory().getArmorStack(2).getDamage()
                     < mc.player.getInventory().getArmorStack(2).getMaxDamage()) {
                     if (i5 == -1) {
                        int i6 = this.findBestElytraSlot();
                        if (this.getDurabilityPercent(mc.player.getInventory().getArmorStack(2)) <= this.elytraDamage.getValue().intValue()
                           && (i6 == -1 || this.getDurabilityPercent(mc.player.getInventory().getStack(i6)) <= this.elytraDamage.getValue().intValue())) {
                           if (this.supplyEnable.getValue()) {
                              if (this.needXpSupply && this.xpSupplyEnable.getValue()) {
                                 this.baritoneHelperItem = BaritoneHelperItem.XP;
                                 this.baritoneHelperState = BaritoneHelperState.SUPPLY;
                              } else if (this.hasReadyFlightGear()) {
                                 this.baritoneHelperState = BaritoneHelperState.MOVE;
                                 this.stopwatch2.reset();
                              } else {
                                 this.disconnect("无经验瓶和满足飞行条件的鞘翅！");
                              }
                           } else {
                              this.disconnect("没有满足飞行条件的鞘翅,没有开启补给功能!!! ");
                           }
                        } else {
                           this.baritoneHelperState = BaritoneHelperState.MOVE;
                           this.stopwatch2.reset();
                        }

                        this.resetPathFlags();
                        return;
                     }

                     if (this.xpThrowTicks < this.xPDelay.getValue().intValue()) {
                        this.xpThrowTicks++;
                        return;
                     }

                     this.xpThrowTicks = 0;
                     int i7 = mc.player.getInventory().selectedSlot;
                     if (i5 < 9 && i5 != i7) {
                        InventoryUtils.selectHotbarSlot(i5);
                     } else {
                        InventoryUtils.swapWithSelectedSlot(i5);
                     }

                     this.lookAtGroundBlock();
                     if (i5 < 9 && i5 != i7) {
                        InventoryUtils.selectHotbarSlot(i7);
                     } else {
                        InventoryUtils.swapWithSelectedSlot(i5);
                     }
                  } else {
                     int i8 = 0;

                     do {
                        ItemStack stack3 = mc.player.getInventory().getStack(i8);
                        if (stack3.getItem() == Items.ELYTRA && this.hasMending(stack3) && stack3.getMaxDamage() - stack3.getDamage() < stack3.getMaxDamage()) {
                           HotbarUtils.equipArmor(i8, ArmorSlot.CHESTPLATE, true);
                           return;
                        }
                     } while (++i8 < 36);

                     this.baritoneHelperState = BaritoneHelperState.MOVE;
                     this.stopwatch2.reset();
                     this.resetPathFlags();
                  }
               }
         }
      }
   }

   @EventHandler
   public void onSettingChanged(SettingChangedEvent event) {
      if (this.isInWorld()) {
         ;
      }
   }

   public BaritoneHelper() {
      super("BaritoneHelper", "baritone助手", ModuleCategory.MISCELLANEOUS);
      this.setDescription("Baritone助手");
   }

   public boolean hasReadyFlightGear() {
      SlotResult slotResult = InventoryUtils.findItems(Items.FIREWORK_ROCKET);
      if (slotResult.isFound() && slotResult.count() > this.fireWorks.getValue().intValue()) {
         int i = this.findBestElytraSlot();
         if (i != -1 && this.getDurabilityPercent(mc.player.getInventory().getStack(i)) > this.elytraDamage.getValue().intValue()
            || mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA
               && this.getDurabilityPercent(mc.player.getInventory().getArmorStack(2)) > this.elytraDamage.getValue().intValue()) {
            return true;
         }
      } else {
         int i2 = this.findBestElytraSlot();
         if ((i2 == -1 || this.getDurabilityPercent(mc.player.getInventory().getStack(i2)) <= this.elytraDamage.getValue().intValue())
            && mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA
            && this.getDurabilityPercent(mc.player.getInventory().getArmorStack(2)) > this.elytraDamage.getValue().intValue()) {
         }
      }

      return false;
   }

   private int getArmorProtectionScore(Object obj) {
      if (!(((ItemStack)obj).getItem() instanceof ArmorItem)) {
         return -1;
      } else {
         NameUtils.readEnchantments((ItemStack)obj, this.map);
         int i = 0 + NameUtils.getLevel(this.map, Enchantments.PROTECTION);
         i += NameUtils.getLevel(this.map, Enchantments.BLAST_PROTECTION);
         i += NameUtils.getLevel(this.map, Enchantments.FIRE_PROTECTION);
         i += NameUtils.getLevel(this.map, Enchantments.PROJECTILE_PROTECTION);
         i += NameUtils.getLevel(this.map, Enchantments.UNBREAKING);
         i += 2 * NameUtils.getLevel(this.map, Enchantments.MENDING);
         if (((ItemStack)obj).contains(DataComponentTypes.ATTRIBUTE_MODIFIERS)) {
            AttributeModifiersComponent attributeModifiersComponent = ((ItemStack)obj).get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
            Iterator iterator = attributeModifiersComponent.modifiers().iterator();

            while (iterator.hasNext()) {
               Entry entry = (Entry)iterator.next();
               if (entry.attribute() == EntityAttributes.ARMOR || entry.attribute() == EntityAttributes.ARMOR_TOUGHNESS) {
                  double d = entry.modifier().value();

                  i += switch (entry.modifier().operation()) {
                     case ADD_VALUE -> (int)d;
                     case ADD_MULTIPLIED_BASE -> (int)(d * mc.player.getAttributeBaseValue(entry.attribute()));
                     case ADD_MULTIPLIED_TOTAL -> (int)(d * i);
                     default -> throw new MatchException(null, null);
                  };
               }
            }
         }

         return i;
      }
   }

   public BaritoneHelperItem getNextNeededSupply() {
      if (InventoryUtils.findItems(Items.EXPERIENCE_BOTTLE).count() < this.xPS.getValue().intValue()
         && this.needXpSupply
         && this.fixElytra.getValue()
         && this.xpSupplyEnable.getValue()) {
         return BaritoneHelperItem.XP;
      } else if (InventoryUtils.findItems(Items.TOTEM_OF_UNDYING).count() < this.totems.getValue().intValue() && this.needTotemSupply && this.ttSupplyEnable.getValue()
         )
       {
         return BaritoneHelperItem.Totem;
      } else if (InventoryUtils.findItems(Items.FIREWORK_ROCKET).count() < this.fireWorks.getValue().intValue()
         && this.needFireworkSupply
         && this.fwSupplyEnable.getValue()) {
         return BaritoneHelperItem.FIREWORK;
      } else {
         return !this.foodtypes.getValue().equals("None")
               && InventoryUtils.findItems(this.getFoodItem()).count() <= this.foods.getValue().intValue()
               && this.needArmorSupply
               && this.fdSupplyEnable.getValue()
            ? BaritoneHelperItem.FOOD
            : null;
      }
   }

   public int findBestElytraSlot() {
      int i = -1;
      int i2 = -1;
      int i3;
      if (mc.player.getInventory().getArmorStack(2).getItem().equals(Items.ELYTRA)) {
         i2 = mc.player.getInventory().getArmorStack(2).getMaxDamage() - mc.player.getInventory().getArmorStack(2).getDamage();
         i3 = 0;
      } else {
         i3 = 0;
         if (i3 >= 36) {
            return i;
         }
      }

      do {
         if (mc.player.getInventory().getStack(i3).getItem() == Items.ELYTRA) {
            int i4 = mc.player.getInventory().getStack(i3).getMaxDamage() - mc.player.getInventory().getStack(i3).getDamage();
            if (i2 < i4) {
               i2 = i4;
               i = i3;
            }
         }
      } while (++i3 < 36);

      return i;
   }

   public void placeSupplyBox(int i, BlockPos pos) {
      if (mc.world.getBlockState(pos).getBlock() != Blocks.ENDER_CHEST && !(mc.world.getBlockState(pos).getBlock() instanceof ShulkerBoxBlock)) {
         if ((
               mc.player.getInventory().getStack(i).getItem() == Items.ENDER_CHEST
                  || mc.player.getInventory().getStack(i).getItem() instanceof BlockItem arg && arg.getBlock() instanceof ShulkerBoxBlock
            )
            && mc.world.getBlockState(pos).getBlock().asItem() == Items.AIR
            && mc.world.getBlockState(pos).isReplaceable()
            && PlacementUtils.hasPlaceDirection(pos, true)
            && MiningUtils.canPlaceObsidian(pos)) {
            int i2 = mc.player.getInventory().selectedSlot;
            if (i < 9) {
               InventoryUtils.selectHotbarSlot(i);
            } else {
               InventoryUtils.swapWithSelectedSlot(i);
            }

            PlacementUtils.canPlaceAt(pos);
            if (i < 9) {
               InventoryUtils.selectHotbarSlot(i2);
            } else {
               InventoryUtils.swapWithSelectedSlot(i);
            }
         }
      } else {
         this.groundedForSupply = true;
      }
   }

   public void lookAtGroundBlock() {
      float f = mc.player.getYaw();
      float f2 = 90.0F;
      if (mc.player.isOnGround() && mc.world.getBlockState(mc.player.getBlockPos().down()).getBlock().asItem() == Items.AIR) {
         for (BlockPos pos : (Iterable<BlockPos>) (PlayerUtils.getOccupiedPositions(mc.player))) {
            if (mc.world.getBlockState(pos.down()).getBlock().asItem() != Items.AIR) {
               f2 = (float)AngleUtils.getPitchTo(pos.down());
               f = (float)AngleUtils.getYawTo(pos.down());
               break;
            }
         }
      }

      GGBoyClient.rotationPacketSender.sendRotation(new Rotation(f, f2).setPriority(10));
      float f3 = f;
      float f4 = f2;
      PacketUtils.sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, f3, f4));
      PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.valueOf(this.swingMode.getValue()));
      GGBoyClient.rotationPacketSender.syncRotation();
   }

   public void resetPathFlags() {
      this.needStartPath = false;
      this.pathStarted = false;
      this.pathResetDone = false;
   }

   public boolean hasItemInShulker(Item item) {
      int i = 0;
      ItemStack stack = mc.player.getInventory().getStack(i);
      if (stack.getItem() instanceof BlockItem arg && arg.getBlock() instanceof ShulkerBoxBlock) {
         ComponentType<ContainerComponent> CONTAINER = DataComponentTypes.CONTAINER;
         ContainerComponent containerComponent = stack.get(CONTAINER);

         for (ItemStack stack2 : containerComponent.stream().toList()) {
            if (stack2.getItem() == item) {
               return true;
            }
         }
      }

      i++;

      do {
         stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() instanceof BlockItem arg2 && arg2.getBlock() instanceof ShulkerBoxBlock) {
            ComponentType<ContainerComponent> CONTAINER2 = DataComponentTypes.CONTAINER;
            ContainerComponent containerComponent2 = stack.get(CONTAINER2);

            for (ItemStack stack3 : containerComponent2.stream().toList()) {
               if (stack3.getItem() == item) {
                  return true;
               }
            }
         }
      } while (++i < 36);

      return false;
   }

   @Override
   public void onEnable() {
      if (!this.isInWorld()) {
         this.setEnabled(false);
      } else if (!WorldUtils.isInNether()) {
         this.sendMessage("请在地狱维度使用此功能....");
         this.setEnabled(false);
      } else {
         this.elytraProcess = (ElytraProcess)(Object)BaritoneAPI.getProvider().getPrimaryBaritone().getElytraProcess();
         BaritoneAPI.getSettings().elytraTermsAccepted.value = 1;

         try {
            BaritoneAPI.getSettings().elytraNetherSeed.value = Long.valueOf(this.seed.getValue());
         } catch (Exception e) {
            this.sendMessage("请输入正确的种子");
            this.setEnabled(false);
            return;
         }

         BaritoneAPI.getSettings().elytraPredictTerrain.value = 1;
         BaritoneAPI.getSettings().elytraAllowEmergencyLand.value = 1;
         this.baritoneHelperState = BaritoneHelperState.MOVE;
         this.stopwatch2.reset();
         this.resetPathFlags();
         this.enableAllSupplies();
         this.resetSupplyState();
         this.stopwatch.reset();
         this.supplyAnnounced = false;
      }
   }

   public int getSupplyTargetCount(Item item) {
      if (item == Items.EXPERIENCE_BOTTLE) {
         return this.supXps.getValue().intValue();
      } else if (item == Items.FIREWORK_ROCKET) {
         return this.supFireWorks.getValue().intValue();
      } else if (item == Items.TOTEM_OF_UNDYING) {
         return this.supTotems.getValue().intValue();
      } else {
         return item != Items.GOLDEN_APPLE && item != Items.ENCHANTED_GOLDEN_APPLE && item != Items.GOLDEN_CARROT && item != Items.BREAD
            ? 0
            : this.supFoods.getValue().intValue();
      }
   }

   public boolean hasEmptyInventorySlot() {
      int i = 0;
      int i2 = 0;
      if (mc.player.getInventory().getStack(i2).isEmpty()) {
         i++;
         i2++;
      } else if (++i2 >= 36) {
         return i > 1;
      }

      do {
         if (mc.player.getInventory().getStack(i2).isEmpty()) {
            i++;
         }
      } while (++i2 < 36);

      return i > 1;
   }

   public int getSupplyMinCount(Item item) {
      if (item == Items.EXPERIENCE_BOTTLE) {
         return this.xPS.getValue().intValue();
      } else if (item == Items.FIREWORK_ROCKET) {
         return this.fireWorks.getValue().intValue();
      } else if (item == Items.TOTEM_OF_UNDYING) {
         return this.totems.getValue().intValue();
      } else {
         return item != Items.GOLDEN_APPLE && item != Items.ENCHANTED_GOLDEN_APPLE && item != Items.GOLDEN_CARROT && item != Items.BREAD
            ? 0
            : this.foods.getValue().intValue();
      }
   }

   public Item getFoodItem() {
      String value = this.foodtypes.getValue();
      switch (value) {
         case "EGapple":
               return Items.ENCHANTED_GOLDEN_APPLE;
            
         case "Bread":
               return Items.BREAD;
            
         case "Gcarrot":
               return Items.GOLDEN_CARROT;
            
         case "Gapple":
               return Items.GOLDEN_APPLE;
            
      }

      return Items.BREAD;
   }

   public int findSupplyShulkerSlot(Item item) {
      int i;
      int i2;
      int i3;
      label73: {
         i3 = -1;
         i2 = -1;
         i = 0;
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() instanceof BlockItem arg && arg.getBlock() instanceof ShulkerBoxBlock) {
            ContainerComponent containerComponent = stack.get(DataComponentTypes.CONTAINER);
            int i4 = 0;
            Iterator iterator = containerComponent.stream().toList().iterator();

            outerLoop16:
            while (iterator.hasNext()) {
               ItemStack stack2 = (ItemStack)iterator.next();
               if (stack2.getItem() == item) {
                  outerLoop17:
                  while (true) {
                     i4 += stack2.getCount();

                     while (iterator.hasNext()) {
                        stack2 = (ItemStack)iterator.next();
                        if (stack2.getItem() == item) {
                           continue outerLoop17;
                        }
                     }

                     if (i4 != 0 && i4 > i2) {
                        i2 = i4;
                        i3 = i++;
                        break label73;
                     }
                     break outerLoop16;
                  }
               }
            }
         }

         if (++i >= 36) {
            return i3;
         }
      }

      outerLoop18:
      do {
         ItemStack stack3 = mc.player.getInventory().getStack(i);
         if (stack3.getItem() instanceof BlockItem arg2 && arg2.getBlock() instanceof ShulkerBoxBlock) {
            ContainerComponent containerComponent2 = stack3.get(DataComponentTypes.CONTAINER);
            int i5 = 0;
            Iterator iterator2 = containerComponent2.stream().toList().iterator();

            while (iterator2.hasNext()) {
               ItemStack stack4 = (ItemStack)iterator2.next();
               if (stack4.getItem() == item) {
                  outerLoop19:
                  while (true) {
                     i5 += stack4.getCount();

                     while (iterator2.hasNext()) {
                        stack4 = (ItemStack)iterator2.next();
                        if (stack4.getItem() == item) {
                           continue outerLoop19;
                        }
                     }

                     if (i5 != 0 && i5 > i2) {
                        i2 = i5;
                        i3 = i;
                     }
                     continue outerLoop18;
                  }
               }
            }
         }
      } while (++i < 36);

      return i3;
   }

   public BaritoneHelperItem getTotemSupplyType() {
      return BaritoneHelperItem.Totem;
   }

   public boolean needsElytraRepair() {
      ItemStack stack = mc.player.getInventory().getArmorStack(2);
      PlayerInventory inventory = mc.player.getInventory();
      byte b = 2;
      return inventory.getArmorStack(b).getItem().equals(Items.ELYTRA) && this.getDurabilityPercent(stack) < this.elytraDamage.getValue().intValue();
   }

   public void resetSupplyState() {
      this.pos = null;
      this.groundedForSupply = false;
      this.supplyBoxSlot = -1;
      this.supplyScreenOpen = false;
      this.boxPlaced = false;
   }

   public boolean hasMending(ItemStack stack) {
      if (stack.getItem() != Items.ELYTRA) {
         return false;
      } else {
         for (RegistryEntry registryEntry : stack.getEnchantments().getEnchantments()) {
            if (((RegistryKey)registryEntry.getKey().get()).equals(Enchantments.MENDING)) {
               return true;
            }
         }

         return false;
      }
   }

   public void equipElytraIfNeeded() {
      ItemStack stack = mc.player.getInventory().getArmorStack(2);
      if (stack.getItem() != Items.ELYTRA) {
         int i = this.findBestElytraSlot();
         if (i == -1) {
            if (!this.armorSwapEnable.getValue()) {
               this.setEnabled(false);
               this.sendInfoMessage("没有找到鞘翅");
            }

            return;
         }

         HotbarUtils.equipArmor(i, ArmorSlot.CHESTPLATE, true);
      } else if (mc.player.getInventory().getArmorStack(2).getItem().equals(Items.ELYTRA)) {
         ItemStack stack2 = mc.player.getInventory().getArmorStack(2);
         if (this.getDurabilityPercent(stack2) < this.elytraDamage.getValue().intValue()) {
            int i2 = this.findBestElytraSlot();
            if (i2 == -1) {
               return;
            }

            HotbarUtils.equipArmor(i2, ArmorSlot.CHESTPLATE, true);
         }
      }

      if (!InventoryUtils.findItemsInHandOrHotbar(Items.FIREWORK_ROCKET).isFound()) {
         int i3 = InventoryUtils.findInMainInventory(Items.FIREWORK_ROCKET).slot();
         if (i3 != -1) {
            InventoryUtils.swapSlotWithHotbar(i3, this.fireWorkSlot.getValue().intValue());
         }
      }

      if (!InventoryUtils.findItemsInHandOrHotbar(this.getFoodItem()).isFound()) {
         int i4 = InventoryUtils.findInMainInventory(this.getFoodItem()).slot();
         if (i4 != -1) {
            InventoryUtils.swapSlotWithHotbar(i4, this.foodSlot.getValue().intValue());
         }
      }
   }

   public void startGoalXZ(ElytraProcess elytraProcess, GoalXZ goalXZ) {
      elytraProcess.pathTo(goalXZ);
   }

   public void disconnect(String s) {
      mc.getNetworkHandler().onDisconnect(new DisconnectS2CPacket(Text.literal(s)));
      this.setEnabled(false);
   }

   public void enableAllSupplies() {
      this.needFoodSupply = true;
      this.needFireworkSupply = true;
      this.needXpSupply = true;
      this.needTotemSupply = true;
      this.needArmorSupply = true;
   }

   @Override
   public void onDisable() {
      PathManagerProvider.getPathManager().cancelPathing();
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.savedPitch != -999.0F) {
            mc.player.setPitch(this.savedPitch);
            this.savedPitch = -999.0F;
         }
      }
   }

   private int findBestArmorSlot() {
      List list = HotbarUtils.findSlotsByClass(ArmorItem.class);
      if (list.size() == 0) {
         return -1;
      } else {
         ArrayList list2 = new ArrayList();

         for (int i = 0; i < list.size(); i++) {
            if (mc.player.getInventory().getStack((Integer)list.get(i)).getItem() instanceof ArmorItem
               && this.getEquipmentSlotIndex(mc.player.getInventory().getStack((Integer)list.get(i))) == 2) {
               list2.add((Integer)list.get(i));
            }
         }

         if (list2.size() == 0) {
            return -1;
         } else {
            int i2 = -1;
            int i3 = 0;

            for (int j = 0; j < ((List)list2).size(); j++) {
               ItemStack stack = mc.player.getInventory().getStack((Integer)list2.get(j));
               int i4 = this.getArmorProtectionScore(stack);
               if (i4 > i3) {
                  i3 = i4;
                  i2 = (Integer)list2.get(j);
               }
            }

            return i2;
         }
      }
   }

   public void startBlockPosPath(ElytraProcess elytraProcess, BlockPos pos) {
      elytraProcess.pathTo(pos);
   }

   @EventHandler
   public void onTotemPop(TotemPopEvent event) {
      if (event.getPlayer() == mc.player && this.pop.getValue() && this.logEnable.getValue()) {
         this.disconnect("炸了一个图腾！！！");
         this.setEnabled(false);
      }
   }

   private int getEquipmentSlotIndex(Object obj) {
      ItemStack stack = (ItemStack)obj;
      ComponentType GLIDER = DataComponentTypes.GLIDER;
      return stack.contains(GLIDER) ? 2 : ((ItemStack)obj).<EquippableComponent>get(DataComponentTypes.EQUIPPABLE).slot().getEntitySlotId();
   }

   public void mineSupplyBox(BlockPos pos) {
      if (pos != null) {
         label34:
         if (!(mc.player.getMainHandStack().getItem() instanceof PickaxeItem)) {
            int i = 0;
            if (!(mc.player.getInventory().getStack(0).getItem() instanceof PickaxeItem)) {
               if (!(mc.player.getInventory().getStack(++i).getItem() instanceof PickaxeItem)) {
                  do {
                     if (++i >= 36) {
                        break label34;
                     }
                  } while (!(mc.player.getInventory().getStack(i).getItem() instanceof PickaxeItem));

                  if (i >= 9) {
                     InventoryUtils.swapWithSelectedSlot(i);
                     break label34;
                  }
               }
            }

            InventoryUtils.selectHotbarSlot(i);
         }

         PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);
         if (packetMine.isEnabled()) {
            packetMine.handleMineDown(pos, PlayerUtils.getClosestFacing(pos));
            this.boxPlaced = true;
         } else {
            mc.player.setYaw((float)AngleUtils.getYawTo(pos));
            mc.player.setPitch((float)AngleUtils.getPitchTo(pos));
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.interactionManager.updateBlockBreakingProgress(pos, PlayerUtils.getClosestFacing(pos));
         }
      }
   }

   public int getDurabilityPercent(ItemStack stack) {
      return (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage();
   }
}
