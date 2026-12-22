package me.ggboy.settings;
public enum KeyAction {
   Press,
   Repeat,
   Release;

   public static KeyAction fromId(int i) {
      return switch (i) {
         case 0 -> Release;
         case 1 -> Press;
         default -> Repeat;
      };
   }
}
