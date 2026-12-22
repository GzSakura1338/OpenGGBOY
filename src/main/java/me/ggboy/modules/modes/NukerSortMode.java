package me.ggboy.modules.modes;
public enum NukerSortMode {
   None("None"),
   Closest("Closest"),
   Furthest("Furthest"),
   TopDown("TopDown");

   public String displayName;

   private NukerSortMode(Object obj) {
      this.displayName = (String)obj;
   }
}
