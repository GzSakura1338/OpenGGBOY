package me.ggboy.modules.misc;

import com.google.common.collect.Sets;
import java.util.Set;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
public class NoSoundLag extends Module {
   public BooleanSetting armor = new BooleanSetting("Armor", "Prevents lagging caused by armor sounds.", true);
   public BooleanSetting withers = new BooleanSetting("Withers", "Prevents lagging caused by wither sounds.", true);
   public BooleanSetting ghasts = new BooleanSetting("Ghasts", "Prevents lagging caused by ghast sounds.", true);
   public static final Set blockedEquipSounds = Sets.newHashSet(
      new RegistryEntry[]{
         SoundEvents.ITEM_ARMOR_EQUIP_GENERIC,
         SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA,
         SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND,
         SoundEvents.ITEM_ARMOR_EQUIP_IRON,
         SoundEvents.ITEM_ARMOR_EQUIP_GOLD,
         SoundEvents.ITEM_ARMOR_EQUIP_CHAIN,
         SoundEvents.ITEM_ARMOR_EQUIP_LEATHER
      }
   );
   public static final Set blockedWitherSounds = Sets.newHashSet(
      new SoundEvent[]{
         SoundEvents.ENTITY_WITHER_AMBIENT,
         SoundEvents.ENTITY_WITHER_DEATH,
         SoundEvents.ENTITY_WITHER_BREAK_BLOCK,
         SoundEvents.ENTITY_WITHER_HURT,
         SoundEvents.ENTITY_WITHER_SPAWN,
         SoundEvents.ENTITY_WITHER_SHOOT
      }
   );
   public Set blockedGhastSounds = Sets.newHashSet(
      new SoundEvent[]{
         SoundEvents.ENTITY_GHAST_AMBIENT,
         SoundEvents.ENTITY_GHAST_DEATH,
         SoundEvents.ENTITY_GHAST_HURT,
         SoundEvents.ENTITY_GHAST_SCREAM,
         SoundEvents.ENTITY_GHAST_SHOOT,
         SoundEvents.ENTITY_GHAST_WARN
      }
   );

   public NoSoundLag() {
      super("NoSoundLag", "Prevents lagging caused by a large amount of sounds being played.", ModuleCategory.MISCELLANEOUS);
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof PlaySoundS2CPacket playSoundS2CPacket) {
         if ((!this.armor.getValue() || !blockedEquipSounds.contains(playSoundS2CPacket.getSound())) && (!this.withers.getValue() || !blockedWitherSounds.contains(playSoundS2CPacket.getSound().value()))) {
            if (!this.ghasts.getValue()) {
               return;
            }

            Set blockedGhastSounds2 = this.blockedGhastSounds;
            Object value = playSoundS2CPacket.getSound().value();
            if (!blockedGhastSounds2.contains(value)) {
               return;
            }
         }

         event.setCancelled(true);
      }
   }
}
