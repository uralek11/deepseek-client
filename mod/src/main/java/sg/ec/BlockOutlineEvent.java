package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class BlockOutlineEvent extends CancellableEvent {
   private final Vec3 cameraPos;
   private final boolean translucent;
   private final PoseStack poseStack;
   private final @Nullable VoxelShape voxelShape;
   private final @Nullable BlockPos blockPos;
   private final SubmitNodeCollector submitNodeCollector;

   public @Nullable BlockPos getBlockPos() {
      return this.blockPos;
   }

   @Override
   public String toString() {
      return "EventBlockOverlay(poseStack="
         + this.getPoseStack()
         + ", submitNodeCollector="
         + this.getSubmitNodeCollector()
         + ", translucentPass="
         + this.isTranslucent()
         + ", blockPos="
         + this.getBlockPos()
         + ", shape="
         + this.getShape()
         + ", cameraPos="
         + this.getCameraPos()
         + ")";
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof BlockOutlineEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (this.isTranslucent() != var2.isTranslucent()) {
            return false;
         }

         Object var3 = this.getPoseStack();
         Object var4 = var2.getPoseStack();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getSubmitNodeCollector();
            Object var6 = var2.getSubmitNodeCollector();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.getBlockPos();
               Object var8 = var2.getBlockPos();
               if (var7 == null ? var8 == null : var7.equals(var8)) {
                  Object var9 = this.getShape();
                  Object var10 = var2.getShape();
                  if (var9 == null ? var10 == null : var9.equals(var10)) {
                     Object var11 = this.getCameraPos();
                     Object var12 = var2.getCameraPos();
                     return var11 == null ? var12 == null : var11.equals(var12);
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public BlockOutlineEvent(PoseStack var1, SubmitNodeCollector var2, boolean var3, @Nullable BlockPos var4, @Nullable VoxelShape var5, Vec3 var6) {
      this.poseStack = var1;
      this.submitNodeCollector = var2;
      this.translucent = var3;
      this.blockPos = var4;
      this.voxelShape = var5;
      this.cameraPos = var6;
   }

   public boolean isTranslucent() {
      return this.translucent;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof BlockOutlineEvent;
   }

   public @Nullable VoxelShape getShape() {
      return this.voxelShape;
   }

   public Vec3 getCameraPos() {
      return this.cameraPos;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + (this.isTranslucent() ? 79 : 97);
      Object var3 = this.getPoseStack();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getSubmitNodeCollector();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.getBlockPos();
      var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      Object var6 = this.getShape();
      var2 = var2 * 59 + (var6 == null ? 43 : var6.hashCode());
      Object var7 = this.getCameraPos();
      return var2 * 59 + (var7 == null ? 43 : var7.hashCode());
   }

   public SubmitNodeCollector getSubmitNodeCollector() {
      return this.submitNodeCollector;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }
}
