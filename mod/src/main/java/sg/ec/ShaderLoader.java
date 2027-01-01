package sg.ec;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.lwjgl.opengl.GL20;

public class ShaderLoader {
   static final String ASSETS_DEEPSEEK_SHADERS = "/assets/deepseek/shaders/";
   private static final Map<String, Integer> shaderIds = new LinkedHashMap<>();

   static int loadProgram(String var0) {
      String var1 = "/assets/deepseek/shaders/" + var0 + "/";
      String var2 = readResourceText(var1 + var0 + ".vsh");
      String var3 = readResourceText(var1 + var0 + ".fsh");
      int var4 = linkProgram(35633, var2, var0 + ".vsh");
      int var5 = linkProgram(35632, var3, var0 + ".fsh");
      int var6 = linkProgram(var4, var5, var0);
      shaderIds.put(var0, var6);
      return var6;
   }

   public static void deleteAllPrograms() {
      shaderIds.values().forEach(GL20::glDeleteProgram);
      shaderIds.clear();
   }

   public static int linkProgram(int var0, int var1, String var2) {
      int var3 = GL20.glCreateProgram();
      GL20.glAttachShader(var3, var0);
      GL20.glAttachShader(var3, var1);
      GL20.glLinkProgram(var3);
      GL20.glDeleteShader(var0);
      GL20.glDeleteShader(var1);
      if (GL20.glGetProgrami(var3, 35714) == 0) {
         String var4 = GL20.glGetProgramInfoLog(var3);
         GL20.glDeleteProgram(var3);
         throw new RuntimeException("Shader link error [" + var2 + "]: " + var4);
      } else {
         return var3;
      }
   }

   public static int linkProgram(int var0, String var1, String var2) {
      int var3 = GL20.glCreateShader(var0);
      GL20.glShaderSource(var3, var1);
      GL20.glCompileShader(var3);
      if (GL20.glGetShaderi(var3, 35713) == 0) {
         String var4 = GL20.glGetShaderInfoLog(var3);
         GL20.glDeleteShader(var3);
         throw new RuntimeException("Shader compile error [" + var2 + "]: " + var4);
      } else {
         return var3;
      }
   }

   public static String readResourceText(String var0) {
      try (InputStream var1 = ShaderLoader.class.getResourceAsStream(var0)) {
         if (var1 == null) {
            throw new RuntimeException("Shader resource not found: " + var0);
         } else {
            return new String(var1.readAllBytes(), StandardCharsets.UTF_8);
         }
      } catch (IOException var1_2) {
         throw new RuntimeException("Failed to read shader resource: " + var0, var1_2);
      }
   }
}
