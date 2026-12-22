package me.ggboy.modules.modes;

import lombok.Generated;
public enum AntiPhaseBlockType {
   All("All"),
   DisplayBox("DisplayBox"),
   SURROUNDBOX("SURROUNDBOX"),
   Ladder("Ladder"),
   SCAFFOLDING("SCAFFOLDING"),
   PAINTING("PAINTING"),
   BillBOARD("BillBOARD");

   public String displayName;

   private AntiPhaseBlockType(Object obj) {
      this.displayName = (String)obj;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }
}
