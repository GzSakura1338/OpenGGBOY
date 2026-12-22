package me.ggboy.settings;
public enum ListMode {
   Whitelist("Whitelist"),
   Blacklist("Blacklist");

   public String displayName;

   private ListMode(Object obj) {
      this.displayName = (String)obj;
   }
}
