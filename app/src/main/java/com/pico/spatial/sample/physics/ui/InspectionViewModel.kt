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
package com.pico.spatial.sample.physics.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.pico.spatial.sample.physics.data.AiFound
import com.pico.spatial.sample.physics.data.AiRecognition
import com.pico.spatial.sample.physics.data.HazardItem
import com.pico.spatial.sample.physics.data.InspectionCatalog
import com.pico.spatial.sample.physics.data.InspectionDevice
import com.pico.spatial.sample.physics.data.RiskLevel
import com.pico.spatial.sample.physics.data.SamplePhoto
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * 巡检状态管理（路线一第一、二阶段）。
 *
 * 第一阶段：选一台设备进入巡检，勾选集自动载入该设备的预置勾选
 * （演示版 v2 的示例场景）；切设备时勾选集随之重置。
 *
 * 第二阶段（Run #31）：位置与巡检人可编辑；隐患登记与报告生成；
 * AI 识别接线（Agnes agnes-3.0-flash，提示词与演示版 v2 相同）。
 * API Key 由使用者在设备上现填，只放内存，不写仓库、不落盘。
 */
class InspectionViewModel : ViewModel() {
    val devices: List<InspectionDevice> = InspectionCatalog.DEVICES

    val selectedDevice = mutableStateOf<InspectionDevice?>(devices.firstOrNull())

    val checkedHazards = mutableStateOf<Set<Int>>(
        selectedDevice.value?.presetChecks?.toSet() ?: emptySet(),
    )

    val checkedExtras = mutableStateOf<Set<Int>>(emptySet())

    /** 位置：第二阶段起可编辑；切设备时回到该设备的位置（演示版 v2 的示例行为）。 */
    val location = mutableStateOf(selectedDevice.value?.location ?: "")

    /** 巡检人：第二阶段起可编辑；切设备时不重置（演示版 v2 的行为）。 */
    val inspector = mutableStateOf(InspectionCatalog.DEFAULT_INSPECTOR)

    /** API Key：使用者在设备上现填，只放内存，不写仓库、不落盘。 */
    val apiKey = mutableStateOf("")

    /** AI 识别状态文案（演示版 v2 的 aiStatus）。 */
    val aiStatus = mutableStateOf("")

    /** AI 给每项隐患的备注：id -> " AI：依据（置信度 n%）"（演示版 v2 的 applyAI）。 */
    val aiNotes = mutableStateOf<Map<Int, String>>(emptyMap())

    /** 识别方式（演示版 v2 的 aiMode）。 */
    val recognitionMode = mutableStateOf(InspectionCatalog.RECOGNITION_MODE_MANUAL)

    /** 本次生成的巡检报告文本（空表示尚未生成）。 */
    val reportText = mutableStateOf("")

    /** AI 是否在调用中（防重复点击）。 */
    val aiRunning = mutableStateOf(false)

    /** 是否打开 3D 配电房视图（路线二，主窗口“3D 配电房”入口控制）。 */
    val showRoom3d = mutableStateOf(false)

    fun selectDevice(device: InspectionDevice) {
        selectedDevice.value = device
        checkedHazards.value = device.presetChecks.toSet()
        checkedExtras.value = emptySet()
        location.value = device.location
        clearAiState()
    }

    /** 清空 AI 相关状态（识别备注、识别方式、状态文案、已生成的报告）。 */
    private fun clearAiState() {
        aiNotes.value = emptyMap()
        recognitionMode.value = InspectionCatalog.RECOGNITION_MODE_MANUAL
        aiStatus.value = ""
        reportText.value = ""
    }

    /**
     * 勾选隐患：12 号“无可见隐患”与其他隐患互斥。
     * 勾 12 号时只留 12 号；勾其他项时先去掉 12 号。
     */
    fun toggleHazard(id: Int) {
        val current = checkedHazards.value
        checkedHazards.value =
            if (id == NO_VISIBLE_HAZARD_ID) {
                if (current.contains(id)) current - id else setOf(id)
            } else {
                val withoutNoHazard = current - NO_VISIBLE_HAZARD_ID
                if (withoutNoHazard.contains(id)) withoutNoHazard - id else withoutNoHazard + id
            }
    }

    fun toggleExtra(id: Int) {
        val current = checkedExtras.value
        checkedExtras.value = if (current.contains(id)) current - id else current + id
    }

    fun resetToPreset() {
        val device = selectedDevice.value ?: return
        checkedHazards.value = device.presetChecks.toSet()
        checkedExtras.value = emptySet()
        clearAiState()
    }

    fun clearChecks() {
        checkedHazards.value = emptySet()
        checkedExtras.value = emptySet()
        clearAiState()
    }

    fun extraChecksForCurrentDevice(): List<HazardItem> =
        InspectionCatalog.extraChecksFor(selectedDevice.value?.deviceType)

    private fun riskOf(id: Int): RiskLevel? =
        InspectionCatalog.hazardById(id)?.risk
            ?: InspectionCatalog.EXTRA_CHECKS.values.flatten().find { it.id == id }?.risk

    val highCount: Int
        get() =
            checkedHazards.value.count { riskOf(it) == RiskLevel.HIGH } +
                checkedExtras.value.count { riskOf(it) == RiskLevel.HIGH }

    val mediumCount: Int
        get() =
            checkedHazards.value.count { riskOf(it) == RiskLevel.MEDIUM } +
                checkedExtras.value.count { riskOf(it) == RiskLevel.MEDIUM }

    /** 隐患数：12 号“无可见隐患”不计入（只勾 12 号时为 0 项）。 */
    val totalCount: Int
        get() =
            (checkedHazards.value - NO_VISIBLE_HAZARD_ID).size + checkedExtras.value.size

    /** 只有示例 4（GFB2 配电柜实拍）自带照片，AI 识别只能用它（演示版 v2 同理）。 */
    val hasPhoto: Boolean
        get() = selectedDevice.value?.id == 4

    fun clearApiKey() {
        apiKey.value = ""
    }

    /**
     * AI 识别：演示版 v2 的 callAI 流程。
     * 无 Key 时提示粘贴 Key；无照片时提示先选示例 4；调用失败回落到
     * 人工勾选（演示版 v2 相同），功能不断。
     */
    fun runAiRecognition() {
        if (aiRunning.value) return
        val key = apiKey.value.trim()
        if (key.isEmpty()) {
            aiStatus.value = "请先粘贴 API Key（从 Agnes 控制台复制）。"
            return
        }
        if (!hasPhoto) {
            aiStatus.value = "请先选择示例 4（GFB2 配电柜实拍）再点 AI 识别。"
            return
        }
        aiRunning.value = true
        aiStatus.value = "AI 正在看图…"
        val deviceAtStart = selectedDevice.value
        AiRecognition.recognize(key, SamplePhoto.GFB2_DATA_URI) { found, error ->
            aiRunning.value = false
            if (selectedDevice.value != deviceAtStart) {
                aiStatus.value = "识别期间已切换设备，本次结果已丢弃，请重新识别。"
                return@recognize
            }
            if (error != null || found == null) {
                aiStatus.value = "AI 调用失败（${error ?: "未知错误"}），已回落到人工勾选模式，可继续出报告。"
                recognitionMode.value = InspectionCatalog.RECOGNITION_MODE_AI_FAILED
                return@recognize
            }
            applyAiFound(found)
            aiStatus.value = "AI 识别完成：检出 ${found.size} 项，已自动勾选，请人工核对。"
            recognitionMode.value = InspectionCatalog.RECOGNITION_MODE_AI
        }
    }

    /**
     * 演示版 v2 的 applyAI：一项且 id 为 12（无可见隐患）时勾选集替换为只含 12；
     * 否则逐项勾选（跳过 12），并在每项后附 AI 备注与置信度。
     * AI 只针对 12 项主清单（提示词里只有这 12 项），专属检查不参与。
     */
    private fun applyAiFound(found: List<AiFound>) {
        aiNotes.value = emptyMap()
        if (found.size == 1 && found[0].id == NO_VISIBLE_HAZARD_ID) {
            checkedHazards.value = setOf(NO_VISIBLE_HAZARD_ID)
            return
        }
        val notes = mutableMapOf<Int, String>()
        var hazards = checkedHazards.value - NO_VISIBLE_HAZARD_ID
        for (item in found) {
            if (item.id == NO_VISIBLE_HAZARD_ID) continue
            if (item.id in 1..12) {
                hazards = hazards + item.id
                val percent = (item.confidence * 100).roundToInt()
                notes[item.id] = " AI：${item.note}（置信度 $percent%）"
            }
        }
        checkedHazards.value = hazards
        aiNotes.value = notes
    }

    /** 已勾选的隐患（含专属检查），按清单顺序，用于隐患登记与报告；12 号不计入。 */
    fun checkedItems(): List<HazardItem> {
        val all = InspectionCatalog.HAZARDS + InspectionCatalog.EXTRA_CHECKS.values.flatten()
        val checked = checkedHazards.value + checkedExtras.value
        return all.filter { checked.contains(it.id) && it.id != NO_VISIBLE_HAZARD_ID }
    }

    /**
     * 生成巡检报告：照搬演示版 v2 的 genReport，一字不改口径。
     * 标题、五节结构、建议文案、签字栏与免责声明与演示版一致。
     */
    fun generateReport() {
        val now = LocalDate.now()
        val date = "${now.year}年${now.monthValue}月${now.dayOfMonth}日"
        val device = selectedDevice.value
        val items = checkedItems()
        val hi = items.count { it.risk == RiskLevel.HIGH }
        val mid = items.count { it.risk == RiskLevel.MEDIUM }
        val level = InspectionCatalog.overallConclusion(hi, items.size)
        val photoText = if (hasPhoto) "演示示例照片 1 张" else "未上传（示例演示）"
        val photoInfo = if (hasPhoto) "演示示例照片（GFB2 公开产品图）" else "未上传照片"
        val text = buildString {
            append("配电房电气安全隐患排查报告（演示版）\n")
            append("\n一、基本信息\n")
            append("巡检日期：$date\n巡检人：${inspector.value.ifBlank { "—" }}")
            append("\n设备：${device?.deviceType ?: "—"}\n位置：${location.value.ifBlank { "—" }}")
            append("\n照片：$photoText")
            append("\n识别方式：${recognitionMode.value}")
            append("\n\n二、隐患清单表\n")
            if (items.isNotEmpty()) {
                append("序号 | 隐患内容 | 风险等级 | 建议\n")
                items.forEachIndexed { index, item ->
                    append("${index + 1} | ${item.name} | ${item.risk.label}风险 | ${InspectionCatalog.adviceFor(item.risk)}\n")
                }
            } else {
                append("无可见隐患。\n")
            }
            append("\n三、照片页\n照片来源：$photoInfo。打印时附照片页。\n")
            append("\n四、总体结论\n$level。发现隐患 ${items.size} 项（高风险 $hi 项，中风险 $mid 项）。\n建议：高风险项先停电复查再处理；中风险项列入整改清单、复查留档。\n")
            append("\n五、签字确认\n巡检人（签字）：______  日期：______\n复查人（签字）：______  日期：______\n")
            append("\n免责：${InspectionCatalog.REPORT_DISCLAIMER}")
        }
        reportText.value = text
    }
}

/** 12 号隐患“无可见隐患”：与其他隐患互斥，且不计入隐患数。 */
private const val NO_VISIBLE_HAZARD_ID = 12
