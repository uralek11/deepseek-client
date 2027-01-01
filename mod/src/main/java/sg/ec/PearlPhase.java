package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class PearlPhase extends Module {
   private static final String PEARL_PHASE = "pearl-phase";
   private Angle throwAngle;
   private int lastAimTick;
   private Angle activeAngle;
   private static final double NO_SCORE = Double.MAX_VALUE;
   private boolean active;
   private static final String AUTO_PEARL_PITCH = "Автоматически подбирает pitch для прокида эндер-жемчуга через блок";
   private final ModeSetting bypass;
   private static final String RENDER = "Рендер";
   private static final String PEARL_PHASE_NAME = "Pearl Phase";
   private boolean dispatched;
   private static final String BYPASS = "Обход";
   private BlockHitResult wallHit;
   private final KeybindSetting dropButton;
   private static final String HOLYWORLD = "HolyWorld";
   private static final String DROP_BUTTON = "Кнопка бросания";
   private final BooleanSetting render;

   public void onKeyInput(KeyInputEvent var1) {
      BundleManager var2 = this.getBundleManager();
      if (var2 == null || !var2.isBusy(PEARL_PHASE)) {
         this.active = this.dropButton.get() == var1.getKeyCode()
            && var1.isPressed()
            && mc.gui.screen() == null
            && mc.player != null
            && !mc.player.getCooldowns().isOnCooldown(new ItemStack(Items.ENDER_PEARL))
            && InteractionHelper.findItemSlot(Items.ENDER_PEARL) != -1;
         if (this.active) {
            this.activeAngle = null;
            this.dispatched = false;
         }
      }
   }

   private BlockHitResult raycastFromEyes(double var1, float var3, float var4) {
      Vec3 var5 = mc.player.getEyePosition();
      Vec3 var6 = mc.player.calculateViewVector(var4, var3);
      Vec3 var7 = var5.add(var6.x * var1, var6.y * var1, var6.z * var1);
      return mc.level.clip(new ClipContext(var5, var7, Block.COLLIDER, Fluid.NONE, mc.player));
   }

   private boolean isAngleAligned() {
      return this.activeAngle == null ? false : Angle.fromVector().lerpVector(this.activeAngle) <= 1.0;
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player == null || mc.level == null || mc.gameMode == null) {
         this.resetState();
      } else if (this.active) {
         if (mc.player.getCooldowns().isOnCooldown(new ItemStack(Items.ENDER_PEARL))) {
            this.resetState();
         } else {
            int var2 = InteractionHelper.findItemSlot(Items.ENDER_PEARL);
            if (var2 == -1) {
               this.resetState();
            } else {
               if (this.activeAngle == null) {
                  this.updateAim();
                  this.activeAngle = this.throwAngle;
                  if (this.activeAngle == null) {
                     this.resetState();
                     return;
                  }
               }

               this.getRotationManager().rotateTo(this.activeAngle, 360.0F, 1000);
               BundleManager var3 = this.getBundleManager();
               if (var3 == null) {
                  this.resetState();
               } else if (!var3.isBusy(PEARL_PHASE)) {
                  if (this.dispatched) {
                     this.resetState();
                  } else if (this.isAngleAligned()) {
                     var3.startSwap(
                        PEARL_PHASE,
                        var2,
                        mc.player.getInventory().getSelectedSlot(),
                        InteractionHand.MAIN_HAND,
                        BundleManager.BundleBypassMode.fromSetting(this.bypass)
                     );
                     this.dispatched = true;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.resetState();
      BundleManager var1 = this.getBundleManager();
      if (var1 != null) {
         var1.cancel(PEARL_PHASE);
      }

      this.lastAimTick = -1;
      this.wallHit = null;
      this.throwAngle = null;
      super.onDisable();
   }

   public void onWorldRender(WorldRenderEvent var1) {
      if (this.isEnabled() && mc.player != null && mc.level != null) {
         if (this.render.get()) {
            if (InteractionHelper.findItemSlot(Items.ENDER_PEARL) != -1) {
               this.updateAim();
               if (this.wallHit != null && this.wallHit.getType() == Type.BLOCK) {
                  Direction var2 = this.wallHit.getDirection();
                  BlockPos var3 = this.wallHit.getBlockPos();
                  boolean var4 = this.throwAngle != null;
                  int var5 = var4 ? ColorUtil.rgb(0, 255, 0, 200) : ColorUtil.rgb(255, 0, 0, 200);
                  int var6 = var4 ? ColorUtil.rgb(0, 255, 0, 90) : ColorUtil.rgb(255, 0, 0, 90);
                  AABB var7 = new AABB(var3.getX(), var3.getY(), var3.getZ(), var3.getX() + 1, var3.getY() + 1, var3.getZ() + 1).inflate(0.001);
                  WorldEspShader.flushShapes(var7, var5, false, true);
                  if (var2.getAxis().isHorizontal()) {
                     BlockPos var8 = var3.relative(var2.getOpposite());
                     AABB var9 = new AABB(var8.getX(), var8.getY(), var8.getZ(), var8.getX() + 1, var8.getY() + 1, var8.getZ() + 1).inflate(0.001);
                     WorldEspShader.flushShapes(var9, var6, false, true);
                  }

                  WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix());
               }
            }
         }
      }
   }

   private Angle raycastFromEyes(BlockHitResult var1) {
      if (mc.player != null && mc.level != null) {
         if (var1 != null && var1.getType() == Type.BLOCK) {
            float var2 = this.getRotationHandler().isActive() ? this.getRotationHandler().resetRotation().x : mc.player.getYRot();
            Direction var3 = var1.getDirection();
            if (var3.getAxis().isVertical()) {
               return null;
            }

            BlockPos var4 = var1.getBlockPos();
            float var5 = 0.0F;
            boolean var6 = false;
            double var7 = NO_SCORE;

            for (float var9 = -89.0F; var9 <= 89.0F; var9 += 0.5F) {
               BlockHitResult var10 = this.raycastFromEyes(4.5, var2, var9);
               if (var10.getType() == Type.BLOCK && var10.getBlockPos().equals(var4) && var10.getDirection() == var3) {
                  Vec3 var11 = var10.getLocation();
                  Vec3 var12 = var11.subtract(var4.getX(), var4.getY(), var4.getZ());
                  double var13 = var12.y;
                  if (!(var13 < 0.0) && !(var13 > 1.0)) {
                     double var15;
                     if (var3.getAxis() == Axis.Z) {
                        double var17 = var12.x;
                        if (var17 < 0.0 || var17 > 1.0) {
                           continue;
                        }

                        var15 = Math.min(var17, 1.0 - var17);
                     } else {
                        double var17 = var12.z;
                        if (var17 < 0.0 || var17 > 1.0) {
                           continue;
                        }

                        var15 = Math.min(var17, 1.0 - var17);
                     }

                     double var17 = var13 + var15;
                     if (!var6 || var17 < var7 || var17 == var7 && var9 > var5) {
                        var6 = true;
                        var7 = var17;
                        var5 = var9;
                     }
                  }
               }
            }

            return !var6 ? null : new Angle(var2, Mth.clamp(var5, -89.0F, 89.0F));
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private BundleManager getBundleManager() {
      return DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
   }

   private void resetState() {
      this.active = false;
      this.activeAngle = null;
      this.dispatched = false;
   }

   private void updateAim() {
      if (mc.player == null) {
         this.lastAimTick = -1;
         this.wallHit = null;
         this.throwAngle = null;
      } else if (this.lastAimTick != mc.player.tickCount) {
         this.lastAimTick = mc.player.tickCount;
         this.wallHit = this.findWallHit();
         this.throwAngle = this.raycastFromEyes(this.wallHit);
      }
   }

   private BlockHitResult findWallHit() {
      if (mc.player != null && mc.level != null) {
         float var1 = this.getRotationHandler().isActive() ? this.getRotationHandler().resetRotation().x : mc.player.getYRot();
         Vec3 var2 = mc.player.position().add(0.0, 0.2, 0.0);
         Vec3 var3 = mc.player.calculateViewVector(0.0F, var1);
         Vec3 var4 = var2.add(var3.scale(1.0));
         BlockHitResult var5 = mc.level.clip(new ClipContext(var2, var4, Block.COLLIDER, Fluid.NONE, mc.player));
         if (var5.getType() == Type.BLOCK && !var5.getDirection().getAxis().isVertical()) {
            return var5;
         }

         Vec3 var6 = var2.add(var3.scale(1.0));
         BlockPos var7 = BlockPos.containing(var6);
         if (mc.level.getBlockState(var7).isAir()) {
            return null;
         }

         Direction var8 = Direction.getApproximateNearest((float)(-var3.x), 0.0F, (float)(-var3.z));
         if (var8.getAxis().isVertical()) {
            return null;
         }

         Vec3 var9 = new Vec3(var7.getX() + 0.5, var6.y, var7.getZ() + 0.5);
         return new BlockHitResult(var9, var8, var7, false);
      } else {
         return null;
      }
   }

   public PearlPhase() {
      super(PEARL_PHASE_NAME, AUTO_PEARL_PITCH, Category.Player);
      this.dropButton = new KeybindSetting(DROP_BUTTON);
      this.bypass = new ModeSetting(BYPASS, HOLYWORLD, BundleManager.BundleBypassMode.MODE_NAMES);
      this.render = new BooleanSetting(RENDER, true);
      this.lastAimTick = -1;
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      this.addSettings(this.dropButton, this.bypass, this.render);
   }
}
