package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class TimingPersonaManager {
   private static final String EARLYCDQ = "earlyCdQ";
   private String configuredPersona;
   private long reselectDelayMs;
   private static TimingPersonaManager timingPersonaManager;
   private boolean profileRolled;
   private static final String LABEL = "label";
   private float earlyChargeThreshold;
   private float fullChargeThreshold;
   private static final String CHARGETICKS = "chargeTicks";
   private float timingScale;
   private static final String FULLCHARGE = "fullCharge";
   private static final String DWELLQ = "dwellQ";
   private static final String PERSONAS = "personas";
   private boolean earlyAttack;
   private double dwellTicks;
   private static final String PEARLY = "pEarly";
   private double adaptiveBias;
   private final Stopwatch personaStopwatch;
   private TimingPersonaData currentPersona;
   private static final String ASSETS_DEEPSEEK_TIMING_PERSONAS_JSON = "/assets/deepseek/timing/personas.json";
   private final Stopwatch dwellStopwatch;
   private final List<TimingPersonaData> personas = new ArrayList<>();
   private final Random random = new Random();
   private boolean dwellStarted;

   public boolean shouldAttack(float var1, long var2, boolean var4, long var5) {
      if (this.currentPersona == null) {
         return var1 >= 0.85F;
      }

      if (this.personaStopwatch.hasElapsed(this.reselectDelayMs)) {
         this.selectPersona(this.configuredPersona);
      }

      if (!this.profileRolled) {
         this.rollPersonaProfile();
      }

      if (var1 < 0.85F) {
         return false;
      }

      if (var5 >= 600L) {
         return true;
      }

      if (this.earlyAttack) {
         return var1 >= this.earlyChargeThreshold;
      }

      if (var1 < this.fullChargeThreshold) {
         this.dwellStarted = false;
         return false;
      }

      if (var4) {
         return true;
      }

      if (!this.dwellStarted) {
         this.dwellStarted = true;
         this.dwellStopwatch.reset();
      }

      double var7 = this.dwellTicks * 16.666666666666668 + var2;
      if (var7 < 0.0) {
         var7 = 0.0;
      }

      return this.dwellStopwatch.getElapsed() >= var7;
   }

   private TimingPersonaData shouldAttack(String var1) {
      if (var1 == null) {
         return null;
      }

      for (TimingPersonaData var3 : this.personas) {
         if (var3.label.equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   private void selectPersona(String var1) {
      if (this.personas.isEmpty()) {
         this.currentPersona = null;
      } else {
         this.currentPersona = this.shouldAttack(var1);
         if (this.currentPersona == null) {
            this.currentPersona = this.personas.get(this.random.nextInt(this.personas.size()));
         }

         this.adaptiveBias = 0.0;
         this.reselectDelayMs = 420000L + (long)(this.random.nextDouble() * 300000.0);
         this.personaStopwatch.reset();
      }
   }

   public void reset() {
      this.profileRolled = false;
      this.dwellStarted = false;
      this.updateAdaptiveBias();
      this.rollPersonaProfile();
   }

   private void loadPersonas() {
      try {
         label84: {
            try (InputStream var1 = TimingPersonaManager.class.getResourceAsStream(ASSETS_DEEPSEEK_TIMING_PERSONAS_JSON)) {
               if (var1 != null) {
                  JsonObject var2 = JsonParser.parseReader(new InputStreamReader(var1, StandardCharsets.UTF_8)).getAsJsonObject();
                  if (var2.has(FULLCHARGE) && var2.get(FULLCHARGE).getAsFloat() > 0.0F) {
                     this.fullChargeThreshold = var2.get(FULLCHARGE).getAsFloat();
                  }

                  JsonArray var3 = var2.getAsJsonArray(PERSONAS);
                  if (var3 == null) {
                     return;
                  }

                  for (JsonElement var5 : var3) {
                     if (var5.isJsonObject()) {
                        JsonObject var6 = var5.getAsJsonObject();
                        this.personas
                           .add(
                              new TimingPersonaData(
                                 var6.get(LABEL).getAsString(),
                                 var6.get(PEARLY).getAsFloat(),
                                 var6.get(CHARGETICKS).getAsInt(),
                                 shouldAttack(var6.getAsJsonArray(DWELLQ)),
                                 shouldAttack(var6.getAsJsonArray(EARLYCDQ))
                              )
                           );
                     }
                  }
                  break label84;
               }
            }

            return;
         }
      } catch (Exception var1_2) {
         this.personas.clear();
      }
   }

   private void rollPersonaProfile() {
      if (this.currentPersona == null) {
         this.profileRolled = true;
      } else {
         this.earlyAttack = this.random.nextFloat() < this.currentPersona.earlyProbability;
         if (this.earlyAttack) {
            this.earlyChargeThreshold = Math.max(0.82F, Math.min(this.fullChargeThreshold, this.currentPersona.sampleCurve(this.random.nextDouble())));
         } else {
            this.dwellTicks = Math.max(
               0.0, Math.min(4.0, this.currentPersona.sampleDwell(this.random.nextDouble()) * 0.12 * (1.0 + this.adaptiveBias) * this.timingScale)
            );
         }

         this.profileRolled = true;
      }
   }

   private TimingPersonaManager() {
      this.personaStopwatch = new Stopwatch();
      this.dwellStopwatch = new Stopwatch();
      this.fullChargeThreshold = 0.85F;
      this.timingScale = 1.0F;
      this.loadPersonas();
      this.selectPersona(null);
   }

   private static float[] shouldAttack(JsonArray var0) {
      if (var0 == null) {
         return new float[0];
      }

      float[] var1 = new float[var0.size()];

      for (int var2 = 0; var2 < var0.size(); var2++) {
         var1[var2] = var0.get(var2).getAsFloat();
      }

      return var1;
   }

   private void updateAdaptiveBias() {
      this.adaptiveBias = this.adaptiveBias + (-0.03 * this.adaptiveBias + 0.05 * this.random.nextGaussian());
      this.adaptiveBias = Math.max(-0.3, Math.min(0.3, this.adaptiveBias));
   }

   public void shouldAttack(String var1, float var2) {
      if (var1 == null ? this.configuredPersona != null : !var1.equals(this.configuredPersona)) {
         this.configuredPersona = var1;
         this.selectPersona(var1);
      }

      this.timingScale = Math.max(0.0F, var2);
   }

   public static TimingPersonaManager shouldAttack() {
      if (timingPersonaManager == null) {
         timingPersonaManager = new TimingPersonaManager();
      }

      return timingPersonaManager;
   }
}
