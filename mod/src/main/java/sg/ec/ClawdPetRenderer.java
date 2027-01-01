package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * Рендер питомца Clawd, зацепленный к CosmeticRenderer по id из cosmetic_37.json.
 *
 * АНИМАЦИИ: IDLE/WALK/RUN/JUMP/FALL переключаются автоматически по реальному движению
 * mc.player (скорость по горизонтали и вертикальная скорость/onGround) — поэтому Clawd сейчас
 * реально идёт/бежит рядом, когда ты идёшь/бежишь, и подпрыгивает/падает вместе с тобой.
 * Плюс пока стоишь на месте — раз в ~20 секунд короткая GREETING, затем DANCE, чтобы не
 * выглядел статичной фигуркой. Остальные стадии (THINKING, USING_TOOL, DONE, ASLEEP, ERROR,
 * WAITING, TYPING, COFFEE, ROBOT) в ClawdRenderState тоже реализованы (портированы из
 * Dimasik), но не запускаются здесь — в оригинале они включались событиями менеджера Dimasik
 * (использование предмета, урон и т.д.), которых в DeepSeek нет и они не перенесены. Также в
 * DeepSeek нет свободно гуляющих питомцев ("attach": "world") — Clawd, как и остальные
 * питомцы, крепится к модели игрока (к телу), а не ходит по миру отдельно.
 *
 * Текстуры не требует вообще: вся отрисовка — сплошные цвета по вершинам, поэтому
 * зашифрованный (HCU1) texture.png оригинала здесь не используется и не нужен.
 */
public final class ClawdPetRenderer implements MinecraftAccess {
   /** Совпадает с именем файла cosmetic_37.json — так его видит CosmeticManager/CosmeticEntry.getId(). */
   public static final int COSMETIC_ID = 37;

   private static final Identifier WHITE_TEX = Identifier.fromNamespaceAndPath("deepseek", "textures/deepseek/white.png");
   private static final ClawdState STATE = new ClawdState();
   // Порог времени между кадрами, выше которого считаем его лагом/телепортом/паузой и не
   // прокручиваем фазу шага рывком вперёд.
   private static final float MAX_DELTA_TICKS = 5.0F;
   private static float prevTimer = System.currentTimeMillis() / 50.0F;
   // Сколько по времени (в тиках по 50мс, как и весь остальной таймер тут) Clawd уже стоит
   // на месте — чтобы он не торчал в одной и той же позе IDLE вечно, а периодически "оживал".
   private static float idleTimer = 0.0F;
   private static final float IDLE_CYCLE = 400.0F; // ~20 секунд
   private static final float IDLE_GREETING_AT = 340.0F;
   private static final float IDLE_DANCE_AT = 360.0F;

   private ClawdPetRenderer() {
   }

   private static ClawdState.Stage resolveStage(float var1) {
      // Защита: если в этой сборке MC вдруг изменится/не найдётся какой-то из методов игрока,
      // Clawd просто останется в IDLE вместо того, чтобы полностью пропасть с экрана.
      try {
         if (mc.player == null) {
            idleTimer = 0.0F;
            return ClawdState.Stage.IDLE;
         }

         Vec3 var2 = mc.player.getDeltaMovement();
         double var3 = Math.sqrt(var2.x * var2.x + var2.z * var2.z);

         if (!mc.player.onGround() && !mc.player.isInWater() && !mc.player.isFallFlying()) {
            STATE.padding = 0.0F;
            idleTimer = 0.0F;
            return var2.y > 0.1 ? ClawdState.Stage.JUMP : ClawdState.Stage.FALL;
         }

         if (var3 > 0.17) {
            STATE.padding = (float) Math.min(1.0, var3 / 0.3);
            STATE.radius += var1 * 2.2F;
            idleTimer = 0.0F;
            return ClawdState.Stage.RUN;
         }

         if (var3 > 0.02) {
            STATE.padding = (float) Math.min(1.0, var3 / 0.17);
            STATE.radius += var1;
            idleTimer = 0.0F;
            return ClawdState.Stage.WALK;
         }

         // Стоим на месте: сначала обычный IDLE, а раз в ~20 секунд — короткая "живая" вставка
         // (GREETING, затем DANCE), чтобы Clawd не выглядел статичной фигуркой при долгом стоянии.
         STATE.padding = 0.0F;
         idleTimer += var1;
         float var5 = idleTimer % IDLE_CYCLE;
         if (var5 > IDLE_DANCE_AT) {
            return ClawdState.Stage.DANCE;
         } else if (var5 > IDLE_GREETING_AT) {
            return ClawdState.Stage.GREETING;
         }

         return ClawdState.Stage.IDLE;
      } catch (Throwable var4) {
         STATE.padding = 0.0F;
         return ClawdState.Stage.IDLE;
      }
   }

   public static void render(PoseStack var1, SubmitNodeCollector var2, int var3) {
      float var4 = System.currentTimeMillis() / 50.0F;
      float var5 = var4 - prevTimer;
      if (var5 < 0.0F || var5 > MAX_DELTA_TICKS) {
         var5 = 0.0F;
      }

      prevTimer = var4;

      STATE.margin = STATE.count = (int) var4;
      STATE.speed = 1.0F;
      STATE.running = true;
      ClawdState.Stage var6 = resolveStage(var5);

      var1.pushPose();
      // Позиционирование и разворот на 180° уже сделаны в renderOnBody() (как у обычных
      // питомцев CosmeticModelRenderer) — здесь только собственный масштаб модели Clawd.
      var1.scale(0.8F, 0.8F, 0.8F);
      // Встроенное "дыхание" в ClawdRenderState (IDLE) само по себе очень мелкое (доли процента
      // масштаба) и почти не заметно глазу, поэтому добавляем явное лёгкое покачивание вверх-вниз
      // поверх него, но только в IDLE (в остальных стадиях своя анимация уже заметна и так).
      if (var6 == ClawdState.Stage.IDLE) {
         float var7 = Mth.sin(var4 * 0.05F) * 0.06F;
         var1.translate(0.0F, var7, 0.0F);
      }

      var2.submitCustomGeometry(var1, RenderTypes.entityCutout(WHITE_TEX), (var9, var10) -> {
         PoseStack var11 = new PoseStack();
         var11.last().pose().set(var9.pose());
         var11.last().normal().set(var9.normal());
         ClawdRenderState.render(
            var11,
            var10,
            ClawdRenderState.interpolateClawdState(STATE, var6, 0.0F, var4 % 1000.0F, 1.0F, 0.0F),
            var3,
            1.0F,
            1.0F,
            1.0F,
            1.0F
         );
      });
      var1.popPose();
   }

   public static void renderOnBody(PoseStack var1, SubmitNodeCollector var2, int var3, HumanoidModel<?> var4) {
      var1.pushPose();
      if (var4 != null) {
         var1.translate(var4.body.x * 0.0625F, var4.body.y * 0.0625F, var4.body.z * 0.0625F);
         var1.mulPose(Axis.ZP.rotation(var4.body.zRot));
         var1.mulPose(Axis.YP.rotation(var4.body.yRot));
         var1.mulPose(Axis.XP.rotation(var4.body.xRot));
      }

      // ВАЖНО (баг-фикс): у обычных питомцев (CosmeticModelRenderer.renderCube) крепление к
      // кости тела всегда сопровождается разворотом на 180° по Z и сдвигом слота BODY на
      // -0.3 по Y (см. CosmeticModelRenderer.renderCube(CosmeticSlot,...) -> case BODY yield -0.3F).
      // Без этого сдвига Clawd оказывался внутри/позади головы игрока и был полностью перекрыт
      // её моделью — рендерился без ошибок, но был невидим.
      //
      // Две предыдущие попытки сдвинуть его "назад к ногам" через Z не получились:
      // z=-0.3 увело его под землю (перекрыт рельефом), z=-0.25 при x=0 оказалось прямо по
      // центру перед камерой/лицом игрока (из-за перспективы смотрелось как гигантская голова).
      // Возвращаю проверенную рабочую схему обычных питомцев (cosmetic_38/39/40.json: x=1.1,
      // y=0.2375, z=0 — сбоку от тела) и только опускаю его пониже, к поясу/ногам, без смещения
      // по Z, чтобы не попадать ни в землю, ни перед лицо игрока.
      //
      // По просьбе: (1) развернуть Clawd лицом к игроку/камере — после крепления к кости тела
      // он смотрит туда же, куда и игрок, добавляем ещё разворот на 180° по Y, чтобы он смотрел
      // в обратную сторону, то есть на игрока; (2) убрать "зависание в воздухе" — опускаем ниже,
      // почти до земли (было -0.65, теперь -0.85).
      var1.mulPose(Axis.ZP.rotationDegrees(180.0F));
      var1.mulPose(Axis.YP.rotationDegrees(180.0F));
      var1.translate(1.0F, -0.85F, 0.0F);

      render(var1, var2, var3);
      var1.popPose();
   }
}
