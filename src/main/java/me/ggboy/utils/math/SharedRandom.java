package me.ggboy.utils.math;

import java.util.Random;
public class SharedRandom {
   private static Random random = new Random();

   public static Random getRandom() {
      return random;
   }
}
