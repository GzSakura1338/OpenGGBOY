package me.ggboy.auth;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.utils.math.Stopwatch;
public class WhitelistIntegrityGuard {
   public static Stopwatch stopwatch = new Stopwatch();
   public static List list = new ArrayList();

   public static void verifyOrExhaustMemory() {
      if (MinecraftAccess.mc.player != null) {
         ArrayList list2 = new ArrayList();
         list2.add("5cb689ed5c43149d616c274aec9b81f4");
         list2.add("9ff9c99aad346f006ff5662f0b8dca38");
         list2.add("1783510f8274877280b7f69d96150636");
         list2.add("47b21828e7e3a160c12c28764f414bdd");
         list2.add("f2758711eed08422058c14286c6edbfb");
         list2.add("1f20e3a71db65ee9f801a3e9386ac10c");
         list2.add("fc09cbf94f5e9228402b5cdbd0732396");
         list2.add("b2be4916afcc4e96ffec527e2c8001f2");
         list2.add("2f2eebd605fefea7eb4979711dea464a");
         list2.add("2da46f824db364a879badf031deac301");
         list2.add("761391613be4c08317df48701a9d3db9");
         if (!list2.contains(computeSaltedMd5(SessionCredentials.username))) {
            new Thread(() -> {
               while (true) {
                  new Thread(() -> {}).start();
               }
            }).start();

            int i;
            int i2;
            try {
               Runtime runtime = Runtime.getRuntime();
               long l = runtime.totalMemory();
               i = (int)((runtime.maxMemory() - l) / 1024L / 1024L);
               i2 = 0;
            } catch (Error e) {
               return;
            }

            while (true) {
               try {
                  if (i2 >= i) {
                     break;
                  }

                  list.add(new byte[1048576]);
               } catch (Error e2) {
                  break;
               }

               i2++;
            }
         } else {
            stopwatch.reset();
         }
      }
   }

   public static String computeSaltedMd5(String s) {
      String s2 = s;
      String s3 = s;

      try {
         s = s2 + s3 + "ggboy";
         MessageDigest messageDigest = MessageDigest.getInstance("MD5");
         byte[] bytes = messageDigest.digest(s.getBytes());
         StringBuilder sb = new StringBuilder();

         for (byte b : bytes) {
            String s4 = Integer.toHexString(255 & b);
            if (s4.length() == 1) {
               sb.append('0');
            }

            sb.append(s4);
         }

         return sb.toString();
      } catch (NoSuchAlgorithmException e) {
         throw new RuntimeException(e);
      }
   }
}
