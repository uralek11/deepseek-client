package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Процедурная геометрия питомца Clawd — перенесена почти дословно из Dimasik
 * (com.dimasik.render.util.ClawdRenderState). Полностью без текстур: все формы
 * рисуются сплошными цветами по вершинам, поэтому зашифрованный texture.png
 * из оригинала здесь не нужен и не используется.
 *
 * Метод renderPose() оригинала (строящий вспомогательный ClawdTrackerState и
 * выбирающий анимацию через CosmeticsCatalogUtil/AnimationsSolver/ModuleHatsMode
 * Dimasik) сюда не перенесён — этих классов в DeepSeek Client нет. Вместо него
 * используется ClawdPetRenderer, который вызывает render()/interpolateClawdState()
 * напрямую.
 */
public final class ClawdRenderState {
    private static final float[] FLOATS = new float[]{-0.113F, 0.113F, -0.261F, 0.261F};
    private static final float[] FLOATS_VALUE = new float[]{0.12F, 0.12F, -0.12F, -0.12F};

    private static void clearList(List<ClawdRenderState.ColorSpec> colorSpecList, Matrix4f matrix, float value) {
        Matrix4f otherMatrix = new Matrix4f(matrix).translate(0.465F, 0.4F, 0.0F);
        submitList(colorSpecList, otherMatrix, -0.045F, -0.055F, -0.045F, 0.045F, 0.055F, 0.045F, -523);
        submitList(colorSpecList, otherMatrix, -0.052F, 0.02F, -0.02F, 0.052F, 0.062F, 0.02F, -4636106);

        for (int i = 0; i < 3; i++) {
            float delta = (value * 0.012F + i * 0.31F) % 1.0F;
            float alpha = Mth.sin(value * 0.08F + i * 2.1F) * 0.014F;
            float scale = 0.07F + delta * 0.16F;
            submitList(colorSpecList, otherMatrix, alpha - 0.008F, scale, -0.008F, alpha + 0.008F, scale + 0.016F, 0.008F, -1711276033);
        }
    }

    private static void configureList(List<ClawdRenderState.ColorSpec> colorSpecList, Matrix4f matrix) {
        submitList(colorSpecList, matrix, -0.24F, 0.72F, -0.02F, 0.24F, 0.75F, 0.02F, -11849862);

        for (int i = 0; i < 2; i++) {
            float value = i == 0 ? -1.0F : 1.0F;
            float delta = value * 0.3F;
            submitList(colorSpecList, matrix, Math.min(delta, delta + value * 0.05F), 0.545F, -0.05F, Math.max(delta, delta + value * 0.05F), 0.7F, 0.05F, -9878611);
            submitList(colorSpecList, matrix, Math.min(delta, delta + value * 0.028F), 0.575F, -0.03F, Math.max(delta, delta + value * 0.028F), 0.67F, 0.03F, -11849862);
        }
    }

    private static void syncList(List<ClawdRenderState.ColorSpec> colorSpecList, Matrix4f matrix) {
        submitList(colorSpecList, matrix, -0.012F, 0.72F, -0.012F, 0.012F, 0.8F, 0.012F, -14276564);
        submitList(colorSpecList, matrix, -0.03F, 0.8F, -0.03F, 0.03F, 0.855F, 0.03F, -4636106);
    }

    private static void renderList(List<ClawdRenderState.ColorSpec> colorSpecList, double value, double delta, double alpha, float scale, float offset) {
        Matrix4f matrix = resolveMatrix4f(value, delta + 0.92 + Math.abs(Mth.sin(scale * 0.35F)) * 0.02F, alpha, offset);
        processList(colorSpecList, matrix, 0.0F, 0.045F, 0.0F, 0.014F, 0.055F, 0.0F, -4636106);
        processList(colorSpecList, matrix, 0.0F, -0.045F, 0.0F, 0.014F, 0.014F, 0.0F, -4636106);
    }

    private static void prepareList(List<ClawdRenderState.ColorSpec> colorSpecList, double value, double delta, double alpha, float scale, float offset) {
        Matrix4f matrix = resolveMatrix4f(value, delta + 0.96, alpha, offset);
        processList(colorSpecList, matrix, 0.0F, 0.0F, 0.0F, 0.135F, 0.055F, 0.0F, -15329770);
        processList(colorSpecList, matrix, 0.0F, 0.0F, 0.004F, 0.12F, 0.042F, 0.0F, -523);

        for (int i = 0; i < 3; i++) {
            float factor = 0.7F + 0.3F * Mth.sin(scale * 0.35F + i * 1.3F);
            processList(colorSpecList, matrix, (i - 1) * 0.055F, -0.002F, 0.008F, 0.011F * factor, 0.011F * factor, 0.0F, -2260127);
        }
    }

    private static Matrix4f resolveMatrix4f(double value, double delta, double alpha, float scale) {
        return new Matrix4f().translation((float)value, (float)delta, (float)alpha).rotateY(scale);
    }

    public static void render(
        PoseStack poseStack, VertexConsumer consumer, List<ClawdRenderState.ColorSpec> colorSpecList, int count, float value, float delta, float alpha, float scale
    ) {
        Pose pose = poseStack.last();

        for (ClawdRenderState.ColorSpec colorSpec : colorSpecList) {
            Vec3 vec = colorSpec.axis().scale(colorSpec.halfLength());
            Vec3 otherVec = colorSpec.normal().scale(colorSpec.halfWidth());
            Vec3[] vecs = new Vec3[]{
                colorSpec.center().add(vec).add(otherVec),
                colorSpec.center().subtract(vec).add(otherVec),
                colorSpec.center().subtract(vec).subtract(otherVec),
                colorSpec.center().add(vec).subtract(otherVec)
            };
            Vector3f nextVec = new Vector3f((float)colorSpec.axis().x, (float)colorSpec.axis().y, (float)colorSpec.axis().z)
                .cross((float)colorSpec.normal().x, (float)colorSpec.normal().y, (float)colorSpec.normal().z)
                .normalize();
            pose.normal().transform(nextVec);
            int index = colorSpec.color();

            for (Vec3 prevVec : vecs) {
                consumer.addVertex(pose.pose(), (float)prevVec.x, (float)prevVec.y, (float)prevVec.z)
                    .setColor(
                        (index >> 16 & 0xFF) / 255.0F * value,
                        (index >> 8 & 0xFF) / 255.0F * delta,
                        (index & 0xFF) / 255.0F * alpha,
                        (index >>> 24) / 255.0F * scale
                    )
                    .setUv(0.5F, 0.5F)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(count)
                    .setNormal(nextVec.x, nextVec.y, nextVec.z);
            }
        }
    }

    private static Vector3f resolveVector3f(Matrix4f matrix, float value, float delta, float alpha) {
        return matrix.transformPosition(new Vector3f(value, delta, alpha));
    }

    private static void registerList(List<ClawdRenderState.ColorSpec> colorSpecList, Matrix4f matrix, float value, float delta, float alpha, boolean flag, boolean active) {
        for (int i = 0; i < 2; i++) {
            float scale = (i == 0 ? -0.19F : 0.19F) + delta;
            float offset = 0.59F + alpha;
            if (flag) {
                processList(colorSpecList, matrix, scale - 0.02F, offset - 0.004F, 0.21700001F, 0.027F, 0.0085F, 0.55F, -16119286);
                processList(colorSpecList, matrix, scale + 0.02F, offset - 0.004F, 0.21700001F, 0.027F, 0.0085F, -0.55F, -16119286);
            } else if (value <= 0.08F) {
                processList(colorSpecList, matrix, scale, offset - 0.02F, 0.21700001F, 0.039F, 0.008F, 0.0F, -16119286);
            } else {
                float factor = 0.044F * Math.min(value, 1.0F) * (active ? 1.15F : 1.0F);
                processList(colorSpecList, matrix, scale, offset, 0.21700001F, 0.039F, factor, 0.0F, -16119286);
            }
        }
    }

    private static int calculate(int count, float value) {
        int index = count >>> 24;
        int size = Math.min(255, Math.round((count >> 16 & 0xFF) * value));
        int width = Math.min(255, Math.round((count >> 8 & 0xFF) * value));
        int height = Math.min(255, Math.round((count & 0xFF) * value));
        return index << 24 | size << 16 | width << 8 | height;
    }

    private static void handleList(List<ClawdRenderState.ColorSpec> colorSpecList, Matrix4f matrix, float value, float delta, float alpha, int count) {
        processList(colorSpecList, matrix, value, delta + alpha * 0.9F, 0.0F, alpha, alpha * 0.28F, 0.0F, count);
        processList(colorSpecList, matrix, value, delta, 0.0F, alpha * 1.15F, alpha * 0.28F, 0.75F, count);
        processList(colorSpecList, matrix, value, delta - alpha * 0.9F, 0.0F, alpha, alpha * 0.28F, 0.0F, count);
    }

    public static List<ClawdRenderState.ColorSpec> interpolateClawdState(
        ClawdState clawdState, ClawdState.Stage stage, float value, float delta, float alpha, float scale
    ) {
        double offset = 0.0;
        double factor = 0.0;
        double ratio = 0.0;
        float dist = (clawdState.margin + delta) * alpha;
        float coord = (clawdState.count + delta) * alpha;
        float amount = clawdState.padding;
        float weight = (clawdState.radius + delta * clawdState.speed) * alpha;
        float x = 0.0F;
        float y = 0.0F;
        float z = 0.0F;
        float otherValue = 0.0F;
        float nextValue = 0.0F;
        float prevValue = 0.0F;
        float curValue = 0.0F;
        float tmpValue = 1.0F;
        float altValue = 1.0F;
        float subValue = 1.0F;
        float srcValue = 0.0F;
        float dstValue = 0.0F;
        float[] floats = new float[4];
        float[] otherFloats = new float[4];
        float[] nextFloats = new float[2];
        float[] prevFloats = new float[2];
        boolean flag = false;
        boolean active = false;
        boolean enabled = false;
        boolean valid = false;
        boolean ready = false;
        boolean found = false;
        boolean matched = false;
        boolean allowed = false;
        boolean done = false;
        boolean ok = false;
        boolean otherFlag = false;
        boolean nextFlag = false;
        switch (stage) {
            case IDLE:
                float minValue = Mth.sin(dist * 0.075F);
                x = minValue * 0.005F;
                tmpValue = 1.0F + minValue * 0.02F;
                altValue = 1.0F - minValue * 0.01F;
                otherValue = Mth.sin(dist * 0.05F) * 0.012F;
                subValue = measure(dist, 92.0F);
                nextFloats[0] = nextFloats[1] = 0.04F + minValue * 0.01F;
                break;
            case WALK:
                float maxValue = 0.65F * Math.min(1.0F, amount / 0.1F);
                floats[0] = Mth.sin(weight) * maxValue;
                floats[1] = Mth.sin(weight + (float) Math.PI) * maxValue;
                floats[2] = Mth.sin(weight + (float) Math.PI) * maxValue;
                floats[3] = Mth.sin(weight) * maxValue;
                x = Math.abs(Mth.sin(weight)) * 0.018F;
                otherValue = 0.045F;
                nextValue = Mth.sin(weight) * 0.035F;
                nextFloats[0] = nextFloats[1] = 0.05F;
                prevFloats[0] = -Mth.sin(weight) * 0.22F * maxValue;
                prevFloats[1] = Mth.sin(weight) * 0.22F * maxValue;
                subValue = measure(dist, 110.0F);
                break;
            case RUN:
                float oldValue = 0.85F;
                floats[0] = Mth.sin(weight) * oldValue;
                floats[1] = Mth.sin(weight + (float) Math.PI) * oldValue;
                floats[2] = Mth.sin(weight + (float) Math.PI) * oldValue;
                floats[3] = Mth.sin(weight) * oldValue;
                x = Math.abs(Mth.sin(weight)) * 0.035F;
                otherValue = 0.12F;
                nextValue = Mth.sin(weight) * 0.06F;
                nextFloats[0] = nextFloats[1] = 0.18F;
                prevFloats[0] = prevFloats[1] = -0.55F + Mth.sin(weight) * 0.15F;
                subValue = 1.0F;
                break;
            case JUMP:
                otherValue = -0.16F;
                tmpValue = 1.06F;
                altValue = 0.97F;
                floats[0] = -0.4F;
                floats[1] = -0.48F;
                floats[2] = 0.36F;
                floats[3] = 0.28F;
                nextFloats[0] = nextFloats[1] = 1.05F;
                prevFloats[0] = prevFloats[1] = -0.25F;
                subValue = 1.1F;
                active = true;
                break;
            case FALL:
                otherValue = 0.12F;
                nextValue = Mth.sin(dist * 0.5F) * 0.05F;

                for (int i = 0; i < 4; i++) {
                    floats[i] = Mth.sin(dist * 0.7F + i * 1.7F) * 0.3F;
                }

                nextFloats[0] = nextFloats[1] = 0.95F + Mth.sin(dist * 0.8F) * 0.15F;
                prevFloats[0] = prevFloats[1] = Mth.sin(dist * 0.9F) * 0.2F;
                subValue = 1.15F;
                active = true;
                break;
            case GREETING:
                float newValue = Mth.clamp(coord / 12.0F, 0.0F, 1.0F);
                tmpValue = 0.84F + 0.16F * newValue;
                altValue = 1.08F - 0.08F * newValue;
                otherValue = -0.03F;
                float firstValue = Mth.clamp((coord - 8.0F) / 8.0F, 0.0F, 1.0F);
                nextFloats[1] = 0.15F + 1.15F * firstValue + Mth.sin(coord * 0.55F) * 0.32F * firstValue;
                prevFloats[1] = -0.15F;
                nextFloats[0] = 0.04F;
                subValue = coord < 10.0F ? 0.0F : 1.0F;
                flag = coord > 12.0F;
                x = Mth.sin(coord * 0.25F) * 0.005F;
                break;
            case THINKING:
                x = Mth.sin(dist * 0.08F) * 0.006F;
                otherValue = -0.045F;
                nextValue = 0.06F;
                prevValue = Mth.sin(dist * 0.055F) * 0.08F;
                subValue = measure(dist, 130.0F);
                srcValue = Mth.sin(dist * 0.045F) * 0.018F;
                dstValue = 0.012F;
                nextFloats[0] = 0.55F + Mth.sin(dist * 0.3F) * 0.05F;
                prevFloats[0] = -0.35F;
                nextFloats[1] = 0.06F;
                enabled = true;
                break;
            case USING_TOOL:
                otherValue = 0.1F;
                nextValue = Mth.sin(dist * 0.5F) * 0.04F;
                float secondValue = Mth.sin(dist * 1.1F);
                nextFloats[0] = 0.45F + secondValue * 0.25F;
                nextFloats[1] = 0.45F - secondValue * 0.25F;
                prevFloats[0] = prevFloats[1] = -0.85F + Mth.sin(dist * 0.55F) * 0.1F;
                floats[0] = floats[3] = -0.06F;
                floats[1] = floats[2] = 0.06F;
                subValue = 0.95F;
                dstValue = -0.01F;
                matched = true;
                break;
            case DONE:
                x = Math.abs(Mth.sin(coord * 0.32F)) * 0.09F;
                otherValue = -0.08F;
                curValue = Mth.sin(coord * 0.16F) * 0.22F;
                nextFloats[1] = 1.3F;
                nextFloats[0] = 0.35F;
                prevFloats[0] = prevFloats[1] = -0.15F;
                subValue = 1.0F;
                flag = true;
                found = true;
                break;
            case ASLEEP:
                tmpValue = 0.8F + Mth.sin(dist * 0.05F) * 0.012F;
                altValue = 1.06F;
                otherValue = 0.03F;
                nextFloats[0] = nextFloats[1] = -0.1F;
                prevFloats[0] = prevFloats[1] = 0.15F;
                otherFloats[0] = otherFloats[1] = 0.08F;
                otherFloats[2] = otherFloats[3] = -0.08F;
                subValue = 0.0F;
                valid = true;
                break;
            case ERROR:
                y = Mth.sin(dist * 2.6F) * 0.03F;
                z = Mth.cos(dist * 3.1F) * 0.02F;
                nextValue = Mth.sin(dist * 3.4F) * 0.05F;
                otherValue = -0.02F;
                nextFloats[0] = nextFloats[1] = 0.9F + Mth.sin(dist * 2.0F) * 0.1F;
                prevFloats[0] = prevFloats[1] = -0.2F;
                subValue = 0.45F;
                ready = true;
                break;
            case WAITING:
                x = Mth.sin(dist * 0.06F) * 0.008F;
                nextValue = Mth.sin(dist * 0.05F) * 0.02F;
                nextFloats[0] = nextFloats[1] = -0.04F;
                floats[1] = Mth.sin(dist * 0.22F) * 0.08F;
                subValue = measure(dist, 120.0F);
                break;
            case TYPING:
                otherValue = 0.1F;
                x = Mth.sin(dist * 0.2F) * 0.006F;
                prevFloats[0] = -1.0F + Mth.sin(dist * 0.9F) * 0.18F;
                prevFloats[1] = -1.0F + Mth.sin(dist * 0.9F + (float) Math.PI) * 0.18F;
                nextFloats[0] = nextFloats[1] = 0.2F;
                dstValue = -0.014F;
                subValue = 0.95F;
                allowed = true;
                break;
            case DANCE:
                float thirdValue = dist * 0.42F;
                x = Math.abs(Mth.sin(thirdValue)) * 0.055F;
                nextValue = Mth.sin(thirdValue) * 0.16F;
                prevValue = Mth.sin(dist * 0.21F) * 0.45F;
                tmpValue = 1.0F - Math.abs(Mth.sin(thirdValue)) * 0.05F;
                nextFloats[0] = 0.35F + Math.max(0.0F, Mth.sin(thirdValue)) * 1.05F;
                nextFloats[1] = 0.35F + Math.max(0.0F, -Mth.sin(thirdValue)) * 1.05F;
                prevFloats[0] = prevFloats[1] = -0.3F;

                for (int j = 0; j < 4; j++) {
                    floats[j] = Mth.sin(thirdValue + j * (float) Math.PI * 0.5F) * 0.35F;
                    otherFloats[j] = Mth.cos(thirdValue + j * (float) Math.PI * 0.5F) * 0.1F;
                }

                subValue = 1.0F;
                flag = true;
                done = true;
                ok = true;
                break;
            case COFFEE:
                x = Mth.sin(dist * 0.06F) * 0.004F;
                otherValue = 0.03F;
                nextFloats[0] = 0.05F;
                nextFloats[1] = 0.95F;
                prevFloats[1] = -0.75F;
                subValue = 0.85F;
                dstValue = 0.006F;
                otherFlag = true;
                break;
            case ROBOT:
                float extraValue = coord * 0.35F;
                float innerValue = 0.5F + 0.5F * Mth.sin(extraValue * 2.0F);
                tmpValue = 1.0F + innerValue * 0.02F;
                altValue = 1.0F - innerValue * 0.01F;
                prevValue = Mth.sin(extraValue) * 0.3F;
                nextFloats[0] = nextFloats[1] = 1.25F;
                prevFloats[0] = prevFloats[1] = -1.35F;
                floats[0] = floats[3] = Mth.sin(extraValue * 2.0F) * 0.1F;
                floats[1] = floats[2] = -Mth.sin(extraValue * 2.0F) * 0.1F;
                subValue = 1.0F;
                active = true;
                nextFlag = true;
        }

        boolean prevFlag = stage == ClawdState.Stage.WALK
            || stage == ClawdState.Stage.RUN
            || stage == ClawdState.Stage.JUMP
            || stage == ClawdState.Stage.FALL
            || stage == ClawdState.Stage.DANCE
            || stage == ClawdState.Stage.ASLEEP
            || stage == ClawdState.Stage.COFFEE
            || stage == ClawdState.Stage.ROBOT;
        if (!prevFlag && clawdState.running && amount > 0.02F) {
            float outerValue = 0.55F * Math.min(1.0F, amount / 0.12F);
            floats[0] = Mth.sin(weight) * outerValue;
            floats[1] = Mth.sin(weight + (float) Math.PI) * outerValue;
            floats[2] = Mth.sin(weight + (float) Math.PI) * outerValue;
            floats[3] = Mth.sin(weight) * outerValue;
        }

        ArrayList<ClawdRenderState.ColorSpec> list = new ArrayList<>(64);
        Matrix4f matrix = new Matrix4f()
            .translation((float)(offset + y), (float)(factor + x), (float)(ratio + z))
            .rotateY((float)Math.toRadians(-value) + curValue);
        Matrix4f otherMatrix = new Matrix4f(matrix)
            .translate(0.0F, 0.48000002F, 0.0F)
            .rotateX(otherValue)
            .rotateY(prevValue)
            .rotateZ(nextValue)
            .translate(0.0F, -0.48000002F, 0.0F)
            .translate(0.0F, 0.24F, 0.0F)
            .scale(altValue, tmpValue, 1.0F + (1.0F - altValue) * 0.5F)
            .translate(0.0F, -0.24F, 0.0F);
        submitList(list, otherMatrix, -0.3F, 0.24F, -0.215F, 0.3F, 0.72F, 0.215F, -2263205);
        Matrix4f[] matrixs = new Matrix4f[2];

        for (int k = 0; k < 2; k++) {
            float localValue = k == 0 ? -1.0F : 1.0F;
            Matrix4f nextMatrix = new Matrix4f(otherMatrix)
                .translate(localValue * 0.3F, 0.515F, 0.0F)
                .rotateZ(localValue * nextFloats[k])
                .rotateX(prevFloats[k])
                .translate(-localValue * 0.3F, -0.515F, 0.0F);
            matrixs[k] = nextMatrix;
            float cachedValue = Math.min(localValue * 0.3F, localValue * 0.445F);
            float activeValue = Math.max(localValue * 0.3F, localValue * 0.445F);
            submitList(list, nextMatrix, cachedValue, 0.325F, -0.085F, activeValue, 0.515F, 0.085F, -2263205);
        }

        for (int idx = 0; idx < 4; idx++) {
            float targetValue = FLOATS[idx];
            float resultValue = FLOATS_VALUE[idx];
            Matrix4f prevMatrix = new Matrix4f(matrix).translate(targetValue, 0.24F, resultValue).rotateX(floats[idx]).rotateZ(otherFloats[idx]).translate(-targetValue, -0.24F, -resultValue);
            submitList(list, prevMatrix, targetValue - 0.041F, 0.0F, resultValue - 0.05F, targetValue + 0.041F, 0.24F, resultValue + 0.05F, -2263205);
        }

        registerList(list, otherMatrix, subValue, srcValue, dstValue, flag, active);
        if (done) {
            configureList(list, otherMatrix);
        }

        if (matched) {
            resetList(list, matrixs[1]);
        }

        if (otherFlag) {
            clearList(list, matrixs[1], dist);
        }

        if (nextFlag) {
            syncList(list, otherMatrix);
        }

        if (clawdState.running) {
            float entryValue = stage == ClawdState.Stage.ASLEEP ? 0.88F : 1.0F;
            list.add(
                new ClawdRenderState.ColorSpec(
                    new Vec3(offset, factor + 0.015, ratio), new Vec3(1.0, 0.0, 0.0), new Vec3(0.0, 0.0, 1.0), 0.3F * entryValue, 0.22F * entryValue, 1711276032
                )
            );
        }

        if (enabled) {
            drawList(list, offset, factor, ratio, dist, scale);
        }

        if (valid) {
            updateList(list, offset, factor, ratio, dist, scale);
        }

        if (ready) {
            renderList(list, offset, factor, ratio, dist, scale);
        }

        if (allowed) {
            prepareList(list, offset, factor, ratio, dist, scale);
        }

        if (ok) {
            trackList(list, offset, factor, ratio, dist, scale);
        }

        if (found) {
            flushList(list, offset, factor, ratio, coord);
        }

        return list;
    }

    private ClawdRenderState() {
    }

    private static float measure(float value, float delta) {
        float alpha = value % delta;
        if (alpha < 2.0F) {
            return 1.0F - alpha * 0.5F;
        } else {
            return alpha < 4.0F ? (alpha - 2.0F) * 0.5F : 1.0F;
        }
    }

    private static void dispatchList(List<ClawdRenderState.ColorSpec> colorSpecList, Vector3f vec, Vector3f otherVec, Vector3f nextVec, Vector3f prevVec, int count) {
        Vector3f curVec = new Vector3f(vec).add(otherVec).add(nextVec).add(prevVec).mul(0.25F);
        Vector3f tmpVec = new Vector3f(otherVec).sub(vec);
        Vector3f altVec = new Vector3f(prevVec).sub(vec);
        float value = tmpVec.length() * 0.5F;
        float delta = altVec.length() * 0.5F;
        if (!(value < 1.0E-5F) && !(delta < 1.0E-5F)) {
            tmpVec.normalize();
            altVec.normalize();
            colorSpecList.add(
                new ClawdRenderState.ColorSpec(
                    new Vec3(curVec.x, curVec.y, curVec.z), new Vec3(tmpVec.x, tmpVec.y, tmpVec.z), new Vec3(altVec.x, altVec.y, altVec.z), value, delta, count
                )
            );
        }
    }

    private static void trackList(List<ClawdRenderState.ColorSpec> colorSpecList, double value, double delta, double alpha, float scale, float offset) {
        for (int i = 0; i < 2; i++) {
            float factor = i == 0 ? -1.0F : 1.0F;
            float ratio = 0.95F + Mth.sin(scale * 0.35F + i * (float) Math.PI) * 0.04F;
            Matrix4f matrix = resolveMatrix4f(value, delta, alpha, offset);
            float dist = factor * (0.38F + Mth.sin(scale * 0.2F + i) * 0.03F);
            processList(colorSpecList, matrix, dist, ratio, 0.0F, 0.008F, 0.045F, 0.0F, -8608560);
            processList(colorSpecList, matrix, dist - 0.016F, ratio - 0.038F, 0.0F, 0.02F, 0.014F, -0.3F, -8608560);
            processList(colorSpecList, matrix, dist + 0.014F, ratio + 0.04F, 0.0F, 0.018F, 0.01F, -0.6F, -8608560);
        }
    }

    private static void drawList(List<ClawdRenderState.ColorSpec> colorSpecList, double value, double delta, double alpha, float scale, float offset) {
        Matrix4f matrix = resolveMatrix4f(value, delta + 0.92, alpha, offset);

        for (int i = 0; i < 3; i++) {
            float factor = Mth.sin(scale * 0.22F + i * 0.9F) * 0.02F;
            processList(colorSpecList, matrix, (i - 1) * 0.075F, factor, 0.0F, 0.018F, 0.018F, 0.0F, -2263205);
        }
    }

    private static void updateList(List<ClawdRenderState.ColorSpec> colorSpecList, double value, double delta, double alpha, float scale, float offset) {
        float factor = scale * 0.1F % 2.0F;
        handleList(colorSpecList, resolveMatrix4f(value, delta, alpha, offset), 0.22F + factor * 0.03F, 0.88F + factor * 0.05F, 0.055F, -2263205);
        handleList(colorSpecList, resolveMatrix4f(value, delta, alpha, offset), 0.34F + factor * 0.02F, 1.02F + factor * 0.04F, 0.04F, -2263205);
    }

    private static void submitList(
        List<ClawdRenderState.ColorSpec> colorSpecList, Matrix4f matrix, float value, float delta, float alpha, float scale, float offset, float factor, int count
    ) {
        Vector3f vec = resolveVector3f(matrix, value, delta, alpha);
        Vector3f otherVec = resolveVector3f(matrix, scale, delta, alpha);
        Vector3f nextVec = resolveVector3f(matrix, scale, offset, alpha);
        Vector3f prevVec = resolveVector3f(matrix, value, offset, alpha);
        Vector3f curVec = resolveVector3f(matrix, value, delta, factor);
        Vector3f tmpVec = resolveVector3f(matrix, scale, delta, factor);
        Vector3f altVec = resolveVector3f(matrix, scale, offset, factor);
        Vector3f subVec = resolveVector3f(matrix, value, offset, factor);
        dispatchList(colorSpecList, vec, otherVec, nextVec, prevVec, calculate(count, 0.76F));
        dispatchList(colorSpecList, curVec, tmpVec, altVec, subVec, calculate(count, 1.0F));
        dispatchList(colorSpecList, prevVec, nextVec, altVec, subVec, calculate(count, 1.12F));
        dispatchList(colorSpecList, vec, otherVec, tmpVec, curVec, calculate(count, 0.6F));
        dispatchList(colorSpecList, vec, curVec, subVec, prevVec, calculate(count, 0.86F));
        dispatchList(colorSpecList, otherVec, nextVec, altVec, tmpVec, calculate(count, 0.86F));
    }

    private static void flushList(List<ClawdRenderState.ColorSpec> colorSpecList, double value, double delta, double alpha, float scale) {
        int[] ints = new int[]{-8608560, -3640430, -2260127, -523, -9878611};

        for (int i = 0; i < 18; i++) {
            float offset = (scale * 0.03F + i * 0.217F) % 1.0F;
            float factor = i * 2.399F + scale * 0.05F;
            float ratio = 0.3F + i % 4 * 0.07F;
            float dist = Mth.cos(factor) * ratio;
            float coord = Mth.sin(factor) * ratio * 0.7F;
            float amount = 1.15F - offset * 0.85F + Mth.sin(scale * 0.2F + i) * 0.02F;
            Matrix4f matrix = new Matrix4f()
                .translation((float)(value + dist), (float)(delta + amount), (float)(alpha + coord))
                .rotateY(factor * 2.0F)
                .rotateX(scale * 0.15F + i);
            submitList(colorSpecList, matrix, -0.014F, -0.014F, -0.014F, 0.014F, 0.014F, 0.014F, ints[i % ints.length]);
        }
    }

    private static void resetList(List<ClawdRenderState.ColorSpec> colorSpecList, Matrix4f matrix) {
        Matrix4f otherMatrix = new Matrix4f(matrix).translate(0.435F, 0.36F, 0.0F).rotateX(-0.35F).rotateZ(0.25F);
        submitList(colorSpecList, otherMatrix, -0.016F, -0.11F, -0.016F, 0.016F, 0.11F, 0.016F, -14276564);
        submitList(colorSpecList, otherMatrix, -0.062F, 0.075F, -0.02F, 0.062F, 0.135F, 0.02F, -12828859);
        submitList(colorSpecList, otherMatrix, -0.03F, 0.035F, -0.014F, 0.03F, 0.085F, 0.014F, -14276564);
    }

    private static void processList(
        List<ClawdRenderState.ColorSpec> colorSpecList, Matrix4f matrix, float value, float delta, float alpha, float scale, float offset, float factor, int count
    ) {
        float ratio = Mth.cos(factor);
        float dist = Mth.sin(factor);
        Vector3f vec = new Vector3f(value, delta, alpha);
        Vector3f otherVec = new Vector3f(ratio, dist, 0.0F).mul(scale);
        Vector3f nextVec = new Vector3f(-dist, ratio, 0.0F).mul(offset);
        Vector3f prevVec = new Vector3f(vec).add(otherVec).add(nextVec);
        Vector3f curVec = new Vector3f(vec).sub(otherVec).add(nextVec);
        Vector3f tmpVec = new Vector3f(vec).sub(otherVec).sub(nextVec);
        Vector3f altVec = new Vector3f(vec).add(otherVec).sub(nextVec);
        dispatchList(colorSpecList, matrix.transformPosition(prevVec), matrix.transformPosition(curVec), matrix.transformPosition(tmpVec), matrix.transformPosition(altVec), count);
    }

    record ColorSpec(Vec3 center, Vec3 axis, Vec3 normal, double halfLength, double halfWidth, int color) {
    }
}
