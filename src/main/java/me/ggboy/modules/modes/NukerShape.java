package me.ggboy.modules.modes;

import lombok.Generated;
public enum NukerShape {
   Cube("Cube"),
   UniformCube("UniformCube"),
   Sphere("Sphere");

   public String displayName;

   private NukerShape(Object obj) {
      this.displayName = (String)obj;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }
}
