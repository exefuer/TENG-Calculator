package com.tengwear.calculator.widget

import com.exefuer.wearlauncher.widgetapi.WatchWidgetProvider
import com.exefuer.wearlauncher.widgetapi.WidgetContent
import com.exefuer.wearlauncher.widgetapi.WidgetProviderInfo
import com.exefuer.wearlauncher.widgetapi.widgetContent
import com.exefuer.wearlauncher.widgetapi.widgetInfo
import com.tengwear.calculator.logic.RecentFeatures
import com.tengwear.calculator.ui.ExtensionItems

/**
 * 腕启小组件：显示最近使用的 3 个功能。
 *
 * 约定：
 * - 回调运行在 binder 线程池，RecentFeatures 内部已加锁；
 * - 目标 MainActivity 必须 exported（已在 manifest 中声明）；
 * - 返回 open 时把卡片内容一起返回，避免宿主闪空。
 */
class RecentFeaturesWidgetService : WatchWidgetProvider() {

    override fun onInfo(): WidgetProviderInfo = widgetInfo {
        widget(
            id = RecentFeatures.WIDGET_ID,
            title = "最近使用",
            icon = "res:drawable/ic_launcher",
            background = "color:#111318",
            refreshSeconds = 30
        )
    }

    override fun onContent(widgetId: String): WidgetContent =
        if (widgetId == RecentFeatures.WIDGET_ID) {
            buildContent()
        } else {
            widgetContent { fail("未知组件：$widgetId") }
        }

    override fun onEvent(widgetId: String, eventId: String): WidgetContent? {
        if (widgetId != RecentFeatures.WIDGET_ID) return null

        if (eventId == EVENT_OPEN_APP) {
            return buildContent(openApp = true)
        }

        if (!eventId.startsWith(EVENT_OPEN_FEATURE)) return null
        val featureId = eventId.removePrefix(EVENT_OPEN_FEATURE)
        // titleOf 对未知 id 会原样返回，借此过滤非法事件。
        if (ExtensionItems.titleOf(featureId) == featureId) return null

        return buildContent(openFeature = featureId)
    }

    private fun buildContent(
        openFeature: String? = null,
        openApp: Boolean = false
    ): WidgetContent {
        val recent = RecentFeatures.list(this)
            .filter { ExtensionItems.titleOf(it) != it }

        return widgetContent {
            title = "最近使用"

            if (recent.isEmpty()) {
                text("还没有使用记录", muted = false)
                text("使用功能后会自动出现在这里", muted = true)
                row(EVENT_OPEN_APP, "打开计算器", "›")
            } else {
                recent.forEach { id ->
                    row("$EVENT_OPEN_FEATURE$id", ExtensionItems.titleOf(id), "›")
                }
            }

            if (openFeature != null) {
                // 内容和 open 必须在同一份内容里；extras 作为 vararg 传入。
                open(
                    "$packageName/.MainActivity",
                    null,
                    null,
                    RecentFeatures.EXTRA_FEATURE to openFeature
                )
            } else if (openApp) {
                open("$packageName/.MainActivity", null, null)
            }
        }
    }

    private companion object {
        const val EVENT_OPEN_APP = "open_app"
        const val EVENT_OPEN_FEATURE = "open_feature:"
    }
}
