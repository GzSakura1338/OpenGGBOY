package me.ggboy.settings;
public class StringSettingCondition extends SettingVisibility {
   private final StringSetting stringSetting;
   private final String expectedValue;

   @Override
   public void update() {
      if (this.stringSetting.getVisibility() != null) {
         this.stringSetting.getVisibility().update();
         if (!this.stringSetting.getVisibility().isVisible()) {
            this.setVisible(false);
            return;
         }
      }

      this.setVisible(this.stringSetting.getValue().equals(this.expectedValue));
   }

   public StringSettingCondition(StringSetting stringSetting, String s) {
      super(stringSetting);
      this.stringSetting = stringSetting;
      this.expectedValue = s;
   }
}
