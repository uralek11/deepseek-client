package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;

public final class MsdfFontLoader {
   private static final String GLYPHS = "glyphs";
   private static final String METRICS = "metrics";
   private static final String UNICODE = "unicode";
   private static final String VARIANTS = "variants";
   private static final String HEIGHT = "height";
   private static final String YORIGIN = "yOrigin";
   private static final String RIGHT = "right";
   private static final String ATLASBOUNDS = "atlasBounds";
   private static final String PLANEBOUNDS = "planeBounds";
   private static final String BOTTOM = "bottom";
   private static final String ASCENDER = "ascender";
   private static final String ATLAS = "atlas";
   private static final String LINEHEIGHT = "lineHeight";
   private static final String WIDTH = "width";
   private static final String LEFT = "left";
   private static final String ADVANCE = "advance";

   private MsdfFontLoader() {
   }

   public static FontAtlas loadFontAtlas(String var0) {
      String var1 = "/assets/deepseek/fonts/" + var0 + ".json";
      String var2 = "/assets/deepseek/fonts/" + var0 + ".png";

      try (
         InputStream var3_2 = FontManager.class.getResourceAsStream(var1);
         InputStream var4 = FontManager.class.getResourceAsStream(var2);
      ) {
         if (var3_2 != null && var4 != null) {
            JsonObject var5 = JsonParser.parseReader(new InputStreamReader(var3_2, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject var6 = var5.getAsJsonObject(ATLAS);
            JsonObject var7;
            JsonArray var8;
            if (var5.has(VARIANTS)) {
               JsonArray var9 = var5.getAsJsonArray(VARIANTS);
               if (var9 == null || var9.isEmpty()) {
                  throw new RuntimeException("MSDF atlas has no variants: " + var0);
               }

               JsonObject var10 = var9.get(0).getAsJsonObject();
               var7 = var10.getAsJsonObject(METRICS);
               var8 = var10.getAsJsonArray(GLYPHS);
            } else {
               var7 = var5.getAsJsonObject(METRICS);
               var8 = var5.getAsJsonArray(GLYPHS);
            }

            if (var7 != null && var8 != null) {
               int var9_2 = var6.get(WIDTH).getAsInt();
               int var10_2 = var6.get(HEIGHT).getAsInt();
               float var11 = var7.get(ASCENDER).getAsFloat();
               float var12 = var7.get(LINEHEIGHT).getAsFloat();
               boolean var13 = BOTTOM.equalsIgnoreCase(var6.has(YORIGIN) ? var6.get(YORIGIN).getAsString() : BOTTOM);
               int var14 = 0;

               for (JsonElement var16_2 : var8) {
                  JsonObject var17_2 = var16_2.getAsJsonObject();
                  if (var17_2.has(UNICODE)) {
                     int var18_2 = var17_2.get(UNICODE).getAsInt();
                     if (Character.isBmpCodePoint(var18_2) && var18_2 > var14) {
                        var14 = var18_2;
                     }
                  }
               }

               GlyphMetrics[] var15 = new GlyphMetrics[var14 + 1];

               for (JsonElement var17 : var8) {
                  JsonObject var18 = var17.getAsJsonObject();
                  if (var18.has(UNICODE)) {
                     int var19 = var18.get(UNICODE).getAsInt();
                     if (Character.isBmpCodePoint(var19)) {
                        float var20 = var18.has(ADVANCE) ? var18.get(ADVANCE).getAsFloat() : 0.0F;
                        if (var18.has(PLANEBOUNDS) && var18.has(ATLASBOUNDS)) {
                           JsonObject var21 = var18.getAsJsonObject(PLANEBOUNDS);
                           JsonObject var22 = var18.getAsJsonObject(ATLASBOUNDS);
                           float var23 = var21.get(LEFT).getAsFloat();
                           float var24 = var21.get(BOTTOM).getAsFloat();
                           float var25 = var21.get(RIGHT).getAsFloat();
                           float var26 = var21.get("top").getAsFloat();
                           float var27 = var11 - var26;
                           float var28 = var25 - var23;
                           float var29 = var26 - var24;
                           float var30 = var22.get(LEFT).getAsFloat();
                           float var31 = var22.get(BOTTOM).getAsFloat();
                           float var32 = var22.get(RIGHT).getAsFloat();
                           float var33 = var22.get("top").getAsFloat();
                           float var34 = var30 / var9_2;
                           float var35 = var32 / var9_2;
                           float var36;
                           float var37;
                           if (var13) {
                              var36 = (var10_2 - var33) / var10_2;
                              var37 = (var10_2 - var31) / var10_2;
                           } else {
                              var36 = var33 / var10_2;
                              var37 = var31 / var10_2;
                           }

                           var15[var19] = new GlyphMetrics(var28, var29, var23, var27, var20, var34, var36, var35, var37);
                        } else {
                           var15[var19] = GlyphMetrics.empty(var20);
                        }
                     }
                  }
               }

               BufferedImage var16 = ImageIO.read(var4);
               if (var16 == null) {
                  throw new RuntimeException("Failed to decode PNG for atlas: " + var0);
               } else {
                  return new FontAtlas(var9_2, var10_2, var12, var15, var16);
               }
            } else {
               throw new RuntimeException("Invalid MSDF atlas JSON layout: " + var0);
            }
         } else {
            throw new RuntimeException("MSDF atlas not found: " + var0 + " (looked for " + var1 + " and " + var2 + ")");
         }
      } catch (RuntimeException var3_3) {
         throw var3_3;
      } catch (Exception var3) {
         throw new RuntimeException("Failed to load MSDF atlas: " + var0, var3);
      }
   }
}
