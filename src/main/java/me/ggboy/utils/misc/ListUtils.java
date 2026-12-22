package me.ggboy.utils.misc;

import java.util.List;
import java.util.Objects;
public class ListUtils {
   public static int indexOfIgnoreCase(List list, String s) {
      for (int i = 0; i < list.size(); i++) {
         if (Objects.equals(s.toUpperCase(), ((String)list.get(i)).toUpperCase())) {
            return i;
         }
      }

      return -1;
   }
}
