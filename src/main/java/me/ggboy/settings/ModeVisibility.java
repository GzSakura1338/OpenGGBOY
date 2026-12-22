package me.ggboy.settings;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
public class ModeVisibility extends SettingVisibility {
   private final ModeSetting modeSetting;
   private final List<String> list;

   @Override
   public void update() {
      if (this.modeSetting.getVisibility() != null) {
         this.modeSetting.getVisibility().update();
         if (!this.modeSetting.getVisibility().isVisible()) {
            this.setVisible(false);
            return;
         }
      }

      boolean flag = false;

      for (String s : this.list) {
         String value = this.modeSetting.getValue();
         if (Objects.equals(s, value)) {
            flag = true;
            break;
         }
      }

      this.setVisible(flag);
   }

   public ModeVisibility(ModeSetting modeSetting, String... value) {
      super(modeSetting);
      this.modeSetting = modeSetting;
      this.list = Arrays.asList(value);
   }
}
