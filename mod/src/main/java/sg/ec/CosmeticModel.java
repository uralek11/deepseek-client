package sg.ec;

import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;

public final class CosmeticModel {
   private final Identifier texture;
   private final float yaw;
   private final float y;
   private final JsonObject modelJson;
   private final CosmeticSlot cosmeticSlot;
   private final float x;
   private final float z;
   private final int id;
   private final float scale;
   private final String name;
   private final float pitch;
   private final float roll;
   private final JsonObject animationJson;

   public String getName() {
      return this.name;
   }

   public JsonObject getModelJson() {
      return this.modelJson;
   }

   public float getPitch() {
      return this.pitch;
   }

   public float getRoll() {
      return this.roll;
   }

   public float getYaw() {
      return this.yaw;
   }

   public CosmeticSlot getSlot() {
      return this.cosmeticSlot;
   }

   public float getZ() {
      return this.z;
   }

   public float getScale() {
      return this.scale;
   }

   public Identifier getTexture() {
      return this.texture;
   }

   public CosmeticModel(
      int var1,
      String var2,
      JsonObject var3,
      Identifier var4,
      CosmeticSlot var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      JsonObject var13
   ) {
      this.id = var1;
      this.name = var2;
      this.modelJson = var3;
      this.texture = var4;
      this.cosmeticSlot = var5;
      this.scale = var6;
      this.x = var7;
      this.y = var8;
      this.z = var9;
      this.yaw = var10;
      this.pitch = var11;
      this.roll = var12;
      this.animationJson = var13;
   }

   public int getId() {
      return this.id;
   }

   public JsonObject getAnimationJson() {
      return this.animationJson;
   }

   public float getX() {
      return this.x;
   }

   public float getY() {
      return this.y;
   }
}
