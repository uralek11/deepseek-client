package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class NeuroModel {
   private static final String OUT_W = "out.w";
   private static final String FREEZECUT = "freezeCut";
   private static final String UNITS = "units";
   private static final String FEATURES = "features";
   private final int hiddenSize;
   private static final String HIDDEN = "hidden";
   private static final String LIMITS = "limits";
   private static final String MISSING_MODEL_MATRIX = "отсутствует матрица модели";
   private static final String INVALID_NEURO_INPUT_SIZE = "Неверный размер входа нейро-модели";
   private static final String MODEL_FILE_TOO_LARGE = "Файл модели слишком большой";
   private final float[] errorCurve;
   private static final String INVALID_ROTATION_LIMITS = "некорректные ограничения ротации";
   public static final int REQUIRED_FEATURE_COUNT = 17;
   private static final String GRU_WI = "gru.wi";
   private static final String ERROR = "error";
   private static final String MODEL_MUST_USE_DEGREES = "модель должна работать в градусах";
   private final float yawLimit;
   private static final String MODEL_NO_GRU_LAYERS = "в модели нет GRU-слоёв";
   private static final String NO_ROTATION_LIMITS = "нет ограничений ротации";
   private final float[] outBias;
   private final int mixCount;
   private static final String INVALID_GRU_BIAS_SIZE = "неверный размер GRU bias";
   private static final String GRU_WH = "gru.wh";
   private static final String INVALID_MODEL_ARCHITECTURE = "некорректная архитектура модели";
   private static final String MODEL_NEEDS_17_FEATURES = "модель должна содержать 17 признаков";
   private final float[][] floatValue;
   private final int freezeCutTicks;
   private final float[][] outWeights;
   private static final String INVALID_OUT_B_SIZE = "неверный размер out.b";
   private static final String MISSING_MODEL_VECTOR = "отсутствует вектор модели";
   private static final String MODEL_HAS_NAN = "модель содержит NaN/Infinity";
   private final float pitchLimit;
   private final float[] recurrentBias;
   private final float[] inputBias;
   private final float[][] floatValue2;

   public static NeuroModel loadFromStream(InputStream var0) throws IOException {
      byte[] var1 = var0.readNBytes(16777217);
      if (var1.length > 16777216) {
         throw new IOException(MODEL_FILE_TOO_LARGE);
      } else {
         return loadFromStream(new String(var1, StandardCharsets.UTF_8));
      }
   }

   private static NeuroModel loadFromStream(String var0) throws IOException {
      try {
         return new NeuroModel(JsonParser.parseString(var0).getAsJsonObject());
      } catch (IOException var1_2) {
         throw var1_2;
      } catch (Exception var1) {
         throw new IOException("Модель JSON повреждена: " + var1.getMessage(), var1);
      }
   }

   private static void loadFromStream(boolean var0, String var1) throws IOException {
      if (!var0) {
         throw new IOException(var1);
      }
   }

   private static float[] parseVector(JsonArray var0) throws IOException {
      loadFromStream(var0 != null, MISSING_MODEL_VECTOR);
      float[] var1 = new float[var0.size()];

      for (int var2 = 0; var2 < var0.size(); var2++) {
         var1[var2] = requireFinite(var0.get(var2).getAsFloat());
      }

      return var1;
   }

   public float sampleErrorCurve(float var1) {
      if (this.errorCurve.length == 0) {
         return 0.0F;
      }

      float var2 = Math.clamp(var1, 0.0F, 1.0F) * (this.errorCurve.length - 1);
      int var3 = (int)var2;
      return var3 >= this.errorCurve.length - 1
         ? this.errorCurve[this.errorCurve.length - 1]
         : this.errorCurve[var3] + (this.errorCurve[var3 + 1] - this.errorCurve[var3]) * (var2 - var3);
   }

   private NeuroModel(JsonObject var1) throws IOException {
      loadFromStream(var1.has(FEATURES) && var1.get(FEATURES).getAsInt() == 17, MODEL_NEEDS_17_FEATURES);
      loadFromStream(var1.has(UNITS) && "deg".equals(var1.get(UNITS).getAsString()), MODEL_MUST_USE_DEGREES);
      this.hiddenSize = var1.get(HIDDEN).getAsInt();
      this.mixCount = var1.get("mix").getAsInt();
      this.freezeCutTicks = var1.has(FREEZECUT) ? var1.get(FREEZECUT).getAsInt() : 40;
      loadFromStream(
         this.hiddenSize > 0 && this.hiddenSize <= 512 && this.mixCount > 0 && this.mixCount <= 16 && this.freezeCutTicks > 0, INVALID_MODEL_ARCHITECTURE
      );
      JsonArray var2 = var1.getAsJsonArray(LIMITS);
      loadFromStream(var2 != null && var2.size() == 2, NO_ROTATION_LIMITS);
      this.yawLimit = requireFinite(var2.get(0).getAsFloat());
      this.pitchLimit = requireFinite(var2.get(1).getAsFloat());
      loadFromStream(this.yawLimit > 0.0F && this.pitchLimit > 0.0F, INVALID_ROTATION_LIMITS);
      this.errorCurve = var1.has(ERROR) ? parseVector(var1.getAsJsonArray(ERROR)) : new float[0];
      JsonObject var3 = var1.getAsJsonObject("gru");
      JsonObject var4 = var1.getAsJsonObject("out");
      loadFromStream(var3 != null && var4 != null, MODEL_NO_GRU_LAYERS);
      this.floatValue = loadFromStream(var3.getAsJsonArray("wi"));
      this.floatValue2 = loadFromStream(var3.getAsJsonArray("wh"));
      this.inputBias = parseVector(var3.getAsJsonArray("bi"));
      this.recurrentBias = parseVector(var3.getAsJsonArray("bh"));
      this.outWeights = loadFromStream(var4.getAsJsonArray("w"));
      this.outBias = parseVector(var4.getAsJsonArray("b"));
      int var5 = this.hiddenSize * 3;
      int var6 = 1 + this.mixCount * 6;
      loadFromStream(this.floatValue, var5, 17, GRU_WI);
      loadFromStream(this.floatValue2, var5, this.hiddenSize, GRU_WH);
      loadFromStream(this.inputBias.length == var5 && this.recurrentBias.length == var5, INVALID_GRU_BIAS_SIZE);
      loadFromStream(this.outWeights, var6, this.hiddenSize, OUT_W);
      loadFromStream(this.outBias.length == var6, INVALID_OUT_B_SIZE);
   }

   public static float applySigmoid(float var0) {
      return sigmoid(var0);
   }

   public static NeuroModel loadFromStream(Path var0) throws IOException {
      if (!Files.isRegularFile(var0)) {
         throw new IOException("Модель не найдена: " + var0.getFileName());
      } else if (Files.size(var0) > 16777216L) {
         throw new IOException(MODEL_FILE_TOO_LARGE);
      } else {
         return loadFromStream(Files.readString(var0));
      }
   }

   public int loadFromStream(float[] var1, float var2) {
      float var3 = var1[1];

      for (int var4_2 = 1; var4_2 < this.mixCount; var4_2++) {
         var3 = Math.max(var3, var1[1 + 6 * var4_2]);
      }

      float var4 = 0.0F;

      for (int var5_2 = 0; var5_2 < this.mixCount; var5_2++) {
         var4 += (float)Math.exp(var1[1 + 6 * var5_2] - var3);
      }

      float var5 = var2 * var4;

      for (int var6 = 0; var6 < this.mixCount; var6++) {
         var5 -= (float)Math.exp(var1[1 + 6 * var6] - var3);
         if (var5 <= 0.0F) {
            return var6;
         }
      }

      return this.mixCount - 1;
   }

   private static void loadFromStream(float[][] var0, int var1, int var2, String var3) throws IOException {
      loadFromStream(var0.length == var1, "неверный размер " + var3);

      for (float[] var7 : var0) {
         loadFromStream(var7.length == var2, "неверный размер " + var3);
      }
   }

   private static float[][] loadFromStream(JsonArray var0) throws IOException {
      loadFromStream(var0 != null, MISSING_MODEL_MATRIX);
      float[][] var1 = new float[var0.size()][];

      for (int var2 = 0; var2 < var0.size(); var2++) {
         var1[var2] = parseVector(var0.get(var2).getAsJsonArray());
      }

      return var1;
   }

   public float[] loadFromStream(float[] var1, float[] var2) {
      if (var1.length == 17 && var2.length == this.hiddenSize) {
         float[] var3 = new float[this.hiddenSize * 3];
         float[] var4 = new float[this.hiddenSize * 3];

         for (int var5_2 = 0; var5_2 < var3.length; var5_2++) {
            float var6 = this.inputBias[var5_2];

            for (int var7_2 = 0; var7_2 < 17; var7_2++) {
               var6 += this.floatValue[var5_2][var7_2] * var1[var7_2];
            }

            var3[var5_2] = var6;
            var6 = this.recurrentBias[var5_2];

            for (int var7_2 = 0; var7_2 < this.hiddenSize; var7_2++) {
               var6 += this.floatValue2[var5_2][var7_2] * var2[var7_2];
            }

            var4[var5_2] = var6;
         }

         for (int var5_2 = 0; var5_2 < this.hiddenSize; var5_2++) {
            float var6 = sigmoid(var3[var5_2] + var4[var5_2]);
            float var7 = sigmoid(var3[this.hiddenSize + var5_2] + var4[this.hiddenSize + var5_2]);
            float var8_2 = (float)Math.tanh(var3[this.hiddenSize * 2 + var5_2] + var6 * var4[this.hiddenSize * 2 + var5_2]);
            var2[var5_2] = (1.0F - var7) * var8_2 + var7 * var2[var5_2];
         }

         float[] var5 = new float[this.outWeights.length];

         for (int var6_2 = 0; var6_2 < var5.length; var6_2++) {
            float var7 = this.outBias[var6_2];

            for (int var8 = 0; var8 < this.hiddenSize; var8++) {
               var7 += this.outWeights[var6_2][var8] * var2[var8];
            }

            var5[var6_2] = var7;
         }

         return var5;
      } else {
         throw new IllegalArgumentException(INVALID_NEURO_INPUT_SIZE);
      }
   }

   public float loadFromStream(float var1, float var2, boolean var3, float var4, float var5) {
      float var6 = (float)Math.exp(Math.clamp(var2, -4.0F, 1.5F));
      float var7 = Math.clamp(var1 + var5 * var6 * var4, -8.0F, 8.0F);
      float var8 = var3 ? this.yawLimit : this.pitchLimit;
      return Math.clamp((float)Math.sinh(var7), -var8, var8);
   }

   private static float sigmoid(float var0) {
      return 1.0F / (1.0F + (float)Math.exp(-var0));
   }

   private static float requireFinite(float var0) throws IOException {
      if (!Float.isFinite(var0)) {
         throw new IOException(MODEL_HAS_NAN);
      } else {
         return var0;
      }
   }

   public static float squashOutput(float var0) {
      return (float)Math.tanh(var0) * 0.95F;
   }

   public int getFreezeCutTicks() {
      return this.freezeCutTicks;
   }

   public float[] loadFromStream() {
      return new float[this.hiddenSize];
   }
}
