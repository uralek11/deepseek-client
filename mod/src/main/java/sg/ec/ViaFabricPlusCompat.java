package sg.ec;

import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.phys.Vec2;
import org.slf4j.LoggerFactory;

public final class ViaFabricPlusCompat {
   private static final String VIAFABRICPLUS = "viafabricplus";
   private static final String DEEPSEEK_VIACOMPAT = "DeepSeek/ViaCompat";
   private static final String CANNOT_QUERY_VIAFABRICPLUS_TARGET_KEEPING_NATIVE = "Cannot query ViaFabricPlus target; keeping native sprint input";
   private static boolean warningLogged;

   private ViaFabricPlusCompat() {
   }

   public static boolean isTargetVersionAtMost1_21_4() {
      if (!FabricLoader.getInstance().isModLoaded(VIAFABRICPLUS)) {
         return false;
      }

      try {
         Object var0 = ViaFabricPlusCompat.ViaFabricPlusApiAccess.getApiMethod.invoke(null);
         return isVersionAtMost1_21_4(ViaFabricPlusCompat.ViaFabricPlusApiAccess.getTargetVersionMethod.invoke(var0));
      } catch (ReflectiveOperationException | RuntimeException | LinkageError var0_2) {
         if (!warningLogged) {
            warningLogged = true;
            LoggerFactory.getLogger(DEEPSEEK_VIACOMPAT).warn(CANNOT_QUERY_VIAFABRICPLUS_TARGET_KEEPING_NATIVE, var0_2);
         }

         return false;
      }
   }

   static boolean isVersionAtMost1_21_4(Object var0) throws ReflectiveOperationException {
      return var0 != null
         && (Boolean)ViaFabricPlusCompat.ProtocolVersionAccess.olderThanOrEqualToMethod.invoke(var0, ViaFabricPlusCompat.ProtocolVersionAccess.version1_21_4);
   }

   private static Method findMethod(Class<?> var0, String var1, String var2) throws NoSuchMethodException {
      try {
         return var0.getMethod(var1);
      } catch (NoSuchMethodException var3) {
         return var0.getMethod(var2);
      }
   }

   public static Vec2 findMethod(Vec2 var0, boolean var1) {
      if (var0.lengthSquared() < 1.0E-8F) {
         return Vec2.ZERO;
      } else {
         return var1 ? var0 : var0.normalized();
      }
   }

   private static final class ProtocolVersionAccess {
      private static final String OLDER_THAN_OR_EQUAL_TO_NAME = "olderThanOrEqualTo";
      private static final Object version1_21_4;
      private static final String V_1_21_4_FIELD_NAME = "v1_21_4";
      private static final Method olderThanOrEqualToMethod;

      static {
         try {
            Class<?> var0 = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion");
            version1_21_4 = var0.getField(V_1_21_4_FIELD_NAME).get(null);
            olderThanOrEqualToMethod = var0.getMethod(OLDER_THAN_OR_EQUAL_TO_NAME, var0);
         } catch (ReflectiveOperationException var0_2) {
            throw new ExceptionInInitializerError(var0_2);
         }
      }
   }

   private static final class ViaFabricPlusApiAccess {
      private static final Method getApiMethod;
      private static final Method getTargetVersionMethod;

      static {
         try {
            Class<?> var0_2 = Class.forName("com.viaversion.viafabricplus.ViaFabricPlus");
            getApiMethod = ViaFabricPlusCompat.findMethod(var0_2, "api", "getImpl");
            getTargetVersionMethod = ViaFabricPlusCompat.findMethod(getApiMethod.getReturnType(), "targetVersion", "getTargetVersion");
         } catch (ReflectiveOperationException var0) {
            throw new ExceptionInInitializerError(var0);
         }
      }
   }
}
