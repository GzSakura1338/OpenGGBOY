package me.ggboy.modules.combat;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PacketSentEvent;
import me.ggboy.events.impl.SettingChangedEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.AttackSwitchHammerMode;
import me.ggboy.modules.modes.AttackSwitchWeapon;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.NameUtils;
import me.ggboy.utils.world.DamageUtils;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSources;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
public class AttackSwitchHammer extends Module {
   public ModeSetting mode = new ModeSetting(
      "Mode", "切换哪种锤子", AttackSwitchHammerMode.Piercing.name(), (String[])Arrays.stream(AttackSwitchHammerMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public ModeSetting weapon = new ModeSetting(
      "Weapon", "攻击后切换回哪种武器", AttackSwitchWeapon.Sword.displayName, (String[])Arrays.stream(AttackSwitchWeapon.values()).map(AttackSwitchWeapon::getDisplayName).toArray(String[]::new)
   );
   public BooleanSetting antiShield = new BooleanSetting("AntiShield", "反盾牌", true);
   public BooleanSetting noPost = new BooleanSetting("NoPost", "", false);
   public BooleanSetting pauseOnCrit = new BooleanSetting("PauseOnCrit", "开启刀爆时关闭", false);
   public BooleanSetting pauseOnGround = new BooleanSetting("pauseOnGround", "落地时停止", false);
   public BooleanSetting invSwap = new BooleanSetting("InvSwap", "背包鬼手", true);
   private LivingEntity entity = null;
   private final Object2IntMap map = new Object2IntOpenHashMap();
   private int previousSlot = -1;
   public boolean switching = false;

   public static Entity getTargetEntity(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return mc.world == null ? null : mc.world.getEntityById(playerInteractEntityC2SPacket.entityId);
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (!this.isOutOfWorld()) {
         if (!this.pauseOnGround.getValue() || !mc.player.isOnGround()) {
            if (!this.pauseOnCrit.getValue() || !((Criticals)GGBoyClient.moduleManager.getModule(Criticals.class)).isEnabled()) {
               Entity entity;
               if (event.getPacket() instanceof PlayerInteractEntityC2SPacket arg
                  && arg.type.getType() == InteractType.ATTACK
                  && !((entity = getTargetEntity(arg)) instanceof EndCrystalEntity)
                  && entity instanceof LivingEntity) {
                  if (this.noPost.getValue()) {
                     if (this.switching) {
                        return;
                     }

                     this.switching = true;
                     Packet packet = event.getPacket();
                     this.performWeaponSwitch((LivingEntity)entity);
                     mc.getNetworkHandler().sendPacket(packet);
                     this.restorePreviousSlot();
                     event.setCancelled(true);
                     this.switching = false;
                  } else {
                     this.performWeaponSwitch((LivingEntity)entity);
                  }
               }
            }
         }
      }
   }

   private int findBestWeaponSlot(Object obj) {
      int i;
      float f;
      label371: {
         int i2 = -1;
         i = 0;
         f = DamageUtils.getAttackDamage(mc.player, (LivingEntity)obj, mc.player.getInventory().getStack(i));
         if (mc.player.getInventory().getStack(i).getItem() instanceof SwordItem) {
            if (this.weapon.getValue().equals(AttackSwitchWeapon.Sword.displayName)
               && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
               && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
               float f2;
               label332: {
                  i2 = i;
                  f2 = f;
                  f = DamageUtils.getAttackDamage(mc.player, (LivingEntity)obj, mc.player.getInventory().getStack(++i));
                  if (mc.player.getInventory().getStack(i).getItem() instanceof SwordItem) {
                     if (this.weapon.getValue().equals(AttackSwitchWeapon.Sword.displayName)
                        && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                        && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                        && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                        && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
                        if (f > f) {
                           i2 = i;
                        }
                     } else if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem
                        && this.weapon.getValue().equals(AttackSwitchWeapon.Axe.displayName)
                        && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                        && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                        && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                        && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE
                        && f > f) {
                        break label332;
                     }
                  } else if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem
                     && this.weapon.getValue().equals(AttackSwitchWeapon.Axe.displayName)
                     && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                     && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                     && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                     && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE
                     && f > f) {
                     break label332;
                  }

                  while (true) {
                     if (++i >= 9) {
                        return i2;
                     }

                     f = DamageUtils.getAttackDamage(mc.player, (LivingEntity)obj, mc.player.getInventory().getStack(i));
                     if (mc.player.getInventory().getStack(i).getItem() instanceof SwordItem
                        && this.weapon.getValue().equals(AttackSwitchWeapon.Sword.displayName)
                        && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                        && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                        && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                        && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
                        if (f > f2) {
                           i2 = i;

                           while (++i < 9) {
                              f = DamageUtils.getAttackDamage(mc.player, (LivingEntity)obj, mc.player.getInventory().getStack(i));
                              if (mc.player.getInventory().getStack(i).getItem() instanceof SwordItem
                                 && this.weapon.getValue().equals(AttackSwitchWeapon.Sword.displayName)
                                 && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                                 && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                                 && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                                 && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
                                 if (i2 == -1) {
                                    break label371;
                                 }

                                 if (f > f2) {
                                    i2 = i;
                                 }
                              } else if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem
                                 && this.weapon.getValue().equals(AttackSwitchWeapon.Axe.displayName)
                                 && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                                 && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                                 && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                                 && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
                                 if (i2 == -1) {
                                    break label371;
                                 }

                                 if (f > f2) {
                                    i2 = i;
                                 }
                              }
                           }

                           return i2;
                        }
                     } else if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem
                        && this.weapon.getValue().equals(AttackSwitchWeapon.Axe.displayName)
                        && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                        && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                        && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                        && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE
                        && f > f2) {
                        break;
                     }
                  }
               }

               i2 = i;

               while (++i < 9) {
                  f = DamageUtils.getAttackDamage(mc.player, (LivingEntity)obj, mc.player.getInventory().getStack(i));
                  if (mc.player.getInventory().getStack(i).getItem() instanceof SwordItem
                     && this.weapon.getValue().equals(AttackSwitchWeapon.Sword.displayName)
                     && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                     && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                     && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                     && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
                     if (i2 == -1) {
                        break label371;
                     }

                     if (f > f2) {
                        i2 = i;
                     }
                  } else if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem
                     && this.weapon.getValue().equals(AttackSwitchWeapon.Axe.displayName)
                     && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                     && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                     && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                     && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
                     if (i2 == -1) {
                        break label371;
                     }

                     if (f > f2) {
                        i2 = i;
                     }
                  }
               }

               return i2;
            }

            if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem
               && this.weapon.getValue().equals(AttackSwitchWeapon.Axe.displayName)
               && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
               && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
               break label371;
            }

            i++;
         } else {
            if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem
               && this.weapon.getValue().equals(AttackSwitchWeapon.Axe.displayName)
               && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
               && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
               break label371;
            }

            if (++i >= 9) {
               return i2;
            }
         }

         while (true) {
            f = DamageUtils.getAttackDamage(mc.player, (LivingEntity)obj, mc.player.getInventory().getStack(i));
            if (mc.player.getInventory().getStack(i).getItem() instanceof SwordItem
                  && this.weapon.getValue().equals(AttackSwitchWeapon.Sword.displayName)
                  && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                  && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                  && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                  && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE
               || mc.player.getInventory().getStack(i).getItem() instanceof AxeItem
                  && this.weapon.getValue().equals(AttackSwitchWeapon.Axe.displayName)
                  && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
                  && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
                  && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
                  && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
               break;
            }

            if (++i >= 9) {
               return i2;
            }
         }
      }

      outerLoop:
      while (true) {
         int i3 = i;
         float f3 = f;

         while (++i < 9) {
            f = DamageUtils.getAttackDamage(mc.player, (LivingEntity)obj, mc.player.getInventory().getStack(i));
            if (mc.player.getInventory().getStack(i).getItem() instanceof SwordItem
               && this.weapon.getValue().equals(AttackSwitchWeapon.Sword.displayName)
               && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
               && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
               if (i3 == -1) {
                  continue outerLoop;
               }

               if (f > f3) {
                  i3 = i;
               }
            } else if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem
               && this.weapon.getValue().equals(AttackSwitchWeapon.Axe.displayName)
               && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
               && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
               if (i3 == -1) {
                  continue outerLoop;
               }

               if (f > f3) {
                  i3 = i;
               }
            }
         }

         return i3;
      }
   }

   @EventHandler
   public void onSettingChanged(SettingChangedEvent event) {
      if (event.getSetting().equals(this.noPost)) {
         this.switching = false;
      }
   }

   @EventHandler
   public void onPacketSent(PacketSentEvent event) {
      if (!this.isOutOfWorld()) {
         if (!this.pauseOnGround.getValue() || !mc.player.isOnGround()) {
            if (!this.pauseOnCrit.getValue() || !((Criticals)GGBoyClient.moduleManager.getModule(Criticals.class)).isEnabled()) {
               if (event.getPacket() instanceof PlayerInteractEntityC2SPacket arg
                  && arg.type.getType() == InteractType.ATTACK
                  && !(getTargetEntity(arg) instanceof EndCrystalEntity)
                  && !this.noPost.getValue()) {
                  this.restorePreviousSlot();
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.entity = null;
      this.previousSlot = -1;
      this.switching = false;
   }

   public static InteractType getInteractType(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return playerInteractEntityC2SPacket.type.getType();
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

   public AttackSwitchHammer() {
      super("AttackSwitchHammer", "攻击切换重锤", ModuleCategory.COMBAT);
      this.setDescription("攻击切换重锤");
   }

   private int getArmorSlotIndex(Object obj) {
      return ((ItemStack)obj).contains(DataComponentTypes.GLIDER)
         ? 2
         : ((ItemStack)obj).<EquippableComponent>get(DataComponentTypes.EQUIPPABLE).slot().getEntitySlotId();
   }

   public void restorePreviousSlot() {
      if (this.weapon.getValue().equals(AttackSwitchWeapon.None.displayName)) {
         if (this.previousSlot != -1 && this.previousSlot != mc.player.getInventory().selectedSlot) {
            if (this.previousSlot < 9) {
               InventoryUtils.selectHotbarSlot(this.previousSlot);
            } else {
               InventoryUtils.swapWithSelectedSlot(this.previousSlot);
            }

            this.previousSlot = -1;
         }
      } else {
         if (this.entity != null) {
            int i = this.findBestWeaponSlot(this.entity);
            if (i == -1) {
               return;
            }

            InventoryUtils.selectHotbarSlot(i);
            this.entity = null;
         }
      }
   }

   @Override
   public void onDisable() {
      this.entity = null;
      this.previousSlot = -1;
      this.switching = false;
   }

   public void performWeaponSwitch(LivingEntity entity) {
      int i;
      label228: {
         this.entity = entity;
         this.previousSlot = mc.player.getInventory().selectedSlot;
         if ((mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING || mc.player.getMainHandStack().getItem() instanceof PickaxeItem)
            && mc.player.isOnGround()) {
            label147: {
               i = -1;
               float f = -1.0F;
               int i2 = 0;
               float f2 = DamageUtils.getAttackDamage(mc.player, this.entity, mc.player.getInventory().getStack(0));
               if (mc.player.getInventory().getStack(0).getItem() instanceof SwordItem) {
                  i = i2;
                  f = f2;
                  i2++;
               } else if (++i2 >= 9) {
                  break label147;
               }

               do {
                  f2 = DamageUtils.getAttackDamage(mc.player, this.entity, mc.player.getInventory().getStack(i2));
                  if (mc.player.getInventory().getStack(i2).getItem() instanceof SwordItem) {
                     if (i == -1) {
                        i = i2;
                        f = f2;
                     } else if (f2 > f) {
                        i = i2;
                     }
                  }
               } while (++i2 < 9);
            }

            if (i != -1) {
               break label228;
            }
         } else {
            int i3;
            label239: {
               label225: {
                  if (this.antiShield.getValue() && entity instanceof PlayerEntity player) {
                     DamageSources damageSources = mc.world.getDamageSources();
                     ClientPlayerEntity player2 = mc.player;
                     if (player.blockedByShield(damageSources.playerAttack(player2))) {
                        i3 = 0;
                        if (mc.player.getInventory().getStack(0).getItem() instanceof AxeItem
                           || mc.player.getInventory().getStack(++i3).getItem() instanceof AxeItem) {
                           break label239;
                        }

                        while (++i3 < 36) {
                           if (mc.player.getInventory().getStack(i3).getItem() instanceof AxeItem) {
                              if (i3 < 9) {
                                 break label239;
                              }
                              break label225;
                           }
                        }
                     }
                  }

                  if (this.mode.getValue().equals(AttackSwitchHammerMode.Axe.name())) {
                     i = 0;
                     if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                        break label228;
                     }

                     i++;

                     do {
                        if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                           break label228;
                        }
                     } while (++i < 9);
                  }

                  if (mc.player.getMainHandStack().getItem() == Items.MACE) {
                     this.previousSlot = -1;
                     return;
                  }

                  i = -1;
                  i3 = -1;
                  int i4 = 0;
                  if (this.invSwap.getValue()) {
                  }

                  label173: {
                     if (mc.player.getInventory().getStack(i4).getItem() != Items.MACE) {
                        i4++;
                        if (this.invSwap.getValue()) {
                           while (mc.player.getInventory().getStack(i4).getItem() != Items.MACE) {
                              if (++i4 >= (this.invSwap.getValue() ? 36 : 9)) {
                                 String value = this.mode.getValue();
                                 if (Objects.equals(AttackSwitchHammerMode.Piercing.name(), value)) {
                                 }

                                 value = this.mode.getValue();
                                 if (Objects.equals(AttackSwitchHammerMode.Dense.name(), value)) {
                                 }

                                 if (this.mode.getValue().equals(AttackSwitchHammerMode.Auto.name()) && mc.player.fallDistance > 1.5) {
                                 }

                                 return;
                              }
                           }
                        } else if (mc.player.getInventory().getStack(i4).getItem() != Items.MACE) {
                           do {
                              if (++i4 >= (this.invSwap.getValue() ? 36 : 9)) {
                                 break label173;
                              }
                           } while (mc.player.getInventory().getStack(i4).getItem() != Items.MACE);
                        }
                     }

                     outerLoop2:
                     while (true) {
                        NameUtils.readEnchantments(mc.player.getInventory().getStack(i4), this.map);
                        int i5 = NameUtils.getLevel(this.map, Enchantments.DENSITY);
                        int i6 = NameUtils.getLevel(this.map, Enchantments.BREACH);
                        if (i5 > 0) {
                           i = i4;
                        }

                        if (i6 > 0) {
                           i3 = i4;
                        }

                        do {
                           if (++i4 >= (this.invSwap.getValue() ? 36 : 9)) {
                              break outerLoop2;
                           }
                        } while (mc.player.getInventory().getStack(i4).getItem() != Items.MACE);
                     }
                  }

                  String value2 = this.mode.getValue();
                  if (Objects.equals(AttackSwitchHammerMode.Piercing.name(), value2) && i3 != -1) {
                     if (i3 < 9) {
                        InventoryUtils.selectHotbarSlot(i3);
                     } else {
                        InventoryUtils.swapWithSelectedSlot(i3);
                        this.previousSlot = i3;
                     }
                  }

                  value2 = this.mode.getValue();
                  if (Objects.equals(AttackSwitchHammerMode.Dense.name(), value2) && i != -1) {
                     if (i < 9) {
                        InventoryUtils.selectHotbarSlot(i);
                     } else {
                        InventoryUtils.swapWithSelectedSlot(i);
                        this.previousSlot = i;
                     }
                  }

                  if (!this.mode.getValue().equals(AttackSwitchHammerMode.Auto.name())) {
                     return;
                  }

                  if (mc.player.fallDistance > 1.5 && i != -1) {
                     if (i < 9) {
                        InventoryUtils.selectHotbarSlot(i);
                     } else {
                        InventoryUtils.swapWithSelectedSlot(i);
                        this.previousSlot = i;
                     }

                     return;
                  }

                  if (i3 == -1) {
                     return;
                  }

                  if (i3 < 9) {
                     InventoryUtils.selectHotbarSlot(i3);
                     return;
                  }
               }

               InventoryUtils.swapWithSelectedSlot(i3);
               this.previousSlot = i3;
               return;
            }

            InventoryUtils.selectHotbarSlot(i3);
         }

         return;
      }

      InventoryUtils.selectHotbarSlot(i);
   }

   private int findBestArmorSlot() {
      List list = HotbarUtils.findSlotsByClass(ArmorItem.class);
      if (list.size() == 0) {
         return -1;
      } else {
         ArrayList list2 = new ArrayList();

         for (int i = 0; i < list.size(); i++) {
            if (mc.player.getInventory().getStack((Integer)list.get(i)).getItem() instanceof ArmorItem
               && this.getArmorSlotIndex(mc.player.getInventory().getStack((Integer)list.get(i))) == 2) {
               list2.add((Integer)list.get(i));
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
}
