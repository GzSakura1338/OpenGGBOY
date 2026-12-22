package me.ggboy.modules.movement;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.misc.BaritoneHelper;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.ArmorSlot;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.NameUtils;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
public class ElytraAndArmor extends Module {
   public NumberSetting delay = new NumberSetting("delay", "双空格间隔", 0.317F, 0.0F, 1.0F);
   private long lastSwitchTime = 0L;
   private boolean swapPending = false;
   private boolean elytraEquipped = false;
   private final Object2IntMap map = new Object2IntOpenHashMap();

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

            for (Entry entry : attributeModifiersComponent.modifiers()) {
               if (entry.attribute() == EntityAttributes.ARMOR || entry.attribute() == EntityAttributes.ARMOR_TOUGHNESS) {
                  double d = entry.modifier().value();

                  i += switch (entry.modifier().operation()) {
                     case ADD_VALUE -> (int)d;
                     case ADD_MULTIPLIED_BASE -> {
                        ClientPlayerEntity player = mc.player;
                        RegistryEntry attribute = entry.attribute();
                        yield (int)(d * player.getAttributeBaseValue(attribute));
                     }
                     case ADD_MULTIPLIED_TOTAL -> (int)(d * i);
                     default -> throw new MatchException(null, null);
                  };
               }
            }
         }

         return i;
      }
   }

   private int getEquipmentSlotIndex(Object obj) {
      return ((ItemStack)obj).contains(DataComponentTypes.GLIDER)
         ? 2
         : ((ItemStack)obj).<EquippableComponent>get(DataComponentTypes.EQUIPPABLE).slot().getEntitySlotId();
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!((BaritoneHelper)GGBoyClient.moduleManager.getModule(BaritoneHelper.class)).isEnabled()
            && !((ElytraFly)GGBoyClient.moduleManager.getModule(ElytraFly.class)).isEnabled()) {
            if (this.swapPending) {
               if (!this.elytraEquipped) {
                  mc.options.sneakKey.setPressed(true);
                  this.elytraEquipped = true;
               } else if (this.elytraEquipped) {
                  this.elytraEquipped = false;
                  this.swapPending = false;
                  mc.options.sneakKey.setPressed(false);
               }
            }

            if (mc.player != null) {
               if (!(mc.player.getInventory().getArmorStack(2).getItem() instanceof ArmorItem)) {
                  if (mc.player.isOnGround()
                     && (
                        mc.player.getInventory().getArmorStack(2).getItem() == Items.AIR
                           || mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA
                     )
                     && mc.currentScreen == null) {
                     int i = this.findBestArmorSlot();
                     if (i != -1) {
                        HotbarUtils.equipArmor(i, ArmorSlot.CHESTPLATE, true);
                        mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
                        this.swapPending = true;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.swapPending = false;
      this.elytraEquipped = false;
   }

   private int findBestArmorSlot() {
      List list = HotbarUtils.findSlotsByClass(ArmorItem.class);
      if (list.size() == 0) {
         return -1;
      } else {
         ArrayList list2 = new ArrayList();

         for (int i = 0; i < list.size(); i++) {
            if (mc.player.getInventory().getStack((Integer)list.get(i)).getItem() instanceof ArmorItem) {
               ItemStack stack = mc.player.getInventory().getStack((Integer)list.get(i));
               if (this.getEquipmentSlotIndex(stack) == 2) {
                  list2.add((Integer)list.get(i));
               }
            }
         }

         if (list2.size() == 0) {
            return -1;
         } else {
            int i2 = -1;
            int i3 = 0;

            for (int j = 0; j < list2.size(); j++) {
               int i4 = this.getArmorProtectionScore(mc.player.getInventory().getStack((Integer)list2.get(j)));
               if (i4 > i3) {
                  i3 = i4;
                  i2 = (Integer)list2.get(j);
               }
            }

            return i2;
         }
      }
   }

   public ElytraAndArmor() {
      super("ElytraAndArmor", "胸甲鞘翅自动切换", ModuleCategory.MOVEMENT);
      String s = "胸甲鞘翅自动切换";
      this.setDescription(s);
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (!this.isOutOfWorld()) {
         if (event.getKey() == 32 && KeyAction.fromId(event.getAction()) == KeyAction.Press) {
            if (this.lastSwitchTime == 0L) {
               this.lastSwitchTime = System.currentTimeMillis();
               return;
            }

            long l = System.currentTimeMillis();
            if ((float)(l - this.lastSwitchTime) > this.delay.getValue().floatValue() * 1000.0F) {
               this.lastSwitchTime = System.currentTimeMillis();
               return;
            }

            if (mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA) {
               this.lastSwitchTime = l;
               return;
            }

            if (mc.player.getInventory().getArmorStack(2).isEmpty() || mc.player.getInventory().getArmorStack(2).getItem() instanceof ArmorItem) {
               if (mc.currentScreen != null) {
                  mc.currentScreen.close();
               }

               int i = HotbarUtils.findLastItemSlot(Items.ELYTRA);
               if (i != -1) {
                  HotbarUtils.equipArmor(i, ArmorSlot.CHESTPLATE, true);
                  mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
               }
            }
         }
      }
   }
}
