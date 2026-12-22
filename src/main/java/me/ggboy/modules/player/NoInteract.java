package me.ggboy.modules.player;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import net.minecraft.item.Items;
public class NoInteract extends Module {
   public ModeSetting mode = new ModeSetting("Mode", "The way that right-clickable blocks will be ignored.", "Sneak", new String[]{"Sneak", "Disable"});
   public BooleanSetting gapple = new BooleanSetting("Gapple", "Only disables interactions when holding a golden apple in your main hand.", false);

   @Override
   public String getSuffix() {
      return this.mode.getValue();
   }

   public boolean shouldAllowInteract() {
      return !this.gapple.getValue() || mc.player.getMainHandStack().getItem().equals(Items.ENCHANTED_GOLDEN_APPLE);
   }

   public NoInteract() {
      super("NoInteract", "Prevents you from interacting with right-clickable blocks.", ModuleCategory.PLAYER);
      this.setDescription("无交互");
   }
}
