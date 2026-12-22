package me.ggboy.modules.player;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.OpenScreenEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.mixins.accessors.AbstractSignEditScreenAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.StringSetting;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.client.gui.screen.ingame.MerchantScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
public class AutoSign extends Module {
   private String[] signLines;
   public BooleanSetting villagerMode = new BooleanSetting("Villager-Mode", "村民模式", true);
   public StringSetting line1 = new StringSetting("Line1", "第一行", new BooleanVisibility(this.villagerMode, false), "");
   public StringSetting line2 = new StringSetting("Line2", "第二行", new BooleanVisibility(this.villagerMode, false), "");
   public StringSetting line3 = new StringSetting("Line3", "第三行", new BooleanVisibility(this.villagerMode, false), "");
   public StringSetting line4 = new StringSetting("Line4", "第四行", new BooleanVisibility(this.villagerMode, false), "");
   private List list = new ArrayList();

   public AutoSign() {
      super("AutoSign", "自动过签名", ModuleCategory.PLAYER);
      this.setDescription("自动过签名/村民告示牌");
   }

   @Override
   public void onDisable() {
      this.signLines = null;
   }

   @EventHandler
   public void onOpenScreen(OpenScreenEvent event) {
      if (event.screen instanceof AbstractSignEditScreen && this.signLines != null) {
         SignBlockEntity sign = ((AbstractSignEditScreenAccessor)event.screen).getSign();
         ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
         UpdateSignC2SPacket updateSignC2SPacket = new UpdateSignC2SPacket(sign.getPos(), true, this.signLines[0], this.signLines[1], this.signLines[2], this.signLines[3]);
         networkHandler.sendPacket(updateSignC2SPacket);
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (!this.villagerMode.getValue()) {
         if (event.getPacket() instanceof UpdateSignC2SPacket) {
            this.signLines = ((UpdateSignC2SPacket)event.getPacket()).getText();
         }
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.villagerMode.getValue() && mc.currentScreen instanceof MerchantScreen merchantScreen) {
            TradeOfferList recipes = merchantScreen.getScreenHandler().getRecipes();
            ArrayList list = new ArrayList();

            for (int i = 0; i < recipes.size(); i++) {
               Set enchantmentEntries = EnchantmentHelper.getEnchantments(((TradeOffer)recipes.get(i)).getSellItem()).getEnchantmentEntries();
               Consumer consumer = arg -> {
                  Enchantment value = (Enchantment)((RegistryEntry)((Entry) arg).getKey()).value();
                  int i2 = ((Entry) arg).getIntValue();
                  String string = value.description().getString();
                  String s = string + i2;
                  list.add(s);
               };
               enchantmentEntries.forEach(consumer);
            }

            if (list.size() == 0) {
               this.signLines = null;
               return;
            }

            if (list.size() < 4) {
               for (int j = list.size(); j < 4; j++) {
                  list.add(" ");
               }

               this.signLines = (String[])list.toArray(new String[((List)list).size()]);
               return;
            }

            if (list.size() >= 4) {
               this.signLines = new String[]{(String)list.get(0), (String)list.get(1), (String)list.get(2), (String)((List)list).get(3)};
            }
         } else if (!this.villagerMode.getValue()) {
            this.signLines = new String[]{this.line1.getValue(), this.line2.getValue(), this.line3.getValue(), this.line4.getValue()};
         }
      }
   }
}
