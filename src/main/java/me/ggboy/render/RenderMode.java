package me.ggboy.render;
public enum RenderMode {
   Lines,
   Sides,
   Both;

   public boolean hasSides() {
      return this == Sides || this == Both;
   }

   public boolean hasLines() {
      return this == Lines || this == Both;
   }
}
