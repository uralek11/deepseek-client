package sg.ec;

import java.util.ArrayList;
import java.util.List;

public final class ModelData {
   public final List<ModelData.ModelBone> bones = new ArrayList<>();

   public static final class ModelBone {
      public final String name;
      public float pivotY;
      public final List<ModelData.ModelBone> children = new ArrayList<>();
      public final List<ModelData.ModelCube> cubes = new ArrayList<>();
      public float scaleY;
      public float poseY;
      public float rotationY;
      public float poseZ;
      public float pivotZ;
      public float scaleX = 1.0F;
      public float pivotX;
      public float poseX;
      public float scaleZ;
      public float rotationX;
      public float rotationZ;

      public ModelBone(String var1) {
         this.scaleY = 1.0F;
         this.scaleZ = 1.0F;
         this.name = var1;
      }
   }

   public static final class ModelCube {
      public float rotationZ;
      public float pivotZ;
      public float pivotX;
      public float rotationX;
      public final ModelData.ModelQuad[] quads = new ModelData.ModelQuad[6];
      public float sizeZ;
      public float rotationY;
      public float pivotY;
      public float sizeY;
      public float sizeX;
   }

   public record ModelQuad(ModelData.ModelVertex[] vertices, float normalX, float normalY, float normalZ) {
   }

   public record ModelVertex(float x, float y, float z, float u, float v) {
   }
}
