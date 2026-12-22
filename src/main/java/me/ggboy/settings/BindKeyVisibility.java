package me.ggboy.settings;
public class BindKeyVisibility extends SettingVisibility {
   private final BindSetting bindSetting;
   private final int expectedKey;

   @Override
   public void update() {
      if (this.bindSetting.getVisibility() != null) {
         this.bindSetting.getVisibility().update();
         if (!this.bindSetting.getVisibility().isVisible()) {
            this.setVisible(false);
            return;
         }
      }

      this.setVisible(this.bindSetting.getKey() == this.expectedKey);
   }

   public BindKeyVisibility(BindSetting bindSetting, int i) {
      super(bindSetting);
      this.bindSetting = bindSetting;
      this.expectedKey = i;
   }
}
