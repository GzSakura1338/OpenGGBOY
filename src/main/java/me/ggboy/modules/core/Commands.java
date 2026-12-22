package me.ggboy.modules.core;

import java.util.Objects;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.misc.TextStyleUtils;
public class Commands extends Module {
   public StringSetting prefix = new StringSetting("Prefix", "Prefix", "The prefix that will be used to execute commands.", "-");
   public GroupSetting watermark = new GroupSetting("Watermark", "The category that contains all of the settings for the chat watermark.");
   public BooleanSetting watermark2 = new BooleanSetting(
      "Watermark", "Enabled", "Whether or not to have the client's watermark show up before every chat message.", new GroupExpandedVisibility(this.watermark), true
   );
   public StringSetting watermarkText = new StringSetting(
      "WatermarkText", "Text", "The text that will be shown as the watermark.", new GroupExpandedVisibility(this.watermark), "GGBOY"
   );
   public StringSetting opening = new StringSetting("Opening", "The symbol that will be placed before the watermark text.", new GroupExpandedVisibility(this.watermark), "[");
   public StringSetting closing = new StringSetting("Closing", "The symbol that will be placed after the watermark text.", new GroupExpandedVisibility(this.watermark), "]");
   public ModeSetting primaryWatermarkColor = new ModeSetting(
      "PrimaryWatermarkColor", "Primary", "The primary color for the watermark.", new GroupExpandedVisibility(this.watermark), "Client", TextStyleUtils.COLOR_NAMES
   );
   public ModeSetting secondaryWatermarkColor = new ModeSetting(
      "SecondaryWatermarkColor", "Secondary", "The secondary color for the watermark.", new GroupExpandedVisibility(this.watermark), "Dark Gray", TextStyleUtils.COLOR_NAMES
   );
   public GroupSetting message = new GroupSetting("Message", "The category that contains all of the settings for the chat messages themselves.");
   public ModeSetting primaryMessageColor = new ModeSetting(
      "PrimaryMessageColor", "Primary", "The primary color for the message.", new GroupExpandedVisibility(this.message), "Client", TextStyleUtils.COLOR_NAMES
   );
   public ModeSetting secondaryMessageColor = new ModeSetting(
      "SecondaryMessageColor", "Secondary", "The secondary color for the message.", new GroupExpandedVisibility(this.message), "White", TextStyleUtils.COLOR_NAMES
   );

   public Commands() {
      super("Commands", "Manages the client's command and chat message system.", ModuleCategory.CORE, true, false, false, 0);
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (Objects.equals("".toUpperCase(), this.prefix.getValue().toUpperCase())
         || Objects.equals(" ".toUpperCase(), this.prefix.getValue().toUpperCase())
         || Objects.equals("null".toUpperCase(), this.prefix.getValue().toUpperCase())) {
         this.prefix.setValue("-");
      }
   }
}
