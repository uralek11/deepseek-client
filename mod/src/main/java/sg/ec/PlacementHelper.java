package sg.ec;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;

public final class PlacementHelper {
   private PlacementHelper() {
   }

   public static List<PlacementHelper.PlacementPos> isDamageAcceptable(
      double var0, double var2, double var4, double var6, double var8, double var10, boolean var12, boolean var13
   ) {
      int var14 = (int)Math.floor(var0 + 0.001);
      int var15 = (int)Math.floor(var6 - 0.001);
      int var16 = (int)Math.floor(var2 + 0.001);
      int var17 = (int)Math.floor(var8 - 0.001);
      int var18 = (int)Math.floor(var4 + 0.001);
      int var19 = (int)Math.floor(var10 - 0.001);
      LinkedHashSet<PlacementHelper.PlacementPos> var20 = new LinkedHashSet<>();

      for (int var21 = var16; var21 <= var17; var21++) {
         for (int var22 = var14; var22 <= var15; var22++) {
            for (int var23 = var18; var23 <= var19; var23++) {
               if (var22 == var14) {
                  var20.add(new PlacementHelper.PlacementPos(var22 - 1, var21, var23));
               }

               if (var22 == var15) {
                  var20.add(new PlacementHelper.PlacementPos(var22 + 1, var21, var23));
               }

               if (var23 == var18) {
                  var20.add(new PlacementHelper.PlacementPos(var22, var21, var23 - 1));
               }

               if (var23 == var19) {
                  var20.add(new PlacementHelper.PlacementPos(var22, var21, var23 + 1));
               }
            }
         }
      }

      if (var12) {
         for (int var21 = var14; var21 <= var15; var21++) {
            for (int var22 = var18; var22 <= var19; var22++) {
               var20.add(new PlacementHelper.PlacementPos(var21, var17 + 1, var22));
            }
         }
      }

      if (var13) {
         for (int var21 = var14; var21 <= var15; var21++) {
            for (int var22 = var18; var22 <= var19; var22++) {
               var20.add(new PlacementHelper.PlacementPos(var21, var16 - 1, var22));
            }
         }
      }

      return List.copyOf(var20);
   }

   public static boolean isDamageAcceptable(float var0, float var1, float var2, float var3, float var4, float var5) {
      return Float.isFinite(var0)
         && Float.isFinite(var1)
         && Float.isFinite(var2)
         && var0 >= var3
         && var1 < var5
         && (!(var1 > var4) || !(var1 >= var0))
         && (!(var2 > var4) || !(var2 >= var0));
   }

   public static List<PlacementHelper.PlacementPos> getSortedOffsets() {
      List<PlacementHelper.PlacementPos> var0 = new ArrayList<>();

      for (int var1 = -3; var1 <= 3; var1++) {
         for (int var2 = -3; var2 <= 3; var2++) {
            for (int var3 = 1; var3 >= -4; var3--) {
               var0.add(new PlacementHelper.PlacementPos(var1, var3, var2));
            }
         }
      }

      var0.sort(
         Comparator.<PlacementHelper.PlacementPos>comparingInt(var0x -> (var0x.x * var0x.x + var0x.z * var0x.z) * 64 + Math.abs(var0x.y + 1) * 8 + 1 - var0x.y)
            .thenComparingInt(PlacementHelper.PlacementPos::x)
            .thenComparingInt(PlacementHelper.PlacementPos::y)
            .thenComparingInt(PlacementHelper.PlacementPos::z)
      );
      return List.copyOf(var0);
   }

   public static float isDamageAcceptable(
      float var0, float var1, float var2, double var3, boolean var5, boolean var6, boolean var7, boolean var8, float var9, int var10, boolean var11
   ) {
      return var0
         - var1 * 2.0F
         - var2 * 2.0F
         - (float)var3 * 3.0F
         - (var5 ? 3 : 0)
         - (var6 ? 3 : 0)
         + (var7 ? 2 : 0)
         + (var8 ? 4 : 0)
         - var9 * 0.1F
         - Math.max(0, var10 - 1) * 3
         + (var11 ? 8 : 0);
   }

   public record PlacementPos(int x, int y, int z) {
   }
}
