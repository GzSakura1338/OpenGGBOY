package me.ggboy.modules.modes;

import java.util.function.BiPredicate;
public enum AutoEatCondition {
   Health((BiPredicate<Boolean, Boolean>)(arg, arg2) -> arg),
   Hunger((BiPredicate<Boolean, Boolean>)(arg, arg2) -> arg2),
   Any((BiPredicate<Boolean, Boolean>)(arg, arg2) -> arg || arg2),
   Both((BiPredicate<Boolean, Boolean>)(arg, arg2) -> arg && arg2);

   private final BiPredicate conditionPredicate;

   private AutoEatCondition(Object obj) {
      this.conditionPredicate = (BiPredicate)obj;
   }

   public boolean test(boolean flag, boolean flag2) {
      BiPredicate conditionPredicate = this.conditionPredicate;
      Boolean bool = flag;
      Boolean bool2 = flag2;
      Boolean bool3 = bool;
      return conditionPredicate.test(bool3, bool2);
   }
}
