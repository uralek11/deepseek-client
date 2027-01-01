package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;
import org.joml.Vector4f;
import sg.mx.EntityRenderStateMixin;

public class EntityESP extends Module implements MinecraftAccess {
   private static final String ENTITY_BOXES_GLOW = "Боксы, свечение, chams и скелет для сущностей";
   private static final String CUSTOM = "Кастом";
   private static final String SQUARE = "Квадрат";
   private final NumberSetting gradientDarkening;
   private static final String CHAMS_TEXTURE = "Текстура Chams";
   private static final String CLIENT_SIDE = "Клиентский";
   private static final String GRADIENT_SPEED = "Скорость градиента";
   private static final String ENTITY_ESP = "Entity ESP";
   private static final String OF_PLAYERS = "Игроков";
   private final BooleanSetting chams;
   private static final String VISIBLE_ONLY = "Visible only";
   private static final String FRIEND_COLOR = "Цвет друзей";
   private static final String COLOR = "Цвет";
   private static final float EDGE_HALF_THICKNESS = 0.5F;
   private static final String ANGLES = "Углы";
   private final NumberSetting chamsTexture;
   private static final String OF_NAKED = "Голых";
   private static final float EDGE_HALF_THICKNESS_ALT = 0.5F;
   private static final String GLOW = "Свечение";
   private final ModeSetting glowColorMode;
   private static final String GLOW_RADIUS = "Радиус свечения";
   public final BooleanGroupSetting targetFilter;
   private ProjectionHelper.ScreenProjector projection;
   private static final String CONST_STATIC = "Статичный";
   private static final String THEME = "Тема";
   private final BooleanSetting visibleOnly;
   private final NumberSetting glowRadius;
   private static final String OUTLINE = "Обводка";
   private static final String SKELETON_2D = "Скелет 2D";
   private final NumberSetting gradientSpeed;
   private final BooleanSetting glow;
   private final BooleanSetting skeleton2d;
   private static final String CHAMS_COLOR = "Цвет Chams";
   private static final String DISPLAY = "Отображать";
   private static final String GRADIENT_DARKENING = "Затемнение градиента";
   private static final String FRIENDS = "Друзей";
   private static final String MODE = "Режим";
   private static final String GRADIENT_DENSITY = "Плотность градиента";
   private final IntSetting chamsColor;
   private static final String CHAMS = "Chams";
   private static final String GLOW_COLOR_MODE = "Режим цвета свечения";
   private static final String ITEMS = "Предметы";
   private static final String COLOR_MODE = "Режим цвета";
   private final IntSetting glowColor;
   private static final String OF_MONSTERS = "Монстров";
   private final BooleanSetting outline;
   private final ModeSetting colorMode;
   private final IntSetting color;
   private final BooleanSetting gradient;
   private static final String GRADIENT = "Градиент";
   private static final String OF_VILLAGERS = "Жителей";
   private final IntSetting intSetting;
   private static final String SELF = "Себя";
   private static final String OF_ANIMALS = "Животных";
   private static final String GLOW_COLOR = "Цвет свечения";
   private static final int outlineColor = ColorUtil.rgb(0, 0, 0, 255);
   private final NumberSetting gradientDensity;
   private final ModeSetting mode;

   @Override
   public void onDisable() {
      super.onDisable();
      this.projection = null;
      GlowShader.INSTANCE.clearGlowFilter();
      GlowShader.INSTANCE.dispose();
   }

   private int getEntityColor(Entity var1) {
      if (var1 instanceof Player var2
         && var1 != mc.player
         && this.targetFilter.enabledFor(FRIENDS)
         && DeepSeekClient.getInstance().getFriendManager().isFriend(var2.getName().getString())) {
         return this.intSetting.get();
      } else {
         return this.colorMode.isMode(CONST_STATIC) ? this.color.get() : HudBackgroundRenderer.getAccentColor();
      }
   }

   private boolean isValidTarget(Entity var1) {
      return var1 != null && var1.isAlive() && EntityTargetHelper.isMonsterTarget(var1, this.targetFilter);
   }

   private void getEntityColor(ProjectionHelper.ScreenProjector var1, Vec3 var2, Vec3 var3, float var4, int var5) {
      Vector2f var6 = var1.projectViewPoint(var2);
      Vector2f var7 = var1.projectViewPoint(var3);
      if (var6 != null && var7 != null) {
         RoundedRectShader.drawLine(var6.x, var6.y, var7.x, var7.y, var4, var5);
      }
   }

   public void getEntityColor(EntitySubmitEvent var1) {
      this.projection = var1.isBeginning() && this.isEnabled() && this.skeleton2d.get() && mc.level != null
         ? ProjectionHelper.createEntityBox(var1.getCameraRenderState())
         : null;
   }

   private boolean isGlowTarget(EntityRenderState var1) {
      return this.isValidTarget(this.getEntityColor(var1));
   }

   private void isGlowTarget(GuiGraphicsExtractor var1, float var2, float var3, float var4, float var5, int var6) {
      float var7 = Math.min((var4 - var2) * 0.25F, (var5 - var3) * 0.25F);
      if (!(var7 <= 0.0F)) {
         float var8 = 0.5F;
         float var9 = 0.5F;
         float var10 = var8 + var9 * 2.0F;
         float var11 = var7 + var8;
         RoundedRectShader.drawBlurRectUniformDefault(var2 - var9, var3 - var9, var11 + var9, var10, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var2 - var9, var3 - var9, var10, var11 + var9, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var4 - var11 - var9, var3 - var9, var11 + var9, var10, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var4 - var8 - var9, var3 - var9, var10, var11 + var9, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var2 - var9, var5 - var8 - var9, var11 + var9, var10, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var2 - var9, var5 - var11 - var9, var10, var11 + var9, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var4 - var11 - var9, var5 - var8 - var9, var11 + var9, var10, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var4 - var8 - var9, var5 - var11 - var9, var10, var11 + var9 + 0.5F, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var2, var3, var11, var8, var6);
         RoundedRectShader.drawBlurRectUniformDefault(var2, var3, var8, var11, var6);
         RoundedRectShader.drawBlurRectUniformDefault(var4 - var11, var3, var11, var8, var6);
         RoundedRectShader.drawBlurRectUniformDefault(var4 - var8, var3, var8, var11, var6);
         RoundedRectShader.drawBlurRectUniformDefault(var2, var5 - var8, var11, var8, var6);
         RoundedRectShader.drawBlurRectUniformDefault(var2, var5 - var11, var8, var11, var6);
         RoundedRectShader.drawBlurRectUniformDefault(var4 - var11, var5 - var8, var11, var8, var6);
         RoundedRectShader.drawBlurRectUniformDefault(var4 - var8, var5 - var11, var8, var11, var6);
      }
   }

   public void isGlowTarget(HumanoidRenderEvent var1) {
      ProjectionHelper.ScreenProjector var2 = this.projection;
      if (var2 != null && this.isEnabled() && this.skeleton2d.get() && mc.level != null) {
         LivingEntityRenderState var3 = var1.getRenderState();
         if (this.getEntityColor(var3) instanceof LivingEntity var5) {
            if (this.isValidTarget(var5)) {
               ModelPartPositions.ModelPartSnapshot var6 = ModelPartPositions.getPartOrigin(var1.getPoseStack(), var1.getModel(), var5.getId());
               int var7 = HudBackgroundRenderer.getAccentColor();
               RenderTaskQueue.runPass(() -> {
                  if (this.isEnabled() && this.skeleton2d.get() && var5.level() == mc.level && this.isValidTarget(var5)) {
                     this.getEntityColor(var2, var6, 1.0F, var7);
                  }
               }, RenderTaskQueue.RenderStage.HUD);
            }
         }
      }
   }

   public void onHudRender(HudRenderEvent var1) {
      if (mc.level != null) {
         boolean var2 = this.mode.isMode(SQUARE) || this.mode.isMode(ANGLES);
         boolean var3 = this.mode.isMode(SQUARE);
         if (var2) {
            GuiGraphicsExtractor var4 = var1.getGraphics();
            ProjectionHelper.ScreenProjector var5 = ProjectionHelper.createCurrentProjectionContext();
            if (var5 != null) {
               if (var2) {
                  float var6 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);

                  for (Entity var8 : mc.level.entitiesForRendering()) {
                     if (this.isValidTarget(var8) && var5.isEntityVisible(var8)) {
                        Vec3 var9 = ProjectionHelper.createEntityBox(var8, var6);
                        AABB var10 = ProjectionHelper.createEntityBox(var8, var9);
                        Vector4f var11 = var5.getScreenBounds(var10);
                        float var12 = var11.x;
                        float var13 = var11.y;
                        float var14 = var11.z;
                        float var15 = var11.w;
                        if (!(var14 <= var12) && !(var15 <= var13)) {
                           int var16 = this.getEntityColor(var8);
                           if (var3) {
                              this.getEntityColor(var4, var12, var13, var14, var15, var16);
                           } else if (this.mode.isMode(ANGLES)) {
                              this.isGlowTarget(var4, var12, var13, var14, var15, var16);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private Entity getEntityColor(EntityRenderState var1) {
      if (mc.level == null) {
         return null;
      }

      int var2 = ((EntityRenderStateMixin)var1).deepseek$getEntityId();
      return var2 < 0 ? null : mc.level.getEntity(var2);
   }

   private void getEntityColor(GuiGraphicsExtractor var1, float var2, float var3, float var4, float var5, int var6) {
      float var7 = var4 - var2;
      float var8 = var5 - var3;
      if (!(var7 <= 0.0F) && !(var8 <= 0.0F)) {
         float var9 = 1.5F;
         float var10 = var7 + 1.0F;
         float var11 = var8 + 1.0F;
         RoundedRectShader.drawBlurRectUniformDefault(var2 - 0.5F, var3 - 0.5F, var10, var9, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var2 - 0.5F, var5 - 0.5F - 0.5F, var10, var9, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var2 - 0.5F, var3 - 0.5F, var9, var11, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var4 - 0.5F - 0.5F, var3 - 0.5F, var9, var11, outlineColor);
         RoundedRectShader.drawBlurRectUniformDefault(var2, var3, var7, 0.5F, var6);
         RoundedRectShader.drawBlurRectUniformDefault(var2, var5 - 0.5F, var7, 0.5F, var6);
         RoundedRectShader.drawBlurRectUniformDefault(var2, var3, 0.5F, var8, var6);
         RoundedRectShader.drawBlurRectUniformDefault(var4 - 0.5F, var3, 0.5F, var8, var6);
      }
   }

   public void onWorldRender(WorldRenderEvent var1) {
      GlowShader var2 = GlowShader.INSTANCE;
      if ((this.glow.get() || this.chams.get()) && mc.level != null) {
         var2.prepareUniforms(this::isGlowTarget);
         var2.setOutlineEnabled(this.chams.get() && this.visibleOnly.get());
         boolean var3 = this.chams.get() && this.gradient.get();
         int var4 = this.chamsColor.get();
         int var5 = var3 ? ColorUtil.parseHex(var4, 1.0F - this.gradientDarkening.get() / 100.0F) : var4;
         float var6 = var3 ? this.gradientDensity.get() : 0.0F;
         float var7 = var3 ? (float)(System.currentTimeMillis() % 10000L) / 1000.0F * (this.gradientSpeed.get() / 10.0F) : 0.0F;
         int var8 = this.glowColorMode.isMode(THEME) ? HudBackgroundRenderer.getAccentColor() : this.glowColor.get();
         var2.prepareUniforms(
            var1.getModelViewMatrix(),
            this.glow.get(),
            this.glowRadius.get(),
            var8,
            this.outline.get(),
            this.chams.get(),
            var4,
            var5,
            this.chamsTexture.get() / 100.0F,
            var7,
            var6
         );
      } else {
         var2.clearGlowFilter();
      }
   }

   private void getEntityColor(ProjectionHelper.ScreenProjector var1, ModelPartPositions.ModelPartSnapshot var2, float var3, int var4) {
      Vec3 var5 = var2.lLeg().lerp(var2.rLeg(), 0.5);
      this.getEntityColor(var1, var2.head(), var2.body(), var3, var4);
      this.getEntityColor(var1, var5, var2.body(), var3, var4);
      this.getEntityColor(var1, var2.lLeg(), var2.rLeg(), var3, var4);
      Vec3 var6 = var2.lArm().lerp(var2.rArm(), 0.5);
      this.getEntityColor(var1, var2.lArm(), var2.rArm(), var3, var4);
      this.getEntityColor(var1, var6, var2.body(), var3, var4);
      this.getEntityColor(var1, var2.lArm(), var2.lHand(), var3, var4);
      this.getEntityColor(var1, var2.rArm(), var2.rHand(), var3, var4);
      this.getEntityColor(var1, var2.lLeg(), var2.lFoot(), var3, var4);
      this.getEntityColor(var1, var2.rLeg(), var2.rFoot(), var3, var4);
   }

   public EntityESP() {
      super(ENTITY_ESP, ENTITY_BOXES_GLOW, Category.Visuals);
      this.targetFilter = new BooleanGroupSetting(
         DISPLAY,
         new BooleanSetting(OF_PLAYERS, true),
         new BooleanSetting(OF_MONSTERS, true),
         new BooleanSetting(FRIENDS, true),
         new BooleanSetting(OF_ANIMALS, true),
         new BooleanSetting(SELF, true),
         new BooleanSetting(OF_VILLAGERS, true),
         new BooleanSetting(OF_NAKED, true),
         new BooleanSetting(ITEMS, true)
      );
      this.mode = new ModeSetting(MODE, "Отключено", SQUARE, ANGLES, "Отключено");
      this.colorMode = new ModeSetting(COLOR_MODE, CLIENT_SIDE, () -> this.mode.isMode(SQUARE) || this.mode.isMode(ANGLES), CLIENT_SIDE, CONST_STATIC);
      this.intSetting = new IntSetting(
         FRIEND_COLOR,
         true,
         ColorUtil.rgb(0, 255, 0),
         () -> this.targetFilter.enabledFor(FRIENDS) && (this.mode.isMode(SQUARE) || this.mode.isMode(ANGLES))
      );
      this.color = new IntSetting(COLOR, true, -1, () -> this.colorMode.isMode(CONST_STATIC));
      this.glow = new BooleanSetting(GLOW, true);
      this.glowColorMode = new ModeSetting(GLOW_COLOR_MODE, CUSTOM, this.glow::get, CUSTOM, THEME);
      this.glowColor = new IntSetting(GLOW_COLOR, false, -1, () -> this.glow.get() && this.glowColorMode.isMode(CUSTOM));
      this.glowRadius = new NumberSetting(GLOW_RADIUS, 6.0F, 1.0F, 12.0F, 1.0F, this.glow::get);
      this.outline = new BooleanSetting(OUTLINE, true, this.glow::get);
      this.chams = new BooleanSetting(CHAMS, false);
      this.chamsColor = new IntSetting(CHAMS_COLOR, true, ColorUtil.rgb(130, 100, 255, 255), this.chams::get);
      this.chamsTexture = new NumberSetting(CHAMS_TEXTURE, 0.0F, 0.0F, 100.0F, 1.0F, this.chams::get);
      this.visibleOnly = new BooleanSetting(VISIBLE_ONLY, false, this.chams::get);
      this.gradient = new BooleanSetting(GRADIENT, false, this.chams::get);
      this.gradientDarkening = new NumberSetting(GRADIENT_DARKENING, 60.0F, 0.0F, 100.0F, 1.0F, () -> this.chams.get() && this.gradient.get());
      this.gradientDensity = new NumberSetting(GRADIENT_DENSITY, 1.0F, 1.0F, 8.0F, 1.0F, () -> this.chams.get() && this.gradient.get());
      this.gradientSpeed = new NumberSetting(GRADIENT_SPEED, 5.0F, 0.0F, 30.0F, 1.0F, () -> this.chams.get() && this.gradient.get());
      this.skeleton2d = new BooleanSetting(SKELETON_2D, false);
      EventBus.subscribe(this, EntitySubmitEvent.class, this::getEntityColor);
      EventBus.subscribe(this, HumanoidRenderEvent.class, this::isGlowTarget);
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender, 4);
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender, 4);
      this.addSettings(
         this.targetFilter,
         this.mode,
         this.colorMode,
         this.intSetting,
         this.color,
         this.glow,
         this.glowColorMode,
         this.glowColor,
         this.glowRadius,
         this.outline,
         this.chams,
         this.chamsColor,
         this.chamsTexture,
         this.visibleOnly,
         this.gradient,
         this.gradientDarkening,
         this.gradientDensity,
         this.gradientSpeed,
         this.skeleton2d
      );
   }
}
