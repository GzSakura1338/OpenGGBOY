package me.ggboy.modules.combat;

import java.util.Arrays;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.CrosshairTargetEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.MouseButtonEvent;
import me.ggboy.events.impl.PlayerAddEvent;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.events.impl.PlayerRemoveEvent;
import me.ggboy.managers.OffhandSlotCache;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.KeyBind;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.OffhandItem;
import me.ggboy.utils.player.OffhandSwapItem;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.SlotAccessMode;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.util.Hand;
public class Offhand extends Module {
   public NumberSetting swithDelay = new NumberSetting("swithDelay", "切换延迟", 0, 0, 20);
   public ModeSetting item = new ModeSetting("item", "副手物品", "Totem", new String[]{"EGap", "Gap", "Crystal", "Totem", "Shield", "Potion", "Chorus"});
   public BooleanSetting hotbar = new BooleanSetting("hotbar", "是否使用快捷栏", false);
   public BooleanSetting rightgapple = new BooleanSetting("rightgapple", "右键吃金苹果", false);
   public BooleanSetting container = new BooleanSetting("Container", "右键进食不交互容器", new BooleanVisibility(this.rightgapple, true), false);
   public BooleanSetting egappleFirst = new BooleanSetting("egappleFirst", "优先吃附魔金苹果", new BooleanVisibility(this.rightgapple, true), false);
   public GroupSetting swordGap = new GroupSetting("SwordGap", "剑稿子吃金苹果", new BooleanVisibility(this.rightgapple, true));
   public BooleanSetting swordGap2 = new BooleanSetting("swordGap", "Enable", "主手为武器或稿子按下右键才吃金苹果", new GroupExpandedVisibility(this.swordGap), false);
   public BooleanSetting lSword = new BooleanSetting("LSword", "主手为剑，右键副手切为金苹果", new BooleanVisibility(this.swordGap2, true), false);
   public BooleanSetting lPickaxe = new BooleanSetting("LPickaxe", "主手为稿子，右键副手切为金苹果", new BooleanVisibility(this.swordGap2, true), false);
   public BooleanSetting lMace = new BooleanSetting("LMace", "主手为重锤，右键副手切为金苹果", new BooleanVisibility(this.swordGap2, true), false);
   public BooleanSetting lAxe = new BooleanSetting("LAxe", "主手为斧头，右键副手切为金苹果", new BooleanVisibility(this.swordGap2, true), false);
   public BooleanSetting lTotem = new BooleanSetting("LTotem", "主手为图腾，右键副手切为金苹果", new BooleanVisibility(this.swordGap2, true), false);
   public BooleanSetting alwaysSwordGap = new BooleanSetting("alwaysSwordGap", "主手为武器或稿子副手保持附魔金苹果", new BooleanVisibility(this.rightgapple, false), false);
   public BooleanSetting alwaysPot = new BooleanSetting("alwaysPot", "主手为武器或稿子副手保持药水", new BooleanVisibility(this.rightgapple, false), false);
   public BooleanSetting potionClick = new BooleanSetting("potionClick", "主手为武器或稿子按下右键副手切换为药水", new BooleanVisibility(this.rightgapple, false), false);
   public GroupSetting mainHand = new GroupSetting("MainHand", "主手苹果");
   public NumberSetting eatWait = new NumberSetting("eatWait", "", new GroupExpandedVisibility(this.mainHand), 4.0F, 0.0F, 10.0F);
   public BooleanSetting mainHandEnable = new BooleanSetting("MainHandEnable", "Enable", "开启主手苹果", new GroupExpandedVisibility(this.mainHand), false);
   public BooleanSetting sword = new BooleanSetting("Sword", "手持剑，按下切位金苹果", new GroupExpandedVisibility(this.mainHand), false);
   public BooleanSetting pickaxe = new BooleanSetting("Pickaxe", "手持稿子，按下切位金苹果", new GroupExpandedVisibility(this.mainHand), false);
   public BooleanSetting mace = new BooleanSetting("Mace", "手持重锤，按下切位金苹果", new GroupExpandedVisibility(this.mainHand), false);
   public BooleanSetting axe = new BooleanSetting("Axe", "手持斧子，按下切位金苹果", new GroupExpandedVisibility(this.mainHand), false);
   public BooleanSetting totem = new BooleanSetting("Totem", "手持图腾，按下切位金苹果", new GroupExpandedVisibility(this.mainHand), false);
   public BindSetting changeItemBind = new BindSetting("ChangeItemBind", "一键切换副手物品", KeyBind.createDefault().getValue());
   public BooleanSetting changeItem = new BooleanSetting("ChangeItem", "是否切换物品", false);
   public ModeSetting runawayItem = new ModeSetting(
      "RunawayItem", "物品", OffhandSwapItem.CHORUS.name(), (String[])Arrays.stream(OffhandSwapItem.values()).map(Enum::name).toArray(String[]::new)
   );
   public NumberSetting minHealth = new NumberSetting("min-health", "血量低于此值不在使用副手吃", 10, 0, 36);
   public BooleanSetting elytra = new BooleanSetting("elytra", "飞行时保持副手为图腾", false);
   public BooleanSetting falling = new BooleanSetting("falling", "下落伤害会杀死你时，切换图腾", false);
   public BooleanSetting explosion = new BooleanSetting("explosion", "爆炸伤害会杀死你时，切换图腾", false);
   private boolean swordGapActive;
   private OffhandSlotCache offhandSlotCache = null;
   private boolean swapPending;
   private OffhandItem offhandItem;
   public boolean forceTotem;
   public boolean secondaryFlag;
   private int cooldownTicks;
   private int switchDelayTicks;
   private OffhandSwapItem offhandSwapItem = OffhandSwapItem.CHORUS;
   private Runnable task = null;
   public Stopwatch stopwatch = new Stopwatch();

   @EventHandler
   public void onPlayerAdd(PlayerAddEvent event) {
      if (!this.isOutOfWorld()) {
         PlayerEntity player = mc.world.getPlayerByUuid(event.getUuid());
         if (player != null && mc.player == player) {
            this.task = null;
         }
      }
   }

   @EventHandler(priority = 1199)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!this.swordGapActive && mc.currentScreen == null && this.task != null) {
            if (this.offhandSlotCache == null) {
               this.task = null;
            } else if (this.offhandSlotCache.cachedSlot < 9 && this.stopwatch.hasElapsedMillis(this.eatWait.getValue().floatValue() * 100.0F)) {
               this.task.run();
               this.task = null;
            } else if (this.offhandSlotCache.cachedSlot >= 9) {
               this.task.run();
               this.task = null;
            }
         }

         int i = HotbarUtils.findLastItemSlot(Items.TOTEM_OF_UNDYING);
         int i2 = HotbarUtils.countItem(Items.TOTEM_OF_UNDYING);
         this.cooldownTicks = i2;
         if (this.cooldownTicks <= 0) {
            this.forceTotem = false;
         } else if (this.switchDelayTicks > this.swithDelay.getValue().intValue()) {
            Offhand offhand;
            boolean flag;
            label446: {
               if (mc.player.getHealth()
                     + mc.player.getAbsorptionAmount()
                     - PlayerUtils.getMaxIncomingCrystalDamage(this.explosion.getValue(), this.falling.getValue())
                  <= this.minHealth.getValue().intValue()) {
                  if (this.elytra.getValue() && mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA && mc.player.isGliding()
                     )
                   {
                  }
               } else if (!this.elytra.getValue()
                  || mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() != Items.ELYTRA
                  || !mc.player.isGliding()) {
                  offhand = this;
                  flag = false;
                  break label446;
               }

               offhand = this;
               flag = true;
            }

            offhand.forceTotem = flag;
            if (this.forceTotem
               && mc.player.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING
               && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING) {
               InventoryUtils.pickup().fromInventorySlot(i).toOffhand();
               CloseHandledScreenC2SPacket closeHandledScreenC2SPacket = new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId);
               mc.getNetworkHandler().sendPacket(closeHandledScreenC2SPacket);
            }

            this.switchDelayTicks = 0;
            return;
         }

         this.switchDelayTicks++;
         this.offhandItem = OffhandItem.fromDisplayName(this.item.getValue());
         if (this.changeItem.getValue()) {
            if (!this.forceTotem) {
               if ((
                     this.swordGap2.getValue()
                           && mc.player.getMainHandStack().getItem() instanceof SwordItem
                           && this.lSword.getValue()
                           && !InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
                        || mc.player.getMainHandStack().getItem() instanceof PickaxeItem && this.lPickaxe.getValue()
                        || mc.player.getMainHandStack().getItem() instanceof MaceItem && this.lMace.getValue()
                        || mc.player.getMainHandStack().getItem() instanceof AxeItem && this.lAxe.getValue()
                        || mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING && this.lTotem.getValue()
                  )
                  && this.swordGapActive) {
                  if (this.offhandSwapItem == OffhandSwapItem.CHORUS) {
                     if (HotbarUtils.findLastItemSlot(OffhandItem.Chorus.item) == -1 && mc.player.getOffHandStack().getItem() != OffhandItem.Chorus.item) {
                        this.sendInfoMessage("未找到紫菘果");
                        if ((HotbarUtils.findLastItemSlot(OffhandItem.EGap.item) != -1 || mc.player.getOffHandStack().getItem() == OffhandItem.EGap.item)
                           && this.egappleFirst.getValue()) {
                           this.offhandItem = OffhandItem.EGap;
                        } else {
                           this.offhandItem = OffhandItem.Gap;
                        }

                        this.changeItem.setValue(false);
                     } else {
                        this.offhandItem = OffhandItem.Chorus;
                     }
                  }

                  if (this.offhandSwapItem == OffhandSwapItem.SHIELD) {
                     if (HotbarUtils.findLastItemSlot(OffhandItem.Shield.item) == -1 && mc.player.getOffHandStack().getItem() != OffhandItem.Shield.item) {
                        this.sendInfoMessage("未找到盾牌");
                        if ((HotbarUtils.findLastItemSlot(OffhandItem.EGap.item) != -1 || mc.player.getOffHandStack().getItem() == OffhandItem.EGap.item)
                           && this.egappleFirst.getValue()) {
                           this.offhandItem = OffhandItem.EGap;
                        } else {
                           this.offhandItem = OffhandItem.Gap;
                        }

                        this.changeItem.setValue(false);
                     } else {
                        this.offhandItem = OffhandItem.Shield;
                     }
                  } else if (HotbarUtils.findLastItemSlot(OffhandItem.Potion.item) == -1
                     && mc.player.getOffHandStack().getItem() != OffhandItem.Potion.item) {
                     this.sendInfoMessage("未找到药水");
                     if ((HotbarUtils.findLastItemSlot(OffhandItem.EGap.item) != -1 || mc.player.getOffHandStack().getItem() == OffhandItem.EGap.item)
                        && this.egappleFirst.getValue()) {
                        this.offhandItem = OffhandItem.EGap;
                     } else {
                        this.offhandItem = OffhandItem.Gap;
                     }

                     this.changeItem.setValue(false);
                  } else {
                     this.offhandItem = OffhandItem.Potion;
                  }
               }

               if (!this.swordGap2.getValue() && this.swordGapActive) {
                  if (this.offhandSwapItem == OffhandSwapItem.CHORUS) {
                     if (HotbarUtils.findLastItemSlot(OffhandItem.Chorus.item) == -1 && mc.player.getOffHandStack().getItem() != OffhandItem.Chorus.item) {
                        this.sendInfoMessage("未找到紫菘果");
                        if ((HotbarUtils.findLastItemSlot(OffhandItem.EGap.item) != -1 || mc.player.getOffHandStack().getItem() == OffhandItem.EGap.item)
                           && this.egappleFirst.getValue()) {
                           this.offhandItem = OffhandItem.EGap;
                        } else {
                           this.offhandItem = OffhandItem.Gap;
                        }

                        this.changeItem.setValue(false);
                     } else {
                        this.offhandItem = OffhandItem.Chorus;
                     }
                  }

                  if (this.offhandSwapItem == OffhandSwapItem.SHIELD) {
                     if (HotbarUtils.findLastItemSlot(OffhandItem.Shield.item) == -1 && mc.player.getOffHandStack().getItem() != OffhandItem.Shield.item) {
                        this.sendInfoMessage("未找到盾牌");
                        if ((HotbarUtils.findLastItemSlot(OffhandItem.EGap.item) != -1 || mc.player.getOffHandStack().getItem() == OffhandItem.EGap.item)
                           && this.egappleFirst.getValue()) {
                           this.offhandItem = OffhandItem.EGap;
                        } else {
                           this.offhandItem = OffhandItem.Gap;
                        }

                        this.changeItem.setValue(false);
                     } else {
                        this.offhandItem = OffhandItem.Shield;
                     }
                  } else if (HotbarUtils.findLastItemSlot(OffhandItem.Potion.item) == -1
                     && mc.player.getOffHandStack().getItem() != OffhandItem.Potion.item) {
                     this.sendInfoMessage("未找到紫菘果");
                     if ((HotbarUtils.findLastItemSlot(OffhandItem.EGap.item) != -1 || mc.player.getOffHandStack().getItem() == OffhandItem.EGap.item)
                        && this.egappleFirst.getValue()) {
                        this.offhandItem = OffhandItem.EGap;
                     } else {
                        this.offhandItem = OffhandItem.Gap;
                     }

                     this.changeItem.setValue(false);
                  } else {
                     this.offhandItem = OffhandItem.Potion;
                  }
               }
            } else {
               this.sendInfoMessage("血量过低，副手切为默认值");
               this.changeItem.setValue(false);
            }
         } else if (this.rightgapple.getValue() && this.shouldPauseForMainHand()) {
            if (!this.forceTotem || mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
               if ((
                     this.swordGap2.getValue()
                           && mc.player.getMainHandStack().getItem() instanceof SwordItem
                           && this.lSword.getValue()
                           && !InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
                        || mc.player.getMainHandStack().getItem() instanceof PickaxeItem && this.lPickaxe.getValue()
                        || mc.player.getMainHandStack().getItem() instanceof MaceItem && this.lMace.getValue()
                        || mc.player.getMainHandStack().getItem() instanceof AxeItem && this.lAxe.getValue()
                        || mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING && this.lTotem.getValue()
                  )
                  && this.swordGapActive) {
                  if ((HotbarUtils.findLastItemSlot(OffhandItem.EGap.item) != -1 || mc.player.getOffHandStack().getItem() == OffhandItem.EGap.item)
                     && this.egappleFirst.getValue()) {
                     this.offhandItem = OffhandItem.EGap;
                  } else {
                     this.offhandItem = OffhandItem.Gap;
                  }
               }

               if (!this.swordGap2.getValue() && this.swordGapActive) {
                  if ((HotbarUtils.findLastItemSlot(OffhandItem.EGap.item) != -1 || mc.player.getOffHandStack().getItem() == OffhandItem.EGap.item)
                     && this.egappleFirst.getValue()) {
                     this.offhandItem = OffhandItem.EGap;
                  } else {
                     this.offhandItem = OffhandItem.Gap;
                  }
               }
            }
         } else if ((
               mc.player.getMainHandStack().getItem() instanceof SwordItem
                  || mc.player.getMainHandStack().getItem() instanceof PickaxeItem
                  || mc.player.getMainHandStack().getItem() instanceof AxeItem
                  || mc.player.getMainHandStack().getItem() instanceof MaceItem
                  || mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING
            )
            && this.alwaysSwordGap.getValue()) {
            if ((HotbarUtils.findLastItemSlot(OffhandItem.EGap.item) != -1 || mc.player.getOffHandStack().getItem() == OffhandItem.EGap.item)
               && this.egappleFirst.getValue()) {
               this.offhandItem = OffhandItem.EGap;
            } else {
               this.offhandItem = OffhandItem.Gap;
            }
         } else if (this.potionClick.getValue()) {
            if (!this.forceTotem && mc.player.getMainHandStack().getItem() instanceof SwordItem && this.swordGapActive) {
               this.offhandItem = OffhandItem.Potion;
            }
         } else if ((
               mc.player.getMainHandStack().getItem() instanceof SwordItem
                  || mc.player.getMainHandStack().getItem() instanceof PickaxeItem
                  || mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING
            )
            && this.alwaysPot.getValue()) {
            this.offhandItem = OffhandItem.Potion;
         } else {
            this.offhandItem = OffhandItem.fromDisplayName(this.item.getValue());
         }

         if (mc.player.getOffHandStack().getItem() != this.offhandItem.item && this.switchDelayTicks >= this.swithDelay.getValue().intValue()) {
            if (!this.forceTotem || mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
               int i3;
               if (this.hotbar.getValue()) {
                  i3 = HotbarUtils.findLastItemSlot(this.offhandItem.item);
               } else {
                  i3 = HotbarUtils.findLastStorageItemSlot(this.offhandItem.item);
               }

               if (i3 == -1) {
                  if (mc.player.getOffHandStack().getItem() != this.offhandItem.item && !this.swapPending) {
                     String displayName = "未找到" + this.offhandItem.displayName;
                     this.sendInfoMessage(displayName);
                     this.swapPending = true;
                  }
               } else if (this.swordGapActive || !HotbarUtils.isOffhandSlot(i3)) {
                  try {
                     InventoryUtils.pickup().fromInventorySlot(i3).toOffhand();
                     mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
                     if (mc.player.getInventory().getStack(45).get(DataComponentTypes.FOOD) != null) {
                        mc.player.setCurrentHand(Hand.OFF_HAND);
                     }

                     this.swapPending = false;
                  } catch (Exception e) {
                     e.printStackTrace();
                  }
               }

               this.switchDelayTicks = 0;
               return;
            }

            this.switchDelayTicks++;
         }
      }
   }

   @EventHandler
   public void onMouseButton(MouseButtonEvent event) {
      if (this.isInWorld()) {
         this.swordGapActive = mc.currentScreen == null
            && !this.isUsingConsumableItem()
            && !mc.player.isUsingItem()
            && KeyAction.fromId(event.getAction()) == KeyAction.Press
            && event.getButton() == 1;
         if (this.task == null) {
            if (!this.swordGapActive && this.offhandSlotCache != null) {
               this.task = () -> {
                  if (mc.player.getInventory().getStack(this.offhandSlotCache.cachedSlot).getItem() == this.offhandSlotCache.item) {
                     if (this.offhandSlotCache.cachedSlot < 9) {
                        InventoryUtils.selectHotbarSlot(this.offhandSlotCache.cachedSlot);
                     } else {
                        InventoryUtils.swapSlotWithHotbar(this.offhandSlotCache.cachedSlot, this.offhandSlotCache.previousSlot);
                     }
                  } else {
                     int i = InventoryUtils.findItems(this.offhandSlotCache.item).slot();
                     if (i != -1) {
                        if (i < 9) {
                           InventoryUtils.selectHotbarSlot(i);
                        } else {
                           InventoryUtils.swapSlotWithHotbar(this.offhandSlotCache.cachedSlot, this.offhandSlotCache.previousSlot);
                        }
                     }
                  }

                  this.offhandSlotCache = null;
               };
            }

            if (this.swordGapActive && this.mainHandEnable.getValue()) {
               if (((MainHand)GGBoyClient.moduleManager.getModule(MainHand.class)).isEnabled()
                  && mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
                  if (((MainHand)GGBoyClient.moduleManager.getModule(MainHand.class)).mode.getValue().equals(SlotAccessMode.Get.name())) {
                     return;
                  }

                  Class<MainHand> classValue = MainHand.class;
                  if (mc.player.getInventory().selectedSlot == ((MainHand)GGBoyClient.moduleManager.getModule(classValue)).slot.getValue().intValue()) {
                     return;
                  }
               }

               if (this.sword.getValue()
                     && mc.player.getMainHandStack().getItem() instanceof SwordItem
                     && !InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
                  || this.pickaxe.getValue() && mc.player.getMainHandStack().getItem() instanceof PickaxeItem
                  || this.mace.getValue() && mc.player.getMainHandStack().getItem() instanceof MaceItem
                  || this.axe.getValue() && mc.player.getMainHandStack().getItem() instanceof AxeItem
                  || this.totem.getValue() && mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
                  int i2 = InventoryUtils.findItemsInHandOrHotbar(Items.ENCHANTED_GOLDEN_APPLE).slot();
                  if (i2 == -1) {
                     i2 = InventoryUtils.findInMainInventory(Items.ENCHANTED_GOLDEN_APPLE).slot();
                  }

                  if (i2 == -1) {
                     i2 = InventoryUtils.findItemsInHandOrHotbar(Items.GOLDEN_APPLE).slot();
                  }

                  if (i2 == -1) {
                     i2 = InventoryUtils.findInMainInventory(Items.GOLDEN_APPLE).slot();
                  }

                  if (i2 != -1) {
                     this.offhandSlotCache = new OffhandSlotCache(this);
                     this.offhandSlotCache.item = mc.player.getMainHandStack().getItem();
                     this.offhandSlotCache.previousSlot = mc.player.getInventory().selectedSlot;
                     if (i2 < 9) {
                        this.offhandSlotCache.cachedSlot = mc.player.getInventory().selectedSlot;
                        InventoryUtils.selectHotbarSlot(i2);
                     } else {
                        this.offhandSlotCache.cachedSlot = i2;
                        InventoryUtils.swapWithSelectedSlot(i2);
                     }

                     this.stopwatch.reset();
                  }
               }
            }
         }
      }
   }

   @Override
   public String getSuffix() {
      return this.item.getValue();
   }

   public boolean shouldPauseForMainHand() {
      if (this.mainHandEnable.getValue()) {
         Class<MainHand> classValue = MainHand.class;
         if (((MainHand)GGBoyClient.moduleManager.getModule(classValue)).isEnabled() && mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING) {
            Class<MainHand> classValue2 = MainHand.class;
            if (!((MainHand)GGBoyClient.moduleManager.getModule(classValue2)).mode.getValue().equals(SlotAccessMode.Slot.name())
               || mc.player.getInventory().selectedSlot == ((MainHand)GGBoyClient.moduleManager.getModule(MainHand.class)).slot.getValue().intValue()) {
               return true;
            }
         }

         if (mc.player.getMainHandStack().getItem() instanceof SwordItem
            && this.sword.getValue()
            && this.mainHandEnable.getValue()
            && !InventoryUtils.isHighHashSword(mc.player.getMainHandStack())) {
            return false;
         } else if (mc.player.getMainHandStack().getItem() instanceof PickaxeItem && this.pickaxe.getValue() && this.mainHandEnable.getValue()) {
            return false;
         } else if (mc.player.getMainHandStack().getItem() instanceof MaceItem && this.mace.getValue() && this.mainHandEnable.getValue()) {
            return false;
         } else {
            return mc.player.getMainHandStack().getItem() instanceof AxeItem && this.axe.getValue() && this.mainHandEnable.getValue()
               ? false
               : mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING || !this.totem.getValue() || !this.mainHandEnable.getValue();
         }
      } else {
         return true;
      }
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      if (event.getPlayer() == mc.player) {
         this.task = null;
      }
   }

   private boolean isUsingConsumableItem() {
      return mc.player.getMainHandStack().getItem() == Items.BOW
         || mc.player.getMainHandStack().getItem() == Items.TRIDENT
         || mc.player.getMainHandStack().getItem() == Items.CROSSBOW
         || mc.player.getMainHandStack().getItem().getComponents().contains(DataComponentTypes.FOOD);
   }

   @EventHandler
   public void onCrosshairTarget(CrosshairTargetEvent event) {
      if (this.container.getValue()
         && this.swordGapActive
         && (
            mc.player.getMainHandStack().getItem() instanceof SwordItem
               || mc.player.getMainHandStack().getItem() instanceof PickaxeItem
               || mc.player.getMainHandStack().getItem() instanceof AxeItem
               || mc.player.getMainHandStack().getItem() instanceof MaceItem
               || mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING
         )) {
         event.hitResult = null;
      }
   }

   public Offhand() {
      super("Offhand", "自动切换副手", ModuleCategory.COMBAT);
      this.setDescription("副手");
   }

   @Override
   public void onEnable() {
      this.switchDelayTicks = 0;
      this.swapPending = false;
      this.swordGapActive = false;
      this.offhandItem = OffhandItem.fromDisplayName(this.item.getValue());
      this.task = null;
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.isInWorld()) {
         if (this.changeItemBind.getKey() != KeyBind.createDefault().getValue()) {
            if (event.getKey() == this.changeItemBind.getKey() && KeyAction.fromId(event.getAction()) == KeyAction.Press) {
               if (!this.changeItem.getValue()) {
                  this.offhandSwapItem = OffhandSwapItem.valueOf(this.runawayItem.getValue());
                  this.sendInfoMessage("副手改为:" + this.offhandSwapItem.name());
                  this.changeItem.setValue(true);
               } else if (this.changeItem.getValue()) {
                  this.sendInfoMessage("副手改为默认值");
                  this.changeItem.setValue(false);
               }
            }
         }
      }
   }

   @EventHandler
   public void onPlayerRemove(PlayerRemoveEvent event) {
      if (!this.isOutOfWorld()) {
         PlayerEntity player = mc.world.getPlayerByUuid(event.getUuid());
         if (player != null && mc.player == player) {
            this.task = null;
         }
      }
   }
}
