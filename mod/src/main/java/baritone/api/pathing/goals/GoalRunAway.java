package baritone.api.pathing.goals;

import baritone.api.utils.SettingsUtil;
import it.unimi.dsi.fastutil.doubles.DoubleIterator;
import it.unimi.dsi.fastutil.doubles.DoubleOpenHashSet;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.core.BlockPos;

public class GoalRunAway implements Goal {
   private final BlockPos[] from;
   private final int distanceSq;
   private final Integer maintainY;

   public GoalRunAway(double var1, Integer var3, BlockPos... var4) {
      if (var4.length == 0) {
         throw new IllegalArgumentException("Positions to run away from must not be empty");
      }

      this.from = var4;
      this.distanceSq = (int)(var1 * var1);
      this.maintainY = var3;
   }

   @Override
   public double heuristic(int var1, int var2, int var3) {
      double var4 = Double.MAX_VALUE;

      for (BlockPos var9 : this.from) {
         double var10 = GoalXZ.calculate(var9.getX() - var1, var9.getZ() - var3);
         if (var10 < var4) {
            var4 = var10;
         }
      }

      var4 = -var4;
      if (this.maintainY != null) {
         var4 = var4 * 0.6 + GoalYLevel.calculate(this.maintainY, var2) * 1.5;
      }

      return var4;
   }

   @Override
   public int hashCode() {
      int var1 = Arrays.hashCode(this.from);
      var1 = var1 * 1196803141 + this.distanceSq;
      return var1 * -2053788840 + this.maintainY;
   }

   public GoalRunAway(double var1, BlockPos... var3) {
      this(var1, null, var3);
   }

   @Override
   public double heuristic() {
      int var1 = (int)Math.ceil(Math.sqrt(this.distanceSq));
      int var2 = Integer.MAX_VALUE;
      int var3 = Integer.MAX_VALUE;
      int var4 = Integer.MAX_VALUE;
      int var5 = Integer.MIN_VALUE;
      int var6 = Integer.MIN_VALUE;
      int var7 = Integer.MIN_VALUE;

      for (BlockPos var11_2 : this.from) {
         var2 = Math.min(var2, var11_2.getX() - var1);
         var3 = Math.min(var3, var11_2.getY() - var1);
         var4 = Math.min(var4, var11_2.getZ() - var1);
         var5 = Math.max(var2, var11_2.getX() + var1);
         var6 = Math.max(var3, var11_2.getY() + var1);
         var7 = Math.max(var4, var11_2.getZ() + var1);
      }

      DoubleOpenHashSet var8 = new DoubleOpenHashSet();
      double var9 = Double.POSITIVE_INFINITY;

      for (int var11_3 = var2; var11_3 <= var5; var11_3++) {
         for (int var12 = var3; var12 <= var6; var12++) {
            for (int var13_2 = var4; var13_2 <= var7; var13_2++) {
               double var14 = this.heuristic(var11_3, var12, var13_2);
               if (var14 < var9 && this.isInGoal(var11_3, var12, var13_2)) {
                  var8.add(var14);
               } else {
                  var9 = Math.min(var9, var14);
               }
            }
         }
      }

      double var11 = Double.NEGATIVE_INFINITY;
      DoubleIterator var13 = var8.iterator();

      while (var13.hasNext()) {
         double var14 = var13.nextDouble();
         if (var14 < var9) {
            var11 = Math.max(var11, var14);
         }
      }

      return var11;
   }

   @Override
   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         GoalRunAway var2 = (GoalRunAway)var1;
         return this.distanceSq == var2.distanceSq && Arrays.equals(this.from, var2.from) && Objects.equals(this.maintainY, var2.maintainY);
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      return this.maintainY != null
         ? String.format("GoalRunAwayFromMaintainY y=%s, %s", SettingsUtil.maybeCensor(this.maintainY), Arrays.asList(this.from))
         : "GoalRunAwayFrom" + Arrays.<BlockPos>asList(this.from);
   }

   @Override
   public boolean isInGoal(int var1, int var2, int var3) {
      if (this.maintainY != null && this.maintainY != var2) {
         return false;
      }

      for (BlockPos var7 : this.from) {
         int var8 = var1 - var7.getX();
         int var9 = var3 - var7.getZ();
         int var10 = var8 * var8 + var9 * var9;
         if (var10 < this.distanceSq) {
            return false;
         }
      }

      return true;
   }
}
