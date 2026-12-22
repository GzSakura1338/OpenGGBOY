package me.ggboy.modules.misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.GameJoinEvent;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.events.impl.Render2DEvent;
import me.ggboy.events.impl.TotemPopEvent;
import me.ggboy.gui.NotificationMode;
import me.ggboy.managers.ChatManager;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.core.AntiCheat;
import me.ggboy.modules.core.HUD;
import me.ggboy.render.color.ChatColors;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.EntityInfoUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.text.Text;
public class Notifications extends Module {
   public BooleanSetting ignoreFriend = new BooleanSetting("ignoreFriend", "忽略好友.", false);
   public BooleanSetting totemPops = new BooleanSetting("TotemPops", "Notifies you in chat whenever a player pops a totem.", true);
   public BooleanSetting visualRange = new BooleanSetting("VisualRange", "Notifies you in chat whenever a player enters your render distance.", false);
   public ModeSetting sound;
   public BooleanSetting pearlThrows;
   public BooleanSetting armorNotice;
   public NumberSetting armorDamage;
   public BooleanSetting potionNotice;
   public BooleanSetting allways;
   public NumberSetting potionNums;
   public BooleanSetting potionTime;
   private final ArrayList list;
   private final ArrayList<Integer> trackedPearlIds;
   private List<String> pendingAlerts;

   @EventHandler
   public void onTotemPop(TotemPopEvent event) {
      if (this.totemPops.getValue()) {
         ChatManager chatManager = GGBoyClient.chatManager;
         String s2 = ChatColors.getPrimaryColor()
            + event.getPlayer().getName().getString()
            + ChatColors.getSecondaryColor()
            + " has popped "
            + ChatColors.getPrimaryColor()
            + event.getCount()
            + ChatColors.getSecondaryColor()
            + " totem"
            + (event.getCount() > 1 ? "s" : "")
            + ".";
         String string = "totem-pop-" + event.getPlayer().getName().getString();
         String s3 = s2;
         chatManager.sendMessage(s3, string);
      }
   }

   @EventHandler
   public void onGameJoin(GameJoinEvent event) {
      this.list.clear();
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         if (this.visualRange.getValue()) {
            Iterator iterator = mc.world.getEntities().iterator();

            while (iterator.hasNext()) {
               Entity entity = (Entity)iterator.next();
               if (entity instanceof PlayerEntity arg
                  && entity != mc.player
                  && (!this.ignoreFriend.getValue() || !GGBoyClient.friendManager.isFriend(entity.getName().getString()))
                  && !this.list.contains(arg)) {
                  this.list.add(arg);
                  GGBoyClient.chatManager
                     .sendMessage(
                        ChatColors.getPrimaryColor()
                           + (
                              ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).fakeName.getValue()
                                 ? PlayerUtils.encodePlayerName(arg)
                                 : arg.getName().getString()
                           )
                           + ChatColors.getSecondaryColor()
                           + " has entered your visual range.",
                        "visual-range-"
                           + (
                              ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).fakeName.getValue()
                                 ? PlayerUtils.encodePlayerName(arg)
                                 : arg.getName().getString()
                           )
                     );
                  if (!Objects.equals(NotificationMode.OFF.name(), this.sound.getValue())) {
                     GGBoyClient.soundManager.playNoticeByName(this.sound.getValue());
                  }
               }
            }

            if (!this.list.isEmpty()) {
               iterator = new ArrayList(this.list).iterator();

               while (iterator.hasNext()) {
                  PlayerEntity player2 = (PlayerEntity)iterator.next();
                  if (!mc.world.getPlayers().contains(player2)) {
                     this.list.remove(player2);
                     ChatManager chatManager = GGBoyClient.chatManager;
                     String s2 = String.valueOf(ChatColors.getPrimaryColor());
                     Class<AntiCheat> classValue = AntiCheat.class;
                     chatManager.sendMessage(
                        s2
                           + (
                              ((AntiCheat)GGBoyClient.moduleManager.getModule(classValue)).fakeName.getValue()
                                 ? PlayerUtils.encodePlayerName(player2)
                                 : player2.getName().getString()
                           )
                           + ChatColors.getSecondaryColor()
                           + " has left your visual range.",
                        "visual-range-"
                           + (
                              ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).fakeName.getValue()
                                 ? PlayerUtils.encodePlayerName(player2)
                                 : player2.getName().getString()
                           )
                     );
                  }
               }
            }
         }

         if (this.pearlThrows.getValue()) {
            Iterator iterator2 = mc.world.getEntities().iterator();

            while (iterator2.hasNext()) {
               Entity entity2 = (Entity)iterator2.next();
               if (entity2 instanceof EnderPearlEntity arg2 && arg2.getOwner() != null && !this.trackedPearlIds.contains(arg2.getId())) {
                  Object string = arg2.getOwner().getName().getString();
                  GGBoyClient.chatManager
                     .sendMessage(
                        "" + ChatColors.getPrimaryColor() + string + ChatColors.getSecondaryColor() + " threw a pearl towards " + EntityInfoUtils.getCorrectedPearlDirection(arg2).toString() + ".",
                        "pearl-throws-" + string
                     );
                  this.trackedPearlIds.add(arg2.getId());
               }
            }

            this.trackedPearlIds.removeIf(arg3 -> !(mc.world.getEntityById(arg3) instanceof EnderPearlEntity));
         }
      }
   }

   public Notifications() {
      super("Notifications", "Notifies you in chat whenever something significant happens.", ModuleCategory.MISCELLANEOUS);
      BooleanVisibility booleanVisibility = new BooleanVisibility(this.visualRange, true);
      String s2 = NotificationMode.OFF.name();
      Stream stream = Arrays.stream(NotificationMode.values()).map(Enum::name);
      IntFunction intFunction = String[]::new;
      this.sound = new ModeSetting("Sound", "声音提醒", booleanVisibility, s2, (String[])stream.toArray(intFunction));
      this.pearlThrows = new BooleanSetting("PearlThrows", "Notifies you in chat whenever a player throws a pearl.", true);
      this.armorNotice = new BooleanSetting("ArmorNotice", "Armor耐久度低警告.", false);
      this.armorDamage = new NumberSetting("ArmorDamage", "Armor耐久度.", new BooleanVisibility(this.armorNotice, true), 10, 0, 100);
      this.potionNotice = new BooleanSetting("PotionNotice", "神龟药水数量警告.", false);
      this.allways = new BooleanSetting("Allways", "神龟药水数量警告.", new BooleanVisibility(this.potionNotice, true), false);
      this.potionNums = new NumberSetting("PotionNums", "神龟数量.", new BooleanVisibility(this.potionNotice, true), 1, 1, 36);
      this.potionTime = new BooleanSetting("PotionTime", "药水时间.", false);
      this.list = new ArrayList();
      this.trackedPearlIds = new ArrayList();
      this.pendingAlerts = new ArrayList();
      this.setDescription("消息提醒");
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      int i = (Integer)GGBoyClient.playerTracker.getMap().getOrDefault(event.getPlayer().getUuid(), 0);
      if (this.totemPops.getValue() && i > 0) {
         GGBoyClient.chatManager
            .sendMessage(
               ChatColors.getPrimaryColor()
                  + (
                     ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).fakeName.getValue()
                        ? PlayerUtils.encodePlayerName(event.getPlayer())
                        : event.getPlayer().getName().getString()
                  )
                  + ChatColors.getSecondaryColor()
                  + " has died after popping "
                  + ChatColors.getPrimaryColor()
                  + i
                  + ChatColors.getSecondaryColor()
                  + " totem"
                  + (i > 1 ? "s" : "")
                  + ".",
               "totem-pop-" + event.getPlayer().getName().getString()
            );
      }
   }

   @EventHandler
   public void onRender2D(Render2DEvent event) {
      if (this.isInWorld()) {
         if (this.armorNotice.getValue()) {
            Iterable armorItems = mc.player.getArmorItems();
            String s2 = "";

            for (ItemStack stack : (Iterable<ItemStack>) (armorItems)) {
               if (stack != null
                  && stack.getItem() != Items.AIR
                  && stack.getMaxDamage() != 0
                  && (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage() <= this.armorDamage.getValue().intValue()) {
                  s2 = s2 + stack.getName().getString() + ",";
               }
            }

            if (!s2.equals("")) {
               int i = s2.length() - 1;
               s2 = s2.substring(0, i);
               String s3 = "§4§l警告§r§7:§4§l 你的§e" + s2 + "§4§l 耐久度过低!";
               ((HUD)GGBoyClient.moduleManager.getModule(HUD.class))
                  .drawTextWithGradient(
                     event.getContext(),
                     s3,
                     mc.getWindow().getScaledWidth() / 2,
                     mc.getWindow().getScaledHeight() / 2 - 12 - GGBoyClient.fontManager.getFontHeight(),
                     new java.awt.Color(255, 255, 255, 255)
                  );
            }
         }

         if (this.potionNotice.getValue()) {
            int i2;
            label144: {
               i2 = 0;
               int i3 = 0;
               ItemStack stack2 = mc.player.getInventory().getStack(i3);
               Item item = stack2.getItem();
               if (item instanceof PotionItem && InventoryUtils.hasSplashPotionEffect(stack2, StatusEffects.RESISTANCE.value(), 0)) {
                  i2++;
                  i3++;
               } else if (++i3 >= 36) {
                  break label144;
               }

               do {
                  stack2 = mc.player.getInventory().getStack(i3);
                  item = stack2.getItem();
                  if (item instanceof PotionItem && InventoryUtils.hasSplashPotionEffect(stack2, StatusEffects.RESISTANCE.value(), 0)) {
                     i2++;
                  }
               } while (++i3 < 36);
            }

            if (i2 <= this.potionNums.getValue().intValue() && (this.allways.getValue() || i2 != 0)) {
               String s4 = "§4§l警告§r§7:§4§l 你的§b§l神龟药水§4§l还剩§e" + i2 + "§4§l瓶!";
               if (i2 == 0) {
                  s4 = "§e§l警告§r§7:§e§l 你的§b§l神龟药水§e§l还剩" + i2 + "§e§l瓶!!!";
               }

               ((HUD)GGBoyClient.moduleManager.getModule(HUD.class))
                  .drawTextWithGradient(
                     event.getContext(),
                     s4,
                     mc.getWindow().getScaledWidth() / 2,
                     mc.getWindow().getScaledHeight() / 2 + 15 - GGBoyClient.fontManager.getFontHeight(),
                     new java.awt.Color(255, 255, 255, 255)
                  );
            }
         }

         if (this.potionTime.getValue()) {
            this.pendingAlerts.clear();
            Collection statusEffects = mc.player.getStatusEffects();
            if (mc.player.hasStatusEffect(StatusEffects.SLOWNESS) && mc.player.hasStatusEffect(StatusEffects.RESISTANCE)
               || mc.player.hasStatusEffect(StatusEffects.STRENGTH)) {
               for (StatusEffectInstance statusEffectInstance : (Iterable<StatusEffectInstance>) (statusEffects)) {
                  String s5 = "";
                  if (statusEffectInstance.getEffectType().equals(StatusEffects.RESISTANCE)) {
                     String s6 = statusEffectInstance.getEffectType().value().getName().getString() + (statusEffectInstance.getAmplifier() + 1);
                     String s7 = StatusEffectUtil.getDurationText(statusEffectInstance, 1.0F, mc.world.getTickManager().getTickRate())
                        .getString()
                        .replace(Text.translatable("effect.duration.infinite").getString(), "**:**");
                     String[] strings = s7.split(":");
                     int i4 = 0;
                     if (Integer.parseInt(strings[0]) > 0) {
                        i4 = Integer.parseInt(strings[0]) * 60;
                     }

                     if (Integer.parseInt(strings[1]) > 0) {
                        i4 += Integer.parseInt(strings[1]);
                     }

                     s5 = "" + "§a§l" + s6 + "§r§f: " + i4 + " ";
                  } else if (statusEffectInstance.getEffectType().equals(StatusEffects.STRENGTH)) {
                     String s8 = statusEffectInstance.getEffectType().value().getName().getString() + (statusEffectInstance.getAmplifier() + 1);
                     String s9 = StatusEffectUtil.getDurationText(statusEffectInstance, 1.0F, mc.world.getTickManager().getTickRate())
                        .getString()
                        .replace(Text.translatable("effect.duration.infinite").getString(), "**:**");
                     String[] strings2 = s9.split(":");
                     int i5 = 0;
                     if (Integer.parseInt(strings2[0]) > 0) {
                        i5 = Integer.parseInt(strings2[0]) * 60;
                     }

                     if (Integer.parseInt(strings2[1]) > 0) {
                        i5 += Integer.parseInt(strings2[1]);
                     }

                     s5 = "" + "§c§l" + s8 + "§r§f: " + i5 + " ";
                  }

                  if (!Objects.equals("", s5)) {
                     s5 = s5.replace("抗性提升", "抗性");
                     this.pendingAlerts.add(s5);
                  }
               }
            }

            if (!this.pendingAlerts.isEmpty()) {
               for (int i6 = 0; i6 < this.pendingAlerts.size(); i6++) {
                  Class<HUD> classValue = HUD.class;
                  ((HUD)GGBoyClient.moduleManager.getModule(classValue))
                     .drawTextWithGradient(
                        event.getContext(),
                        (String)this.pendingAlerts.get(i6),
                        mc.getWindow().getScaledWidth() / 2 - 30,
                        mc.getWindow().getScaledHeight() / 2 - 12 * (i6 + 1) - GGBoyClient.fontManager.getFontHeight(),
                        new java.awt.Color(255, 255, 255, 255)
                     );
               }
            }
         }
      }
   }
}
