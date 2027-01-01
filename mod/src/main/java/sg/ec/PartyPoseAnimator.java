package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;

public final class PartyPoseAnimator {
   private static final String CHAIR = "chair";
   private static final String WHEELBARROW = "wheelbarrow";
   private static final String VERTICAL_LOTUS = "vertical_lotus";
   private static final String BRIDGE = "bridge";
   private static final String REVERSE_RIDER = "reverse_rider";
   private static final String SEESAW = "seesaw";
   private static final String BUTTERFLY = "butterfly";
   private static final String PRETZEL = "pretzel";
   private static final String CORKSCREW = "corkscrew";
   private static final String MANTIS = "mantis";
   private static final String SIDE = "side";
   private static final String RIDER = "rider";
   private static final String SCISSORS = "scissors";
   private static final String SPHINX = "sphinx";
   private static final String X_MARK = "x_mark";
   private static final String STANDING = "standing";
   private static final String WATERFALL = "waterfall";
   private static final String LOTUS = "lotus";
   private static final String SPOONS = "spoons";

   private static void offsetBone(ModelPart var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      var0.xRot = lerp(var0.xRot, var1, var7);
      var0.yRot = lerp(var0.yRot, var2, var7);
      var0.zRot = lerp(var0.zRot, var3, var7);
      var0.x += var4 * var7;
      var0.y += var5 * var7;
      var0.z += var6 * var7;
   }

   public static void applyPose(PoseStack var0, PartyManager.PartyPoseAnimation var1, long var2) {
      PartyPoseAnimator.PoseWave var4 = sampleAnimation(var1, var2);
      boolean var5 = var1.role() == PartyManager.PartyPoseRole.TOP;
      switch (var1.pose()) {
         case RIDER:
            if (var5) {
               offsetBone(var0, 0.0F, 0.34F + var4.primary * 0.035F, 0.08F + var4.secondary * 0.015F, var4.blend);
               rotatePose(var0, -7.0F + var4.primary * 5.0F, var4.secondary * 2.0F, var4.primary * 1.5F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.7F, 0.13F, var4.blend);
               rotatePose(var0, 75.0F + var4.primary * 2.0F, 0.0F, var4.secondary * 1.0F, var4.blend);
            }
            break;
         case SPOONS:
            offsetBone(
               var0, (var5 ? 0.13F : -0.08F) + var4.secondary * 0.012F, var5 ? 0.62F : 0.68F, (var5 ? 0.12F : -0.08F) + var4.primary * 0.018F, var4.blend
            );
            rotatePose(var0, 8.0F + var4.primary * 3.0F, var5 ? -7.0F : 5.0F, 87.0F + var4.secondary * 1.5F, var4.blend);
            break;
         case STANDING:
            if (var5) {
               offsetBone(var0, 0.0F, 0.04F + var4.primary * 0.025F, 0.18F + var4.primary * 0.025F, var4.blend);
               rotatePose(var0, 12.0F + var4.primary * 4.0F, var4.secondary * 1.5F, var4.primary * 1.0F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.08F + var4.primary * 0.02F, -0.04F, var4.blend);
               rotatePose(var0, 31.0F + var4.primary * 5.0F, -var4.secondary * 1.5F, -var4.primary * 1.0F, var4.blend);
            }
            break;
         case SIDE:
            offsetBone(var0, var5 ? 0.12F : 0.09F, var5 ? 0.59F : 0.66F, 0.1F + var4.primary * 0.018F, var4.blend);
            rotatePose(var0, 61.0F + var4.primary * 3.0F, var5 ? -10.0F : 8.0F, (var5 ? 24.0F : 29.0F) + var4.secondary * 1.5F, var4.blend);
            break;
         case LOTUS:
            offsetBone(var0, 0.0F, (var5 ? 0.31F : 0.2F) + var4.breath * 0.012F, 0.1F, var4.blend);
            rotatePose(
               var0, -5.0F + var4.primary * (var5 ? 3.0F : 1.5F), var4.secondary * (var5 ? 2.0F : -2.0F), var4.breath * (var5 ? 1.2F : -1.2F), var4.blend
            );
            break;
         case REVERSE_RIDER:
            if (var5) {
               offsetBone(var0, 0.0F, 0.33F + var4.primary * 0.03F, 0.07F + var4.secondary * 0.012F, var4.blend);
               rotatePose(var0, 7.0F + var4.primary * 5.0F, var4.secondary * 2.0F, -var4.primary * 1.4F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.7F, -0.15F, var4.blend);
               rotatePose(var0, 76.0F + var4.primary * 1.5F, 0.0F, -var4.secondary * 0.8F, var4.blend);
            }
            break;
         case BUTTERFLY:
            if (var5) {
               offsetBone(var0, 0.0F, 0.1F + var4.primary * 0.025F, 0.15F + var4.primary * 0.018F, var4.blend);
               rotatePose(var0, 26.0F + var4.primary * 4.5F, var4.secondary * 1.8F, var4.primary * 1.2F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.73F, 0.15F, var4.blend);
               rotatePose(var0, 80.0F + var4.primary * 1.5F, 0.0F, var4.secondary * 0.8F, var4.blend);
            }
            break;
         case WHEELBARROW:
            if (var5) {
               offsetBone(var0, 0.0F, 0.05F + var4.primary * 0.02F, 0.2F + var4.primary * 0.02F, var4.blend);
               rotatePose(var0, 11.0F + var4.primary * 3.5F, var4.secondary * 1.2F, var4.primary * 0.8F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.54F + var4.primary * 0.018F, -0.1F, var4.blend);
               rotatePose(var0, 70.0F + var4.primary * 2.5F, -var4.secondary * 1.0F, var4.primary * 1.0F, var4.blend);
            }
            break;
         case PRETZEL:
            offsetBone(var0, var5 ? 0.11F : 0.08F, var5 ? 0.55F : 0.64F, 0.1F + var4.primary * 0.015F, var4.blend);
            rotatePose(var0, (var5 ? 54.0F : 64.0F) + var4.primary * 2.5F, var5 ? -17.0F : 14.0F, (var5 ? 19.0F : -16.0F) + var4.secondary * 1.5F, var4.blend);
            break;
         case BRIDGE:
            if (var5) {
               offsetBone(var0, 0.0F, 0.22F + var4.primary * 0.025F, 0.11F, var4.blend);
               rotatePose(var0, 33.0F + var4.primary * 4.0F, var4.secondary * 1.5F, var4.primary * 1.0F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.57F - var4.primary * 0.018F, 0.12F, var4.blend);
               rotatePose(var0, 67.0F - var4.primary * 2.0F, 0.0F, -var4.secondary * 1.0F, var4.blend);
            }
            break;
         case CHAIR:
            offsetBone(var0, 0.0F, (var5 ? 0.31F : 0.24F) + var4.primary * (var5 ? 0.028F : 0.012F), 0.09F, var4.blend);
            rotatePose(
               var0, (var5 ? -4.0F : -9.0F) + var4.primary * 3.0F, var4.secondary * (var5 ? 2.0F : -1.2F), var4.primary * (var5 ? 1.3F : -0.7F), var4.blend
            );
            break;
         case SCISSORS:
            offsetBone(var0, var5 ? 0.12F : 0.11F, var5 ? 0.58F : 0.63F, 0.1F + var4.primary * 0.014F, var4.blend);
            rotatePose(var0, 57.0F + var4.primary * 2.5F, var5 ? -24.0F : 22.0F, (var5 ? 43.0F : -43.0F) + var4.secondary * 1.5F, var4.blend);
            break;
         case WATERFALL:
            if (var5) {
               offsetBone(var0, 0.0F, 0.14F + var4.primary * 0.025F, 0.16F, var4.blend);
               rotatePose(var0, 28.0F + var4.primary * 4.0F, var4.secondary * 1.5F, var4.primary * 0.8F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.8F, 0.2F, var4.blend);
               rotatePose(var0, 99.0F + var4.primary * 1.5F, 0.0F, -var4.secondary * 0.8F, var4.blend);
            }
            break;
         case X_MARK:
            offsetBone(var0, 0.1F, var5 ? 0.59F : 0.64F, 0.08F, var4.blend);
            rotatePose(var0, 61.0F + var4.primary * 2.0F, var5 ? -31.0F : 31.0F, var5 ? 48.0F : -48.0F, var4.blend);
            break;
         case SPHINX:
            if (var5) {
               offsetBone(var0, 0.0F, 0.28F + var4.primary * 0.02F, 0.15F + var4.primary * 0.018F, var4.blend);
               rotatePose(var0, 42.0F + var4.primary * 3.5F, var4.secondary * 1.2F, var4.primary * 0.8F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.61F, -0.1F, var4.blend);
               rotatePose(var0, 82.0F + var4.primary * 1.5F, 0.0F, var4.secondary * 0.7F, var4.blend);
            }
            break;
         case CORKSCREW:
            offsetBone(var0, var5 ? 0.14F : 0.1F, var5 ? 0.48F : 0.66F, (var5 ? 0.12F : 0.1F) + var4.primary * 0.016F, var4.blend);
            rotatePose(var0, (var5 ? 39.0F : 66.0F) + var4.primary * 2.5F, (var5 ? -47.0F : 19.0F) + var4.secondary * 1.5F, var5 ? 31.0F : -58.0F, var4.blend);
            break;
         case SEESAW:
            offsetBone(var0, 0.0F, (var5 ? 0.34F : 0.32F) + var4.primary * (var5 ? 0.025F : -0.025F), 0.12F, var4.blend);
            rotatePose(
               var0, (var5 ? -23.0F : 23.0F) + var4.primary * 4.0F, var4.secondary * (var5 ? 2.0F : -2.0F), var4.primary * (var5 ? 1.4F : -1.4F), var4.blend
            );
            break;
         case VERTICAL_LOTUS:
            if (var5) {
               offsetBone(var0, 0.0F, 0.24F + var4.primary * 0.028F, 0.1F, var4.blend);
               rotatePose(var0, -5.0F + var4.primary * 3.5F, var4.secondary * 2.0F, var4.primary * 1.0F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.02F + var4.primary * 0.012F, 0.1F, var4.blend);
               rotatePose(var0, 2.0F + var4.primary * 1.5F, -var4.secondary * 1.0F, -var4.primary * 0.6F, var4.blend);
            }
            break;
         case MANTIS:
            if (var5) {
               offsetBone(var0, 0.0F, 0.2F + var4.primary * 0.022F, 0.14F + var4.primary * 0.018F, var4.blend);
               rotatePose(var0, 38.0F + var4.primary * 4.0F, var4.secondary * 1.5F, var4.primary * 1.0F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.25F + var4.primary * 0.015F, -0.05F, var4.blend);
               rotatePose(var0, 56.0F + var4.primary * 3.0F, -var4.secondary * 1.0F, -var4.primary * 0.8F, var4.blend);
            }
            break;
         default:
            if (var5) {
               offsetBone(var0, 0.0F, 0.14F + var4.primary * 0.025F, 0.09F + var4.primary * 0.02F, var4.blend);
               rotatePose(var0, 22.0F + var4.primary * 4.0F, var4.secondary * 1.5F, var4.primary * 1.2F, var4.blend);
            } else {
               offsetBone(var0, 0.0F, 0.72F, 0.16F, var4.blend);
               rotatePose(var0, 78.0F + var4.primary * 1.5F, 0.0F, var4.secondary * 0.8F, var4.blend);
            }
      }
   }

   private static void animateXMark(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      float var3 = var1 ? 1.0F : -1.0F;
      offsetBone(var0.body, 0.31F + var2.primary * 0.04F, var3 * 0.38F, var3 * 0.2F, 0.0F, 0.45F, 0.4F, var2.blend);
      offsetBone(var0.head, -0.18F, -var3 * 0.3F, -var3 * 0.16F, 0.0F, -0.2F, 0.0F, var2.blend);
      offsetBone(var0.rightArm, var1 ? -1.18F : -0.54F, -0.56F, 0.42F, -0.7F, 0.25F, -0.5F, var2.blend);
      offsetBone(var0.leftArm, var1 ? -0.54F : -1.18F, 0.56F, -0.42F, 0.7F, 0.25F, -0.5F, var2.blend);
      offsetBone(var0.rightLeg, var1 ? -0.92F : 0.62F, -0.64F, 0.18F, -0.9F, -0.1F, var1 ? 1.9F : 1.0F, var2.blend);
      offsetBone(var0.leftLeg, var1 ? 0.62F : -0.92F, 0.64F, -0.18F, 0.9F, 0.1F, var1 ? 1.0F : 1.9F, var2.blend);
   }

   private static void animateButterfly(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, 0.66F + var2.primary * 0.075F, var2.secondary * 0.03F, var2.primary * 0.02F, 0.0F, 0.6F, -0.55F, var2.blend);
         offsetBone(var0.head, -0.42F - var2.primary * 0.035F, -var2.secondary * 0.07F, -var2.secondary * 0.02F, 0.0F, -0.25F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.0F + var2.primary * 0.045F, -0.48F, 0.18F, -0.85F, 0.2F, -0.7F, var2.blend);
         offsetBone(var0.leftArm, -1.0F + var2.primary * 0.045F, 0.48F, -0.18F, 0.85F, 0.2F, -0.7F, var2.blend);
         offsetBone(var0.rightLeg, 0.48F - var2.primary * 0.04F, -0.17F, 0.06F, -0.35F, 0.35F, 0.8F, var2.blend);
         offsetBone(var0.leftLeg, 0.48F - var2.primary * 0.04F, 0.17F, -0.06F, 0.35F, 0.35F, 0.8F, var2.blend);
      } else {
         offsetBone(var0.body, 0.02F + var2.primary * 0.02F, 0.0F, var2.secondary * 0.012F, 0.0F, 0.1F, 0.0F, var2.blend);
         offsetBone(var0.head, -0.12F + var2.breath * 0.025F, var2.secondary * 0.05F, 0.0F, 0.0F, -0.2F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -0.24F, -0.12F, 0.62F, -0.3F, 0.25F, 0.35F, var2.blend);
         offsetBone(var0.leftArm, -0.24F, 0.12F, -0.62F, 0.3F, 0.25F, 0.35F, var2.blend);
         offsetBone(var0.rightLeg, -1.48F + var2.primary * 0.04F, -0.5F, 0.13F, -1.0F, -0.3F, 2.55F, var2.blend);
         offsetBone(var0.leftLeg, -1.48F - var2.primary * 0.04F, 0.5F, -0.13F, 1.0F, -0.3F, 2.55F, var2.blend);
      }
   }

   private static void animateSpoons(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      float var3 = var1 ? 1.0F : -1.0F;
      offsetBone(var0.body, 0.24F + var2.primary * 0.04F, var3 * 0.13F, var3 * 0.08F, 0.0F, 0.4F, 0.6F, var2.blend);
      offsetBone(var0.head, -0.1F + var2.breath * 0.025F, var3 * 0.18F, -var3 * 0.08F, 0.0F, -0.15F, 0.0F, var2.blend);
      offsetBone(var0.rightArm, -1.05F + var2.primary * 0.04F, -0.48F, 0.18F, -0.6F, 0.2F, -0.4F, var2.blend);
      offsetBone(var0.leftArm, -0.82F + var2.primary * 0.04F, 0.38F, -0.25F, 0.6F, 0.5F, 0.1F, var2.blend);
      offsetBone(var0.rightLeg, 0.92F + var2.primary * 0.05F, -0.18F, 0.12F, -0.35F, -0.1F, 1.7F, var2.blend);
      offsetBone(var0.leftLeg, 0.58F - var2.primary * 0.04F, 0.16F, -0.09F, 0.35F, 0.4F, 1.1F, var2.blend);
   }

   public static void offsetBone(PlayerModel var0, PartyManager.PartyPoseAnimation var1, long var2) {
      PartyPoseAnimator.PoseWave var4 = sampleAnimation(var1, var2);
      boolean var5 = var1.role() == PartyManager.PartyPoseRole.TOP;
      switch (var1.pose()) {
         case RIDER:
            applyBodyPose(var0, var5, var4);
            break;
         case SPOONS:
            animateSpoons(var0, var5, var4);
            break;
         case STANDING:
            animateStanding(var0, var5, var4);
            break;
         case SIDE:
            animateSide(var0, var5, var4);
            break;
         case LOTUS:
            lerp(var0, var5, var4);
            break;
         case REVERSE_RIDER:
            animateReverseRider(var0, var5, var4);
            break;
         case BUTTERFLY:
            animateButterfly(var0, var5, var4);
            break;
         case WHEELBARROW:
            animateWheelbarrow(var0, var5, var4);
            break;
         case PRETZEL:
            animatePretzel(var0, var5, var4);
            break;
         case BRIDGE:
            animateBridge(var0, var5, var4);
            break;
         case CHAIR:
            animateChair(var0, var5, var4);
            break;
         case SCISSORS:
            animateScissors(var0, var5, var4);
            break;
         case WATERFALL:
            animateWaterfall(var0, var5, var4);
            break;
         case X_MARK:
            animateXMark(var0, var5, var4);
            break;
         case SPHINX:
            animateSphinx(var0, var5, var4);
            break;
         case CORKSCREW:
            animateCorkscrew(var0, var5, var4);
            break;
         case SEESAW:
            animateSeesaw(var0, var5, var4);
            break;
         case VERTICAL_LOTUS:
            animateVerticalLotus(var0, var5, var4);
            break;
         case MANTIS:
            animateMantis(var0, var5, var4);
            break;
         default:
            offsetBone(var0, var5, var4);
      }
   }

   private static void rotatePose(PoseStack var0, float var1, float var2, float var3, float var4) {
      if (var1 != 0.0F) {
         var0.mulPose(Axis.XP.rotationDegrees(var1 * var4));
      }

      if (var2 != 0.0F) {
         var0.mulPose(Axis.YP.rotationDegrees(var2 * var4));
      }

      if (var3 != 0.0F) {
         var0.mulPose(Axis.ZP.rotationDegrees(var3 * var4));
      }
   }

   private static float wrapDegrees(float var0) {
      float var1 = var0 % 360.0F;
      if (var1 >= 180.0F) {
         var1 -= 360.0F;
      }

      if (var1 < -180.0F) {
         var1 += 360.0F;
      }

      return var1;
   }

   private static void animateSeesaw(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      float var3 = var1 ? 1.0F : -1.0F;
      offsetBone(
         var0.body, var3 * (-0.34F + var2.primary * 0.055F), var3 * var2.secondary * 0.04F, var3 * var2.primary * 0.02F, 0.0F, 0.75F, var3 * 0.35F, var2.blend
      );
      offsetBone(var0.head, var3 * 0.2F - var2.breath * 0.02F, -var3 * var2.secondary * 0.08F, 0.0F, 0.0F, -0.1F, 0.0F, var2.blend);
      offsetBone(var0.rightArm, 0.58F, -0.2F, 0.62F, -0.45F, 0.45F, 0.75F, var2.blend);
      offsetBone(var0.leftArm, 0.58F, 0.2F, -0.62F, 0.45F, 0.45F, 0.75F, var2.blend);
      offsetBone(var0.rightLeg, -0.62F - var3 * var2.primary * 0.05F, -0.28F, 0.09F, -0.55F, -0.1F, 1.45F, var2.blend);
      offsetBone(var0.leftLeg, -0.62F + var3 * var2.primary * 0.05F, 0.28F, -0.09F, 0.55F, -0.1F, 1.45F, var2.blend);
   }

   private static void offsetBone(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, 0.76F + var2.primary * 0.08F, var2.secondary * 0.025F, var2.primary * 0.02F, 0.0F, 0.7F, -0.7F, var2.blend);
         offsetBone(var0.head, -0.38F - var2.primary * 0.04F, var2.secondary * 0.08F, -var2.secondary * 0.025F, 0.0F, -0.3F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.18F + var2.primary * 0.06F, -0.2F, 0.14F + var2.secondary * 0.03F, -0.5F, 0.8F, -0.8F, var2.blend);
         offsetBone(var0.leftArm, -1.18F + var2.primary * 0.06F, 0.2F, -0.14F - var2.secondary * 0.03F, 0.5F, 0.8F, -0.8F, var2.blend);
         offsetBone(var0.rightLeg, 0.58F - var2.primary * 0.05F, -0.18F, 0.08F, -0.45F, 0.5F, 1.2F, var2.blend);
         offsetBone(var0.leftLeg, 0.58F - var2.primary * 0.05F, 0.18F, -0.08F, 0.45F, 0.5F, 1.2F, var2.blend);
      } else {
         offsetBone(var0.body, 0.04F + var2.primary * 0.025F, -var2.secondary * 0.02F, var2.secondary * 0.015F, 0.0F, 0.2F, 0.0F, var2.blend);
         offsetBone(var0.head, -0.16F + var2.breath * 0.025F, -var2.secondary * 0.06F, var2.secondary * 0.02F, 0.0F, -0.2F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -0.86F, -0.24F, 0.34F, -0.35F, 0.3F, 0.45F, var2.blend);
         offsetBone(var0.leftArm, -0.86F, 0.24F, -0.34F, 0.35F, 0.3F, 0.45F, var2.blend);
         offsetBone(var0.rightLeg, 0.72F + var2.primary * 0.07F, -0.2F, 0.08F, -0.4F, -0.2F, 1.5F, var2.blend);
         offsetBone(var0.leftLeg, 0.72F - var2.primary * 0.07F, 0.2F, -0.08F, 0.4F, -0.2F, 1.5F, var2.blend);
      }
   }

   private static float smootherstep(float var0) {
      return var0 * var0 * var0 * (var0 * (var0 * 6.0F - 15.0F) + 10.0F);
   }

   public static void offsetBone(PoseStack var0, PartyManager.PartyPoseAnimation var1, long var2) {
      float var4 = computeFade(var1, var2);
      var0.translate(var1.renderOffsetX() * var4, var1.renderOffsetY() * var4, var1.renderOffsetZ() * var4);
   }

   private static void animateWheelbarrow(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, 0.3F + var2.primary * 0.055F, var2.secondary * 0.025F, var2.primary * 0.018F, 0.0F, 0.4F, -0.25F, var2.blend);
         offsetBone(var0.head, -0.18F - var2.primary * 0.025F, -var2.secondary * 0.06F, 0.0F, 0.0F, -0.15F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.12F, -0.34F, 0.22F, -0.7F, 0.4F, -0.6F, var2.blend);
         offsetBone(var0.leftArm, -1.12F, 0.34F, -0.22F, 0.7F, 0.4F, -0.6F, var2.blend);
         offsetBone(var0.rightLeg, 0.18F - var2.primary * 0.025F, -0.1F, 0.03F, -0.2F, 0.0F, 0.15F, var2.blend);
         offsetBone(var0.leftLeg, -0.06F + var2.primary * 0.025F, 0.1F, -0.03F, 0.2F, 0.0F, -0.1F, var2.blend);
      } else {
         offsetBone(var0.body, 0.1F + var2.primary * 0.035F, 0.0F, -var2.secondary * 0.018F, 0.0F, 0.45F, 0.7F, var2.blend);
         offsetBone(var0.head, -0.48F + var2.breath * 0.025F, var2.secondary * 0.08F, var2.secondary * 0.02F, 0.0F, -0.3F, -0.15F, var2.blend);
         offsetBone(var0.rightArm, -1.58F + var2.primary * 0.025F, -0.12F, 0.08F, -0.35F, 0.65F, -1.15F, var2.blend);
         offsetBone(var0.leftArm, -1.58F + var2.primary * 0.025F, 0.12F, -0.08F, 0.35F, 0.65F, -1.15F, var2.blend);
         offsetBone(var0.rightLeg, -0.82F - var2.primary * 0.05F, -0.28F, 0.1F, -0.65F, -0.4F, 2.0F, var2.blend);
         offsetBone(var0.leftLeg, -0.82F - var2.primary * 0.05F, 0.28F, -0.1F, 0.65F, -0.4F, 2.0F, var2.blend);
      }
   }

   private static float lerp(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }

   private PartyPoseAnimator() {
   }

   private static void animateScissors(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      float var3 = var1 ? 1.0F : -1.0F;
      offsetBone(var0.body, 0.28F + var2.primary * 0.04F, var3 * 0.3F, var3 * 0.16F, 0.0F, 0.45F, 0.4F, var2.blend);
      offsetBone(var0.head, -0.16F + var2.breath * 0.02F, -var3 * 0.24F, -var3 * 0.13F, 0.0F, -0.15F, 0.0F, var2.blend);
      offsetBone(var0.rightArm, -0.86F, -0.44F, 0.34F, -0.55F, 0.35F, -0.25F, var2.blend);
      offsetBone(var0.leftArm, -0.86F, 0.44F, -0.34F, 0.55F, 0.35F, -0.25F, var2.blend);
      offsetBone(var0.rightLeg, var1 ? -0.96F : 0.78F, var1 ? -0.72F : -0.45F, 0.2F, -1.0F, -0.2F, var1 ? 2.0F : 1.2F, var2.blend);
      offsetBone(var0.leftLeg, var1 ? 0.78F : -0.96F, var1 ? 0.45F : 0.72F, -0.2F, 1.0F, 0.1F, var1 ? 1.2F : 2.0F, var2.blend);
   }

   private static void animateMantis(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, 0.62F + var2.primary * 0.06F, var2.secondary * 0.03F, var2.primary * 0.02F, 0.0F, 0.65F, -0.5F, var2.blend);
         offsetBone(var0.head, -0.38F - var2.primary * 0.03F, -var2.secondary * 0.07F, 0.0F, 0.0F, -0.2F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.34F, -0.22F, 0.16F, -0.45F, 0.45F, -0.85F, var2.blend);
         offsetBone(var0.leftArm, -1.34F, 0.22F, -0.16F, 0.45F, 0.45F, -0.85F, var2.blend);
         offsetBone(var0.rightLeg, 0.86F, -0.26F, 0.1F, -0.55F, 0.15F, 1.45F, var2.blend);
         offsetBone(var0.leftLeg, 0.86F, 0.26F, -0.1F, 0.55F, 0.15F, 1.45F, var2.blend);
      } else {
         offsetBone(var0.body, 0.92F + var2.primary * 0.045F, -var2.secondary * 0.025F, -var2.primary * 0.018F, 0.0F, 0.85F, -0.75F, var2.blend);
         offsetBone(var0.head, -0.58F + var2.breath * 0.025F, var2.secondary * 0.06F, 0.0F, 0.0F, -0.3F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.48F, -0.14F, 0.1F, -0.35F, 0.6F, -1.0F, var2.blend);
         offsetBone(var0.leftArm, -1.48F, 0.14F, -0.1F, 0.35F, 0.6F, -1.0F, var2.blend);
         offsetBone(var0.rightLeg, -1.28F, -0.24F, 0.11F, -0.5F, -0.3F, 2.35F, var2.blend);
         offsetBone(var0.leftLeg, -1.28F, 0.24F, -0.11F, 0.5F, -0.3F, 2.35F, var2.blend);
      }
   }

   public static void offsetBone(PoseStack var0, PartyManager.PartyPoseAnimation var1, float var2, long var3) {
      if (Float.isFinite(var1.partnerYaw())) {
         float var5 = var1.partnerYaw();
         boolean var6 = var1.pose().equals(SPOONS)
            || var1.pose().equals(STANDING)
            || var1.pose().equals(REVERSE_RIDER)
            || var1.pose().equals(WHEELBARROW)
            || var1.pose().equals(SPHINX)
            || var1.pose().equals(MANTIS);
         if (var6 && var1.role() == PartyManager.PartyPoseRole.BOTTOM) {
            var5 += 180.0F;
         }

         if (var1.pose().equals(SEESAW)) {
            var5 += 180.0F;
         }

         float var7 = wrapDegrees(var2 - var5);
         var0.mulPose(Axis.YP.rotationDegrees(var7 * computeFade(var1, var3)));
      }
   }

   private static void animateVerticalLotus(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, -0.04F + var2.primary * 0.045F, var2.secondary * 0.04F, var2.primary * 0.02F, 0.0F, 0.7F, 0.15F, var2.blend);
         offsetBone(var0.head, 0.02F - var2.primary * 0.025F, -var2.secondary * 0.09F, 0.0F, 0.0F, -0.15F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.34F, -0.5F, 0.2F, -0.85F, 0.2F, -0.65F, var2.blend);
         offsetBone(var0.leftArm, -1.34F, 0.5F, -0.2F, 0.85F, 0.2F, -0.65F, var2.blend);
         offsetBone(var0.rightLeg, -1.46F - var2.primary * 0.03F, -0.58F, 0.18F, -1.2F, -0.45F, 2.5F, var2.blend);
         offsetBone(var0.leftLeg, -1.46F - var2.primary * 0.03F, 0.58F, -0.18F, 1.2F, -0.45F, 2.5F, var2.blend);
      } else {
         offsetBone(var0.body, 0.03F + var2.primary * 0.02F, -var2.secondary * 0.025F, -var2.primary * 0.012F, 0.0F, 0.1F, -0.05F, var2.blend);
         offsetBone(var0.head, -0.03F + var2.breath * 0.02F, var2.secondary * 0.07F, 0.0F, 0.0F, -0.1F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.16F, -0.4F, 0.25F, -0.7F, 0.25F, -0.5F, var2.blend);
         offsetBone(var0.leftArm, -1.16F, 0.4F, -0.25F, 0.7F, 0.25F, -0.5F, var2.blend);
         offsetBone(var0.rightLeg, 0.12F - var2.primary * 0.02F, -0.1F, 0.02F, -0.2F, 0.0F, 0.1F, var2.blend);
         offsetBone(var0.leftLeg, -0.06F + var2.primary * 0.02F, 0.1F, -0.02F, 0.2F, 0.0F, -0.05F, var2.blend);
      }
   }

   private static void animateWaterfall(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, 0.62F + var2.primary * 0.065F, var2.secondary * 0.025F, var2.primary * 0.018F, 0.0F, 0.55F, -0.55F, var2.blend);
         offsetBone(var0.head, -0.4F - var2.primary * 0.03F, -var2.secondary * 0.06F, 0.0F, 0.0F, -0.25F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.08F, -0.36F, 0.22F, -0.65F, 0.3F, -0.65F, var2.blend);
         offsetBone(var0.leftArm, -1.08F, 0.36F, -0.22F, 0.65F, 0.3F, -0.65F, var2.blend);
         offsetBone(var0.rightLeg, 0.54F, -0.16F, 0.06F, -0.3F, 0.25F, 0.85F, var2.blend);
         offsetBone(var0.leftLeg, 0.54F, 0.16F, -0.06F, 0.3F, 0.25F, 0.85F, var2.blend);
      } else {
         offsetBone(var0.body, -0.2F + var2.primary * 0.02F, 0.0F, -var2.secondary * 0.015F, 0.0F, 0.15F, 0.35F, var2.blend);
         offsetBone(var0.head, 0.62F + var2.breath * 0.03F, var2.secondary * 0.06F, var2.secondary * 0.02F, 0.0F, 0.45F, -0.4F, var2.blend);
         offsetBone(var0.rightArm, 0.62F, -0.14F, 0.55F, -0.35F, 0.4F, 0.75F, var2.blend);
         offsetBone(var0.leftArm, 0.62F, 0.14F, -0.55F, 0.35F, 0.4F, 0.75F, var2.blend);
         offsetBone(var0.rightLeg, 0.52F + var2.primary * 0.035F, -0.24F, 0.09F, -0.45F, -0.15F, 1.25F, var2.blend);
         offsetBone(var0.leftLeg, 0.52F - var2.primary * 0.035F, 0.24F, -0.09F, 0.45F, -0.15F, 1.25F, var2.blend);
      }
   }

   private static void animateStanding(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, 0.34F + var2.primary * 0.07F, var2.secondary * 0.035F, var2.primary * 0.02F, 0.0F, 0.4F, -0.3F, var2.blend);
         offsetBone(var0.head, -0.2F - var2.primary * 0.035F, -var2.secondary * 0.07F, -var2.secondary * 0.02F, 0.0F, -0.15F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.02F + var2.primary * 0.05F, -0.42F, 0.24F, -0.75F, 0.3F, -0.55F, var2.blend);
         offsetBone(var0.leftArm, -1.02F + var2.primary * 0.05F, 0.42F, -0.24F, 0.75F, 0.3F, -0.55F, var2.blend);
         offsetBone(var0.rightLeg, 0.16F - var2.primary * 0.03F, -0.11F, 0.03F, -0.25F, 0.0F, 0.2F, var2.blend);
         offsetBone(var0.leftLeg, -0.08F + var2.primary * 0.03F, 0.11F, -0.03F, 0.25F, 0.0F, -0.1F, var2.blend);
      } else {
         offsetBone(var0.body, 0.72F + var2.primary * 0.08F, -var2.secondary * 0.04F, -var2.primary * 0.025F, 0.0F, 0.8F, -0.6F, var2.blend);
         offsetBone(var0.head, -0.42F - var2.primary * 0.03F, var2.secondary * 0.08F, var2.secondary * 0.025F, 0.0F, -0.25F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.34F, -0.16F, 0.16F, -0.35F, 0.5F, -0.8F, var2.blend);
         offsetBone(var0.leftArm, -1.34F, 0.16F, -0.16F, 0.35F, 0.5F, -0.8F, var2.blend);
         offsetBone(var0.rightLeg, 0.5F + var2.primary * 0.05F, -0.17F, 0.06F, -0.35F, 0.3F, 0.9F, var2.blend);
         offsetBone(var0.leftLeg, 0.32F - var2.primary * 0.04F, 0.17F, -0.06F, 0.35F, 0.3F, 0.6F, var2.blend);
      }
   }

   public static float computeFade(PartyManager.PartyPoseAnimation var0, long var1) {
      float var3 = Math.clamp((float)(var1 - var0.startedAt()) / 450.0F, 0.0F, 1.0F);
      float var4 = Math.clamp((float)(var0.endsAt() - var1) / 450.0F, 0.0F, 1.0F);
      return smootherstep(Math.min(var3, var4));
   }

   private static void animateReverseRider(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, 0.13F + var2.primary * 0.07F, -var2.secondary * 0.04F, -var2.primary * 0.025F, 0.0F, 0.95F, 0.45F, var2.blend);
         offsetBone(var0.head, 0.12F - var2.primary * 0.03F, var2.secondary * 0.13F, var2.secondary * 0.025F, 0.0F, -0.2F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -0.44F + var2.primary * 0.04F, -0.18F, 0.5F, -0.5F, 0.45F, 0.25F, var2.blend);
         offsetBone(var0.leftArm, -0.44F + var2.primary * 0.04F, 0.18F, -0.5F, 0.5F, 0.45F, 0.25F, var2.blend);
         offsetBone(var0.rightLeg, -1.14F - var2.primary * 0.05F, -0.44F, 0.13F, -1.05F, -0.25F, 2.35F, var2.blend);
         offsetBone(var0.leftLeg, -1.14F - var2.primary * 0.05F, 0.44F, -0.13F, 1.05F, -0.25F, 2.35F, var2.blend);
      } else {
         offsetBone(var0.body, 0.07F + var2.primary * 0.02F, 0.0F, -var2.secondary * 0.015F, 0.0F, 0.2F, 0.0F, var2.blend);
         offsetBone(var0.head, -0.14F, -var2.secondary * 0.09F, -var2.secondary * 0.02F, 0.0F, -0.2F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -0.38F, -0.12F, 0.5F, -0.2F, 0.2F, 0.35F, var2.blend);
         offsetBone(var0.leftArm, -0.38F, 0.12F, -0.5F, 0.2F, 0.2F, 0.35F, var2.blend);
         offsetBone(var0.rightLeg, 0.32F + var2.primary * 0.03F, -0.2F, 0.05F, -0.4F, 0.0F, 0.9F, var2.blend);
         offsetBone(var0.leftLeg, 0.32F - var2.primary * 0.03F, 0.2F, -0.05F, 0.4F, 0.0F, 0.9F, var2.blend);
      }
   }

   private static void animateSide(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      float var3 = var1 ? 1.0F : -1.0F;
      offsetBone(var0.body, 0.36F + var2.primary * 0.05F, var3 * 0.16F, var3 * 0.11F, 0.0F, 0.55F, 0.45F, var2.blend);
      offsetBone(var0.head, -0.22F + var2.breath * 0.025F, -var3 * 0.15F, -var3 * 0.1F, 0.0F, -0.2F, 0.0F, var2.blend);
      offsetBone(var0.rightArm, -1.22F + var2.primary * 0.05F, -0.38F, 0.28F, -0.55F, 0.45F, -0.65F, var2.blend);
      offsetBone(var0.leftArm, -0.94F + var2.primary * 0.04F, 0.31F, -0.32F, 0.55F, 0.25F, -0.2F, var2.blend);
      offsetBone(var0.rightLeg, 1.02F + var2.primary * 0.06F, -0.28F, 0.16F, -0.55F, -0.2F, 1.9F, var2.blend);
      offsetBone(var0.leftLeg, 0.68F - var2.primary * 0.05F, 0.24F, -0.13F, 0.55F, 0.2F, 1.25F, var2.blend);
   }

   private static void lerp(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, -0.07F + var2.primary * 0.05F, var2.secondary * 0.045F, var2.breath * 0.025F, 0.0F, 0.8F, 0.2F, var2.blend);
         offsetBone(var0.head, 0.04F - var2.primary * 0.025F, -var2.secondary * 0.09F, -var2.breath * 0.03F, 0.0F, -0.2F, -0.1F, var2.blend);
         offsetBone(var0.rightArm, -1.28F + var2.primary * 0.035F, -0.46F, 0.22F, -0.8F, 0.2F, -0.6F, var2.blend);
         offsetBone(var0.leftArm, -1.28F + var2.primary * 0.035F, 0.46F, -0.22F, 0.8F, 0.2F, -0.6F, var2.blend);
         offsetBone(var0.rightLeg, -1.16F - var2.primary * 0.035F, -0.52F, 0.17F, -1.15F, -0.35F, 2.0F, var2.blend);
         offsetBone(var0.leftLeg, -1.16F - var2.primary * 0.035F, 0.52F, -0.17F, 1.15F, -0.35F, 2.0F, var2.blend);
      } else {
         offsetBone(var0.body, -0.04F + var2.primary * 0.025F, -var2.secondary * 0.03F, -var2.breath * 0.018F, 0.0F, 0.65F, -0.1F, var2.blend);
         offsetBone(var0.head, 0.02F + var2.breath * 0.02F, var2.secondary * 0.07F, var2.breath * 0.02F, 0.0F, -0.15F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.08F, -0.38F, 0.28F, -0.65F, 0.3F, -0.45F, var2.blend);
         offsetBone(var0.leftArm, -1.08F, 0.38F, -0.28F, 0.65F, 0.3F, -0.45F, var2.blend);
         offsetBone(var0.rightLeg, -1.28F, 0.5F, 0.22F, -0.8F, -0.1F, 1.7F, var2.blend);
         offsetBone(var0.leftLeg, -1.28F, -0.5F, -0.22F, 0.8F, -0.1F, 1.7F, var2.blend);
      }
   }

   private static void animatePretzel(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      offsetBone(var0.body, 0.4F + var2.primary * 0.045F, var1 ? -0.27F : 0.24F, var1 ? 0.14F : -0.12F, 0.0F, 0.5F, 0.45F, var2.blend);
      offsetBone(var0.head, -0.2F + var2.breath * 0.02F, var1 ? 0.22F : -0.2F, var1 ? -0.12F : 0.1F, 0.0F, -0.2F, 0.0F, var2.blend);
      offsetBone(var0.rightArm, var1 ? -1.18F : -0.72F, -0.4F, var1 ? 0.2F : 0.42F, -0.55F, 0.3F, -0.45F, var2.blend);
      offsetBone(var0.leftArm, var1 ? -0.76F : -1.16F, 0.38F, var1 ? -0.4F : -0.2F, 0.55F, 0.45F, -0.25F, var2.blend);
      offsetBone(var0.rightLeg, var1 ? -1.18F : 0.82F, var1 ? -0.52F : -0.18F, var1 ? 0.16F : 0.12F, -0.8F, -0.2F, var1 ? 2.2F : 1.4F, var2.blend);
      offsetBone(var0.leftLeg, var1 ? 0.66F : -1.22F, var1 ? 0.2F : 0.5F, var1 ? -0.1F : -0.16F, 0.8F, 0.2F, var1 ? 1.2F : 2.2F, var2.blend);
   }

   private static void applyBodyPose(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, -0.08F + var2.primary * 0.07F, var2.secondary * 0.04F, var2.primary * 0.025F, 0.0F, 1.0F, 0.4F, var2.blend);
         offsetBone(var0.head, 0.05F - var2.primary * 0.035F, -var2.secondary * 0.09F, -var2.secondary * 0.025F, 0.0F, -0.2F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -0.72F + var2.primary * 0.04F, -0.34F, 0.2F, -0.7F, 0.3F, -0.35F, var2.blend);
         offsetBone(var0.leftArm, -0.72F + var2.primary * 0.04F, 0.34F, -0.2F, 0.7F, 0.3F, -0.35F, var2.blend);
         offsetBone(var0.rightLeg, -1.12F - var2.primary * 0.05F, -0.42F, 0.12F, -1.0F, -0.3F, 2.4F, var2.blend);
         offsetBone(var0.leftLeg, -1.12F - var2.primary * 0.05F, 0.42F, -0.12F, 1.0F, -0.3F, 2.4F, var2.blend);
      } else {
         offsetBone(var0.body, 0.08F + var2.primary * 0.02F, 0.0F, var2.secondary * 0.015F, 0.0F, 0.2F, 0.0F, var2.blend);
         offsetBone(var0.head, -0.2F + var2.breath * 0.02F, var2.secondary * 0.05F, 0.0F, 0.0F, -0.25F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -0.48F, -0.14F, 0.45F, -0.2F, 0.25F, 0.3F, var2.blend);
         offsetBone(var0.leftArm, -0.48F, 0.14F, -0.45F, 0.2F, 0.25F, 0.3F, var2.blend);
         offsetBone(var0.rightLeg, 0.36F + var2.primary * 0.04F, -0.24F, 0.06F, -0.45F, 0.0F, 1.0F, var2.blend);
         offsetBone(var0.leftLeg, 0.36F - var2.primary * 0.04F, 0.24F, -0.06F, 0.45F, 0.0F, 1.0F, var2.blend);
      }
   }

   private static void animateCorkscrew(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      offsetBone(var0.body, var1 ? 0.58F : 0.34F, var1 ? -0.48F : 0.4F, var1 ? 0.28F : -0.32F, 0.0F, 0.5F, 0.45F, var2.blend);
      offsetBone(var0.head, var1 ? -0.36F : -0.18F, var1 ? 0.35F : -0.32F, var1 ? -0.22F : 0.25F, 0.0F, -0.2F, 0.0F, var2.blend);
      offsetBone(var0.rightArm, var1 ? -1.24F : -0.68F, -0.5F, var1 ? 0.2F : 0.48F, -0.65F, 0.35F, -0.55F, var2.blend);
      offsetBone(var0.leftArm, var1 ? -0.72F : -1.2F, 0.46F, var1 ? -0.45F : -0.22F, 0.65F, 0.3F, -0.4F, var2.blend);
      offsetBone(var0.rightLeg, var1 ? 0.76F : -1.06F, -0.36F, 0.14F, -0.55F, 0.0F, var1 ? 1.2F : 2.0F, var2.blend);
      offsetBone(var0.leftLeg, var1 ? -1.08F : 0.72F, 0.4F, -0.14F, 0.55F, 0.1F, var1 ? 2.0F : 1.15F, var2.blend);
   }

   private static void offsetBone(PoseStack var0, float var1, float var2, float var3, float var4) {
      var0.translate(var1 * var4, var2 * var4, var3 * var4);
   }

   private static PartyPoseAnimator.PoseWave sampleAnimation(PartyManager.PartyPoseAnimation var0, long var1) {
      float var3 = (float)Math.max(0L, var1 - var0.startedAt()) / 1000.0F;
      float var4 = (float)Math.sin(var3 * 8.4823F);
      float var5 = (float)Math.cos(var3 * 8.4823F);
      float var6 = (float)Math.sin(var3 * (float) Math.PI * 0.7F);
      return new PartyPoseAnimator.PoseWave(computeFade(var0, var1), var4, var5, var6);
   }

   private static void animateSphinx(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, 0.7F + var2.primary * 0.065F, var2.secondary * 0.025F, var2.primary * 0.018F, 0.0F, 0.65F, -0.55F, var2.blend);
         offsetBone(var0.head, -0.44F - var2.primary * 0.03F, -var2.secondary * 0.06F, 0.0F, 0.0F, -0.25F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.22F, -0.28F, 0.16F, -0.5F, 0.35F, -0.75F, var2.blend);
         offsetBone(var0.leftArm, -1.22F, 0.28F, -0.16F, 0.5F, 0.35F, -0.75F, var2.blend);
         offsetBone(var0.rightLeg, 0.74F, -0.2F, 0.08F, -0.4F, 0.25F, 1.05F, var2.blend);
         offsetBone(var0.leftLeg, 0.74F, 0.2F, -0.08F, 0.4F, 0.25F, 1.05F, var2.blend);
      } else {
         offsetBone(var0.body, 0.48F + var2.primary * 0.03F, 0.0F, var2.secondary * 0.015F, 0.0F, 0.55F, 0.75F, var2.blend);
         offsetBone(var0.head, -0.62F + var2.breath * 0.025F, var2.secondary * 0.07F, var2.secondary * 0.02F, 0.0F, -0.3F, -0.2F, var2.blend);
         offsetBone(var0.rightArm, -1.42F, -0.16F, 0.24F, -0.4F, 0.55F, -0.95F, var2.blend);
         offsetBone(var0.leftArm, -1.42F, 0.16F, -0.24F, 0.4F, 0.55F, -0.95F, var2.blend);
         offsetBone(var0.rightLeg, -1.12F, -0.24F, 0.1F, -0.5F, -0.25F, 2.15F, var2.blend);
         offsetBone(var0.leftLeg, -1.12F, 0.24F, -0.1F, 0.5F, -0.25F, 2.15F, var2.blend);
      }
   }

   private static void animateBridge(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, 0.58F + var2.primary * 0.065F, var2.secondary * 0.03F, var2.primary * 0.02F, 0.0F, 0.65F, -0.5F, var2.blend);
         offsetBone(var0.head, -0.36F - var2.primary * 0.03F, -var2.secondary * 0.07F, 0.0F, 0.0F, -0.2F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.2F, -0.28F, 0.18F, -0.55F, 0.35F, -0.7F, var2.blend);
         offsetBone(var0.leftArm, -1.2F, 0.28F, -0.18F, 0.55F, 0.35F, -0.7F, var2.blend);
         offsetBone(var0.rightLeg, 0.72F - var2.primary * 0.04F, -0.17F, 0.07F, -0.35F, 0.2F, 1.0F, var2.blend);
         offsetBone(var0.leftLeg, 0.72F - var2.primary * 0.04F, 0.17F, -0.07F, 0.35F, 0.2F, 1.0F, var2.blend);
      } else {
         offsetBone(var0.body, -0.58F + var2.primary * 0.035F, 0.0F, var2.secondary * 0.02F, 0.0F, -0.4F, 0.4F, var2.blend);
         offsetBone(var0.head, 0.48F + var2.breath * 0.025F, var2.secondary * 0.05F, 0.0F, 0.0F, 0.35F, -0.2F, var2.blend);
         offsetBone(var0.rightArm, 0.72F, -0.18F, 0.58F, -0.4F, 0.5F, 0.8F, var2.blend);
         offsetBone(var0.leftArm, 0.72F, 0.18F, -0.58F, 0.4F, 0.5F, 0.8F, var2.blend);
         offsetBone(var0.rightLeg, 1.02F + var2.primary * 0.04F, -0.22F, 0.12F, -0.55F, -0.4F, 1.8F, var2.blend);
         offsetBone(var0.leftLeg, 1.02F - var2.primary * 0.04F, 0.22F, -0.12F, 0.55F, -0.4F, 1.8F, var2.blend);
      }
   }

   private static void animateChair(PlayerModel var0, boolean var1, PartyPoseAnimator.PoseWave var2) {
      if (var1) {
         offsetBone(var0.body, -0.05F + var2.primary * 0.055F, var2.secondary * 0.04F, var2.primary * 0.02F, 0.0F, 0.85F, 0.25F, var2.blend);
         offsetBone(var0.head, 0.03F - var2.primary * 0.025F, -var2.secondary * 0.09F, -var2.secondary * 0.02F, 0.0F, -0.15F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.14F, -0.4F, 0.24F, -0.7F, 0.25F, -0.5F, var2.blend);
         offsetBone(var0.leftArm, -1.14F, 0.4F, -0.24F, 0.7F, 0.25F, -0.5F, var2.blend);
         offsetBone(var0.rightLeg, -1.12F - var2.primary * 0.04F, -0.44F, 0.14F, -1.0F, -0.3F, 2.25F, var2.blend);
         offsetBone(var0.leftLeg, -1.12F - var2.primary * 0.04F, 0.44F, -0.14F, 1.0F, -0.3F, 2.25F, var2.blend);
      } else {
         offsetBone(var0.body, -0.12F + var2.primary * 0.025F, -var2.secondary * 0.025F, -var2.primary * 0.012F, 0.0F, 0.6F, -0.1F, var2.blend);
         offsetBone(var0.head, 0.08F + var2.breath * 0.02F, var2.secondary * 0.07F, 0.0F, 0.0F, -0.1F, 0.0F, var2.blend);
         offsetBone(var0.rightArm, -1.0F, -0.34F, 0.3F, -0.6F, 0.3F, -0.35F, var2.blend);
         offsetBone(var0.leftArm, -1.0F, 0.34F, -0.3F, 0.6F, 0.3F, -0.35F, var2.blend);
         offsetBone(var0.rightLeg, -1.38F, -0.12F, 0.05F, -0.35F, -0.2F, 2.55F, var2.blend);
         offsetBone(var0.leftLeg, -1.38F, 0.12F, -0.05F, 0.35F, -0.2F, 2.55F, var2.blend);
      }
   }

   private record PoseWave(float blend, float primary, float secondary, float breath) {
   }
}
