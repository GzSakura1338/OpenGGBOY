package me.ggboy.gui;

import org.lwjgl.glfw.GLFW;
public enum CursorType {
   Default,
   Click,
   Type;

   private boolean created;
   private long handle;

   public long getHandle() {
      if (!this.created) {
         switch (this) {
            case Click:
               this.handle = GLFW.glfwCreateStandardCursor(221188);
               break;
            case Type:
               this.handle = GLFW.glfwCreateStandardCursor(221186);
         }

         this.created = true;
      }

      return this.handle;
   }
}
