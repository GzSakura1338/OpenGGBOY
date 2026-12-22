package me.ggboy.modules;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ModuleInfo;
import me.ggboy.events.impl.ModuleToggleEvent;
import me.ggboy.mixins.accessors.WorldRendererAccessor;
import me.ggboy.render.anim.Animation;
import me.ggboy.render.anim.Easing;
import me.ggboy.render.color.ChatColors;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.settings.Setting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.PreciseBlockPos;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public abstract class Module implements MinecraftAccess {
   private final String name;
   private final String displayName;
   private final ModuleCategory category;
   private String description = "无";
   private final boolean alwaysEnabled;
   private boolean enabled;
   private final List<Setting> settings;
   public BooleanSetting chatNotify;
   public BooleanSetting drawn;
   public BooleanSetting toggleOnRelese;
   public BindSetting bind;
   private final Animation toggleAnimation;

   public static boolean isBoxVisible(Box box) {
      return ((WorldRendererAccessor)mc.worldRenderer).getFrustum() != null && ((WorldRendererAccessor)mc.worldRenderer).getFrustum().isVisible(box);
   }

   public Module(String s2, String s3, ModuleCategory moduleCategory) {
      ModuleInfo moduleInfo = (ModuleInfo)this.getClass().getAnnotation(ModuleInfo.class);
      this.name = s2;
      this.displayName = s3;
      this.category = moduleCategory;
      this.alwaysEnabled = false;
      this.enabled = false;
      this.settings = new ArrayList();
      this.toggleAnimation = new Animation(300, Easing.EASE_OUT_CUBIC);
      this.chatNotify = new BooleanSetting("ChatNotify", "Notifies you in chat whenever the module gets toggled on or off.", true);
      this.drawn = new BooleanSetting("Drawn", "Renders the module's name on the HUD's module list.", true);
      this.toggleOnRelese = new BooleanSetting("ToggleOnRelese", "ToggleOnRelese", false);
      this.bind = new BindSetting("Bind", "The keybind that toggles the module on and off.", 0);
      if (this.alwaysEnabled) {
         this.enabled = true;
      }

      if (this.enabled) {
         GGBoyClient.EVENT_BUS.subscribe(this);
      }
   }

   @Generated
   public List getSettings() {
      return this.settings;
   }

   public boolean isInsideSolidBlock() {
      for (BlockPos pos : (Iterable<BlockPos>) (PlayerUtils.getOccupiedPositions(mc.player))) {
         if (mc.world.getBlockState(pos).isSolid() && mc.player.getBoundingBox().intersects(new Box(pos))) {
            return true;
         }
      }

      return false;
   }

   @Generated
   public BooleanSetting getToggleOnRelease() {
      return this.toggleOnRelese;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public boolean isEnabled() {
      return this.enabled;
   }

   public String getSuffix() {
      return "";
   }

   public boolean isInWorld() {
      return mc.player != null && mc.world != null;
   }

   @Generated
   public boolean isAlwaysEnabled() {
      return this.alwaysEnabled;
   }

   public static void sendSequencedPacket(SequencedPacketCreator sequencedPacketCreator) {
      if (mc.getNetworkHandler() != null && mc.world != null) {
         PendingUpdateManager incrementSequence = mc.world.getPendingUpdateManager().incrementSequence();
         PendingUpdateManager pendingUpdateManager = incrementSequence;

         try {
            int i = pendingUpdateManager.getSequence();
            mc.getNetworkHandler().sendPacket(sequencedPacketCreator.predict(i));
         } catch (Throwable e) {
            if (incrementSequence != null) {
               pendingUpdateManager = incrementSequence;

               try {
                  pendingUpdateManager.close();
               } catch (Throwable e2) {
                  e.addSuppressed(e2);
               }
            }

            throw e;
         }

         if (incrementSequence != null) {
            incrementSequence.close();
         }
      }
   }

   public int getBindKey() {
      return this.bind.getKey();
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }

   public void resetSettings() {
      for (Setting setting : this.settings) {
         if (setting instanceof BooleanSetting booleanSetting) {
            booleanSetting.reset();
         }

         if (setting instanceof NumberSetting numberSetting) {
            numberSetting.reset();
         }

         if (setting instanceof ModeSetting modeSetting) {
            modeSetting.reset();
         }

         if (setting instanceof StringSetting stringSetting) {
            stringSetting.reset();
         }

         if (setting instanceof BindSetting bindSetting) {
            bindSetting.reset();
         }

         if (setting instanceof RegistryListSetting registryListSetting) {
            registryListSetting.clear();
         }

         if (setting instanceof ColorSetting colorSetting) {
            colorSetting.reset();
         }
      }
   }

   public static BlockPos getPlayerBlockPos(boolean flag) {
      return new PreciseBlockPos(mc.player.getPos(), flag);
   }

   public void onDisable() {
   }

   @Generated
   public ModuleCategory getCategory() {
      return this.category;
   }

   public void logWithTimestamp(String s2) {
      LocalDateTime now = LocalDateTime.now();
      DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
   }

   @Generated
   public void setDescription(String s2) {
      this.description = s2;
   }

   public static float getTickDelta() {
      return mc.getRenderTickCounter().getTickDelta(true);
   }

   public Setting getSetting(String s2) {
      return (Setting)this.settings
         .stream()
         .filter(arg -> Objects.equals(s2.toUpperCase(), arg.getId().toUpperCase()) && !(arg instanceof GroupSetting))
         .findFirst()
         .orElse(null);
   }

   public boolean isOutOfWorld() {
      return mc.player == null || mc.world == null;
   }

   @Generated
   public BooleanSetting getDrawn() {
      return this.drawn;
   }

   public void sendMessage(String s2) {
      if (GGBoyClient.chatManager != null) {
         GGBoyClient.chatManager.sendTaggedMessagePlain(s2, this.getName());
      }
   }

   public void sendInfoMessage(String s2) {
      if (GGBoyClient.chatManager != null) {
         GGBoyClient.chatManager.sendTaggedMessageWithId(s2, this.getName(), "info-" + this.getName());
      }
   }

   public void onEnable() {
   }

   public void setBindKey(int i) {
      this.bind.setKey(i);
   }

   @Generated
   public BooleanSetting getChatNotify() {
      return this.chatNotify;
   }

   @Generated
   public Animation getToggleAnimation() {
      return this.toggleAnimation;
   }

   public void setEnabled(boolean flag, boolean flag2) {
      if (!this.alwaysEnabled) {
         if (flag != this.enabled) {
            this.enabled = flag;
            GGBoyClient.EVENT_BUS.post(new ModuleToggleEvent(this, this.enabled));
            if (this.enabled) {
               this.toggleAnimation.setEasing(Easing.EASE_OUT_CUBIC);
               if (flag2 && this.chatNotify.getValue()) {
                  GGBoyClient.chatManager
                     .sendMessage(
                        ChatColors.getPrimaryColor()
                           + this.name
                           + ChatColors.getSecondaryColor()
                           + "  Toggled  "
                           + Formatting.GREEN
                           + "ON"
                           + ChatColors.getSecondaryColor()
                           + ";",
                        "toggle-" + this.getName().toLowerCase()
                     );
               }

               this.onEnable();
               if (this.enabled) {
                  GGBoyClient.EVENT_BUS.subscribe(this);
               }
            } else {
               this.toggleAnimation.setEasing(Easing.EASE_IN_CUBIC);
               GGBoyClient.EVENT_BUS.unsubscribe(this);
               this.onDisable();
               if (flag2 && this.chatNotify.getValue()) {
                  GGBoyClient.chatManager
                     .sendMessage(
                        ChatColors.getPrimaryColor()
                           + this.name
                           + ChatColors.getSecondaryColor()
                           + "  Toggled  "
                           + Formatting.RED
                           + "OFF"
                           + ChatColors.getSecondaryColor()
                           + ";",
                        "toggle-" + this.getName().toLowerCase()
                     );
               }
            }
         }
      }
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   public void setEnabled(boolean flag) {
      this.setEnabled(flag, true);
   }

   public Module(String s2, String s3, ModuleCategory moduleCategory, boolean flag, boolean flag2, boolean flag3, int i) {
      ModuleInfo moduleInfo = (ModuleInfo)this.getClass().getAnnotation(ModuleInfo.class);
      this.name = s2;
      this.displayName = s3;
      this.category = moduleCategory;
      this.alwaysEnabled = flag;
      this.enabled = flag2;
      this.settings = new ArrayList();
      this.toggleAnimation = new Animation(300, Easing.EASE_OUT_CUBIC);
      this.chatNotify = new BooleanSetting("ChatNotify", "Notifies you in chat whenever the module gets toggled on or off.", true);
      this.drawn = new BooleanSetting("Drawn", "Renders the module's name on the HUD's module list.", flag3);
      this.toggleOnRelese = new BooleanSetting("ToggleOnRelese", "ToggleOnRelese", false);
      this.bind = new BindSetting("Bind", "The keybind that toggles the module on and off.", i);
      if (flag || flag2) {
         GGBoyClient.EVENT_BUS.subscribe(this);
      }
   }
}
