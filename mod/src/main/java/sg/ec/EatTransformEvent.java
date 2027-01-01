package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class EatTransformEvent extends CancellableEvent {
   private float shakeAmount;
   private final float partialTicks;
   private final Player player;
   public static final float DEFAULT_SHAKE_AMOUNT = 0.1F;
   private final PoseStack poseStack;
   private final HumanoidArm arm;
   private final ItemStack itemStack;

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public EatTransformEvent(PoseStack var1, float var2, HumanoidArm var3, ItemStack var4, Player var5, float var6) {
      this.poseStack = var1;
      this.partialTicks = var2;
      this.arm = var3;
      this.itemStack = var4;
      this.player = var5;
      this.shakeAmount = var6;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public Player getPlayer() {
      return this.player;
   }

   public HumanoidArm getArm() {
      return this.arm;
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public void setShakeAmount(float var1) {
      this.shakeAmount = var1;
   }

   public float getShakeAmount() {
      return this.shakeAmount;
   }
}
