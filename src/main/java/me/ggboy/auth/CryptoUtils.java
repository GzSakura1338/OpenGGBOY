package me.ggboy.auth;

import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Iterator;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
public class CryptoUtils {
   public static byte[] encryptHybrid(byte[] bytes, String s, String s2) {
      return rsaEncrypt(aesEncrypt(bytes, s2), s);
   }

   public static byte[] decryptHybrid(byte[] bytes, String s, String s2) {
      return aesDecrypt(rsaDecrypt(bytes, s), s2);
   }

   public static byte[] rsaDecrypt(byte[] bytes, String s) {
      if (bytes == null) {
         return null;
      } else {
         int i;
         Iterator iterator;
         byte[] bytes2;
         try {
            X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(s));
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PublicKey publicKey = keyFactory.generatePublic(x509EncodedKeySpec);
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(2, publicKey);
            int i2 = bytes.length;
            ArrayList list = new ArrayList();
            int i3 = 0;

            while (i3 < i2) {
               int i4 = Math.min(i2 - i3, 256);
               bytes2 = cipher.doFinal(bytes, i3, i4);
               list.add(bytes2);
               i3 += i4;
            }

            int i5 = list.stream().mapToInt(arg -> ((byte[]) arg).length).sum();
            bytes2 = new byte[i5];
            i = 0;
            iterator = list.iterator();
         } catch (IllegalBlockSizeException | NoSuchAlgorithmException | InvalidKeySpecException | BadPaddingException | InvalidKeyException | NoSuchPaddingException noSuchPaddingException) {
            return null;
         }

         while (true) {
            int i6;
            int i7;
            
               if (!iterator.hasNext()) {
                  return bytes2;
               }

               byte[] bytes3 = (byte[])iterator.next();
               System.arraycopy(bytes3, 0, bytes2, i, bytes3.length);
               i6 = i;
               i7 = bytes3.length;
            

            i = i6 + i7;
         }
      }
   }

   public static byte[] aesEncrypt(byte[] bytes, String s) {
      if (bytes == null) {
         return null;
      } else {
         byte b = 32;

         try {
            byte[] bytes2 = new byte[b];
            System.arraycopy(s.getBytes(), 0, bytes2, 0, 32);
            SecretKeySpec secretKeySpec = new SecretKeySpec(bytes2, "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(1, secretKeySpec);
            return cipher.doFinal(bytes);
         } catch (IllegalBlockSizeException | NoSuchAlgorithmException | BadPaddingException | InvalidKeyException | NoSuchPaddingException noSuchPaddingException) {
            return null;
         }
      }
   }

   public static byte[] aesDecrypt(byte[] bytes, String s) {
      if (bytes == null) {
         return null;
      } else {
         byte b = 32;

         try {
            byte[] bytes2 = new byte[b];
            System.arraycopy(s.getBytes(), 0, bytes2, 0, 32);
            SecretKeySpec secretKeySpec = new SecretKeySpec(bytes2, "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(2, secretKeySpec);
            return cipher.doFinal(bytes);
         } catch (IllegalBlockSizeException | NoSuchAlgorithmException | BadPaddingException | InvalidKeyException | NoSuchPaddingException noSuchPaddingException) {
            return null;
         }
      }
   }

   public static byte[] rsaEncrypt(byte[] bytes, String s) {
      if (bytes == null) {
         return null;
      } else {
         int i;
         Iterator iterator;
         byte[] bytes2;
         try {
            X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(s));
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PublicKey publicKey = keyFactory.generatePublic(x509EncodedKeySpec);
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(1, publicKey);
            int i2 = bytes.length;
            ArrayList list = new ArrayList();
            int i3 = 0;

            while (i3 < i2) {
               int i4 = Math.min(i2 - i3, 245);
               bytes2 = cipher.doFinal(bytes, i3, i4);
               list.add(bytes2);
               i3 += i4;
            }

            int i5 = list.stream().mapToInt(arg -> ((byte[]) arg).length).sum();
            bytes2 = new byte[i5];
            i = 0;
            iterator = list.iterator();
         } catch (BadPaddingException | NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeySpecException | InvalidKeyException | IllegalBlockSizeException illegalBlockSizeException) {
            return null;
         }

         while (true) {
            int i6;
            int i7;
            
               if (!iterator.hasNext()) {
                  return bytes2;
               }

               byte[] bytes3 = (byte[])iterator.next();
               System.arraycopy(bytes3, 0, bytes2, i, bytes3.length);
               i6 = i;
               i7 = bytes3.length;
            

            i = i6 + i7;
         }
      }
   }
}
