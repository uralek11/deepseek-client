package sg.ec;

public final class ServerProfile {
   private ServerProfile() {
   }

   public enum CrystalTuning {
      DONUT(0, 360.0F, 8),
      REALLY_WORLD(1, 139.0F, 12);

      public final int cooldownTicks;
      public final int delayTicks;
      public final float rotationSpeed;

      CrystalTuning(int var3, float var4, int var5) {
         this.delayTicks = var3;
         this.rotationSpeed = var4;
         this.cooldownTicks = var5;
      }
   }

   public record DamageProfile(float target, float self) {
      public boolean isSafe(float var1, float var2, float var3, float var4, float var5) {
         if (Float.isFinite(this.target) && Float.isFinite(this.self) && !(this.target <= 0.0F) && !(this.self < 0.0F)) {
            boolean var6 = this.target >= var2;
            return this.self < var1 - var5 && this.self <= var4 && (this.target >= var3 || var6) && (this.self < this.target || var6);
         } else {
            return false;
         }
      }

      public boolean isBetterThan(ServerProfile.DamageProfile var1) {
         return var1 == null || this.target > var1.target || this.target == var1.target && this.self < var1.self;
      }
   }
}
