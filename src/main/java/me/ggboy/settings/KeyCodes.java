package me.ggboy.settings;

import net.minecraft.client.util.InputUtil;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;
public class KeyCodes {
    public static int getKeyCode(final String s) {
        final String lowerCase = s.toLowerCase();
        while (true) {
            switch (lowerCase) {
               case "backspace":
                        return 259;
                    
               case "button4":
                        return -5;
                    
               case "button3":
                        return -4;
                    
               case "apostrophe":
                        return 39;
                    
               case "space":
                        return 32;
                    
               case "right":
                        return 262;
                    
               case "rctrl":
                        return 345;
                    
               case "pause":
                        return 284;
                    
               case "lctrl":
                        return 341;
                    
               case "grave":
                        return 96;
                    
               case "enter":
                        return 257;
                    
               case "ralt":
                        return 346;
                    
               case "pgup":
                        return 266;
                    
               case "none":
                        return 0;
                    
               case "menu":
                        return 348;
                    
               case "left":
                        return 263;
                    
               case "lalt":
                        return 342;
                    
               case "home":
                        return 268;
                    
               case "down":
                        return 264;
                    
               case "tab":
                        return 258;
                    
               case "esc":
                        return 256;
                    
               case "end":
                        return 269;
                    
               case "f25":
                        return 314;
                    
               case "f24":
                        return 313;
                    
               case "f23":
                        return 312;
                    
               case "f22":
                        return 311;
                    
               case "f21":
                        return 310;
                    
               case "f20":
                        return 309;
                    
               case "f19":
                        return 308;
                    
               case "f18":
                        return 307;
                    
               case "f17":
                        return 306;
                    
               case "f16":
                        return 305;
                    
               case "f15":
                        return 304;
                    
               case "f14":
                        return 303;
                    
               case "f13":
                        return 302;
                    
               case "f12":
                        return 301;
                    
               case "f11":
                        return 300;
                    
               case "f10":
                        return 299;
                    
               case "up":
                        return 265;
                    
               case "f9":
                        return 298;
                    
               case "f8":
                        return 297;
                    
               case "f7":
                        return 296;
                    
               case "f6":
                        return 295;
                    
               case "f5":
                        return 294;
                    
               case "f4":
                        return 293;
                    
               case "f3":
                        return 292;
                    
               case "f2":
                        return 291;
                    
               case "f1":
                        return 290;
                    
               case "capslock":
                        return 280;
                    
               case "world2":
                        return 162;
                    
               case "world1":
                        return 161;
                    
               case "rsuper":
                        return 347;
                    
               case "rshift":
                        return 344;
                    
               case "rclick":
                        return -2;
                    
               case "prtscr":
                        return 283;
                    
               case "pgdown":
                        return 267;
                    
               case "mclick":
                        return -3;
                    
               case "lsuper":
                        return 343;
                    
               case "lshift":
                        return 340;
                    
               case "insert":
                        return 260;
                    
               case "delete":
                        return 261;
                    
               case "numenter":
                        return 335;
                    
               case "numlock":
                        return 282;
                    
            }
            try {
                return InputUtil.fromTranslationKey("key.keyboard." + s).getCode();
            }
            catch (final NumberFormatException ex) {
                return 0;
            }
        }
    }

   public static String getKeyName(int i) {
      return switch (i) {
         case -5 -> "Button 4";
         case -4 -> "Button 3";
         case -3 -> "Middle Click";
         case -2 -> "Right Click";
         case -1 -> "Unknown";
         case 0 -> "None";
         case 32 -> "Space";
         case 39 -> "Apostrophe";
         case 96 -> "Grave Accent";
         case 161 -> "World 1";
         case 162 -> "World 2";
         case 256 -> "Esc";
         case 257 -> "Enter";
         case 258 -> "Tab";
         case 259 -> "Backspace";
         case 260 -> "Insert";
         case 261 -> "Delete";
         case 262 -> "Arrow Right";
         case 263 -> "Arrow Left";
         case 264 -> "Arrow Down";
         case 265 -> "Arrow Up";
         case 266 -> "Page Up";
         case 267 -> "Page Down";
         case 268 -> "Home";
         case 269 -> "End";
         case 280 -> "Caps Lock";
         case 282 -> "Num Lock";
         case 283 -> "Print Screen";
         case 284 -> "Pause";
         case 290 -> "F1";
         case 291 -> "F2";
         case 292 -> "F3";
         case 293 -> "F4";
         case 294 -> "F5";
         case 295 -> "F6";
         case 296 -> "F7";
         case 297 -> "F8";
         case 298 -> "F9";
         case 299 -> "F10";
         case 300 -> "F11";
         case 301 -> "F12";
         case 302 -> "F13";
         case 303 -> "F14";
         case 304 -> "F15";
         case 305 -> "F16";
         case 306 -> "F17";
         case 307 -> "F18";
         case 308 -> "F19";
         case 309 -> "F20";
         case 310 -> "F21";
         case 311 -> "F22";
         case 312 -> "F23";
         case 313 -> "F24";
         case 314 -> "F25";
         case 335 -> "Numpad Enter";
         case 340 -> "Left Shift";
         case 341 -> "Left Control";
         case 342 -> "Left Alt";
         case 343 -> "Left Super";
         case 344 -> "Right Shift";
         case 345 -> "Right Control";
         case 346 -> "Right Alt";
         case 347 -> "Right Super";
         case 348 -> "Menu";
         default -> {
            String s2 = GLFW.glfwGetKeyName(i, 0);
            yield s2 == null ? "Unknown" : StringUtils.capitalize(s2);
         }
      };
   }
}
