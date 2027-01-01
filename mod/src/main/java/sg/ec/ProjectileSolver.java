package sg.ec;

public final class ProjectileSolver {
   private static double[] simulateArc(double var0, double var2, double var4, double var6, double var8, double var10) {
      double var12 = Math.pow(var2 * Math.cos(var0), 2.0) - var8 * var8;
      if (var12 < 0.0) {
         return null;
      }

      double var14 = var6 + Math.sqrt(var12);
      double var16 = var2 * Math.sin(var0) + var10;
      if (var14 <= 0.1) {
         return null;
      }

      double var18 = 0.0;
      double var20 = 0.0;

      for (int var22 = 1; var22 <= 400; var22++) {
         double var23 = var18;
         double var25 = var20;
         var18 += var14;
         var20 += var16;
         var14 *= 0.99;
         var16 = var16 * 0.99 - 0.05;
         if (var18 >= var4) {
            double var27 = (var4 - var23) / (var18 - var23);
            return new double[]{var25 + (var20 - var25) * var27, var22 - 1 + var27};
         }
      }

      return null;
   }

   public static ProjectileSolver.AimSolution determinant3x3(
      ProjectileSolver.Point3d var0, double var1, ProjectileSolver.Point3d var3, ProjectileSolver.TargetMotion var4, double var5
   ) {
      if (Double.isFinite(var1) && !(var1 <= 0.0) && Double.isFinite(var5) && !(var5 < 0.0)) {
         double var7 = Math.hypot(var4.center.x - var0.x, var4.center.z - var0.z) / var1;
         double var9 = 0.0;
         double var11 = 0.0;
         double var13 = 0.0;
         double var15 = 0.0;

         for (int var17_2 = 0; var17_2 < 10; var17_2++) {
            double var18 = Math.ceil(var7) + var5;
            double var20 = var4.center.x + var4.velocity.x * var18 + determinant3x3(var4.accelerationX, var18) - var0.x;
            double var22 = var4.center.z + var4.velocity.z * var18 + determinant3x3(var4.accelerationZ, var18) - var0.z;
            double var24 = determinant3x3(var4, var18) - var0.y;
            double var26 = Math.hypot(var20, var22);
            if (!Double.isFinite(var26) || var26 < 0.01) {
               return null;
            }

            var11 = var20 / var26;
            var13 = var22 / var26;
            double var28 = var3.x * var11 + var3.z * var13;
            var15 = -var3.x * var13 + var3.z * var11;
            double[] var30 = determinant3x3(var1, var26, var24, var28, var15, var3.y);
            if (var30 == null) {
               return null;
            }

            var9 = var30[0];
            var7 = var30[1];
         }

         double var17 = Math.pow(var1 * Math.cos(var9), 2.0) - var15 * var15;
         if (var17 < 0.0) {
            return null;
         }

         double var19 = Math.sqrt(var17);
         double var21 = var19 * var11 + var15 * var13;
         double var23 = var19 * var13 - var15 * var11;
         return new ProjectileSolver.AimSolution((float)Math.toDegrees(Math.atan2(-var21, var23)), (float)(-Math.toDegrees(var9)), var7);
      } else {
         return null;
      }
   }

   private static double determinant3x3(double var0, double var2, double var4, double var6, double var8, double var10, double var12, double var14, double var16) {
      return var0 * (var8 * var16 - var10 * var14) - var2 * (var6 * var16 - var10 * var12) + var4 * (var6 * var14 - var8 * var12);
   }

   private static double determinant3x3(double var0, double var2) {
      return Math.clamp(0.5 * var0 * var2 * var2, -1.5, 1.5);
   }

   public static ProjectileSolver.MotionEstimate determinant3x3(double[] var0) {
      int var1 = var0.length;
      if (var1 < 2) {
         return new ProjectileSolver.MotionEstimate(0.0, 0.0);
      }

      if (var1 < 4) {
         return new ProjectileSolver.MotionEstimate(var0[var1 - 1] - var0[var1 - 2], 0.0);
      }

      double var2 = 0.0;
      double var4 = 0.0;
      double var6 = 0.0;
      double var8 = 0.0;
      double var10 = 0.0;
      double var12 = 0.0;
      double var14 = 0.0;
      double var16 = var0[var1 - 1];

      for (int var18 = 0; var18 < var1; var18++) {
         double var19 = var18 - (var1 - 1);
         double var21 = var19 * var19;
         double var23 = var0[var18] - var16;
         var2 += var19;
         var4 += var21;
         var6 += var21 * var19;
         var8 += var21 * var21;
         var10 += var23;
         var12 += var19 * var23;
         var14 += var21 * var23;
      }

      double var18_2 = determinant3x3(var1, var2, var4, var2, var4, var6, var4, var6, var8);
      if (Math.abs(var18_2) < 1.0E-9) {
         return new ProjectileSolver.MotionEstimate(0.0, 0.0);
      }

      double var20 = determinant3x3(var10, var2, var4, var12, var4, var6, var14, var6, var8) / var18_2;
      double var22 = determinant3x3(var1, var10, var4, var2, var12, var6, var4, var14, var8) / var18_2;
      double var24 = determinant3x3(var1, var2, var10, var2, var4, var12, var4, var6, var14) / var18_2;
      double var26 = 0.0;

      for (int var28_2 = 0; var28_2 < var1; var28_2++) {
         double var29 = var28_2 - (var1 - 1);
         double var31 = var0[var28_2] - var16 - (var20 + var22 * var29 + var24 * var29 * var29);
         var26 += var31 * var31;
      }

      double var28 = 1.0 / (1.0 + 8.0 * Math.max(0.0, Math.sqrt(var26 / var1) - 0.15));
      return new ProjectileSolver.MotionEstimate(var22, 2.0 * var24 * var28);
   }

   private ProjectileSolver() {
   }

   private static double determinant3x3(ProjectileSolver.TargetMotion var0, double var1) {
      if (var0.grounded && var0.velocity.y <= 0.0) {
         return var0.center.y;
      }

      double var3 = var0.center.y;
      double var5 = var0.velocity.y;
      int var7 = (int)Math.floor(var1);

      for (int var8 = 0; var8 < var7; var8++) {
         var3 += var5;
         var5 = (var5 - 0.08) * 0.98;
         if (var3 < var0.floor) {
            var3 = var0.floor;
            var5 = 0.0;
         }
      }

      return Math.max(var3 + var5 * (var1 - var7), var0.floor);
   }

   private static double[] determinant3x3(double var0, double var2, double var4, double var6, double var8, double var10) {
      double var12 = Double.NaN;
      double var14 = Double.NaN;

      for (double var16 = -85.0; var16 <= 85.0; var16 += 0.5) {
         double var18 = Math.toRadians(var16);
         double[] var20 = simulateArc(var18, var0, var2, var6, var8, var10);
         if (var20 != null) {
            double var21 = var20[0] - var4;
            if (!Double.isNaN(var14) && var14 * var21 <= 0.0) {
               double var23 = var12;
               double var25 = var18;
               double var27 = var14;

               for (int var29_2 = 0; var29_2 < 40; var29_2++) {
                  double var30 = (var23 + var25) * 0.5;
                  double[] var32 = simulateArc(var30, var0, var2, var6, var8, var10);
                  if (var32 == null) {
                     var25 = var30;
                  } else {
                     double var33 = var32[0] - var4;
                     if (Math.abs(var33) < 1.0E-4) {
                        return new double[]{var30, var32[1]};
                     }

                     if (var27 * var33 <= 0.0) {
                        var25 = var30;
                     } else {
                        var23 = var30;
                        var27 = var33;
                     }
                  }
               }

               double var29 = (var23 + var25) * 0.5;
               double[] var31 = simulateArc(var29, var0, var2, var6, var8, var10);
               return var31 == null ? null : new double[]{var29, var31[1]};
            }

            var12 = var18;
            var14 = var21;
         }
      }

      return null;
   }

   public record AimSolution(float yaw, float pitch, double flightTicks) {
   }

   public record MotionEstimate(double velocity, double acceleration) {
   }

   public record Point3d(double x, double y, double z) {
   }

   public record TargetMotion(
      ProjectileSolver.Point3d center, double floor, boolean grounded, ProjectileSolver.Point3d velocity, double accelerationX, double accelerationZ
   ) {
   }
}
