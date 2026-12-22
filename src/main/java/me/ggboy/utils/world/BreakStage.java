package me.ggboy.utils.world;
public enum BreakStage {
   Breaked("Breaked"),
   StartBreak("StartBreak");

   private String displayName;

   public String getDisplayName() {
      return this.displayName;
   }

   private BreakStage(Object obj) {
      this.displayName = (String)obj;
   }
}
