package sg.ec;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.BindGroupLayout.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.platform.BlendOp;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.ShaderSource;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

public final class ShaderPipelineManager {
   private static final Pattern uniformPattern = Pattern.compile(ShaderPipelineManager.M_S_UNIFORM_S_SAMPLER_A_ZA_Z0_9_S_A_ZA_Z0_9_S_S);
   private static final String SAMPLER0 = "Sampler0";
   private static final Pattern samplerPattern = Pattern.compile(ShaderPipelineManager.M_S_UNIFORM_S_SAMPLER_A_ZA_Z0_9_S_A_ZA_Z0_9_S_S_2);
   private static final String M_S_UNIFORM_S_SAMPLER_A_ZA_Z0_9_S_A_ZA_Z0_9_S_S = "(?m)^\\s*uniform\\s+(?!sampler)([A-Za-z0-9_]+)\\s+([A-Za-z0-9_]+)(?:\\s*\\[\\s*(\\d+)\\s*])?\\s*;\\s*(?://.*)?$";
   private static final Map<String, ShaderPipelineManager.ParsedShaderProgram> parsedPrograms = new HashMap<>();
   private static final String DEEPSEEKPARAMS = "DeepSeekParams";
   private static final Map<ShaderPipelineManager.PipelineConfig, RenderPipeline> pipelineCache = new HashMap<>();
   private static final Set<ShaderPipelineManager.PipelineConfig> failedPipelines = new LinkedHashSet<>();
   private static final String DEEPSEEK = "deepseek";
   private static final String GOOD_RAIN = "good_rain";
   private static final String M_S_UNIFORM_S_SAMPLER_A_ZA_Z0_9_S_A_ZA_Z0_9_S_S_2 = "(?m)^\\s*uniform\\s+sampler[A-Za-z0-9_]*\\s+([A-Za-z0-9_]+)\\s*;\\s*(?://.*)?$";

   private static RenderPipeline buildPipeline(ShaderPipelineManager.ParsedShaderProgram var0, ShaderPipelineManager.PipelineConfig var1) {
      Builder var2 = BindGroupLayout.builder().withUniform(DEEPSEEKPARAMS, UniformType.UNIFORM_BUFFER);

      for (String var4 : var0.samplers) {
         var2.withSampler(var4);
      }

      com.mojang.blaze3d.pipeline.RenderPipeline.Builder var3 = RenderPipeline.builder(new Snippet[0])
         .withLocation(Identifier.fromNamespaceAndPath(DEEPSEEK, "pipeline/vulkan/" + var1.shader + "/" + Integer.toUnsignedString(var1.hashCode(), 36)))
         .withVertexShader(var0.shaderId)
         .withFragmentShader(var0.shaderId)
         .withBindGroupLayout(var2.build())
         .withColorTargetState(buildPipeline(var1.blend, var1.colorFormat))
         .withCull(var1.cull)
         .withVertexBinding(0, var1.format)
         .withPrimitiveTopology(var1.topology);
      if (!var1.depthTest && !var1.depthWrite) {
         var3.withDepthStencilState(Optional.empty());
      } else {
         var3.withDepthStencilState(new DepthStencilState(var1.depthTest ? CompareOp.GREATER_THAN_OR_EQUAL : CompareOp.ALWAYS_PASS, var1.depthWrite));
      }

      return var3.build();
   }

   private static ColorTargetState buildPipeline(ShaderPipelineManager.BlendMode var0, GpuFormat var1) {
      Optional<BlendFunction> var2 = switch (var0) {
         case ALPHA -> Optional.of(BlendFunction.TRANSLUCENT);
         case ADDITIVE -> Optional.of(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendOp.ADD, BlendFactor.ZERO, BlendFactor.ONE, BlendOp.ADD));
         case PREMULTIPLIED -> Optional.of(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA);
         case VIGNETTE -> Optional.of(new BlendFunction(BlendFactor.ZERO, BlendFactor.ONE_MINUS_SRC_COLOR));
         case NONE -> Optional.empty();
      };
      return new ColorTargetState(var2, var1, 15);
   }

   private ShaderPipelineManager() {
   }

   public static boolean buildPipeline(
      ShaderUniforms var0,
      GpuBuffer var1,
      int var2,
      VertexFormat var3,
      PrimitiveTopology var4,
      ShaderPipelineManager.BlendMode var5,
      boolean var6,
      boolean var7,
      boolean var8,
      boolean var9
   ) {
      if (TextureManager.isVulkan() && var1 != null && var2 > 0) {
         RenderTarget var10 = TextureManager.getRenderTarget();
         if (var10 != null && var10.getColorTextureView() != null && var10.getColorTexture() != null) {
            TextureManager.ViewportRect var11 = TextureManager.getScissorRect();
            if (var11 == null || var11.width() > 0 && var11.height() > 0) {
               ShaderPipelineManager.ParsedShaderProgram var12 = parsedPrograms.computeIfAbsent(
                  var0.getShaderName(), ShaderPipelineManager.ParsedShaderProgram::parse
               );
               ShaderPipelineManager.PipelineConfig var13 = new ShaderPipelineManager.PipelineConfig(
                  var0.getShaderName(), var3, var4, var10.getColorTexture().getFormat(), var5, var6, var7, var8
               );
               if (failedPipelines.contains(var13)) {
                  return false;
               }

               RenderPipeline var14 = pipelineCache.computeIfAbsent(var13, var2x -> buildPipeline(var12, var13));
               CompiledRenderPipeline var15 = RenderSystem.getDevice().precompilePipeline(var14, var12.shaderSource);
               if (!var15.isValid()) {
                  if (failedPipelines.add(var13)) {
                     System.err.println("[DeepSeek/Render] Vulkan pipeline failed: " + var14.getLocation());
                  }

                  return false;
               } else {
                  int var16 = var12.samplers.isEmpty() ? 0 : TextureManager.getFallbackWhiteId();
                  MemoryStack var17 = MemoryStack.stackPush();

                  try {
                     GpuBuffer var18 = RenderSystem.getDevice()
                        .createBuffer(() -> "DeepSeek uniforms / " + var0.getShaderName(), 128, var12.encodeUniformBuffer(var17, var0.getRecordedUniforms()));

                     try {
                        GpuTextureView var19 = var6 ? var10.getDepthTextureView() : null;
                        RenderPass var20 = RenderSystem.getDevice()
                           .createCommandEncoder()
                           .createRenderPass(
                              () -> "DeepSeek Vulkan / " + var0.getShaderName(), var10.getColorTextureView(), Optional.empty(), var19, OptionalDouble.empty()
                           );

                        try {
                           var20.setPipeline(var14);
                           var20.setUniform(DEEPSEEKPARAMS, var18);
                           FilterMode var21 = var9 ? FilterMode.NEAREST : FilterMode.LINEAR;

                           for (String var23 : var12.samplers) {
                              int var24 = var0.getTextureId(var23);
                              GpuTextureView var25 = TextureManager.setRenderTarget(var24);
                              if (var25 == null) {
                                 var25 = TextureManager.setRenderTarget(var16);
                              }

                              GpuSampler var26 = GOOD_RAIN.equals(var0.getShaderName()) && SAMPLER0.equals(var23)
                                 ? RenderSystem.getSamplerCache().getSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.REPEAT, var21, var21, false)
                                 : RenderSystem.getSamplerCache().getClampToEdge(var21);
                              var20.bindTexture(var23, var25, var26);
                           }

                           if (var11 != null) {
                              var20.enableScissor(var11.x(), var11.y(), var11.width(), var11.height());
                           }

                           var20.setVertexBuffer(0, var1.slice());
                           var20.draw(var2, 1, 0, 0);
                        } catch (Throwable var35) {
                           if (var20 != null) {
                              try {
                                 var20.close();
                              } catch (Throwable var34) {
                                 var35.addSuppressed(var34);
                              }
                           }

                           throw var35;
                        }

                        if (var20 != null) {
                           var20.close();
                        }
                     } finally {
                        var18.close();
                     }
                  } catch (Throwable var37) {
                     if (var17 != null) {
                        try {
                           var17.close();
                        } catch (Throwable var33) {
                           var37.addSuppressed(var33);
                        }
                     }

                     throw var37;
                  }

                  if (var17 != null) {
                     var17.close();
                  }

                  return true;
               }
            } else {
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public enum BlendMode {
      ALPHA,
      ADDITIVE,
      PREMULTIPLIED,
      VIGNETTE,
      NONE;
   }

   private static final class ParsedShaderProgram {
      final Identifier shaderId;
      final int uniformBufferSize;
      final List<String> samplers;
      final List<ShaderPipelineManager.UniformField> uniformFields;
      final ShaderSource shaderSource;

      private static void collectSamplers(String var0, Set<String> var1) {
         Matcher var2 = ShaderPipelineManager.samplerPattern.matcher(var0);

         while (var2.find()) {
            var1.add(var2.group(1));
         }
      }

      private static int computeBufferSize(List<ShaderPipelineManager.UniformField> var0) {
         Std140SizeCalculator var1 = new Std140SizeCalculator();

         for (ShaderPipelineManager.UniformField var3 : var0) {
            if (var3.arrayLength > 0) {
               for (int var4 = 0; var4 < var3.arrayLength; var4++) {
                  var1.align(16);
                  addTypeSize(var1, var3.type);
               }
            } else {
               addTypeSize(var1, var3.type);
            }
         }

         return var1.get() + 15 & -16;
      }

      private static float[] asFloatArray(Object var0, int var1) {
         return var0 instanceof float[] var2 && var2.length >= var1 ? var2 : new float[var1];
      }

      private static void addTypeSize(Std140SizeCalculator var0, String var1) {
         switch (var1.toLowerCase(Locale.ROOT)) {
            case "float":
               var0.putFloat();
               break;
            case "int":
            case "bool":
               var0.putInt();
               break;
            case "vec2":
               var0.putVec2();
               break;
            case "vec3":
               var0.putVec3();
               break;
            case "vec4":
               var0.putVec4();
               break;
            case "mat4":
               var0.putMat4f();
               break;
            default:
               throw new IllegalArgumentException("Unsupported uniform type: " + var1);
         }
      }

      private ParsedShaderProgram(String var1, List<ShaderPipelineManager.UniformField> var2, List<String> var3, String var4, String var5) {
         this.shaderId = Identifier.fromNamespaceAndPath("deepseek", "runtime/" + var1);
         this.uniformFields = var2;
         this.samplers = var3;
         this.uniformBufferSize = computeBufferSize(var2);
         this.shaderSource = (var3x, var4x) -> {
            if (!this.shaderId.equals(var3x)) {
               return null;
            } else {
               return var4x == ShaderType.VERTEX ? var4 : var5;
            }
         };
      }

      static ShaderPipelineManager.ParsedShaderProgram parse(String var0) {
         String var1 = "/assets/deepseek/shaders/" + var0 + "/" + var0;
         String var2 = ShaderLoader.readResourceText(var1 + ".vsh");
         String var3 = ShaderLoader.readResourceText(var1 + ".fsh");
         LinkedHashMap<String, ShaderPipelineManager.UniformField> var4 = new LinkedHashMap<>();
         collectUniforms(var2, var4);
         collectUniforms(var3, var4);
         LinkedHashSet<String> var5 = new LinkedHashSet<>();
         collectSamplers(var2, var5);
         collectSamplers(var3, var5);
         String var6 = buildUniformBlock(var4.values());
         String var7 = injectUniformBlock(var2, var6);
         String var8 = injectUniformBlock(var3, var6);
         return new ShaderPipelineManager.ParsedShaderProgram(var0, List.copyOf(var4.values()), List.copyOf(var5), var7, var8);
      }

      private static void writeUniform(Std140Builder var0, String var1, Object var2) {
         switch (var1.toLowerCase(Locale.ROOT)) {
            case "float":
               var0.putFloat(var2 instanceof Number var5_3 ? var5_3.floatValue() : 0.0F);
               break;
            case "int":
            case "bool":
               var0.putInt(var2 instanceof Number var5_3 ? var5_3.intValue() : 0);
               break;
            case "vec2": {
               float[] var5 = asFloatArray(var2, 2);
               var0.putVec2(var5[0], var5[1]);
               break;
            }
            case "vec3": {
               float[] var5 = asFloatArray(var2, 3);
               var0.putVec3(var5[0], var5[1], var5[2]);
               break;
            }
            case "vec4": {
               float[] var5 = asFloatArray(var2, 4);
               var0.putVec4(var5[0], var5[1], var5[2], var5[3]);
               break;
            }
            case "mat4":
               var0.putMat4f(var2 instanceof Matrix4f var5_2 ? var5_2 : new Matrix4f());
               break;
            default:
               throw new IllegalArgumentException("Unsupported uniform type: " + var1);
         }
      }

      private static String buildUniformBlock(Iterable<ShaderPipelineManager.UniformField> var0) {
         StringBuilder var1 = new StringBuilder("\nlayout(std140) uniform DeepSeekParams {\n");
         int var2 = 0;

         for (ShaderPipelineManager.UniformField var4 : var0) {
            var1.append("    ").append(var4.type).append(' ').append(var4.name);
            if (var4.arrayLength > 0) {
               var1.append('[').append(var4.arrayLength).append(']');
            }

            var1.append(";\n");
            if (var4.arrayLength == 0 && "vec3".equalsIgnoreCase(var4.type)) {
               var1.append("    float deepseek_internal_padding_").append(var2++).append(";\n");
            }
         }

         return var1.append("};\n").toString();
      }

      private static void collectUniforms(String var0, LinkedHashMap<String, ShaderPipelineManager.UniformField> var1) {
         Matcher var2 = ShaderPipelineManager.uniformPattern.matcher(var0);

         while (var2.find()) {
            String var3 = var2.group(1);
            String var4 = var2.group(2);
            int var5 = var2.group(3) == null ? 0 : Integer.parseInt(var2.group(3));
            ShaderPipelineManager.UniformField var6 = var1.putIfAbsent(var4, new ShaderPipelineManager.UniformField(var3, var4, var5));
            if (var6 != null && (!var6.type.equals(var3) || var6.arrayLength != var5)) {
               throw new IllegalStateException("Conflicting uniform " + var4);
            }
         }
      }

      ByteBuffer encodeUniformBuffer(MemoryStack var1, Map<String, Object> var2) {
         Std140Builder var3 = Std140Builder.onStack(var1, this.uniformBufferSize);

         for (ShaderPipelineManager.UniformField var5 : this.uniformFields) {
            if (var5.arrayLength > 0) {
               for (int var6 = 0; var6 < var5.arrayLength; var6++) {
                  var3.align(16);
                  writeUniform(var3, var5.type, var2.get(var5.name + "[" + var6 + "]"));
               }
            } else {
               writeUniform(var3, var5.type, var2.get(var5.name));
            }
         }

         var3.align(16);
         return var3.get();
      }

      private static String injectUniformBlock(String var0, String var1) {
         String var2 = ShaderPipelineManager.uniformPattern.matcher(var0).replaceAll("");
         var2 = var2.replace("#version 330 core", "#version 330");
         int var3 = var2.indexOf(10);
         return var3 < 0 ? var2 + var1 : var2.substring(0, var3 + 1) + var1 + var2.substring(var3 + 1);
      }
   }

   private record PipelineConfig(
      String shader,
      VertexFormat format,
      PrimitiveTopology topology,
      GpuFormat colorFormat,
      ShaderPipelineManager.BlendMode blend,
      boolean depthTest,
      boolean depthWrite,
      boolean cull
   ) {
   }

   private record UniformField(String type, String name, int arrayLength) {
   }
}
