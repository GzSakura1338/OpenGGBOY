package me.ggboy.settings;
public class GroupExpandedVisibility extends SettingVisibility {
   private final GroupSetting groupSetting;

   public GroupExpandedVisibility(GroupSetting groupSetting) {
      super(groupSetting);
      this.groupSetting = groupSetting;
   }

   @Override
   public void update() {
      if (this.groupSetting.getVisibility() != null) {
         this.groupSetting.getVisibility().update();
         if (!this.groupSetting.getVisibility().isVisible()) {
            this.setVisible(false);
            return;
         }
      }

      this.setVisible(this.groupSetting.isExpanded());
   }
}
