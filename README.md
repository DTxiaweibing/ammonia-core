# ammonia-core

水产养殖氨氮毒性计算库（纯 Java，零依赖）

面向对虾/水产养殖的 **游离氨（NH₃）毒性计算**、**安全阈值曲线** 与 **养殖建议**。逻辑源自实际养殖场"动态水质调控板"经验标准。

[![Maven Central](https://img.shields.io/maven-central/v/io.github.dtxiaweibing/ammonia-core)](https://search.maven.org/artifact/io.github.dtxiaweibing/ammonia-core)

## 特性

- 纯 Java 8+，无任何第三方依赖
- 游离氨浓度计算（基于 pH、温度、总氨氮 TAN）
- 安全阈值曲线：按养殖天数分段线性 + 盐度修正系数
- 养殖建议：温度 / pH / 游离氨超限自动提示
- 养虾水质监控可直接接入

## 安装

Maven：

```xml
<dependency>
    <groupId>io.github.dtxiaweibing</groupId>
    <artifactId>ammonia-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

Gradle：

```groovy
implementation 'io.github.dtxiaweibing:ammonia-core:1.0.0'
```

## 使用

```java
import io.github.dtxiaweibing.ammonia.AmmoniaToxicity;

double ph = 8.2;
double tempC = 28.0;
double tan = 0.50;    // 总氨氮 mg/L
int day = 30;         // 养殖天数
double salinity = 20.0; // 盐度 ‰

// 游离氨浓度
double nh3 = AmmoniaToxicity.calcNH3(ph, tempC, tan);
// → 约 0.021 mg/L

// 安全阈值（30天、盐度20‰）
double safe = AmmoniaToxicity.getFinalSafeNH3(salinity, day);
// → 0.20 mg/L

// 超限判断 + 建议
if (nh3 > safe) {
    String advice = AmmoniaToxicity.getNh3Advice(nh3, safe, tan, ph);
    System.out.println(advice); // "⚠️ NH₃超：光合菌+红糖，减料增氧..."
}

// 温度和 pH 建议
System.out.println(AmmoniaToxicity.getTempAdvice(33.0)); // 温度>32℃ 提示
System.out.println(AmmoniaToxicity.getPhAdvice(8.9));    // pH≥8.8 提示
```

## API

| 方法 | 说明 |
|---|---|
| `calcPKa(tempC)` | 氨电离平衡常数 pKa |
| `calcNH3(ph, tempC, tan)` | 游离氨浓度 (mg/L) |
| `getSalinityFactor(sal)` | 盐度修正系数 |
| `getBaseSafeNH3(day)` | 基础安全阈值 (mg/L) |
| `getFinalSafeNH3(salinity, day)` | 最终安全阈值 |
| `getTempAdvice(tempC)` | 温度养殖建议（正常返回空串） |
| `getPhAdvice(ph)` | pH 养殖建议（正常返回空串） |
| `getNh3Advice(nh3, safeNh3, tan, ph)` | 游离氨超限建议 |

## 安全阈值曲线（基础安全 NH₃）

| 养殖天数 | 基础安全阈值 (mg/L) |
|---|---|
| 1 ~ 15 天 | 0.05 |
| 16 ~ 45 天 | 0.05 → 0.20 线性插值 |
| 46 ~ 60 天 | 0.20 → 0.35 线性插值 |
| > 60 天 | 0.35 |

最终阈值 = 基础阈值 × 盐度系数。该曲线为养虾经验标准，用于日常水质监控参考。

## License

Apache-2.0