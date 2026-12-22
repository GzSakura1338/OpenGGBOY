package me.ggboy.utils.world;
public enum DimensionKind {
   Overworld,
   Nether,
   End;

   public DimensionKind opposite() {
      return switch (this) {
         case Overworld -> Nether;
         case Nether -> Overworld;
         default -> this;
      };
   }
}
