package me.ggboy.settings;
public class BooleanVisibility extends SettingVisibility {
   private final BooleanSetting booleanSetting;
   private final boolean expectedValue;

   public BooleanVisibility(BooleanSetting booleanSetting, boolean flag) {
      super(booleanSetting);
      this.booleanSetting = booleanSetting;
      this.expectedValue = flag;
   }

   @Override
   public void update() {
      if (this.booleanSetting.getVisibility() != null) {
         this.booleanSetting.getVisibility().update();
         if (!this.booleanSetting.getVisibility().isVisible()) {
            this.setVisible(false);
            return;
         }
      }

      this.setVisible(this.booleanSetting.getValue() == this.expectedValue);
   }
}
