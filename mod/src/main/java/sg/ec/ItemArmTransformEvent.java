package sg.ec;

import net.minecraft.world.entity.HumanoidArm;

public class ItemArmTransformEvent extends CancellableEvent {
   private final float equipProgress;
   private final HumanoidArm humanoidArm;
   private float offsetScale = 0.6F;

   public ItemArmTransformEvent(HumanoidArm var1, float var2) {
      this.humanoidArm = var1;
      this.equipProgress = var2;
   }

   public float getOffsetScale() {
      return this.offsetScale;
   }

   public void setOffsetScale(float var1) {
      this.offsetScale = var1;
   }

   public HumanoidArm getArm() {
      return this.humanoidArm;
   }

   public float getEquipProgress() {
      return this.equipProgress;
   }
}
