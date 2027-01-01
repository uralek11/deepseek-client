package sg.ec;

import baritone.utils.accessor.IRenderPipelines;
import baritone.utils.accessor.IRenderType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;

public class ChinaHat extends Module {
   private static final RenderType coneRenderType = ((IRenderType)RenderTypes.lines())
      .createRenderType(
         ChinaHat.DEEPSEEK_CHINA_HAT_CONE,
         RenderSetup.builder(
               RenderPipeline.builder(new Snippet[]{((IRenderPipelines)(new RenderPipelines())).getMatricesFogSnippet()})
                  .withLocation(ChinaHat.PIPELINE_DEEPSEEK_CHINA_HAT_CONE)
                  .withVertexShader(ChinaHat.CORE_POSITION_COLOR)
                  .withFragmentShader(ChinaHat.CORE_POSITION_COLOR)
                  .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                  .withCull(false)
                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                  .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                  .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
                  .build()
            )
            .createRenderSetup()
      );
   private static final String CORE_POSITION_COLOR = "core/position_color";
   private static final String CHINESE_HAT_COSMETIC = "Добавляет китайскую шапку, изменяя внешний вид персонажа";
   private static final String PIPELINE_DEEPSEEK_CHINA_HAT_OUTLINE = "pipeline/deepseek_china_hat_outline";
   private static final String CHINA_HAT = "China Hat";
   private static final String PIPELINE_DEEPSEEK_CHINA_HAT_CONE = "pipeline/deepseek_china_hat_cone";
   private final BooleanSetting showOnFriends;
   private static final RenderType OUTLINE_RENDER_TYPE = ((IRenderType)RenderTypes.lines())
      .createRenderType(
         ChinaHat.DEEPSEEK_CHINA_HAT_OUTLINE,
         RenderSetup.builder(
               RenderPipeline.builder(new Snippet[]{((IRenderPipelines)(new RenderPipelines())).getMatricesFogSnippet()})
                  .withLocation(PIPELINE_DEEPSEEK_CHINA_HAT_OUTLINE)
                  .withVertexShader(CORE_POSITION_COLOR)
                  .withFragmentShader(CORE_POSITION_COLOR)
                  .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                  .withCull(false)
                  .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                  .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                  .withPrimitiveTopology(PrimitiveTopology.QUADS)
                  .build()
            )
            .sortOnUpload()
            .createRenderSetup()
      );
   private static final String DEEPSEEK_CHINA_HAT_OUTLINE = "deepseek_china_hat_outline";
   private static final String SHOW_ON_FRIENDS = "Отображать на друзьях";
   private static final String DEEPSEEK_CHINA_HAT_CONE = "deepseek_china_hat_cone";

   public ChinaHat() {
      super(CHINA_HAT, CHINESE_HAT_COSMETIC, Category.Visuals);
      this.showOnFriends = new BooleanSetting(SHOW_ON_FRIENDS, true);
      EventBus.subscribe(this, HumanoidRenderEvent.class, this::buildConeVertices);
      this.addSettings(this.showOnFriends);
   }

   private static void buildConeVertices(Matrix4f var0, VertexConsumer var1, float var2) {
      for (int var3 = 0; var3 <= 90; var3++) {
         float var4 = var3 * 0.06981317F;
         int var5 = var3 * 8;
         int var6 = HudBackgroundRenderer.getAccentColor();
         float var7 = Mth.sin(var4) * var2;
         float var8 = Mth.cos(var4) * var2;
         int var9 = ColorUtil.currentTimeBlend(
            3, var5, HudBackgroundRenderer.getAccentColor(), ColorUtil.parseHex(HudBackgroundRenderer.getAccentColor(), 0.5F)
         );
         int var10 = ColorUtil.applyAlphaFactor(var9, ColorUtil.getAlpha(var9) / 255.0F * 0.5F);
         var1.addVertex(var0, var7, 0.0F, var8).setColor(var10);
         var1.addVertex(var0, 0.0F, 0.3F, 0.0F).setColor(var6);
      }
   }

   private static void buildConeVertices(Matrix4f var0, VertexConsumer var1, float var2, float var3, float var4, float var5) {
      float var6 = Mth.sin(0.0) * var2;
      float var7 = Mth.cos(0.0) * var2;
      float var8 = Mth.sin(0.0) * var3;
      float var9 = Mth.cos(0.0) * var3;

      for (int var10 = 1; var10 <= 90; var10++) {
         float var11 = var10 * 0.06981317F;
         int var12 = (var10 - 1) * 8;
         float var13 = Mth.sin(var11) * var2;
         float var14 = Mth.cos(var11) * var2;
         float var15 = Mth.sin(var11) * var3;
         float var16 = Mth.cos(var11) * var3;
         int var17 = ColorUtil.currentTimeBlend(
            3, var12, HudBackgroundRenderer.getAccentColor(), ColorUtil.parseHex(HudBackgroundRenderer.getAccentColor(), 0.5F)
         );
         var1.addVertex(var0, var6, var4, var7).setColor(var17);
         var1.addVertex(var0, var6, var4 + var5, var7).setColor(var17);
         var1.addVertex(var0, var13, var4 + var5, var14).setColor(var17);
         var1.addVertex(var0, var13, var4, var14).setColor(var17);
         var1.addVertex(var0, var8, var4 + var5, var9).setColor(var17);
         var1.addVertex(var0, var15, var4 + var5, var16).setColor(var17);
         var1.addVertex(var0, var13, var4 + var5, var14).setColor(var17);
         var1.addVertex(var0, var6, var4 + var5, var7).setColor(var17);
         var6 = var13;
         var7 = var14;
         var8 = var15;
         var9 = var16;
      }
   }

   public void buildConeVertices(HumanoidRenderEvent var1) {
      if (mc.level != null && mc.player != null) {
         LivingEntityRenderState var2 = var1.getRenderState();
         if (var2 instanceof AvatarRenderState var3) {
            if (mc.level.getEntity(var3.id) instanceof Player var5) {
               boolean var6 = DeepSeekClient.getInstance().getFriendManager().isFriend(var5.getName().getString());
               boolean var7 = var5 == mc.player;
               if (var7 || this.showOnFriends.get() && var6) {
                  HumanoidModel var8 = var1.getModel();
                  PoseStack var9 = var1.getPoseStack();
                  SubmitNodeCollector var10 = var1.getSubmitNodeCollector();
                  double var11 = var2.boundingBoxWidth;
                  float var13 = 0.42F;
                  if (!var3.headEquipment.isEmpty()) {
                     var13 = 0.485F;
                  }

                  var9.pushPose();
                  var8.head.translateAndRotate(var9);
                  var9.translate(0.0F, -var13, 0.0F);
                  var9.mulPose(Axis.ZN.rotationDegrees(180.0F));
                  var9.mulPose(Axis.YP.rotationDegrees(90.0F));
                  float var14 = -0.01F;
                  float var15 = 0.01F;
                  float var16 = 0.01F;
                  float var17 = (float)(var11 + var16);
                  float var18 = (float)(var11 - var16);
                  var10.submitCustomGeometry(var9, coneRenderType, (var2x, var3x) -> buildConeVertices(var2x.pose(), var3x, (float)var11));
                  var10.submitCustomGeometry(var9, OUTLINE_RENDER_TYPE, (var4, var5x) -> buildConeVertices(var4.pose(), var5x, var17, var18, var14, var15));
                  var9.popPose();
               }
            }
         }
      }
   }
}
