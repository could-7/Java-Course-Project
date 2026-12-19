package com.tankarena.ui.vfx;

/** 用于相机抖动和炮管后坐的一维阻尼弹簧。 */
public final class SpringValue {
    private static final double MAX_STEP_SECONDS = 1.0 / 120.0;
    private static final double REST_THRESHOLD = 0.000001;

    private final double stiffness;
    private final double damping;
    private double value;
    private double target;
    private double velocity;

    /**
     * 创建初始位移和速度为零的弹簧。
     * @param stiffness 弹簧刚度，必须为有限正数
     * @param damping 阻尼系数，必须为有限非负数
     * @throws IllegalArgumentException 刚度或阻尼无效
     */
    public SpringValue(double stiffness, double damping) {
        if (!Double.isFinite(stiffness) || stiffness <= 0 || !Double.isFinite(damping) || damping < 0) {
            throw new IllegalArgumentException("弹簧刚度或阻尼无效");
        }
        this.stiffness = stiffness;
        this.damping = damping;
    }

    /**
     * 设置弹簧趋近的目标值。
     * @param target 目标位移
     */
    public void setTarget(double target) {
        this.target = target;
    }

    /**
     * 瞬间将弹簧移到指定位置并停稳。
     * @param value 新位移及目标值
     */
    public void snapTo(double value) {
        this.value = value;
        target = value;
        velocity = 0;
    }

    /**
     * 向弹簧施加一次瞬时速度变化。
     * @param impulse 速度增量
     */
    public void impulse(double impulse) {
        velocity += impulse;
    }

    /**
     * 按经过的时间推进弹簧。
     * @param dt 时间步长，单位为秒，非正或非有限的步长会被忽略
     */
    public void update(double dt) {
        if (!Double.isFinite(dt) || dt <= 0) {
            return;
        }
        int steps = (int) Math.min(120, Math.ceil(dt / MAX_STEP_SECONDS));
        double step = dt / steps;
        for (int index = 0; index < steps; index++) {
            // 以步末位移和速度求弹力，隐式积分在较刚或延迟的帧中也能保持稳定。
            velocity = (velocity - step * stiffness * (value - target))
                    / (1 + step * damping + step * step * stiffness);
            value += velocity * step;
        }
        if (Math.abs(value - target) < REST_THRESHOLD && Math.abs(velocity) < REST_THRESHOLD) {
            snapTo(target);
        }
    }

    /**
     * 获取当前位移。
     * @return 当前位移
     */
    public double getValue() {
        return value;
    }

    /**
     * 获取当前速度。
     * @return 当前速度
     */
    public double getVelocity() {
        return velocity;
    }
}
