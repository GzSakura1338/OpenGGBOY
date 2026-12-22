package me.ggboy.managers;

import java.lang.reflect.InvocationTargetException;
import me.ggboy.GGBoyClient;
import me.ggboy.utils.baritone.BaritonePrefixHelper;
public class PathManagerProvider {
   private static PathManager pathManager = new NoPathManager();

   public static PathManager getPathManager() {
      return pathManager;
   }

   public PathManagerProvider() {
      initPathManager();
   }

   public static void initPathManager() {
      if (isClassPresent("meteordevelopment.voyager.PathManager")) {
         try {
            pathManager = (PathManager)Class.forName("meteordevelopment.voyager.PathManager").getConstructor().newInstance();
         } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException | InstantiationException instantiationException) {
            throw new RuntimeException(instantiationException);
         }
      }

      if (isClassPresent("baritone.api.BaritoneAPI")) {
         BaritonePrefixHelper.enabled = true;
         if (pathManager instanceof NoPathManager) {
            pathManager = new BaritonePathManager();
         }
      }

      GGBoyClient.LOGGER.info("Path Manager: {}", pathManager.getName());
   }

   private static boolean isClassPresent(Object obj) {
      Object obj2 = obj;

      try {
         Class.forName((String)obj2);
      } catch (ClassNotFoundException e) {
         return false;
      }

      return true;
   }
}
