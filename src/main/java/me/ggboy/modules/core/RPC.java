package me.ggboy.modules.core;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.math.MillisTimer;
import meteordevelopment.discordipc.DiscordIPC;
import meteordevelopment.discordipc.RichPresence;
public class RPC extends Module {
   public ModeSetting image = new ModeSetting(
      "Image",
      "The mode for the discord presence image.",
      "Random",
      new String[]{
         "MushyGrape",
         "Wizard",
         "EvilMushroom",
         "Nett",
         "Yns",
         "Weed",
         "Miku",
         "Miku2",
         "Rukia",
         "Rei",
         "Nigga",
         "Bladee",
         "VapeV4",
         "Skeletrix",
         "Maxon",
         "ChillGuy",
         "Random"
      }
   );
   public ModeSetting details = new ModeSetting("Details", "The mode for the discord presence details.", "Random", new String[]{"Custom", "Activity", "Random"});
   public StringSetting customDetails = new StringSetting(
      "CustomDetails", "The custom text to use in the discord presence details.", new ModeVisibility(this.details, "Custom"), "margielaware.cc"
   );
   private final String[] statusMessages = new String[]{
      "violently edging",
      "those who know",
      "getting money",
      "currently drinking and driving",
      "悉尼客户万岁",
      "jonking my shi",
      "FxckYouBxtchNxgga",
      "Playing 2b2t.pe",
      "batemanhook uid 3",
      "Abusing Fentanyl",
      "margielaware.cc",
      "richest person alive",
      "my richness powered by Sydney",
      "#hitmaker #trendsetter",
      "#beamer",
      "merry switchmas",
      "surf gang @ da beach +_+"
   };
   private final RichPresence richPresence = new RichPresence();
   private final MillisTimer millisTimer = new MillisTimer();
   private final MillisTimer refreshTimer = new MillisTimer();
   private int cooldownTicks = 0;

   @Override
   public void onDisable() {
      DiscordIPC.stop();
   }

   public RPC() {
      super("RPC", "Enabled the discord presence for the client.", ModuleCategory.CORE);
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.cooldownTicks > 0) {
         this.cooldownTicks--;
      } else {
         if (this.image.getValue().equals("Random")) {
            if (this.millisTimer.hasElapsed(600000)) {
               this.getClass();
               this.richPresence.setLargeImage(this.getImageKeyIndex() + "", "GGBOY 0.3.5");
               this.millisTimer.reset();
            }
         } else {
            this.getClass();
            this.richPresence.setLargeImage(this.getImageKeyIndex() + "", "GGBOY 0.3.5");
         }

         if (Objects.equals("Random", this.details.getValue())) {
            if (this.refreshTimer.hasElapsed(300000)) {
               this.richPresence.setDetails(this.getRandomDetails());
               this.refreshTimer.reset();
            }
         } else if (this.details.getValue().equals("Activity")) {
            if (mc.isInSingleplayer()) {
               this.richPresence.setDetails("Playing Singleplayer");
            } else if (mc.getCurrentServerEntry() != null) {
               this.richPresence.setDetails("Playing " + mc.getCurrentServerEntry().address);
            } else {
               this.richPresence.setDetails("Idling");
            }
         } else {
            this.richPresence.setDetails(this.customDetails.getValue());
         }

         DiscordIPC.setActivity(this.richPresence);
         this.cooldownTicks = 200;
      }
   }

   private String getRandomDetails() {
      return this.statusMessages[(int)MathUtils.randomBetween(this.statusMessages.length, 0.0)];
   }

   private int getImageKeyIndex() {
      String value = this.image.getValue();
      switch (value) {
         case "Random":
               return (int)MathUtils.randomBetween(15.0, 0.0);
            
         case "VapeV4":
               return 11;
            
         case "Wizard":
               return 1;
            
         case "EvilMushroom":
               return 2;
            
         case "Rei":
               return 8;
            
         case "Yns":
               return 4;
            
         case "Miku":
               return 6;
            
         case "Nett":
               return 3;
            
         case "Weed":
               return 5;
            
         case "Maxon":
               return 13;
            
         case "Miku2":
               return 15;
            
         case "Nigga":
               return 9;
            
         case "Rukia":
               return 7;
            
         case "Skeletrix":
               return 12;
            
         case "ChillGuy":
               return 14;
            
         case "Bladee":
               return 10;
            
      }

      return 0;
   }

   private void updateLargeImage() {
      RichPresence richPresence = this.richPresence;
      String s = this.getImageKeyIndex() + "";
      String s2 = "GGBOY 0.3.5";
      String s3 = s;
      richPresence.setLargeImage(s3, s2);
   }

   @Override
   public void onEnable() {
      DiscordIPC.start(1306415893160661003L, null);
      long l = GGBoyClient.START_TIME / 1000L;
      this.richPresence.setStart(l);
      this.getClass();
      this.richPresence.setLargeImage(this.getImageKeyIndex() + "", "GGBOY 0.3.5");
      if (this.details.getValue().equals("Random")) {
         this.richPresence.setDetails(this.getRandomDetails());
      }
   }
}
