#version 330

// 核心参数
#define EDGE_BRIGHT 1.5              // 核心亮度
#define EDGE_WIDTH 1.0               // 硬边宽度
#define MIN_BRIGHT 0.15              // 边缘最低亮度
#define ALPHA_FALLOFF 0.6            // 透明度
#define GRADIENT_SCALE_FACTOR 0.5    // 渐变强度缩放系数（控制整体强度，越小越平缓）

uniform sampler2D DiffuseSampler;
in vec2 texCoord;
in vec2 oneTexel;

uniform int RenderMode;
uniform float FillOpacity;
uniform float GLOW_RANGE;
uniform float GLOW_GRADIENT_STRENGTH; // 渐变强度（0.0~5.0，调节平滑）
uniform float STEP; // 渐变强度（0.0~5.0，调节平滑）

out vec4 fragColor;

// 平滑渐变计算：优化幂次曲线，避免强度突变
float getGradientBrightness(float dist) {
    // 核心优化：增加缩放系数，让参数调节更线性
    float power = GLOW_GRADIENT_STRENGTH * GRADIENT_SCALE_FACTOR;
    // 保底最小值，避免power为0导致渐变失效
    power = max(power, 0.1);

    // 归一化距离（限制在0~1）
    float normalizedDist = clamp(dist / GLOW_RANGE, 0.0, 1.0);
    // 平滑幂次衰减：在基础幂次上叠加轻微的线性过渡，避免突变
    float gradient = pow(1.0 - normalizedDist, power) * (1.0 - 0.1 * normalizedDist);

    return EDGE_BRIGHT * gradient;
}

void main() {
    vec4 current = texture(DiffuseSampler, texCoord);

    // 本体渲染
    if (current.a > 0.05) {
        if (RenderMode == 1) discard;
        fragColor = vec4(current.rgb * 1.1, current.a * FillOpacity);
        return;
    }
    if (RenderMode == 0) discard;

    // 高性能采样：步长3像素+找最近点
    float closestDist = 999.0;
    vec4 glowCol = vec4(0.0);

    for (float x = -GLOW_RANGE; x <= GLOW_RANGE; x += STEP) {
        for (float y = -GLOW_RANGE; y <= GLOW_RANGE; y += STEP) {
            vec2 offset = vec2(x, y) * oneTexel;
            vec4 samp = texture(DiffuseSampler, texCoord + offset);

            if (samp.a > 0.05) {
                float dist = sqrt(x*x + y*y);
                if (dist < closestDist) {
                    closestDist = dist;
                    glowCol = samp;
                }
            }
        }
    }

    if (closestDist > GLOW_RANGE) {
        fragColor = vec4(0.0);
        return;
    }

    // 平滑渐变逻辑
    float bright = 0.0;
    if (closestDist <= EDGE_WIDTH) {
        bright = EDGE_BRIGHT;
    } else {
        bright = getGradientBrightness(closestDist);
        bright = max(bright, MIN_BRIGHT);
    }

    // 透明度也做平滑处理：弱化强度联动，避免过度变化
    float alphaRatio = pow(1.0 - (closestDist / GLOW_RANGE), GLOW_GRADIENT_STRENGTH * GRADIENT_SCALE_FACTOR * 0.8);
    float alpha = bright * alphaRatio * ALPHA_FALLOFF;
    alpha = max(alpha, 0.1);

    fragColor = vec4(glowCol.rgb * bright * 1.1, alpha);
}