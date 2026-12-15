package io.github.hyperisland.xposed.hook

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Handler
import android.view.View
import io.github.hyperisland.R
import io.github.hyperisland.utils.KEEP_ISLAND_MASTER_KEY
import io.github.hyperisland.utils.PrivacyDotScope
import io.github.hyperisland.utils.PrivacyIslandMode
import io.github.hyperisland.utils.PrivacyIslandOptions
import io.github.hyperisland.utils.PrivacyIslandSide
import io.github.hyperisland.xposed.ConfigManager
import io.github.hyperisland.xposed.hook.SystemUI.DynamicIslandVisibilityHook
import io.github.hyperisland.xposed.islanddispatch.IslandDispatcher
import io.github.hyperisland.xposed.islanddispatch.definition.IslandRequest
import io.github.hyperisland.xposed.utils.moduleContext
import kotlin.math.roundToInt

internal const val PRIVACY_ISLAND_NOTIF_ID = 0x50524956

internal class KeepIslandPrivacy(
    private val mainHandler: Handler,
    private val contextProvider: () -> Context?,
    private val canTakeOverKeepIsland: (Context) -> Boolean,
    private val refreshKeepContent: (Context) -> Unit,
    private val reportError: (String) -> Unit,
    private val diag: (() -> String) -> Unit,
    /** 本 fork：常驻岛关着时，把岛临时发出来（由 KeepIslandHook 注入，幂等）。 */
    private val ensureTemporaryIsland: (Context) -> Unit = {},
    /** 本 fork：撤掉那次临时叫出来的岛（清 posted / 缓存 / 数据更新定时器）。 */
    private val releaseTemporaryIsland: (Context) -> Unit = {},
) {
    fun allowsKeepHide(key: String): Boolean = !privacyAvoidanceEnabled() || blocksIndependentPrivacyIsland(key)

    fun restoreAttachedAfterKeepStops(context: Context) {
        if (privacyOptions.mode != PrivacyIslandMode.ATTACHED) return
        if (privacyEnabled && privacyAccess.categories.isNotEmpty()) {
            renderPrivacyTakeover(context, expanded = false, refreshContent = false)
        } else {
            cancelPrivacyTakeover(restore = false)
        }
    }

    fun yieldForIncomingIsland(key: String, window: View, remove: (String) -> Unit) {
        if (!privacyAvoidanceEnabled() || independentIslandExpanded == null ||
            !blocksIndependentPrivacyIsland(key)
        ) return
        DynamicIslandVisibilityHook.currentSlotKeys(window)
            ?.firstOrNull { !blocksIndependentPrivacyIsland(it) }
            ?.let(remove)
        mainHandler.removeCallbacks(restoreIndependentPrivacyIsland)
        setPrivacyYielding(true)
        DynamicIslandVisibilityHook.requestSlotRead()
    }

    private var privacyWatcherStarted = false

    private var privacyEnabled = false

    /**
     * 「全局隐私岛开关」（本 fork 定制，2026-12-08）：true = 本 fork 的隐私逻辑，
     * false = 完全走上游原版。合并上游 741780e7 后随 KeepIslandHook 的拆分搬到这里。
     */
    private var privacyEnhanced = true

    /** 这次访问是为它临时叫出来的岛（常驻岛关着时，本 fork 定制）。 */
    private var privacyTemporaryIsland = false

    /** 供 KeepIslandHook 判断「当前是隐私临时岛，不是常驻岛」。 */
    val isTemporaryIsland: Boolean
        get() = privacyTemporaryIsland

    /** 上游行为：访问结束后岛再留 5 秒；[PrivacyIslandOptions.dismissDelayMs] 覆盖它。 */
    private var originalDismissRunnable: Runnable? = null
    private val originalHoldMs = 5_000L
    private var privacyOptions = PrivacyIslandOptions()
    private var privacyYielding = false
    private var observedPrivacyAccess = PrivacyAccessSnapshot()

    private var privacyAccess = PrivacyAccessSnapshot()

    @Volatile
    private var privacyTakeover: PrivacyTakeover? = null

    // A null value means the independent island is not currently posted.
    private var independentIslandExpanded: Boolean? = null
    private val emptyPrivacyIslandIcon by lazy {
        Icon.createWithBitmap(Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888))
    }
    private val removeIndependentPrivacyIsland = Runnable {
        contextProvider()?.let { context ->
            if (independentIslandExpanded != null) IslandDispatcher.cancel(context, PRIVACY_ISLAND_NOTIF_ID)
        }
        independentIslandExpanded = null
    }
    private var privacyPhaseRunnable: Runnable? = null
    private val restoreIndependentPrivacyIsland = Runnable {
        val occupied = DynamicIslandVisibilityHook.currentSlotKeys()?.any(::blocksIndependentPrivacyIsland)
        if (privacyYielding && privacyAvoidanceEnabled() && occupied != true) {
            setPrivacyYielding(false)
        }
    }

    fun startPrivacyWatcher(context: Context) {
        if (privacyWatcherStarted) return
        privacyWatcherStarted = true
        refreshPrivacyOptions(refreshContent = false)
        runCatching {
            PrivacyAccessMonitor(mainHandler, ::handlePrivacyAccessChanged).start(context) { kind, error ->
                reportError("privacy $kind watcher unavailable: ${error.message}")
            }
        }.onFailure { error ->
            reportError("privacy watcher unavailable: ${error.message}")
        }
    }

    private fun handlePrivacyAccessChanged(snapshot: PrivacyAccessSnapshot, started: Boolean) {
        observedPrivacyAccess = snapshot
        val selectedAccess = snapshot.forPermissions(privacyOptions.permissions)
        if (privacyAccess == selectedAccess) return
        privacyAccess = selectedAccess
        if (!privacyEnabled) {
            cancelPrivacyTakeover(restore = true)
            return
        }
        val context = contextProvider() ?: return
        DynamicIslandVisibilityHook.currentSlotKeys()?.let(::reconcilePrivacyAvoidance)
        val current = privacyTakeover
        if (selectedAccess.categories.isEmpty()) {
            cancelPrivacyPhase()
            // 本 fork：「显示时长」覆盖上游的「结束后再留 5 秒」。
            //   enhanced 关 / 独立岛模式 / dismissDelayMs < 0 ⇒ 走上游原版（留 5 秒）。
            val original = !privacyEnhanced ||
                privacyOptions.mode == PrivacyIslandMode.INDEPENDENT ||
                privacyOptions.dismissDelayMs < 0
            if (original) {
                scheduleOriginalDismiss()
            } else if (current?.expanded == true) {
                // Leave a short access visible for the full takeover duration.
                syncPrivacyDot()
            } else if (current != null) {
                cancelPrivacyTakeover(restore = true, fadeDot = true)
            }
        } else if (started && (privacyOptions.mode == PrivacyIslandMode.INDEPENDENT || canTakeOverKeepIsland(context))) {
            cancelPrivacyPhase()
            showPrivacyTakeover(context)
        } else {
            renderPrivacyTakeover(context, expanded = current?.expanded == true)
        }
    }

    private fun readPrivacyOptions(): PrivacyIslandOptions =
        PrivacyIslandOptions.decode(ConfigManager.getString(PrivacyIslandOptions.KEY))

    fun refreshPrivacyOptions(refreshContent: Boolean) {
        val next = readPrivacyOptions()
        // 本 fork：「全局隐私岛开关」关着时也允许隐私接管（常驻岛关着就临时叫出来）。
        privacyEnhanced = ConfigManager.getBoolean(PrivacyIslandOptions.ENHANCED_KEY, true)
        val enabled = ConfigManager.getBoolean(PrivacyIslandOptions.ENABLED_KEY, false) &&
                (privacyEnhanced || !next.needsKeepIsland(
                    ConfigManager.getBoolean(KEEP_ISLAND_MASTER_KEY, true),
                ))
        PrivacyDotOverlay.setGeometry(next.dotGeometry)
        if (next == privacyOptions.copy(dotGeometry = next.dotGeometry) && enabled == privacyEnabled) {
            privacyOptions = next
            return
        }
        val modeChanged = next.mode != privacyOptions.mode
        if (modeChanged) cancelPrivacyTakeover(restore = refreshContent)
        privacyEnabled = enabled
        privacyOptions = next
        mainHandler.removeCallbacks(restoreIndependentPrivacyIsland)
        privacyYielding = privacyAvoidanceEnabled() &&
            (DynamicIslandVisibilityHook.currentSlotKeys()?.any(::blocksIndependentPrivacyIsland) ?: privacyYielding)
        DynamicIslandVisibilityHook.requestSlotRead()
        privacyAccess = observedPrivacyAccess.forPermissions(next.permissions)
        if (!enabled || privacyAccess.categories.isEmpty()) {
            cancelPrivacyTakeover(restore = refreshContent)
            return
        }
        val context = contextProvider() ?: return
        if (modeChanged && next.mode == PrivacyIslandMode.INDEPENDENT) {
            showPrivacyTakeover(context)
        } else {
            renderPrivacyTakeover(context, expanded = privacyTakeover?.expanded == true, refreshContent = refreshContent)
        }
    }

    private fun privacyAvoidanceEnabled(): Boolean = privacyEnabled && privacyOptions.autoYieldEnabled

    private fun blocksIndependentPrivacyIsland(key: String): Boolean =
        KeepIslandHook.privacyDotHost(key) != PrivacyDotHost.INDEPENDENT_ISLAND

    fun reconcilePrivacyAvoidance(keys: Set<String>) {
        if (!privacyAvoidanceEnabled()) return
        if (keys.any(::blocksIndependentPrivacyIsland)) {
            mainHandler.removeCallbacks(restoreIndependentPrivacyIsland)
            if (!privacyYielding) {
                setPrivacyYielding(true)
            } else if (privacyAccess.dotAccess != null) {
                PrivacyDotAnchorHook.attachAvoidanceSlots(privacyOptions.dotSide)
            }
        } else if (privacyYielding && !mainHandler.hasCallbacks(restoreIndependentPrivacyIsland)) {
            mainHandler.postDelayed(restoreIndependentPrivacyIsland, RESTORE_DELAY_MS)
        }
    }

    private fun setPrivacyYielding(value: Boolean) {
        if (privacyYielding == value) return
        privacyYielding = value
        val context = contextProvider() ?: return
        if (privacyAccess.categories.isNotEmpty()) {
            renderPrivacyTakeover(context, expanded = false)
        } else if (value) {
            cancelPrivacyTakeover(restore = false)
        }
    }

    private fun showPrivacyTakeover(context: Context) {
        // 本 fork：常驻岛主开关关着时，隐私访问照样把岛临时叫出来。
        // `ensureTemporaryIsland` 由 KeepIslandHook 注入（它才知道 posted / postKeepIsland）。
        val temporary = privacyEnhanced &&
            privacyOptions.mode == PrivacyIslandMode.ATTACHED &&
            !ConfigManager.getBoolean(KEEP_ISLAND_MASTER_KEY, true)
        if (temporary) privacyTemporaryIsland = true
        renderPrivacyTakeover(context, expanded = true)
        if (privacyTakeover?.expanded == true) schedulePrivacyDotPhase()
        // 先把 takeover 状态写好再发，岛出来第一帧就是隐私内容。
        if (temporary) ensureTemporaryIsland(context)
    }

    private fun schedulePrivacyDotPhase() {
        cancelPrivacyPhase()
        if (privacyOptions.mode == PrivacyIslandMode.INDEPENDENT) {
            // 独立岛不收缩，交给 2 秒阶段处理（结束时由 handlePrivacyAccessChanged 收尾）。
            val runnable = Runnable {
                privacyPhaseRunnable = null
                val ctx = contextProvider() ?: return@Runnable
                if (privacyAccess.categories.isEmpty()) {
                    cancelPrivacyTakeover(restore = true)
                } else {
                    renderPrivacyTakeover(ctx, expanded = false)
                }
            }
            privacyPhaseRunnable = runnable
            mainHandler.postDelayed(runnable, PRIVACY_TAKEOVER_MS)
            return
        }
        // 本 fork 的「显示时长」：0 = 访问结束后才消失（这里不排阶段）。
        val mode = privacyOptions.dismissDelayMs
        if (mode == 0) return
        val runnable = Runnable {
            privacyPhaseRunnable = null
            val ctx = contextProvider() ?: return@Runnable
            if (privacyAccess.categories.isEmpty()) {
                cancelPrivacyTakeover(restore = true)
                return@Runnable
            }
            // 弹出后两秒消失；或原版要收成圆点、但圆点被关掉了 —— 都没有可留的东西。
            val hideAtOnce = mode >= PRIVACY_TAKEOVER_MS ||
                privacyOptions.dotScope == PrivacyDotScope.OFF
            if (hideAtOnce) {
                cancelPrivacyTakeover(restore = true)
            } else {
                renderPrivacyTakeover(ctx, expanded = false)
            }
        }
        privacyPhaseRunnable = runnable
        mainHandler.postDelayed(runnable, PRIVACY_TAKEOVER_MS)
    }

    /**
     * 上游行为：访问结束后再留 5 秒；期间有新访问会被新的一轮取消。
     * 本 fork 的「显示时长」= 默认值时走这里（与上游一致）。
     */
    private fun scheduleOriginalDismiss() {
        originalDismissRunnable?.let(mainHandler::removeCallbacks)
        val runnable = Runnable {
            originalDismissRunnable = null
            val current = privacyTakeover ?: return@Runnable
            if (privacyAccess.categories.isNotEmpty()) return@Runnable
            if (current.expanded) {
                val ctx = contextProvider() ?: return@Runnable
                renderPrivacyTakeover(ctx, expanded = false)
                schedulePrivacyDotPhase()
            } else {
                cancelPrivacyTakeover(restore = true, fadeDot = true)
            }
        }
        originalDismissRunnable = runnable
        mainHandler.postDelayed(runnable, originalHoldMs)
    }

    private fun cancelPrivacyPhase() {
        privacyPhaseRunnable?.let(mainHandler::removeCallbacks)
        privacyPhaseRunnable = null
        originalDismissRunnable?.let(mainHandler::removeCallbacks)
        originalDismissRunnable = null
    }

    private fun renderPrivacyTakeover(context: Context, expanded: Boolean, refreshContent: Boolean = true) {
        val categories = privacyAccess.categories
        if (categories.isEmpty()) {
            cancelPrivacyTakeover(restore = true)
            return
        }
        val packageName = privacyAccess.packageName
        val expandContent = expanded && !privacyYielding
        val permissionNames = if (expandContent && privacyOptions.permissionNameSide != PrivacyIslandSide.HIDDEN) {
            val resources = context.moduleContext().resources
            val separator = runCatching { resources.getString(R.string.privacy_island_name_separator) }
                .getOrDefault(", ")
            categories.joinToString(separator) { access ->
                runCatching { resources.getString(access.permission.labelRes) }
                    .getOrDefault(access.permission.storageValue)
            }
        } else ""
        val applicationName = if (expandContent && privacyOptions.applicationNameSide != PrivacyIslandSide.HIDDEN) {
            applicationLabel(context, packageName)
        } else ""
        val texts = privacyOptions.visibleTexts(permissionNames, applicationName)
        val showExpanded = expandContent && privacyOptions.hasExpandedContent(texts)
        val wasExpanded = privacyTakeover?.expanded == true
        if (!showExpanded) cancelPrivacyPhase()
        val iconSide = if (showExpanded) privacyOptions.iconSide else PrivacyIslandSide.HIDDEN
        val iconStrip = if (iconSide != PrivacyIslandSide.HIDDEN) createPrivacyIcon(context, categories) else null
        val takeover = PrivacyTakeover(
            categories = categories,
            expanded = showExpanded,
            icon = when {
                iconStrip == null -> null
                categories.size == 1 -> iconStrip
                else -> createPrivacyIcon(context, listOf(categories.last()))
            },
            iconStrip = iconStrip,
            iconSide = iconSide,
            color = categories.last().color,
            texts = texts.first.ifBlank { " " } to texts.second,
        )
        privacyTakeover = takeover
        if (privacyYielding) {
            mainHandler.removeCallbacks(removeIndependentPrivacyIsland)
            removeIndependentPrivacyIsland.run()
            PrivacyDotAnchorHook.attachAvoidanceSlots(privacyOptions.dotSide)
        } else if (privacyOptions.mode == PrivacyIslandMode.INDEPENDENT) {
            updateIndependentPrivacyIsland(context, takeover)
        } else if (refreshContent && (showExpanded || wasExpanded)) {
            refreshKeepContent(context)
        }
        syncPrivacyDot()
        diag { "privacy takeover categories=$categories expanded=$showExpanded pkg=$packageName" }
    }

    private fun updateIndependentPrivacyIsland(context: Context, takeover: PrivacyTakeover) {
        mainHandler.removeCallbacks(removeIndependentPrivacyIsland)
        if (!takeover.expanded && independentIslandExpanded == false) return

        val request = IslandRequest(
            title = takeover.texts.first,
            content = takeover.texts.second.ifBlank { " " },
            icon = takeover.icon ?: emptyPrivacyIslandIcon,
            bigIslandLeftImage = takeover.leftIconStrip,
            bigIslandRightImage = takeover.rightIconStrip,
            notifId = PRIVACY_ISLAND_NOTIF_ID,
            timeoutSecs = Int.MAX_VALUE,
            firstFloat = false,
            enableFloat = false,
            showNotification = false,
            preserveStatusBarSmallIcon = false,
            isOngoing = true,
            showIslandIcon = takeover.leftIconStrip != null,
            sourcePackage = "io.github.hyperisland",
            sourceChannelId = PRIVACY_ISLAND_CHANNEL,
            highlightColor = takeover.color.takeIf { takeover.expanded },
            showLeftHighlightColor = takeover.texts.first.isNotBlank(),
            showRightHighlightColor = takeover.texts.second.isNotBlank(),
            islandOnly = true,
            updatable = independentIslandExpanded != null,
        )
        if (IslandDispatcher.post(context, request)) independentIslandExpanded = takeover.expanded
    }

    private fun syncPrivacyDot() {
        val takeover = privacyTakeover
        val access = privacyAccess.dotAccess
        val side = privacyOptions.dotSide
        if (!privacyEnabled || access == null || takeover == null ||
            (takeover.expanded && takeover.hasContentOn(side))
        ) {
            PrivacyDotOverlay.setColor(null)
            return
        }
        val host = if (privacyOptions.mode == PrivacyIslandMode.INDEPENDENT && !privacyYielding) {
            PrivacyDotHost.INDEPENDENT_ISLAND
        } else PrivacyDotHost.KEEP_ISLAND
        // 本 fork：「显示范围 = 关闭」= 全局关闭小圆点（独立岛 / 常驻岛两种模式都生效，
        // 与下面的「显示范围」开关一致）。上游 741780e7 拆出 KeepIslandPrivacy 时把这条
        // 守卫丢了 —— 关掉「显示范围」后小圆点照样画出来。
        if (privacyOptions.dotScope == PrivacyDotScope.OFF) {
            PrivacyDotOverlay.setColor(null)
            return
        }
        PrivacyDotOverlay.setColor(
            color = Color.parseColor(access.color),
            side = side,
            primaryHost = host,
            showOnOtherIslands = privacyYielding ||
                (!takeover.expanded && privacyOptions.dotScope == PrivacyDotScope.ALL_ISLANDS),
            avoiding = privacyYielding,
        )
    }

    private fun cancelPrivacyTakeover(restore: Boolean, fadeDot: Boolean = false) {
        cancelPrivacyPhase()
        // 本 fork：这次隐私访问的临时岛要一起撤掉，否则常驻岛关着时岛会一直挂着。
        if (privacyTemporaryIsland) {
            privacyTemporaryIsland = false
            contextProvider()?.let(releaseTemporaryIsland)
        }
        val wasExpanded = attachedPrivacyTakeover()?.expanded == true
        privacyTakeover = null
        PrivacyDotOverlay.setColor(null)
        mainHandler.removeCallbacks(removeIndependentPrivacyIsland)
        if (independentIslandExpanded != null) {
            if (fadeDot) {
                mainHandler.postDelayed(removeIndependentPrivacyIsland, PrivacyDotOverlay.ANIMATION_DURATION_MS)
            } else {
                removeIndependentPrivacyIsland.run()
            }
        }
        if (restore && wasExpanded) contextProvider()?.let { refreshKeepContent(it) }
    }

    fun attachedPrivacyTakeover(): PrivacyTakeover? =
        privacyTakeover.takeIf { privacyOptions.mode == PrivacyIslandMode.ATTACHED }

    private fun createPrivacyIcon(context: Context, categories: List<PrivacyAccess>): Icon {
        val resources = context.resources
        val size = privacyPx(context, PRIVACY_ICON_DP)
        val gap = privacyPx(context, PRIVACY_ICON_GAP_DP)
        val height = privacyPx(context, PRIVACY_ICON_STRIP_HEIGHT_DP)
        val width = size * categories.size + gap * (categories.size - 1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val top = (height - size) / 2
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        categories.forEachIndexed { index, category ->
            val left = index * (size + gap)
            val color = Color.parseColor(category.color)
            val id = resources.getIdentifier(category.systemIcon, "drawable", "com.android.systemui")
                .takeIf { it != 0 }
                ?: resources.getIdentifier(category.systemIcon, "drawable", "android")
            val drawable = runCatching { context.getDrawable(id) }.getOrNull()
                ?: runCatching {
                    context.getDrawable(resources.getIdentifier(category.fallbackIcon, "drawable", "android"))
                }.getOrNull()
            if (drawable != null) {
                drawable.mutate().apply {
                    setTint(color)
                    setBounds(left, top, left + size, top + size)
                    draw(canvas)
                }
            } else {
                paint.color = color
                canvas.drawCircle(left + size / 2f, height / 2f, size / 4f, paint)
            }
        }
        return Icon.createWithBitmap(bitmap)
    }

    private fun privacyPx(context: Context, dp: Int): Int =
        (dp * context.resources.displayMetrics.density).roundToInt().coerceAtLeast(1)

    private fun applicationLabel(context: Context, packageName: String): String {
        if (packageName.isBlank()) return ""
        return runCatching {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= 33) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, 0)
            }
            pm.getApplicationLabel(info).toString()
        }.getOrElse { packageName.substringAfterLast('.') }
    }

    data class PrivacyTakeover(
        val categories: List<PrivacyAccess>,
        val expanded: Boolean,
        val icon: Icon?,
        val iconStrip: Icon?,
        val iconSide: PrivacyIslandSide,
        val color: String,
        val texts: Pair<String, String>,
    ) {
        val leftIconStrip: Icon?
            get() = iconStrip.takeIf { iconSide == PrivacyIslandSide.LEFT }
        val rightIconStrip: Icon?
            get() = iconStrip.takeIf { iconSide == PrivacyIslandSide.RIGHT }
        val focusText: String
            get() = listOf(texts.first, texts.second).filter { it.isNotBlank() }.joinToString(" · ")

        fun hasContentOn(side: PrivacyIslandSide): Boolean = when (side) {
            PrivacyIslandSide.LEFT -> leftIconStrip != null || texts.first.isNotBlank()
            PrivacyIslandSide.RIGHT -> rightIconStrip != null || texts.second.isNotBlank()
            PrivacyIslandSide.HIDDEN -> true
        }
    }

    private companion object {
        private const val PRIVACY_ISLAND_CHANNEL = "privacy_island"
        private const val RESTORE_DELAY_MS = 500L
        /** 隐私圆点接管常驻岛的停留时长。 */
        private const val PRIVACY_TAKEOVER_MS = 2000L
        private const val PRIVACY_ICON_DP = 18
        private const val PRIVACY_ICON_GAP_DP = 2
        private const val PRIVACY_ICON_STRIP_HEIGHT_DP = 24
    }
}
