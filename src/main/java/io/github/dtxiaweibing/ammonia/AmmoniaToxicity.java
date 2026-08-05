package io.github.dtxiaweibing.ammonia;

/**
 * 氨氮毒性计算（养虾水质调控经验标准）
 * 源逻辑来自养殖场动态水质调控板 (help.html page-2)。
 */
public class AmmoniaToxicity {

    private AmmoniaToxicity() {}

    /**
     * 氨的电离平衡常数 pKa。
     * 公式：pKa = 0.09018 + 2729.92 / (T + 273.15)
     */
    public static double calcPKa(double tempC) {
        return 0.09018 + 2729.92 / (tempC + 273.15);
    }

    /**
     * 游离氨 (NH3) 浓度 (mg/L)。
     * 公式：NH3 = 总氨氮(TAN) / (10^(pKa - pH) + 1)
     *
     * @param ph     pH 值
     * @param tempC  温度 (℃)
     * @param tan    总氨氮浓度 (mg/L)
     * @return 非离子氨浓度 (mg/L)
     */
    public static double calcNH3(double ph, double tempC, double tan) {
        double pKa = calcPKa(tempC);
        double ratio = Math.pow(10, pKa - ph) + 1;
        return tan / ratio;
    }

    /**
     * 盐度修正系数。
     * 养虾经验标准：
     *   {@code sal < 5‰}  → 0.45
     *   {@code sal < 10‰} → 0.65
     *   {@code sal < 20‰} → 0.85
     *   {@code sal ≥ 20‰}  → 1.0
     *
     * @param sal 盐度 (‰)
     * @return 盐度修正系数
     */
    public static double getSalinityFactor(double sal) {
        if (sal < 5) return 0.45;
        if (sal < 10) return 0.65;
        if (sal < 20) return 0.85;
        return 1.0;
    }

    /**
     * 基础安全 NH3 阈值 (mg/L)，按养殖天数分段线性插值：
     *   1~15天  → 0.05
     *   16~45天 → 0.05→0.20 线性
     *   46~60天 → 0.20→0.35 线性
     *   >60天   → 0.35
     *
     * @param day 养殖天数 (1 起)
     * @return 基础安全 NH3 阈值 (mg/L)
     */
    public static double getBaseSafeNH3(int day) {
        if (day <= 15) return 0.05;
        if (day <= 45) {
            double t = (day - 15) / 30.0;
            return round3(0.05 + t * (0.20 - 0.05));
        }
        if (day <= 60) {
            double t = (day - 45) / 15.0;
            return round3(0.20 + t * (0.35 - 0.20));
        }
        return 0.35;
    }

    /**
     * 最终安全 NH3 阈值 (mg/L) = 基础阈值 × 盐度系数。
     *
     * @param salinity 盐度 (‰)
     * @param day      养殖天数
     * @return 最终安全 NH3 阈值 (mg/L)
     */
    public static double getFinalSafeNH3(double salinity, int day) {
        return getBaseSafeNH3(day) * getSalinityFactor(salinity);
    }

    /**
     * 温度养殖建议。
     *
     * @param tempC 温度 (℃)
     * @return 建议字符串；正常范围返回空串
     */
    public static String getTempAdvice(double tempC) {
        if (tempC > 32) return "\uD83C\uDF21\uFE0F 温度 " + String.format("%.1f", tempC) + "℃：加大增氧、遮阳、加深水位";
        if (tempC < 22) return "\u2744\uFE0F 温度 " + String.format("%.1f", tempC) + "℃：请加温至22℃以上";
        return "";
    }

    /**
     * pH 养殖建议。
     *
     * @param ph pH 值
     * @return 建议字符串；正常范围返回空串
     */
    public static String getPhAdvice(double ph) {
        if (ph >= 9.0) return "\uD83E\uDDEA pH " + String.format("%.2f", ph) + "：遮光+芽孢光合+乳酸菌100斤/亩";
        if (ph >= 8.8) return "\uD83E\uDDEA pH " + String.format("%.2f", ph) + "：遮光+芽孢光合+乳酸菌50斤/亩";
        if (ph >= 8.7) return "\uD83E\uDDEA pH " + String.format("%.2f", ph) + "：遮光控藻";
        if (ph <= 8.0) return "\uD83E\uDDEA pH " + String.format("%.2f", ph) + "：泼洒生石灰5-10kg/亩";
        return "";
    }

    /**
     * 游离氨超限建议。
     *
     * @param nh3     当前游离氨 (mg/L)
     * @param safeNh3 安全阈值 (mg/L)
     * @param tan     总氨氮 (mg/L)
     * @param ph      pH 值
     * @return 建议字符串；未超限返回空串
     */
    public static String getNh3Advice(double nh3, double safeNh3, double tan, double ph) {
        if (nh3 > safeNh3) {
            String advice = "\u26A0\uFE0F NH\u2083超：光合菌+红糖，减料增氧";
            if (ph <= 8.0 && tan > 1.0) advice += "，小球藻种+磷酸二氢钾培藻";
            return advice;
        }
        return "";
    }

    private static double round3(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}