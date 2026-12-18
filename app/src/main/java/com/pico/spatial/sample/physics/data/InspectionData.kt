/*
 * Copyright 2025 - 2026 PICO. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.pico.spatial.sample.physics.data

/**
 * 巡检数据模型：内容照搬 FUTURE MAKERS 演示版 v2
 * ((002)配电房巡检助手-demo.html)，一字不改口径。
 *
 * 隐患 id 为 1..12，与演示版 AI 提示词的编号一致；示例场景的预置勾选在
 * 演示版里是 0-based 下标，这里已换算成 id（下标 + 1）。
 * 专属检查的 id 为 101 起，按设备类型分段编号。
 */

/** 风险等级：演示版 v2 的「高 / 中 / 低」。 */
enum class RiskLevel(val label: String) {
    HIGH("高"),
    MEDIUM("中"),
    LOW("低"),
}

/** 12 项隐患清单中的一项（或一项专属检查）。 */
data class HazardItem(
    val id: Int,
    val name: String,
    val risk: RiskLevel,
)

/** 一台待巡检设备（对应演示版 v2 的一个示例场景）。 */
data class InspectionDevice(
    val id: Int,
    val name: String,
    val deviceType: String,
    val location: String,
    val presetChecks: List<Int>,
)

object InspectionCatalog {
    /** 6 类设备：演示版 v2 设备类型下拉框，一字不改。 */
    val DEVICE_TYPES: List<String> =
        listOf(
            "低压配电柜",
            "高压开关柜",
            "变压器",
            "电缆桥架 / 进线柜",
            "电容补偿柜",
            "其他",
        )

    /** 12 项隐患清单：演示版 v2 的 ITEMS 数组，一字不改。 */
    val HAZARDS: List<HazardItem> =
        listOf(
            HazardItem(1, "接线不规范 / 裸露导线", RiskLevel.HIGH),
            HazardItem(2, "端子松动 / 发热变色", RiskLevel.HIGH),
            HazardItem(3, "烧蚀 / 焦糊痕迹", RiskLevel.HIGH),
            HazardItem(4, "锈蚀 / 污损严重", RiskLevel.MEDIUM),
            HazardItem(5, "缺标识 / 标识不清", RiskLevel.MEDIUM),
            HazardItem(6, "仪表、指示灯异常", RiskLevel.MEDIUM),
            HazardItem(7, "柜门损坏 / 密封不良", RiskLevel.MEDIUM),
            HazardItem(8, "接地线缺失 / 不牢", RiskLevel.HIGH),
            HazardItem(9, "柜内杂物 / 通道堵塞", RiskLevel.MEDIUM),
            HazardItem(10, "线缆无套管保护", RiskLevel.MEDIUM),
            HazardItem(11, "电容鼓包 / 渗漏", RiskLevel.HIGH),
            HazardItem(12, "无可见隐患", RiskLevel.LOW),
        )

    /**
     * 专属检查：演示版 v2 的 EXTRA 表，按设备类型取。
     * key 为设备类型；「其他」无专属检查。
     */
    val EXTRA_CHECKS: Map<String, List<HazardItem>> =
        mapOf(
            "低压配电柜" to
                listOf(
                    HazardItem(101, "母排接头发热 / 变色", RiskLevel.HIGH),
                    HazardItem(102, "断路器脱扣指示异常", RiskLevel.MEDIUM),
                    HazardItem(103, "浪涌保护器失效指示", RiskLevel.MEDIUM),
                ),
            "高压开关柜" to
                listOf(
                    HazardItem(111, "带电显示异常", RiskLevel.HIGH),
                    HazardItem(112, "接地刀闸位置异常", RiskLevel.HIGH),
                    HazardItem(113, "操作机构卡涩", RiskLevel.MEDIUM),
                ),
            "变压器" to
                listOf(
                    HazardItem(121, "油位异常 / 油温过高", RiskLevel.HIGH),
                    HazardItem(122, "本体异响 / 振动异常", RiskLevel.MEDIUM),
                    HazardItem(123, "呼吸器硅胶变色失效", RiskLevel.MEDIUM),
                ),
            "电缆桥架 / 进线柜" to
                listOf(
                    HazardItem(131, "电缆封堵缺失", RiskLevel.MEDIUM),
                    HazardItem(132, "电缆标识缺失", RiskLevel.MEDIUM),
                    HazardItem(133, "桥架接地不良", RiskLevel.HIGH),
                ),
            "电容补偿柜" to
                listOf(
                    HazardItem(141, "投切指示异常", RiskLevel.MEDIUM),
                    HazardItem(142, "补偿控制器报警", RiskLevel.MEDIUM),
                    HazardItem(143, "电容器端子过热", RiskLevel.HIGH),
                ),
        )

    /** 4 个示例场景：演示版 v2 的 SAMPLES 数组，预置勾选已换算成隐患 id。 */
    val DEVICES: List<InspectionDevice> =
        listOf(
            InspectionDevice(
                id = 1,
                name = "示例 1：低压配电柜",
                deviceType = "低压配电柜",
                location = "示例：某厂区 1# 配电房",
                presetChecks = listOf(1, 5, 9),
            ),
            InspectionDevice(
                id = 2,
                name = "示例 2：变压器室",
                deviceType = "变压器",
                location = "示例：某商场变压器室",
                presetChecks = listOf(4, 9),
            ),
            InspectionDevice(
                id = 3,
                name = "示例 3：电缆进线柜",
                deviceType = "电缆桥架 / 进线柜",
                location = "示例：某园区电缆进线柜",
                presetChecks = listOf(2, 6, 10),
            ),
            InspectionDevice(
                id = 4,
                name = "示例 4：GFB2 配电柜实拍",
                deviceType = "低压配电柜",
                location = "示例：GFB2 低压配电柜（网上公开产品图，演示用）",
                presetChecks = listOf(5),
            ),
        )

    /** 默认巡检人：演示版 v2 的 inspector 默认值。 */
    const val DEFAULT_INSPECTOR: String = "笨笨哒"

    /** 识别方式（第一阶段只有人工勾选；AI 识别接线是第二阶段）。 */
    const val RECOGNITION_MODE_MANUAL: String = "人工勾选"

    /** 识别方式（AI 识别成功后，演示版 v2 的 aiMode）。 */
    const val RECOGNITION_MODE_AI: String = "AI 识别 + 人工核对"

    /** 识别方式（AI 调用失败后，演示版 v2 的 aiMode）。 */
    const val RECOGNITION_MODE_AI_FAILED: String = "人工勾选（AI 未接通）"

    /**
     * 隐患建议：演示版 v2 的 genReport 规则。
     * 高风险先停电复查再处理；中、低风险列入整改清单、复查留档。
     */
    fun adviceFor(risk: RiskLevel): String =
        when (risk) {
            RiskLevel.HIGH -> "先停电复查再处理"
            RiskLevel.MEDIUM, RiskLevel.LOW -> "列入整改清单、复查留档"
        }

    /**
     * 总体结论：演示版 v2 的 genReport 规则。
     * 有高风险建议尽快复查；只有中低风险为一般隐患；无隐患为未发现可见隐患。
     */
    fun overallConclusion(highCount: Int, totalCount: Int): String =
        when {
            highCount > 0 -> "建议尽快复查"
            totalCount > 0 -> "一般隐患，建议整改"
            else -> "未发现可见隐患"
        }

    fun hazardById(id: Int): HazardItem? = HAZARDS.find { it.id == id }

    fun extraChecksFor(deviceType: String?): List<HazardItem> =
        if (deviceType == null) emptyList() else EXTRA_CHECKS[deviceType] ?: emptyList()

    /** 报告免责：演示版 v2 的报告末尾，一字不改。 */
    const val REPORT_DISCLAIMER: String =
        "本报告由巡检助手辅助生成，不构成电气安全鉴定；正式巡检结论以持证电工现场检测为准。"

    /** 页面免责：演示版 v2 页面底部的免责，一字不改。 */
    const val PAGE_DISCLAIMER: String =
        "本演示按勾选内容生成建议，不构成电气安全鉴定；正式巡检结论以持证电工现场检测为准。"
}
