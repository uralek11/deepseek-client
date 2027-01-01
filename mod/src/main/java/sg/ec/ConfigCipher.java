package sg.ec;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class ConfigCipher {
   private static final String KOTOPESPROT = "kotopesprot";
   private static final String CIPHER_KEY = "kotopesprot";
   private static final byte[] MAGIC_HEADER = new byte[]{-54, -2, -70, -66};

   public static String encrypt(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         byte[] var1 = var0.getBytes(StandardCharsets.UTF_8);
         byte[] var2 = KOTOPESPROT.getBytes(StandardCharsets.UTF_8);
         byte[] var3 = new byte[var1.length];

         for (int var4_2 = 0; var4_2 < var1.length; var4_2++) {
            var3[var4_2] = (byte)(var1[var4_2] ^ var2[var4_2 % var2.length]);
         }

         byte[] var4 = new byte[MAGIC_HEADER.length + var3.length];
         System.arraycopy(MAGIC_HEADER, 0, var4, 0, MAGIC_HEADER.length);
         System.arraycopy(var3, 0, var4, MAGIC_HEADER.length, var3.length);
         return Base64.getEncoder().encodeToString(var4);
      } else {
         return var0;
      }
   }

   public static String decrypt(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         byte[] var1 = Base64.getDecoder().decode(var0);
         if (var1.length < MAGIC_HEADER.length) {
            return var0;
         }

         boolean var2 = true;

         for (int var3_2 = 0; var3_2 < MAGIC_HEADER.length; var3_2++) {
            if (var1[var3_2] != MAGIC_HEADER[var3_2]) {
               var2 = false;
               break;
            }
         }

         if (!var2) {
            return var0;
         }

         byte[] var3 = new byte[var1.length - MAGIC_HEADER.length];
         System.arraycopy(var1, MAGIC_HEADER.length, var3, 0, var3.length);
         byte[] var4 = KOTOPESPROT.getBytes(StandardCharsets.UTF_8);
         byte[] var5 = new byte[var3.length];

         for (int var6 = 0; var6 < var3.length; var6++) {
            var5[var6] = (byte)(var3[var6] ^ var4[var6 % var4.length]);
         }

         return new String(var5, StandardCharsets.UTF_8);
      } else {
         return var0;
      }
   }
}
