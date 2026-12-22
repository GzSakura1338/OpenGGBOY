package me.ggboy.utils.player;

import java.util.HashMap;
public class ArmorProtectionWeights extends HashMap {
   public ArmorProtectionWeights() {
      this.put("protection", 1);
      this.put("blast_protection", 2);
      this.put("projectile_protection", 1);
      this.put("feather_falling", 1);
      this.put("fire_protection", 1);
   }
}
