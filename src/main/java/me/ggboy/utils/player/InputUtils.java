package me.ggboy.utils.player;

import me.ggboy.api.MinecraftAccess;
import me.ggboy.gui.CursorType;
import me.ggboy.mixins.accessors.KeyBindingAccessor;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;
public class InputUtils implements MinecraftAccess {
   private static final boolean[] KEY_STATES = new boolean[512];
   private static final boolean[] MOUSE_STATES = new boolean[16];
   private static CursorType cursorType = CursorType.Default;

   public static boolean isKeyPressed(int i) {
      return i == -1 ? false : i < KEY_STATES.length && KEY_STATES[i];
   }

   public static int getBoundKeyCode(KeyBinding keyBinding) {
      return ((KeyBindingAccessor)keyBinding).getKey().getCode();
   }

   private InputUtils() {
   }

   public static boolean isMousePressed(int i) {
      return i == -1 ? false : i < MOUSE_STATES.length && MOUSE_STATES[i];
   }

   public static void setKeyPressed(int i, boolean flag) {
      if (i >= 0 && i < KEY_STATES.length) {
         KEY_STATES[i] = flag;
      }
   }

   public static boolean isBindingPressed(KeyBinding keyBinding) {
      return isKeyPressed(((KeyBindingAccessor)keyBinding).getKey().getCode());
   }

   public static void setBindingPressed(KeyBinding keyBinding, boolean flag) {
      setKeyPressed(((KeyBindingAccessor)keyBinding).getKey().getCode(), flag);
   }

   public static void setCursor(CursorType cursorType2) {
      if (cursorType != cursorType2) {
         GLFW.glfwSetCursor(mc.getWindow().getHandle(), cursorType2.getHandle());
         cursorType = cursorType2;
      }
   }
}
