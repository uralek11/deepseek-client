package sg.ec;

public class ShaderHands extends Module {
   private final NumberSetting opacity;
   private static final String SHIMMER_SPEED = "Скорость перелива";
   private static final String ITEM_GLOW = "Item Glow";
   private static final String GRADIENT = "Перелив";
   private static final String SHADER_HANDS = "Shader Hands";
   private final NumberSetting shimmerSpeed;
   private static final String SHIMMER_SCALE = "Масштаб перелива";
   private static final ShaderHandsShader shader = ShaderHandsShader.getInstance();
   private static final String OPACITY = "Прозрачность";
   private final NumberSetting shimmerScale;
   private static final String GLOW_RADIUS = "Радиус свечения";
   private static final String IRIDESCENT_HAND_SHADER = "Переливающийся шейдер со свечением и цветной обводкой на руки и предметы";
   private final NumberSetting outlineStrength;
   private static final String GLOW_STRENGTH = "Сила свечения";
   private static final String FILL = "Заливка";
   private final NumberSetting glowRadius;
   private final NumberSetting fill;
   private final ModeSetting textMod;
   private final NumberSetting glowStrength;
   private static final String OUTLINE_STRENGTH = "Сила обводки";

   public float getOpacity() {
      return this.opacity.get();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      shader.reset();
   }

   public float getOutlineStrength() {
      return this.outlineStrength.get();
   }

   public float getShimmerSpeed() {
      return this.shimmerSpeed.get();
   }

   public ShaderHands() {
      super(SHADER_HANDS, IRIDESCENT_HAND_SHADER, Category.Visuals);
      this.textMod = new ModeSetting("Мод", GRADIENT, GRADIENT, ITEM_GLOW);
      this.shimmerSpeed = new NumberSetting(SHIMMER_SPEED, 1.2F, 0.1F, 5.0F, 0.1F, this::isGradientMode);
      this.shimmerScale = new NumberSetting(SHIMMER_SCALE, 1.0F, 1.0F, 3.0F, 0.1F, this::isGradientMode);
      this.fill = new NumberSetting(FILL, 0.6F, 0.0F, 1.0F, 0.01F, this::isGradientMode);
      this.opacity = new NumberSetting(OPACITY, 1.0F, 0.0F, 1.0F, 0.05F);
      this.glowStrength = new NumberSetting(GLOW_STRENGTH, 1.0F, 0.0F, 1.0F, 0.05F);
      this.glowRadius = new NumberSetting(GLOW_RADIUS, 3.0F, 1.0F, 4.0F, 1.0F);
      this.outlineStrength = new NumberSetting(OUTLINE_STRENGTH, 0.85F, 0.0F, 1.0F, 0.05F, this::isItemGlowMode);
      this.addSettings(this.textMod, this.shimmerSpeed, this.shimmerScale, this.fill, this.opacity, this.glowStrength, this.glowRadius, this.outlineStrength);
   }

   private boolean isGradientMode() {
      return this.textMod.isMode(GRADIENT);
   }

   public float getShimmerScale() {
      return this.shimmerScale.get();
   }

   public float getGlowStrength() {
      return this.glowStrength.get();
   }

   public boolean isItemGlowMode() {
      return this.textMod.isMode(ITEM_GLOW);
   }

   public int getGlowRadius() {
      return Math.max(1, Math.round(this.glowRadius.get()));
   }

   public float getFill() {
      return this.fill.get();
   }
}
