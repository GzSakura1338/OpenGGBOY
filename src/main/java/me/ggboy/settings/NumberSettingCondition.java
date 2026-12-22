package me.ggboy.settings;

import me.ggboy.utils.world.Comparison;
public class NumberSettingCondition extends SettingVisibility {
   private final NumberSetting numberSetting;
   private final Number threshold;
   private final Comparison comparison;

   @Override
   public void update() {
      if (this.numberSetting.getVisibility() != null) {
         this.numberSetting.getVisibility().update();
         if (!this.numberSetting.getVisibility().isVisible()) {
            this.setVisible(false);
            return;
         }
      }

      if (this.numberSetting.getNumberType() == NumberType.INTEGER) {
         this.setVisible(
            this.comparison == Comparison.EQUALS
               ? this.numberSetting.getValue().intValue() == this.threshold.intValue()
               : (
                  this.comparison == Comparison.SMALLER
                     ? this.numberSetting.getValue().intValue() < this.threshold.intValue()
                     : this.numberSetting.getValue().intValue() > this.threshold.intValue()
               )
         );
      }

      if (this.numberSetting.getNumberType() == NumberType.LONG) {
         this.setVisible(
            this.comparison == Comparison.EQUALS
               ? this.numberSetting.getValue().longValue() == this.threshold.longValue()
               : (
                  this.comparison == Comparison.SMALLER
                     ? this.numberSetting.getValue().longValue() < this.threshold.longValue()
                     : this.numberSetting.getValue().longValue() > this.threshold.longValue()
               )
         );
      }

      if (this.numberSetting.getNumberType() == NumberType.DOUBLE) {
         this.setVisible(
            this.comparison == Comparison.EQUALS
               ? this.numberSetting.getValue().doubleValue() == this.threshold.doubleValue()
               : (
                  this.comparison == Comparison.SMALLER
                     ? this.numberSetting.getValue().doubleValue() < this.threshold.doubleValue()
                     : this.numberSetting.getValue().doubleValue() > this.threshold.doubleValue()
               )
         );
      }

      if (this.numberSetting.getNumberType() == NumberType.FLOAT) {
         boolean flag = this.comparison == Comparison.EQUALS
            ? this.numberSetting.getValue().floatValue() == this.threshold.floatValue()
            : (
               this.comparison == Comparison.SMALLER
                  ? this.numberSetting.getValue().floatValue() < this.threshold.floatValue()
                  : this.numberSetting.getValue().floatValue() > this.threshold.floatValue()
            );
         this.setVisible(flag);
      }
   }

   public NumberSettingCondition(NumberSetting numberSetting, Number number, Comparison comparison) {
      super(numberSetting);
      this.numberSetting = numberSetting;
      this.threshold = number;
      this.comparison = comparison;
   }
}
