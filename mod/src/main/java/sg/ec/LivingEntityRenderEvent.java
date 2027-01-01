package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

public class LivingEntityRenderEvent extends CancellableEvent {
   private CameraRenderState cameraRenderState;
   private SubmitNodeCollector submitNodeCollector;
   private EntityModel<?> entityModel;
   private LivingEntityRenderState renderState;
   private PoseStack poseStack;

   public void setPoseStack(PoseStack var1) {
      this.poseStack = var1;
   }

   public void setModel(EntityModel<?> var1) {
      this.entityModel = var1;
   }

   public void setModel(CameraRenderState var1) {
      this.cameraRenderState = var1;
   }

   public void setModel(SubmitNodeCollector var1) {
      this.submitNodeCollector = var1;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof LivingEntityRenderEvent;
   }

   public SubmitNodeCollector getSubmitNodeCollector() {
      return this.submitNodeCollector;
   }

   public LivingEntityRenderState getRenderState() {
      return this.renderState;
   }

   public EntityModel<?> getModel() {
      return this.entityModel;
   }

   public LivingEntityRenderEvent(PoseStack var1, SubmitNodeCollector var2, LivingEntityRenderState var3, CameraRenderState var4, EntityModel<?> var5) {
      this.poseStack = var1;
      this.submitNodeCollector = var2;
      this.renderState = var3;
      this.cameraRenderState = var4;
      this.entityModel = var5;
   }

   public CameraRenderState getCameraRenderState() {
      return this.cameraRenderState;
   }

   public void setModel(LivingEntityRenderState var1) {
      this.renderState = var1;
   }

   @Override
   public String toString() {
      return "EventLivingModelSubmit(poseStack="
         + this.getPoseStack()
         + ", submitNodeCollector="
         + this.getSubmitNodeCollector()
         + ", renderState="
         + this.getRenderState()
         + ", cameraRenderState="
         + this.getCameraRenderState()
         + ", entityModel="
         + this.getModel()
         + ")";
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getPoseStack();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getSubmitNodeCollector();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.getRenderState();
      var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      Object var6 = this.getCameraRenderState();
      var2 = var2 * 59 + (var6 == null ? 43 : var6.hashCode());
      Object var7 = this.getModel();
      return var2 * 59 + (var7 == null ? 43 : var7.hashCode());
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof LivingEntityRenderEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.getPoseStack();
         Object var4 = var2.getPoseStack();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getSubmitNodeCollector();
            Object var6 = var2.getSubmitNodeCollector();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.getRenderState();
               Object var8 = var2.getRenderState();
               if (var7 == null ? var8 == null : var7.equals(var8)) {
                  Object var9 = this.getCameraRenderState();
                  Object var10 = var2.getCameraRenderState();
                  if (var9 == null ? var10 == null : var9.equals(var10)) {
                     Object var11 = this.getModel();
                     Object var12 = var2.getModel();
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
}
