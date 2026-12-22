package me.ggboy.modules.misc;

import java.io.File;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.AttackEntityEvent;
import me.ggboy.events.impl.KillEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.misc.SoundFileUtils;
public class Sounds extends Module {
   public GroupSetting kills = new GroupSetting("Kills", "The kills category for the sounds.");
   public BooleanSetting killSound = new BooleanSetting("KillSound", "Play sounds when you kill a player.", new GroupExpandedVisibility(this.kills), true);
   public NumberSetting killVolume = new NumberSetting("KillVolume", "Volume", "The volume for the kill sounds.", new GroupExpandedVisibility(this.kills), 1.0F, 0.0F, 1.0F);
   public StringSetting killName = new StringSetting("KillName", "Name", "The name of the kill sound file.", new GroupExpandedVisibility(this.kills), "killsound.wav");
   public GroupSetting hits = new GroupSetting("Hits", "The hits category for the sounds.");
   public BooleanSetting hitSound = new BooleanSetting("HitSound", "Play sounds when you hit an entity.", new GroupExpandedVisibility(this.hits), true);
   public NumberSetting hitVolume = new NumberSetting("HitVolume", "Volume", "The volume for the hit sounds.", new GroupExpandedVisibility(this.hits), 1.0F, 0.0F, 1.0F);
   public StringSetting hitName = new StringSetting("HitName", "Name", "The name of the hit sound file.", new GroupExpandedVisibility(this.hits), "hitsound.wav");

   @EventHandler
   public void onAttackEntity(AttackEntityEvent event) {
      if (event.getPlayer() == mc.player) {
         if (this.hitSound.getValue()) {
            SoundFileUtils.playSoundFile(new File("GGBOY/Client/" + this.hitName.getValue()), this.hitVolume.getValue().floatValue());
         }
      }
   }

   public Sounds() {
      super("Sounds", "Plays custom sounds when something happens.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("声音调整");
   }

   @EventHandler
   public void onKill(KillEvent event) {
      if (!this.isOutOfWorld()) {
         if (this.killSound.getValue()) {
            SoundFileUtils.playSoundFile(new File("GGBOY/Client/" + this.killName.getValue()), this.killVolume.getValue().floatValue());
         }
      }
   }
}
