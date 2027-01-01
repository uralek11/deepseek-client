package sg.ec;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

public final class ShaderUniforms {
   private volatile int programId = 0;
   private final String shaderName;
   private final Map<String, Integer> uniformLocations;
   private final Map<String, Integer> uniformTypes = new HashMap<>();
   private final Map<String, Object> uniformValues = new LinkedHashMap<>();
   private static final String NESTED_UNIFORM_RECORDING = "Nested uniform recording";
   private IntArrayBuilder intArrayBuilder;
   private static final FloatBuffer MATRIX_BUFFER = MemoryUtil.memAllocFloat(16);

   public String getShaderName() {
      return this.shaderName;
   }

   public ShaderUniforms setTexture(String var1, int var2) {
      return this.setVec4(var1, 0, var2);
   }

   public ShaderUniforms setVec4(String var1, float var2, float var3, float var4, float var5) {
      if (this.intArrayBuilder != null) {
         this.intArrayBuilder.addString(var1);
         this.intArrayBuilder.addFloat(var2);
         this.intArrayBuilder.addFloat(var3);
         this.intArrayBuilder.addFloat(var4);
         this.intArrayBuilder.addFloat(var5);
         return this;
      } else if (TextureManager.isVulkan()) {
         this.uniformValues.put(var1, new float[]{var2, var3, var4, var5});
         return this;
      } else {
         GL20.glUniform4f(this.getUniformLocation(var1), var2, var3, var4, var5);
         return this;
      }
   }

   public void setVec4(IntArrayBuilder var1, Consumer<ShaderUniforms> var2) {
      if (this.intArrayBuilder != null) {
         throw new IllegalStateException(NESTED_UNIFORM_RECORDING);
      }

      this.intArrayBuilder = var1;

      try {
         var2.accept(this);
      } finally {
         this.intArrayBuilder = null;
      }
   }

   @Override
   public String toString() {
      return "deepseek:" + this.shaderName;
   }

   public ShaderUniforms setVec4(String var1, Matrix4f var2) {
      if (this.intArrayBuilder == null) {
         if (TextureManager.isVulkan()) {
            this.uniformValues.put(var1, new Matrix4f(var2));
            return this;
         } else {
            GL20.glUniformMatrix4fv(this.getUniformLocation(var1), false, var2.get(MATRIX_BUFFER.rewind()));
            MATRIX_BUFFER.clear();
            return this;
         }
      } else {
         this.intArrayBuilder.addString(var1);

         for (int var3 = 0; var3 < 4; var3++) {
            for (int var4 = 0; var4 < 4; var4++) {
               this.intArrayBuilder.addFloat(var2.get(var3, var4));
            }
         }

         return this;
      }
   }

   public ShaderUniforms setVec4() {
      if (TextureManager.isVulkan()) {
         this.uniformValues.clear();
         this.uniformLocations.clear();
         return this;
      } else {
         GlStateManager._glUseProgram(this.getProgramId());
         return this;
      }
   }

   public Map<String, Object> getRecordedUniforms() {
      return this.uniformValues;
   }

   public ShaderUniforms setColorVec4(String var1, int var2) {
      return this.setVec4(var1, (var2 >> 16 & 0xFF) * 0.003921569F, (var2 >> 8 & 0xFF) * 0.003921569F, (var2 & 0xFF) * 0.003921569F, 0.0F);
   }

   public ShaderUniforms setVec4(String var1, float var2, float var3) {
      if (this.intArrayBuilder != null) {
         this.intArrayBuilder.addString(var1);
         this.intArrayBuilder.addFloat(var2);
         this.intArrayBuilder.addFloat(var3);
         return this;
      } else if (TextureManager.isVulkan()) {
         this.uniformValues.put(var1, new float[]{var2, var3});
         return this;
      } else {
         GL20.glUniform2f(this.getUniformLocation(var1), var2, var3);
         return this;
      }
   }

   public ShaderUniforms setVec4(String var1, int var2, int var3) {
      if (this.intArrayBuilder != null) {
         this.intArrayBuilder.addString(var1);
         this.intArrayBuilder.addInt(var2);
         this.intArrayBuilder.addInt(var3);
         return this;
      }

      if (TextureManager.isVulkan()) {
         this.uniformLocations.put(var1, var3);
         return this;
      }

      this.setVec4(var1, var2);
      GlStateManager._activeTexture(33984 + var2);
      GL33.glBindSampler(var2, 0);
      GlStateManager._bindTexture(var3);
      if (var2 != 0) {
         GlStateManager._activeTexture(33984);
      }

      return this;
   }

   private int getUniformLocation(String var1) {
      Integer var2 = this.uniformTypes.get(var1);
      if (var2 != null) {
         return var2;
      }

      int var3 = GlStateManager._glGetUniformLocation(this.getProgramId(), var1);
      this.uniformTypes.put(var1, var3);
      return var3;
   }

   public int getTextureId(String var1) {
      return this.uniformLocations.getOrDefault(var1, 0);
   }

   public ShaderUniforms setVec4(String var1, float var2, float var3, float var4) {
      if (this.intArrayBuilder != null) {
         this.intArrayBuilder.addString(var1);
         this.intArrayBuilder.addFloat(var2);
         this.intArrayBuilder.addFloat(var3);
         this.intArrayBuilder.addFloat(var4);
         return this;
      } else if (TextureManager.isVulkan()) {
         this.uniformValues.put(var1, new float[]{var2, var3, var4});
         return this;
      } else {
         GL20.glUniform3f(this.getUniformLocation(var1), var2, var3, var4);
         return this;
      }
   }

   public ShaderUniforms(String var1) {
      this.uniformLocations = new LinkedHashMap<>();
      this.shaderName = var1;
   }

   public int getProgramId() {
      if (TextureManager.isVulkan()) {
         return 1;
      }

      if (this.programId != 0) {
         return this.programId;
      }

      this.programId = ShaderLoader.loadProgram(this.shaderName);
      return this.programId;
   }

   public ShaderUniforms setColorArgb(String var1, int var2) {
      return this.setVec4(
         var1, (var2 >> 16 & 0xFF) * 0.003921569F, (var2 >> 8 & 0xFF) * 0.003921569F, (var2 & 0xFF) * 0.003921569F, (var2 >>> 24 & 0xFF) * 0.003921569F
      );
   }

   public ShaderUniforms setVec4(String var1, int var2) {
      if (this.intArrayBuilder != null) {
         this.intArrayBuilder.addString(var1);
         this.intArrayBuilder.addInt(var2);
         return this;
      } else if (TextureManager.isVulkan()) {
         this.uniformValues.put(var1, var2);
         return this;
      } else {
         GlStateManager._glUniform1i(this.getUniformLocation(var1), var2);
         return this;
      }
   }

   public ShaderUniforms setVec4(String var1, float var2) {
      if (this.intArrayBuilder != null) {
         this.intArrayBuilder.addString(var1);
         this.intArrayBuilder.addFloat(var2);
         return this;
      } else if (TextureManager.isVulkan()) {
         this.uniformValues.put(var1, var2);
         return this;
      } else {
         GL20.glUniform1f(this.getUniformLocation(var1), var2);
         return this;
      }
   }

   public ShaderUniforms setColorVec3(String var1, int var2) {
      return this.setVec4(var1, (var2 >> 16 & 0xFF) * 0.003921569F, (var2 >> 8 & 0xFF) * 0.003921569F, (var2 & 0xFF) * 0.003921569F);
   }
}
