package sg.ec;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ProjectileHelper {
   private static final String TEXTURES_ITEM_SNOWBALL_PNG = "textures/item/snowball.png";
   private static final String TEXTURES_ITEM_POTION_PNG = "textures/item/potion.png";
   private static final String TEXTURES_ITEM_LINGERING_POTION_PNG = "textures/item/lingering_potion.png";
   private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);
   private static final String TEXTURES_ITEM_ARROW_PNG = "textures/item/arrow.png";
   private static final String TEXTURES_ITEM_TRIDENT_PNG = "textures/item/trident.png";
   private static final float DEG_TO_RAD_ROLL = (float) (Math.PI / 180.0);
   private static final float DEG_TO_RAD_YAW = (float) (Math.PI / 180.0);
   private static final String TEXTURES_ITEM_SPLASH_POTION_PNG = "textures/item/splash_potion.png";

   public static ProjectileHelper.ProjectilePath computeTrajectoryForEntity(Level var0, Player var1, Entity var2) {
      if (var2 instanceof ThrownEnderpearl) {
         return computeTrajectoryForEntity(var0, var1, var2.position(), var2.getDeltaMovement(), Items.ENDER_PEARL);
      } else if (var2 instanceof ThrownTrident) {
         return computeTrajectoryForEntity(var0, var1, var2.position(), var2.getDeltaMovement(), Items.TRIDENT);
      } else if (var2 instanceof AbstractArrow) {
         return computeTrajectoryForEntity(var0, var1, var2.position(), var2.getDeltaMovement(), Items.ARROW);
      } else if (var2 instanceof ItemEntity var3) {
         Item var4 = var3.getItem().isEmpty() ? Items.ARROW : var3.getItem().getItem();
         return computeTrajectoryForEntity(var0, var1, var2.position(), var2.getDeltaMovement(), var4);
      } else {
         return computeTrajectoryForEntity(var0, var1, var2.position(), var2.getDeltaMovement(), Items.ARROW);
      }
   }

   public static Identifier computeTrajectoryForEntity(Item var0) {
      if (var0 == Items.SPLASH_POTION) {
         return Identifier.withDefaultNamespace(TEXTURES_ITEM_SPLASH_POTION_PNG);
      }

      if (var0 == Items.LINGERING_POTION) {
         return Identifier.withDefaultNamespace(TEXTURES_ITEM_LINGERING_POTION_PNG);
      }

      if (var0 instanceof PotionItem) {
         return Identifier.withDefaultNamespace(TEXTURES_ITEM_POTION_PNG);
      }

      if (var0 == Items.ARROW) {
         return Identifier.withDefaultNamespace(TEXTURES_ITEM_ARROW_PNG);
      }

      if (var0 == Items.TRIDENT) {
         return Identifier.withDefaultNamespace(TEXTURES_ITEM_TRIDENT_PNG);
      }

      if (var0 == Items.SNOWBALL) {
         return Identifier.withDefaultNamespace(TEXTURES_ITEM_SNOWBALL_PNG);
      }

      if (var0 != null && var0 != Items.AIR) {
         Identifier var1 = BuiltInRegistries.ITEM.getKey(var0);
         if (var1 != null) {
            Identifier var2 = Identifier.fromNamespaceAndPath(var1.getNamespace(), "textures/item/" + var1.getPath() + ".png");
            if (Minecraft.getInstance().getResourceManager().getResource(var2).isPresent()) {
               return var2;
            }
         }
      }

      return Identifier.withDefaultNamespace(TEXTURES_ITEM_ARROW_PNG);
   }

   private static ProjectileHelper.ProjectileHit computeTrajectoryForEntity(Level var0, Player var1, Vec3 var2, Vec3 var3) {
      BlockHitResult var4 = var0.clipIncludingBorder(new ClipContext(var2, var3, Block.COLLIDER, Fluid.NONE, var1));
      Vec3 var5 = var3;
      if (var4.getType() != Type.MISS) {
         var5 = var4.getLocation();
      }

      AABB var6 = new AABB(var2, var5).inflate(1.0);
      EntityHitResult var7 = ProjectileUtil.getEntityHitResult(
         var0, var1, var2, var5, var6, var1x -> var1x.isPickable() && !var1x.isSpectator() && var1x != var1, 0.3F
      );
      if (var7 != null) {
         return new ProjectileHelper.ProjectileHit(var7.getLocation(), var7.getEntity(), null);
      } else if (var4.getType() != Type.MISS) {
         Direction var8 = var4.getDirection();
         Vec3 var9 = new Vec3(var8.getStepX(), var8.getStepY(), var8.getStepZ());
         return new ProjectileHelper.ProjectileHit(var4.getLocation(), null, var9);
      } else {
         return null;
      }
   }

   private static boolean computeTrajectoryForEntity(Level var0, Vec3 var1) {
      BlockPos var2 = BlockPos.containing(var1);
      return var0.getFluidState(var2).is(FluidTags.WATER);
   }

   public static Vec3 computeTrajectoryForEntity(Player var0, float var1, float var2, float var3) {
      float var4 = var2 * DEG_TO_RAD;
      float var5 = var1 * DEG_TO_RAD_YAW;
      float var6 = Mth.sin(var4);
      float var7 = Mth.cos(var4);
      float var8 = Mth.sin(var5);
      float var9 = Mth.cos(var5);
      Vec3 var10 = new Vec3(-var6 * var9, -var8, var7 * var9).normalize();
      Vec3 var11 = var0.getDeltaMovement();
      return var10.scale(var3).add(-var11.x, 0.0, -var11.z);
   }

   public static Vec3 computeTrajectoryForEntity(Player var0, float var1, float var2) {
      Vec3 var3 = var0.getViewVector(var1).normalize();
      Vec3 var4 = var0.getUpVector(var1);
      Vector3f var5 = new Vector3f((float)var4.x, (float)var4.y, (float)var4.z);
      if (var5.lengthSquared() < 1.0E-5F) {
         var5.set(0.0F, 1.0F, 0.0F);
      } else {
         var5.normalize();
      }

      Vector3f var6 = new Vector3f((float)var3.x, (float)var3.y, (float)var3.z);
      Quaternionf var7 = new Quaternionf().rotationAxis(var2 * DEG_TO_RAD_ROLL, var5);
      var7.transform(var6);
      Vec3 var8 = new Vec3(var6.x, var6.y, var6.z).normalize().scale(3.15F);
      Vec3 var9 = var0.getDeltaMovement();
      return var8.add(-var9.x, 0.0, -var9.z);
   }

   public static ProjectileHelper.ProjectilePath computeTrajectoryForEntity(Level var0, Player var1, Vec3 var2, Vec3 var3, Item var4) {
      ProjectileHelper.ProjectilePhysics var5 = ProjectileHelper.ProjectilePhysics.createProfile(var4);
      Vec3 var6 = var2;
      Vec3 var7 = var3;
      List<Vec3[]> var8 = new ObjectArrayList();
      int[] var9 = new int[var5.maxSteps];
      int var10 = 0;
      Vec3 var11 = null;
      Vec3 var12 = null;
      Entity var13 = null;
      float var14 = 0.0F;

      for (int var15 = 0; var15 < var5.maxSteps; var15++) {
         Vec3 var16 = var6;
         Vec3 var17 = var16.add(var7);
         ProjectileHelper.ProjectileHit var18 = computeTrajectoryForEntity(var0, var1, var16, var17);
         if (var18 != null) {
            var11 = var18.hitPosition;
            var13 = var18.hitEntity;
            var12 = var18.faceNormal;
            var14 = (var15 + 1) * 0.05F;
            var8.add(new Vec3[]{var16, var11});
            var9[var10++] = var15;
            break;
         }

         if (var17.y <= var0.getMinY()) {
            double var19 = var17.y - var16.y;
            double var21 = var19 == 0.0 ? 0.0 : (var0.getMinY() - var16.y) / var19;
            var21 = Mth.clamp(var21, 0.0, 1.0);
            var11 = var16.add(var17.subtract(var16).scale(var21));
            var12 = new Vec3(0.0, 1.0, 0.0);
            var14 = (var15 + 1) * 0.05F;
            var8.add(new Vec3[]{var16, var11});
            var9[var10++] = var15;
            break;
         }

         var8.add(new Vec3[]{var16, var17});
         var9[var10++] = var15;
         var6 = var17;
         boolean var19_2 = computeTrajectoryForEntity(var0, var6);
         float var20 = var19_2 ? var5.waterDrag : var5.airDrag;
         var7 = var7.scale(var20).add(0.0, -var5.gravity, 0.0);
         if (var7.lengthSqr() < 1.0E-7) {
            break;
         }
      }

      int[] var15_2 = new int[var10];
      System.arraycopy(var9, 0, var15_2, 0, var10);
      return new ProjectileHelper.ProjectilePath(var8, var15_2, var11, var12, var14, var13);
   }

   private static final class ProjectileHit {
      private final Entity hitEntity;
      private final Vec3 faceNormal;
      private final Vec3 hitPosition;

      private ProjectileHit(Vec3 var1, Entity var2, Vec3 var3) {
         this.hitPosition = var1;
         this.hitEntity = var2;
         this.faceNormal = var3;
      }
   }

   public static class ProjectilePath {
      public final Vec3 impactPosition;
      public final int[] segmentTicks;
      public final List<Vec3[]> segments;
      public final Entity hitEntity;
      public final Vec3 impactFaceNormal;
      public final float impactTime;

      public ProjectilePath(List<Vec3[]> var1, int[] var2, Vec3 var3, Vec3 var4, float var5, Entity var6) {
         this.segments = var1;
         this.segmentTicks = var2;
         this.impactPosition = var3;
         this.impactFaceNormal = var4;
         this.impactTime = var5;
         this.hitEntity = var6;
      }

      public boolean hasImpact() {
         return this.impactPosition != null;
      }
   }

   private static final class ProjectilePhysics {
      private final float airDrag;
      private final float waterDrag;
      private final float gravity;
      private final int maxSteps;

      private static ProjectileHelper.ProjectilePhysics createProfile(Item var0) {
         if (var0 == Items.TRIDENT) {
            return new ProjectileHelper.ProjectilePhysics(0.05F, 0.99F, 0.99F, 420);
         } else if (var0 == Items.ARROW) {
            return new ProjectileHelper.ProjectilePhysics(0.05F, 0.99F, 0.6F, 320);
         } else if (var0 == Items.SPLASH_POTION || var0 == Items.LINGERING_POTION || var0 instanceof PotionItem) {
            return new ProjectileHelper.ProjectilePhysics(0.05F, 0.99F, 0.8F, 280);
         } else if (var0 == Items.ENDER_PEARL || var0 == Items.SNOWBALL || var0 == Items.EGG) {
            return new ProjectileHelper.ProjectilePhysics(0.03F, 0.99F, 0.8F, 320);
         } else {
            return var0 == Items.EXPERIENCE_BOTTLE
               ? new ProjectileHelper.ProjectilePhysics(0.07F, 0.99F, 0.8F, 280)
               : new ProjectileHelper.ProjectilePhysics(0.04F, 0.98F, 0.99F, 260);
         }
      }

      private ProjectilePhysics(float var1, float var2, float var3, int var4) {
         this.gravity = var1;
         this.airDrag = var2;
         this.waterDrag = var3;
         this.maxSteps = var4;
      }
   }
}
