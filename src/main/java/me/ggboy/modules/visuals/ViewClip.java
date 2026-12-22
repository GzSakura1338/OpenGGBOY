package me.ggboy.modules.visuals;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.MouseScrollEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.NumberSetting;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;
public class ViewClip extends Module {
   public BooleanSetting extend = new BooleanSetting("Extend", "Changes the distance of the third person camera from yourself.", false);
   public NumberSetting distance = new NumberSetting(
      "Distance", "The distance of the third person camera from your character.", new BooleanVisibility(this.extend, true), 8.0F, 1.0F, 50.0F
   );
   public BooleanSetting scrolling = new BooleanSetting(
      "Scrolling", "Allows you to change the distance of the third person camera from yourself using the scroll wheel.", false
   );
   public BindSetting scrollKeybind = new BindSetting(
      "ScrollKeybind",
      "The keybind to change the distance of the third person camera from yourself using the scroll wheel.",
      new BooleanVisibility(this.scrolling, true),
      0
   );
   public NumberSetting scrollSensitivity = new NumberSetting(
      "ScrollSensitivity", "The sensitivity of the scroll wheel.", new BooleanVisibility(this.scrolling, true), 1.0F, 0.0F, 10.0F
   );
   public Boolean active = false;

   @Override
   public String getSuffix() {
      return this.extend.getValue() ? String.valueOf(this.distance.getValue().floatValue()) : "Vanilla";
   }

   @EventHandler
   public void onMouseScroll(MouseScrollEvent event) {
      if (mc.options.getPerspective() != Perspective.FIRST_PERSON && mc.currentScreen == null && this.scrolling.getValue() && this.active) {
         if (this.scrollSensitivity.getValue().floatValue() > 0.0F) {
            float f = this.distance.getValue().floatValue();
            f = (float)(f - event.vertical * 0.25 * (this.scrollSensitivity.getValue().floatValue() * f));
            if (f < this.distance.getMin().floatValue()) {
               f = this.distance.getMin().floatValue();
            }

            if (f > this.distance.getMax().floatValue()) {
               f = this.distance.getMax().floatValue();
            }

            this.distance.setValue(MathHelper.lerp(getTickDelta(), this.distance.getValue().floatValue(), f));
            event.setCancelled(true);
         }
      }
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.scrollKeybind.getKey() != 0 && event.getKey() == this.scrollKeybind.getKey() && KeyAction.fromId(event.getAction()) == KeyAction.Press) {
         this.active = true;
      }

      if (this.scrollKeybind.getKey() != 0
         && event.getKey() == this.scrollKeybind.getKey()
         && KeyAction.fromId(event.getAction()) == KeyAction.Release) {
         this.active = false;
      }
   }

   public ViewClip() {
      super("ViewClip", "Makes your camera clip through walls and allows you to change the camera's distance from yourself.", ModuleCategory.VISUALS);
      this.setDescription("第三人称视距调整");
   }
}
