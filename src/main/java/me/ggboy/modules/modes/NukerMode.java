package me.ggboy.modules.modes;
public enum NukerMode {
   All("All"),
   Flatten("Flatten"),
   Smash("Smash");

   public String displayName;

   private NukerMode(Object obj) {
      this.displayName = (String)obj;
   }
}
