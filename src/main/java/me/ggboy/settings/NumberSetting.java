package me.ggboy.settings;

import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.SettingChangedEvent;
public class NumberSetting extends Setting {
   private Number value;
   private final Number defaultValue;
   private final Number min;
   private final Number max;

   public NumberSetting(String s, String s2, Number number, Number number2, Number number3) {
      super(s, s, s2, new SettingVisibility());
      this.value = number;
      this.defaultValue = number;
      this.min = number2;
      this.max = number3;
   }

   public void setValue(Number number) {
      switch (this.getNumberType()) {
         case LONG:
            this.value = Math.clamp(number.longValue(), this.min.longValue(), this.max.longValue());
            break;
         case DOUBLE:
            this.value = Math.clamp(number.doubleValue(), this.min.doubleValue(), this.max.doubleValue());
            break;
         case FLOAT:
            this.value = Math.clamp(number.floatValue(), this.min.floatValue(), this.max.floatValue());
            break;
         default:
            this.value = Math.clamp(number.intValue(), this.min.intValue(), this.max.intValue());
      }

      GGBoyClient.EVENT_BUS.post(new SettingChangedEvent(this));
   }

   public NumberSetting(String s, String s2, String s3, Number number, Number number2, Number number3) {
      super(s, s2, s3, new SettingVisibility());
      this.value = number;
      this.defaultValue = number;
      this.min = number2;
      this.max = number3;
   }

   public void reset() {
      this.value = this.defaultValue;
   }

   @Generated
   public Number getMax() {
      return this.max;
   }

   @Generated
   public Number getValue() {
      return this.value;
   }

   public NumberSetting(String s, String s2, SettingVisibility settingVisibility, Number number, Number number2, Number number3) {
      super(s, s, s2, settingVisibility);
      this.value = number;
      this.defaultValue = number;
      this.min = number2;
      this.max = number3;
   }

   @Generated
   public Number getDefaultValue() {
      return this.defaultValue;
   }

   public NumberSetting(String s, String s2, String s3, SettingVisibility settingVisibility, Number number, Number number2, Number number3) {
      super(s, s2, s3, settingVisibility);
      this.value = number;
      this.defaultValue = number;
      this.min = number2;
      this.max = number3;
   }

   @Generated
   public Number getMin() {
      return this.min;
   }

   public NumberType getNumberType() {
      if (this.defaultValue.getClass() == Long.class) {
         return NumberType.LONG;
      } else if (this.defaultValue.getClass() == Double.class) {
         return NumberType.DOUBLE;
      } else {
         return this.defaultValue.getClass() == Float.class ? NumberType.FLOAT : NumberType.INTEGER;
      }
   }
}
