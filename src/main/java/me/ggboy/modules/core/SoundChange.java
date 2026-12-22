package me.ggboy.modules.core;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.AttackEntityEvent;
import me.ggboy.events.impl.ChatMessageAddEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlaySoundEvent;
import me.ggboy.managers.SoundManager;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.misc.ChatSound;
import me.ggboy.utils.misc.CritSound;
import me.ggboy.utils.misc.HitSound;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
public class SoundChange extends Module {
   public ModeSetting hitSound = new ModeSetting(
      "HitSound", "击中声音", "OFF", (String[])Arrays.stream(HitSound.values()).map(arg -> arg.name()).toArray(String[]::new)
   );
   public final NumberSetting hitVolume = new NumberSetting("HitVolume", "击中声音大小", 100, 0, 100);
   public ModeSetting cirtSound = new ModeSetting(
      "CirtSound", "暴击声音", "OFF", (String[])Arrays.stream(CritSound.values()).map(arg -> arg.name()).toArray(String[]::new)
   );
   public final NumberSetting cirtVolume = new NumberSetting("CirtVolume", "暴击声音大小", 100, 0, 100);
   public ModeSetting chatSound = new ModeSetting(
      "ChatSound", "聊天栏中提到你时的提示音", "OFF", (String[])Arrays.stream(ChatSound.values()).map(arg -> arg.name()).toArray(String[]::new)
   );
   public final NumberSetting chatVolume = new NumberSetting("chatVolume", "聊天提示音大小", 100, 0, 100);
   public BooleanSetting fireWorkSound = new BooleanSetting("FireWorkSound", "烟花声音", false);
   public final NumberSetting fireWorkVolume = new NumberSetting("FireWorkVolume", "烟花声音大小", new BooleanVisibility(this.fireWorkSound, true), 100, 0, 100);
   public BooleanSetting potionWarning = new BooleanSetting("PotionWarning", "神龟药效警告", true);
   public final NumberSetting times = new NumberSetting("times", "低于该药效时间开始发出警告", new BooleanVisibility(this.potionWarning, true), 5, 1, 15);
   public Stopwatch stopwatch = new Stopwatch();

   public SoundChange() {
      super("SoundChange", "修改游戏内的声音", ModuleCategory.CORE, true, true, false, 0);
   }

   @EventHandler
   public void onChatMessageAdd(ChatMessageAddEvent event) {
   }

   @EventHandler
   public void onAttackEntity(AttackEntityEvent event) {
      if (event.getEntity() instanceof PlayerEntity) {
         SoundManager soundManager = GGBoyClient.soundManager;
         HitSound hitSound2 = HitSound.valueOf(this.hitSound.getValue().toUpperCase());
         float f = this.hitVolume.getValue().floatValue();
         HitSound hitSound3 = hitSound2;
         soundManager.playHitSound(hitSound3, f);
      }
   }

   public static Entity getTargetEntity(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return mc.world == null ? null : mc.world.getEntityById(playerInteractEntityC2SPacket.entityId);
   }

   @EventHandler
   public void onPlaySound(PlaySoundEvent event) {
      if (this.isInWorld()) {
         if (!Objects.equals(CritSound.OFF.name(), this.cirtSound.getValue())) {
            Identifier id = event.soundInstance.getId();
            Identifier id2 = SoundEvents.ENTITY_PLAYER_ATTACK_CRIT.id();
            if (id.equals(id2)) {
               event.setCancelled(true);
               GGBoyClient.soundManager.playCritSound(this.cirtSound.getValue().toUpperCase(), this.cirtVolume.getValue().floatValue());
            }
         }

         String value = this.hitSound.getValue();
         if (!Objects.equals(CritSound.OFF.name(), value)
            && event.soundInstance.getId().equals(SoundEvents.ENTITY_PLAYER_HURT.id())
            && PlayerUtils.distanceTo(event.soundInstance.getX(), event.soundInstance.getY(), event.soundInstance.getZ()) > 1.0) {
            boolean flag = true;
            event.setCancelled(flag);
         }

         if (this.fireWorkSound.getValue()
            && event.soundInstance.getId().equals(SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH.id())
            && PlayerUtils.distanceTo(event.soundInstance.getX(), event.soundInstance.getY(), event.soundInstance.getZ()) < 2.0) {
            event.setCancelled(true);
            SoundManager soundManager = GGBoyClient.soundManager;
            float f = this.fireWorkVolume.getValue().floatValue();
            soundManager.playRandomSpearAttack(f);
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         Collection statusEffects = mc.player.getStatusEffects();
         if (mc.player.hasStatusEffect(StatusEffects.SLOWNESS)
            && mc.player.hasStatusEffect(StatusEffects.RESISTANCE)
            && this.potionWarning.getValue()) {
            for (StatusEffectInstance statusEffectInstance : (Iterable<StatusEffectInstance>) (statusEffects)) {
               if (statusEffectInstance.getEffectType().equals(StatusEffects.RESISTANCE)) {
                  Class<HUD> classValue = HUD.class;
                  String s2 = ((HUD)GGBoyClient.moduleManager.getModule(classValue)).formatEffectText(statusEffectInstance);
                  String[] strings = s2.split(":");
                  if (strings.length < 2) {
                     return;
                  }

                  String s3 = strings[1].replace("s", "").replace(" ", "");
                  if (!s3.equals("**")) {
                     int i = Integer.parseInt(s3);
                     if (i < this.times.getValue().intValue() && this.stopwatch.hasPassed(2000L) && i > 1) {
                        GGBoyClient.soundManager.playWarning();
                        this.stopwatch.reset();
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerInteractEntityC2SPacket arg
         && arg.type.getType() == InteractType.ATTACK
         && getTargetEntity(arg) instanceof PlayerEntity) {
         GGBoyClient.soundManager.playHitSound(HitSound.valueOf(this.hitSound.getValue().toUpperCase()), this.hitVolume.getValue().floatValue());
      }
   }

   public static InteractType getInteractType(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return playerInteractEntityC2SPacket.type.getType();
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (this.isInWorld() && !Objects.equals(ChatSound.OFF.name(), this.chatSound.getValue())) {
         if (event.getPacket() instanceof GameMessageS2CPacket gameMessageS2CPacket) {
            String toLowerCase = gameMessageS2CPacket.content().getString().toLowerCase();
            if (!this.chatSound.getValue().equals(ChatSound.OFF.name())
               && (
                  toLowerCase.contains("whisper")
                     || toLowerCase.contains("-> я")
                     || toLowerCase.contains("-> me")
                     || toLowerCase.contains(" says:")
                     || toLowerCase.contains("\ud83d\udce8")
                     || toLowerCase.contains("悄悄的对你")
                     || toLowerCase.contains("悄悄地对你")
               )
               && !toLowerCase.contains("\ud83d\udce8 你")) {
               GGBoyClient.soundManager.playChatSound(this.chatSound.getValue().toUpperCase(), this.chatVolume.getValue().intValue());
            }
         }

         if (event.getPacket() instanceof ChatMessageS2CPacket arg
            && ((RegistryKey)arg.serializedParameters().type().getKey().get()).equals(MessageType.MSG_COMMAND_INCOMING)) {
            GGBoyClient.soundManager.playChatSound(this.chatSound.getValue().toUpperCase(), this.chatVolume.getValue().intValue());
         }
      }
   }
}
