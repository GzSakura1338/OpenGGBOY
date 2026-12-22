package me.ggboy.modules.combat;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.DisconnectEvent;
import me.ggboy.events.impl.KillEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.utils.player.ContainerSlotUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.SlotAccessMode;
import me.ggboy.utils.player.SlotResult;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
public class MainHand extends Module {
   public ModeSetting mode = new ModeSetting(
      "Mode", "主手模式", SlotAccessMode.Slot.name(), (String[])Arrays.stream(SlotAccessMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public BooleanSetting swapSync = new BooleanSetting("SwapSync", "同步服务器手持物品", true);
   public RegistryListSetting hotBarItem = new RegistryListSetting("HotBarItem", "快捷栏物品,确保这些物品不会被替换", new ModeVisibility(this.mode, SlotAccessMode.Get.name()), RegistryKind.ITEMS);
   public NumberSetting slot = new NumberSetting("slot", "快捷栏物品位置", new ModeVisibility(this.mode, SlotAccessMode.Slot.name()), 0, 0, 8);
   private boolean pausedByMine = false;

   public MainHand() {
      super("MainHand", "主手", ModuleCategory.COMBAT);
      String s = "主手";
      this.setDescription(s);
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled() && this.pausedByMine) {
         String value = this.mode.getValue();
         if (Objects.equals(SlotAccessMode.Get.name(), value)) {
            this.pausedByMine = false;
            Class<PacketMine> classValue = PacketMine.class;
            ((PacketMine)GGBoyClient.moduleManager.getModule(classValue)).savedSlot = -1;
         }
      }
   }

   @Override
   public void onDisable() {
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.isInWorld()) {
         if (this.swapSync.getValue()) {
            String value = this.mode.getValue();
            if (Objects.equals(SlotAccessMode.Slot.name(), value) && mc.player.getInventory().getStack(this.slot.getValue().intValue()).getItem() != Items.TOTEM_OF_UNDYING) {
               int i = InventoryUtils.findInMainInventory(Items.TOTEM_OF_UNDYING).slot();
               if (i == -1) {
                  i = InventoryUtils.findItemSlot(false, Items.TOTEM_OF_UNDYING).slot();
               }

               if (i != -1) {
                  InventoryUtils.swapSlotWithHotbar(ContainerSlotUtils.getContainerSlot(i), this.slot.getValue().intValue());
               }
            }

            if (this.mode.getValue().equals(SlotAccessMode.Get.name())) {
               if (mc.player.isDead()) {
                  this.setEnabled(false);
               } else {
                  for (int i2 = 0; i2 < 9; i2++) {
                     if (mc.player.getInventory().getStack(i2).getItem() == Items.TOTEM_OF_UNDYING) {
                        InventoryUtils.selectHotbarSlot(i2);
                        return;
                     }
                  }

                  int i3;
                  label66: {
                     label65: {
                        HashMap map = new HashMap();
                        int i4 = 0;
                        ItemStack stack = mc.player.getInventory().getStack(i4);
                        Item item = stack.getItem();
                        if (this.hotBarItem.contains(item)) {
                           if (map.containsKey(item)) {
                              i3 = i4;
                              break label66;
                           }

                           while (true) {
                              Integer integer = i4;
                              map.put(item, integer);
                              if (++i4 >= 9) {
                                 return;
                              }

                              stack = mc.player.getInventory().getStack(i4);
                              item = stack.getItem();
                              if (!this.hotBarItem.contains(item)) {
                                 break;
                              }

                              if (map.containsKey(item)) {
                                 i3 = i4;
                                 break label65;
                              }
                           }
                        }

                        i3 = i4;
                     }

                     if (i3 == -1) {
                        return;
                     }
                  }

                  SlotResult slotResult = InventoryUtils.findInMainInventory(Items.TOTEM_OF_UNDYING);
                  if (slotResult.isFound()) {
                     InventoryUtils.swapSlotWithHotbar(slotResult.slot(), i3);
                     InventoryUtils.selectHotbarSlot(i3);
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!this.swapSync.getValue()) {
            if (this.mode.getValue().equals(SlotAccessMode.Slot.name())
               && mc.player.getInventory().getStack(this.slot.getValue().intValue()).getItem() != Items.TOTEM_OF_UNDYING) {
               int i = InventoryUtils.findInMainInventory(Items.TOTEM_OF_UNDYING).slot();
               if (i == -1) {
                  i = InventoryUtils.findItemSlot(false, Items.TOTEM_OF_UNDYING).slot();
               }

               if (i != -1) {
                  InventoryUtils.swapSlotWithHotbar(ContainerSlotUtils.getContainerSlot(i), this.slot.getValue().intValue());
               }
            }

            String value = this.mode.getValue();
            if (Objects.equals(SlotAccessMode.Get.name(), value)) {
               if (mc.player.isDead()) {
                  this.setEnabled(false);
               } else {
                  int i2 = 0;

                  do {
                     if (mc.player.getInventory().getStack(i2).getItem() == Items.TOTEM_OF_UNDYING) {
                        InventoryUtils.selectHotbarSlot(i2);
                        return;
                     }
                  } while (++i2 < 9);

                  int i3;
                  label71: {
                     label70: {
                        HashMap map = new HashMap();
                        int i4 = 0;
                        ItemStack stack = mc.player.getInventory().getStack(0);
                        Item item = stack.getItem();
                        if (this.hotBarItem.contains(item)) {
                           if (map.containsKey(item)) {
                              i3 = 0;
                              break label71;
                           }

                           map.put(item, i4);
                           stack = mc.player.getInventory().getStack(++i4);
                           item = stack.getItem();
                           if (this.hotBarItem.contains(item)) {
                              if (map.containsKey(item)) {
                                 i3 = i4;
                                 break label71;
                              }

                              while (true) {
                                 map.put(item, i4);
                                 if (++i4 >= 9) {
                                    return;
                                 }

                                 stack = mc.player.getInventory().getStack(i4);
                                 item = stack.getItem();
                                 if (!this.hotBarItem.contains(item)) {
                                    break;
                                 }

                                 if (map.containsKey(item)) {
                                    i3 = i4;
                                    break label70;
                                 }
                              }
                           }
                        }

                        i3 = i4;
                     }

                     if (i3 == -1) {
                        return;
                     }
                  }

                  SlotResult slotResult = InventoryUtils.findInMainInventory(Items.TOTEM_OF_UNDYING);
                  if (slotResult.isFound()) {
                     InventoryUtils.swapSlotWithHotbar(slotResult.slot(), i3);
                     InventoryUtils.selectHotbarSlot(i3);
                  }
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled() && this.mode.getValue().equals(SlotAccessMode.Get.name())) {
         this.pausedByMine = true;
      }
   }

   @EventHandler
   public void onKill(KillEvent event) {
      if (this.isInWorld()) {
         if (event.getPlayer() == mc.player && this.mode.getValue().equals(SlotAccessMode.Get.name())) {
            this.setEnabled(false);
         }
      }
   }

   @EventHandler
   public void onDisconnect(DisconnectEvent event) {
      if (this.mode.getValue().equals(SlotAccessMode.Get.name())) {
         boolean flag = false;
         this.setEnabled(flag);
      }
   }
}
