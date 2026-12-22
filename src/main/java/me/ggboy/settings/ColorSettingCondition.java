package me.ggboy.settings;
public class ColorSettingCondition extends SettingVisibility {
   private final ColorSetting colorSetting;
   private final boolean expectedFlag;
   private final ColorMode colorMode;

   @Override
   public void update() {
      if (this.colorSetting.getVisibility() != null) {
         this.colorSetting.getVisibility().update();
         if (!this.colorSetting.getVisibility().isVisible()) {
            this.setVisible(false);
            return;
         }
      }

      this.setVisible(this.colorMode == ColorMode.RAINBOW ? this.colorSetting.isRainbow() == this.expectedFlag : this.colorSetting.isSyncWithClientColor() == this.expectedFlag);
   }

   public ColorSettingCondition(ColorSetting colorSetting, boolean flag, ColorMode colorMode) {
      super(colorSetting);
      this.colorSetting = colorSetting;
      this.expectedFlag = flag;
      this.colorMode = colorMode;
   }
}
