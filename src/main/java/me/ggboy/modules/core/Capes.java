package me.ggboy.modules.core;

import lombok.Generated;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.SettingChangedEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.ModeSetting;
import net.minecraft.util.Identifier;
public class Capes extends Module {
   public ModeSetting cape = new ModeSetting("Cape", "披风", "", this.getCapeNames());
   private Identifier id = Identifier.of("ggboy", "textures/cape.png");

   @Generated
   public ModeSetting getCape() {
      return this.cape;
   }

   public Capes() {
      super("Capes", "Applies the Sydney cape to yourself and to other users.", ModuleCategory.CORE, false, true, false, 0);
      this.setDescription("修改披风");
   }

   @Override
   public void onEnable() {
   }

   @EventHandler
   public void onSettingChanged(SettingChangedEvent event) {
      if (event.getSetting().equals(this.cape) && this.cape.getValue() != "") {
         this.id = Identifier.of("ggboy", "textures/capes/" + this.cape.getValue() + ".png");
      }
   }

   public String[] getCapeNames() {
      return new String[]{
         "b",
         "bacon",
         "bugtracker",
         "cape",
         "cape_1",
         "chara",
         "cherryblossom",
         "chouxiang_1",
         "cobalt",
         "common",
         "cubed",
         "cute_1",
         "cute_2",
         "cute_3",
         "cute_4",
         "dannybstyle",
         "doro",
         "eyeblossom",
         "fifteenanniversary",
         "frogcape",
         "gr8_escape",
         "home",
         "ikun",
         "ikun_1",
         "ikun_3",
         "julianclark",
         "mcchampionship",
         "menace",
         "millionth_customer",
         "ml_1",
         "pink_1",
         "pink_2",
         "pink_3",
         "pretty_1",
         "pretty_10",
         "pretty_2",
         "pretty_3",
         "pretty_4",
         "pretty_5",
         "pretty_6",
         "pretty_7",
         "pretty_8",
         "pretty_9",
         "qiaochi_1",
         "qiaochi_2",
         "tiktok"
      };
   }

   @Generated
   public Identifier getId() {
      return this.id;
   }
}
