package me.ggboy.managers;

import java.io.File;
import java.util.Objects;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl.Type;
import javax.sound.sampled.FloatControl;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.misc.HitSound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
public class SoundManager implements MinecraftAccess {
   public final Identifier KEYPRESS_ID = Identifier.of("ggboy:keypress");
   public SoundEvent KEYPRESS_SOUND = SoundEvent.of(this.KEYPRESS_ID);
   public final Identifier KEYRELEASE_ID = Identifier.of("ggboy:keyrelease");
   public SoundEvent KEYRELEASE_SOUND = SoundEvent.of(this.KEYRELEASE_ID);
   public final Identifier UWU_ID = Identifier.of("ggboy:uwu");
   public SoundEvent UWU_SOUND = SoundEvent.of(this.UWU_ID);
   public final Identifier ENABLE_ID = Identifier.of("ggboy:enable");
   public SoundEvent ENABLE_SOUND = SoundEvent.of(this.ENABLE_ID);
   public final Identifier DISABLE_ID = Identifier.of("ggboy:disable");
   public SoundEvent DISABLE_SOUND = SoundEvent.of(this.DISABLE_ID);
   public final Identifier MOAN_FIRST_ID = Identifier.of("ggboy:moan1");
   public SoundEvent MOAN_FIRST_SOUND = SoundEvent.of(this.MOAN_FIRST_ID);
   public final Identifier MOAN_SECOND_ID = Identifier.of("ggboy:moan2");
   public SoundEvent MOAN_SECOND_SOUND = SoundEvent.of(this.MOAN_SECOND_ID);
   public final Identifier MOAN_THIRD_ID = Identifier.of("ggboy:moan3");
   public SoundEvent MOAN_THIRD_SOUND = SoundEvent.of(this.MOAN_THIRD_ID);
   public final Identifier MOAN_FOURTH_ID = Identifier.of("ggboy:moan4");
   public SoundEvent MOAN_FOURTH_SOUND = SoundEvent.of(this.MOAN_FOURTH_ID);
   public final Identifier SKEET_ID = Identifier.of("ggboy:skeet");
   public SoundEvent SKEET_SOUND = SoundEvent.of(this.SKEET_ID);
   public final Identifier ORTHODOX_ID = Identifier.of("ggboy:orthodox");
   public SoundEvent ORTHODOX_SOUND = SoundEvent.of(this.ORTHODOX_ID);
   public final Identifier BOOLEAN_ID = Identifier.of("ggboy:boolean");
   public SoundEvent BOOLEAN_SOUND = SoundEvent.of(this.BOOLEAN_ID);
   public final Identifier SCROLL_ID = Identifier.of("ggboy:scroll");
   public SoundEvent SCROLL_SOUND = SoundEvent.of(this.SCROLL_ID);
   public final Identifier SWIPE_IN_ID = Identifier.of("ggboy:swipein");
   public SoundEvent SWIPE_IN_SOUND = SoundEvent.of(this.SWIPE_IN_ID);
   public final Identifier SWIPE_OUT_ID = Identifier.of("ggboy:swipeout");
   public SoundEvent SWIPE_OUT_SOUND = SoundEvent.of(this.SWIPE_OUT_ID);
   public final Identifier ALERT_ID = Identifier.of("ggboy:alert");
   public SoundEvent ALERT_SOUND = SoundEvent.of(this.ALERT_ID);
   public final Identifier PM_SOUND_ID = Identifier.of("ggboy:pmsound");
   public SoundEvent PM_SOUND = SoundEvent.of(this.PM_SOUND_ID);
   public final Identifier RIFK_ID = Identifier.of("ggboy:rifk");
   public SoundEvent RIFK_SOUND = SoundEvent.of(this.RIFK_ID);
   public final Identifier CUTIE_ID = Identifier.of("ggboy:cutie");
   public SoundEvent CUTIE_SOUND = SoundEvent.of(this.CUTIE_ID);
   public final Identifier NOTICE_FIRST_ID = Identifier.of("ggboy:notice1");
   public SoundEvent NOTICE_FIRST_SOUND = SoundEvent.of(this.NOTICE_FIRST_ID);
   public final Identifier NOTICE_SECOND_ID = Identifier.of("ggboy:notice2");
   public SoundEvent NOTICE_SECOND_SOUND = SoundEvent.of(this.NOTICE_SECOND_ID);
   public final Identifier NOTICE_THIRD_ID = Identifier.of("ggboy:notice3");
   public SoundEvent NOTICE_THIRD_SOUND = SoundEvent.of(this.NOTICE_THIRD_ID);
   public final Identifier CRIT_FIRST_ID = Identifier.of("ggboy:cirt1");
   public SoundEvent CRIT_FIRST_SOUND = SoundEvent.of(this.CRIT_FIRST_ID);
   public final Identifier CRIT_SECOND_ID = Identifier.of("ggboy:cirt2");
   public SoundEvent CRIT_SECOND_SOUND = SoundEvent.of(this.CRIT_SECOND_ID);
   public final Identifier CRIT_THIRD_ID = Identifier.of("ggboy:cirt3");
   public SoundEvent CRIT_THIRD_SOUND = SoundEvent.of(this.CRIT_THIRD_ID);
   public final Identifier CHAT_FIRST_ID = Identifier.of("ggboy:chat1");
   public SoundEvent CHAT_FIRST_SOUND = SoundEvent.of(this.CHAT_FIRST_ID);
   public final Identifier CHAT_SECOND_ID = Identifier.of("ggboy:chat2");
   public SoundEvent CHAT_SECOND_SOUND = SoundEvent.of(this.CHAT_SECOND_ID);
   public final Identifier CHAT_THIRD_ID = Identifier.of("ggboy:chat3");
   public SoundEvent CHAT_THIRD_SOUND = SoundEvent.of(this.CHAT_THIRD_ID);
   public final Identifier FLY_FIRST_ID = Identifier.of("ggboy:fly1");
   public SoundEvent FLY_FIRST_SOUND = SoundEvent.of(this.FLY_FIRST_ID);
   public final Identifier FLY_SECOND_ID = Identifier.of("ggboy:fly2");
   public SoundEvent FLY_SECOND_SOUND = SoundEvent.of(this.FLY_SECOND_ID);
   public final Identifier FLY_THIRD_ID = Identifier.of("ggboy:fly3");
   public SoundEvent FLY_THIRD_SOUND = SoundEvent.of(this.FLY_THIRD_ID);
   public final Identifier WARNING_ID = Identifier.of("ggboy:warning");
   public SoundEvent WARNING_SOUND = SoundEvent.of(this.WARNING_ID);
   public final Identifier SPEAR_USE_ID = Identifier.of("ggboy:spearuse");
   public SoundEvent SPEAR_USE_SOUND = SoundEvent.of(this.SPEAR_USE_ID);
   public final Identifier SPEAR_ATTACK_FIRST_ID = Identifier.of("ggboy:spearattack1");
   public SoundEvent SPEAR_ATTACK_FIRST_SOUND = SoundEvent.of(this.SPEAR_ATTACK_FIRST_ID);
   public final Identifier SPEAR_ATTACK_SECOND_ID = Identifier.of("ggboy:spearattack2");
   public SoundEvent SPEAR_ATTACK_SECOND_SOUND = SoundEvent.of(this.SPEAR_ATTACK_SECOND_ID);
   public final Identifier SPEAR_ATTACK_THIRD_ID = Identifier.of("ggboy:spearattack3");
   public SoundEvent SPEAR_ATTACK_THIRD_SOUND = SoundEvent.of(this.SPEAR_ATTACK_THIRD_ID);
   private final Stopwatch stopwatch = new Stopwatch();

   public void playSwipeIn() {
      this.playLocalSound(this.SWIPE_IN_SOUND);
   }

   public void registerSounds() {
      Registry.register(Registries.SOUND_EVENT, this.KEYPRESS_ID, this.KEYPRESS_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.KEYRELEASE_ID, this.KEYRELEASE_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.ENABLE_ID, this.ENABLE_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.DISABLE_ID, this.DISABLE_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.MOAN_FIRST_ID, this.MOAN_FIRST_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.MOAN_SECOND_ID, this.MOAN_SECOND_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.MOAN_THIRD_ID, this.MOAN_THIRD_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.MOAN_FOURTH_ID, this.MOAN_FOURTH_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.UWU_ID, this.UWU_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.SKEET_ID, this.SKEET_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.ORTHODOX_ID, this.ORTHODOX_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.SCROLL_ID, this.SCROLL_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.BOOLEAN_ID, this.BOOLEAN_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.SWIPE_IN_ID, this.SWIPE_IN_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.SWIPE_OUT_ID, this.SWIPE_OUT_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.ALERT_ID, this.ALERT_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.PM_SOUND_ID, this.PM_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.RIFK_ID, this.RIFK_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.CUTIE_ID, this.CUTIE_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.NOTICE_FIRST_ID, this.NOTICE_FIRST_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.NOTICE_SECOND_ID, this.NOTICE_SECOND_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.NOTICE_THIRD_ID, this.NOTICE_THIRD_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.CRIT_FIRST_ID, this.CRIT_FIRST_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.CRIT_SECOND_ID, this.CRIT_SECOND_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.CRIT_THIRD_ID, this.CRIT_THIRD_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.CHAT_FIRST_ID, this.CHAT_FIRST_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.CHAT_SECOND_ID, this.CHAT_SECOND_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.CHAT_THIRD_ID, this.CHAT_THIRD_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.FLY_FIRST_ID, this.FLY_FIRST_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.FLY_SECOND_ID, this.FLY_SECOND_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.FLY_THIRD_ID, this.FLY_THIRD_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.WARNING_ID, this.WARNING_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.SPEAR_USE_ID, this.SPEAR_USE_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.SPEAR_ATTACK_FIRST_ID, this.SPEAR_ATTACK_FIRST_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.SPEAR_ATTACK_SECOND_ID, this.SPEAR_ATTACK_SECOND_SOUND);
      Registry.register(Registries.SOUND_EVENT, this.SPEAR_ATTACK_THIRD_ID, this.SPEAR_ATTACK_THIRD_SOUND);
   }

   public void playRandomFlySound(BlockPos pos) {
      SoundEvent sound = switch ((int)randomRange(0.0F, 3.0F)) {
         case 0 -> this.SPEAR_ATTACK_FIRST_SOUND;
         case 1 -> this.SPEAR_ATTACK_SECOND_SOUND;
         case 2 -> this.SPEAR_ATTACK_THIRD_SOUND;
         default -> this.SPEAR_ATTACK_FIRST_SOUND;
      };
      SoundCategory PLAYERS = SoundCategory.PLAYERS;
      this.playBlockSound(pos, sound, mc.options.getSoundVolume(PLAYERS) * 100.0F);
   }

   public void playSwipeOut() {
      this.playLocalSound(this.SWIPE_OUT_SOUND);
   }

   public void playLocalSound(SoundEvent sound) {
      if (mc.player != null && mc.world != null) {
         mc.world.playSound(mc.player, mc.player.getBlockPos(), sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
      }
   }

   public void playWavClip(String s, float f) {
      try {
         Clip clip = AudioSystem.getClip();
         clip.open(AudioSystem.getAudioInputStream(new File("sounds", s + ".wav").getAbsoluteFile()));
         FloatControl floatControl = (FloatControl)clip.getControl(Type.MASTER_GAIN);
         floatControl.setValue(floatControl.getMaximum() - floatControl.getMinimum() * (f / 100.0F) + floatControl.getMinimum());
         clip.start();
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   public void playSpearUse() {
      SoundCategory PLAYERS = SoundCategory.PLAYERS;
      this.playSound(this.SPEAR_USE_SOUND, mc.options.getSoundVolume(PLAYERS) * 100.0F);
   }

   public void playBooleanToggle() {
      this.playLocalSound(this.BOOLEAN_SOUND);
   }

   public void playChatSound(String s, float f) {
      switch (s) {
         case "CHAT1":
               SoundEvent CHAT_FIRST_SOUND = this.CHAT_FIRST_SOUND;
               this.playSound(CHAT_FIRST_SOUND, f);
            
            break;
         case "CHAT2":
               this.playSound(this.CHAT_SECOND_SOUND, f);
            
            break;
         case "CHAT3":
               this.playSound(this.CHAT_THIRD_SOUND, f);
            
      }
   }

   public void playBlockSound(BlockPos pos, SoundEvent sound, float f) {
      if (mc.player != null && mc.world != null) {
         mc.world.playSound(mc.player, pos, sound, SoundCategory.BLOCKS, f / 100.0F, 1.0F);
      }
   }

   public void playHitSound(HitSound hitSound, float f) {
      switch (hitSound) {
         case UWU:
            this.playSound(this.UWU_SOUND, f);
            break;
         case CUTIE:
            this.playSound(this.CUTIE_SOUND, f);
            break;
         case MOAN:
            SoundEvent sound = switch ((int)randomRange(0.0F, 3.0F)) {
               case 0 -> this.MOAN_FIRST_SOUND;
               case 1 -> this.MOAN_SECOND_SOUND;
               case 2 -> this.MOAN_THIRD_SOUND;
               default -> this.MOAN_FOURTH_SOUND;
            };
            this.playSound(sound, f);
            break;
         case CUSTOM:
            this.playWavClip("hit", f);
      }
   }

   public void playWarning() {
      this.playSound(this.WARNING_SOUND, 100.0F);
   }

   public void playCritSound(String s, float f) {
      switch (s) {
         case "CIRT1":
               this.playSound(this.CRIT_FIRST_SOUND, f);
            
            break;
         case "CIRT2":
               SoundEvent CRIT_SECOND_SOUND = this.CRIT_SECOND_SOUND;
               this.playSound(CRIT_SECOND_SOUND, f);
            
            break;
         case "CIRT3":
               this.playSound(this.CRIT_THIRD_SOUND, f);
            
      }
   }

   public static float randomRange(float f, float f2) {
      return (float)(Math.random() * (f2 - f) + f);
   }

   public void playNoticeByName(String s) {
      switch (s) {
         case "NOTICE1":
               this.playLocalSound(this.NOTICE_FIRST_SOUND);
            
            break;
         case "NOTICE2":
               SoundEvent NOTICE_SECOND_SOUND = this.NOTICE_SECOND_SOUND;
               this.playLocalSound(NOTICE_SECOND_SOUND);
            
            break;
         case "NOTICE3":
               this.playLocalSound(this.NOTICE_THIRD_SOUND);
            
      }
   }

   public void playSound(SoundEvent sound, float f) {
      if (mc.player != null && mc.world != null) {
         mc.world.playSound(mc.player, mc.player.getBlockPos(), sound, SoundCategory.BLOCKS, f / 100.0F, 1.0F);
      }
   }

   public void playRandomSpearAttack(float f) {
      SoundEvent sound = switch ((int)randomRange(0.0F, 3.0F)) {
         case 0 -> this.FLY_FIRST_SOUND;
         case 1 -> this.FLY_SECOND_SOUND;
         case 2 -> this.FLY_THIRD_SOUND;
         default -> this.FLY_FIRST_SOUND;
      };
      this.playSound(sound, f);
   }

   public void playKeyPress() {
      float f = 100.0F;
      SoundEvent KEYPRESS_SOUND = this.KEYPRESS_SOUND;
      this.playSound(KEYPRESS_SOUND, f);
   }

   public void playScroll() {
      SoundEvent SCROLL_SOUND = this.SCROLL_SOUND;
      this.playLocalSound(SCROLL_SOUND);
   }

   public void playSpearAttackRandom(float f) {
      SoundEvent sound = switch ((int)randomRange(0.0F, 3.0F)) {
         case 0 -> this.FLY_FIRST_SOUND;
         case 1 -> this.FLY_SECOND_SOUND;
         case 2 -> this.FLY_THIRD_SOUND;
         default -> this.FLY_FIRST_SOUND;
      };
      this.playSound(sound, f);
   }
}
