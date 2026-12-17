package com.win11.launcher

import android.app.Activity
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.provider.Settings
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.text.format.Formatter
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

class App(val label: String, val pkg: String, val cls: String, val icon: Drawable) {
    val id: String get() = "$pkg/$cls"
}

/** Ikon bergaya Windows 11 yang digambar langsung (tanpa file gambar). */
class Glyph(c: Context, private val kind: String, private val col: Int) : View(c) {
    var level = 1f
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(cv: Canvas) {
        val s = minOf(width, height) / 2f
        cv.translate(width / 2f, height / 2f)
        p.color = col
        p.strokeWidth = s * 0.16f
        p.strokeCap = Paint.Cap.ROUND
        p.style = Paint.Style.STROKE
        when (kind) {
            "win" -> {
                p.style = Paint.Style.FILL
                val g = s * 0.1f
                for (i in 0..1) for (j in 0..1) {
                    val x = if (i == 0) -s else g
                    val y = if (j == 0) -s else g
                    cv.drawRect(x, y, x + s - g, y + s - g, p)
                }
            }
            "search" -> {
                cv.drawCircle(-s * 0.15f, -s * 0.15f, s * 0.62f, p)
                cv.drawLine(s * 0.3f, s * 0.3f, s * 0.9f, s * 0.9f, p)
            }
            "task" -> {
                cv.drawRoundRect(RectF(-s * 0.5f, -s * 0.9f, s * 0.9f, s * 0.5f), s * 0.15f, s * 0.15f, p)
                cv.drawRoundRect(RectF(-s * 0.9f, -s * 0.5f, s * 0.5f, s * 0.9f), s * 0.15f, s * 0.15f, p)
            }
            "widgets" -> {
                p.style = Paint.Style.FILL
                val g = s * 0.1f
                val cs = intArrayOf(Color.rgb(76, 194, 255), Color.rgb(0, 120, 212), Color.rgb(0, 120, 212), Color.rgb(76, 194, 255))
                for (i in 0..1) for (j in 0..1) {
                    p.color = cs[i * 2 + j]
                    val x = if (i == 0) -s else g
                    val y = if (j == 0) -s else g
                    cv.drawRoundRect(RectF(x, y, x + s - g, y + s - g), s * 0.2f, s * 0.2f, p)
                }
            }
            "pc" -> {
                cv.drawRoundRect(RectF(-s, -s * 0.8f, s, s * 0.35f), s * 0.12f, s * 0.12f, p)
                cv.drawLine(0f, s * 0.35f, 0f, s * 0.75f, p)
                cv.drawLine(-s * 0.5f, s * 0.8f, s * 0.5f, s * 0.8f, p)
            }
            "wifi" -> {
                val cy = s * 0.7f
                for (r in floatArrayOf(0.5f, 0.95f, 1.4f)) {
                    val rr = r * s
                    cv.drawArc(RectF(-rr, cy - rr, rr, cy + rr), 225f, 90f, false, p)
                }
                p.style = Paint.Style.FILL
                cv.drawCircle(0f, cy, s * 0.12f, p)
            }
            "vol" -> {
                p.style = Paint.Style.FILL
                val path = Path()
                path.moveTo(-s * 0.9f, -s * 0.3f)
                path.lineTo(-s * 0.4f, -s * 0.3f)
                path.lineTo(s * 0.1f, -s * 0.75f)
                path.lineTo(s * 0.1f, s * 0.75f)
                path.lineTo(-s * 0.4f, s * 0.3f)
                path.lineTo(-s * 0.9f, s * 0.3f)
                path.close()
                cv.drawPath(path, p)
                p.style = Paint.Style.STROKE
                for (r in floatArrayOf(0.5f, 0.9f)) {
                    val rr = r * s
                    cv.drawArc(RectF(s * 0.1f - rr, -rr, s * 0.1f + rr, rr), -45f, 90f, false, p)
                }
            }
            "bat" -> {
                cv.drawRoundRect(RectF(-s, -s * 0.5f, s * 0.8f, s * 0.5f), s * 0.15f, s * 0.15f, p)
                p.style = Paint.Style.FILL
                cv.drawRect(s * 0.85f, -s * 0.2f, s, s * 0.2f, p)
                cv.drawRect(-s * 0.8f, -s * 0.3f, -s * 0.8f + s * 1.4f * level.coerceIn(0.05f, 1f), s * 0.3f, p)
            }
            "power" -> {
                cv.drawArc(RectF(-s * 0.75f, -s * 0.75f, s * 0.75f, s * 0.75f), -60f, 300f, false, p)
                cv.drawLine(0f, -s * 0.9f, 0f, -s * 0.1f, p)
            }
        }
    }
}

class MainActivity : Activity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var root: FrameLayout
    private var apps = listOf<App>()
    private var dark = true
    private var useSys = false
    private var flyout: View? = null
    private var scrim: View? = null
    private var flyName: String? = null
    private var dirty = false
    private var lx = 0
    private var ly = 0
    private var clockTv: TextView? = null
    private var batGlyph: Glyph? = null
    private var rcv: BroadcastReceiver? = null
    private val h = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() { tick(); h.postDelayed(this, 15000) }
    }

    // ---------- tema ----------
    private val accent = Color.rgb(0, 120, 212)
    private val winBlue: Int get() = if (dark) Color.rgb(76, 194, 255) else Color.rgb(0, 120, 212)
    private val fg: Int get() = if (dark) Color.WHITE else Color.rgb(25, 25, 25)
    private val sub: Int get() = if (dark) Color.argb(170, 255, 255, 255) else Color.argb(160, 0, 0, 0)
    private val panelBg: Int get() = if (dark) Color.argb(240, 32, 32, 38) else Color.argb(240, 243, 243, 247)
    private val cardBg: Int get() = if (dark) Color.argb(36, 255, 255, 255) else Color.argb(150, 255, 255, 255)
    private val stroke: Int get() = if (dark) Color.argb(40, 255, 255, 255) else Color.argb(35, 0, 0, 0)
    private val taskbarBg: Int get() = if (dark) Color.argb(235, 28, 28, 34) else Color.argb(225, 240, 241, 246)
    private val dim: Int get() = if (dark) Color.argb(215, 10, 10, 14) else Color.argb(215, 235, 236, 242)
    private val tbH: Int get() = dp(56)

    private fun dp(v: Number): Int = (v.toFloat() * resources.displayMetrics.density).toInt()

    // ---------- lifecycle ----------
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        prefs = getSharedPreferences("w11", MODE_PRIVATE)
        dark = prefs.getBoolean("dark", true)
        useSys = prefs.getBoolean("sys", false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        loadApps()
        if (!prefs.contains("pin")) seed()
        val f = IntentFilter(Intent.ACTION_PACKAGE_ADDED)
        f.addAction(Intent.ACTION_PACKAGE_REMOVED)
        f.addDataScheme("package")
        val r = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) { loadApps(); buildUI() }
        }
        rcv = r
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(r, f, Context.RECEIVER_EXPORTED) else registerReceiver(r, f)
        buildUI()
    }

    override fun onResume() {
        super.onResume()
        h.post(ticker)
        closeFlyout()
        if (dirty) { dirty = false; buildUI() }
    }

    override fun onPause() { super.onPause(); h.removeCallbacks(ticker) }
    override fun onDestroy() { super.onDestroy(); rcv?.let { unregisterReceiver(it) } }
    override fun onNewIntent(intent: Intent?) { super.onNewIntent(intent); closeFlyout() }
    override fun onBackPressed() { closeFlyout() }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN) { lx = ev.rawX.toInt(); ly = ev.rawY.toInt() }
        return super.dispatchTouchEvent(ev)
    }

    // ---------- data ----------
    private fun loadApps() {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = packageManager.queryIntentActivities(i, 0)
            .filter { it.activityInfo.packageName != packageName }
            .map { App(it.loadLabel(packageManager).toString(), it.activityInfo.packageName, it.activityInfo.name, it.loadIcon(packageManager)) }
            .distinctBy { it.id }
            .sortedBy { it.label.lowercase() }
    }

    private fun seed() {
        val pref = listOf(
            "com.android.chrome", "com.google.android.youtube", "com.google.android.apps.maps",
            "com.google.android.apps.photos", "com.google.android.gm", "com.whatsapp",
            "com.android.settings", "com.google.android.dialer", "com.google.android.apps.messaging"
        )
        val first = pref.mapNotNull { p -> apps.firstOrNull { it.pkg == p } }
        val rest = apps.filter { it !in first }
        val pin = (first + rest).take(15).map { it.id }
        put("pin", pin); put("tb", pin.take(3)); put("dt", pin.take(3)); put("rec", emptyList())
    }

    private fun lst(k: String): List<String> = prefs.getString(k, "")!!.split("|").filter { it.isNotEmpty() }
    private fun put(k: String, v: List<String>) = prefs.edit().putString(k, v.joinToString("|")).apply()
    private fun has(k: String, id: String) = lst(k).contains(id)
    private fun byId(id: String): App? = apps.firstOrNull { it.id == id }
    private fun App.ic(): Drawable = icon.constantState?.newDrawable(resources) ?: icon

    private fun flip(k: String, id: String) {
        val l = lst(k).toMutableList()
        if (!l.remove(id)) l.add(id)
        put(k, l)
        buildUI()
    }

    private fun setDark(v: Boolean) {
        dark = v
        prefs.edit().putBoolean("dark", v).apply()
        buildUI()
    }

    private fun battery(): Pair<Int, Boolean> {
        val b = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val l = b?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
        val s = b?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val st = b?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        return Pair(l * 100 / s, st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL)
    }

    // ---------- aksi ----------
    private fun go(i: Intent) {
        closeFlyout()
        try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) { Toast.makeText(this, "Not available on this device", Toast.LENGTH_SHORT).show() }
    }

    private fun sett(a: String) = go(Intent(a))

    private fun launch(a: App) {
        put("rec", (listOf(a.id) + lst("rec")).distinct().take(8))
        dirty = true
        go(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setClassName(a.pkg, a.cls)
            .addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED))
    }

    private fun webSearch(t: String) =
        go(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(t))))

    private fun openFiles() = go(Intent(Intent.ACTION_VIEW).setDataAndType(
        Uri.parse("content://com.android.externalstorage.documents/root/primary"), "vnd.android.document/root"))

    // ---------- helper UI ----------
    private fun rounded(c: Int, r: Int, sc: Int = 0): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(c)
        g.cornerRadius = r.toFloat()
        if (sc != 0) g.setStroke(maxOf(dp(1), 1), sc)
        return g
    }

    private fun tv(t: String, sp: Float, c: Int, bold: Boolean = false): TextView {
        val v = TextView(this)
        v.text = t
        v.textSize = sp
        v.setTextColor(c)
        if (bold) v.typeface = Typeface.DEFAULT_BOLD
        return v
    }

    private fun hover(v: View, r: Int = 6) {
        val hc = if (dark) Color.argb(45, 255, 255, 255) else Color.argb(35, 0, 0, 0)
        val sl = StateListDrawable()
        sl.addState(intArrayOf(android.R.attr.state_pressed), rounded(hc, dp(r)))
        sl.addState(intArrayOf(), ColorDrawable(Color.TRANSPARENT))
        v.background = sl
    }

    private fun iconBtn(child: View, sizeDp: Int, onClick: () -> Unit): View {
        val f = FrameLayout(this)
        f.addView(child, FrameLayout.LayoutParams(dp(sizeDp), dp(sizeDp), Gravity.CENTER))
        hover(f)
        f.setOnClickListener { onClick() }
        return f
    }

    private fun panelBox(pad: Int = 16): LinearLayout {
        val p = LinearLayout(this)
        p.orientation = LinearLayout.VERTICAL
        p.background = rounded(panelBg, dp(10), stroke)
        p.setPadding(dp(pad), dp(pad), dp(pad), dp(pad))
        p.elevation = dp(12).toFloat()
        p.isClickable = true
        return p
    }

    private fun card(): LinearLayout {
        val c = LinearLayout(this)
        c.orientation = LinearLayout.VERTICAL
        c.background = rounded(cardBg, dp(10), stroke)
        c.setPadding(dp(14), dp(12), dp(14), dp(12))
        return c
    }

    private fun cellLp(w: Int) = GridLayout.LayoutParams().apply { width = w; height = WRAP }

    private fun cell(icon: View, iconDp: Int, label: String, lc: Int, sp: Float, shadow: Boolean,
                     click: () -> Unit, onLong: (() -> Unit)?): View {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.gravity = Gravity.CENTER_HORIZONTAL
        l.setPadding(dp(2), dp(8), dp(2), dp(8))
        l.addView(icon, LinearLayout.LayoutParams(dp(iconDp), dp(iconDp)))
        val t = tv(label, sp, lc)
        t.maxLines = 2
        t.ellipsize = TextUtils.TruncateAt.END
        t.gravity = Gravity.CENTER
        t.setPadding(0, dp(4), 0, 0)
        if (shadow) t.setShadowLayer(4f, 0f, 1f, Color.BLACK)
        l.addView(t, LinearLayout.LayoutParams(MATCH, WRAP))
        hover(l)
        l.setOnClickListener { click() }
        if (onLong != null) l.setOnLongClickListener { onLong(); true }
        return l
    }

    private fun appCell(a: App, iconDp: Int, lc: Int, sp: Float, shadow: Boolean = false): View {
        val iv = ImageView(this)
        iv.setImageDrawable(a.ic())
        return cell(iv, iconDp, a.label, lc, sp, shadow, { launch(a) }, { appMenu(a) })
    }

    private fun showMenu(items: List<Pair<String, () -> Unit>>) {
        val ref = arrayOfNulls<PopupWindow>(1)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(4), dp(6), dp(4), dp(6))
        col.background = rounded(if (dark) Color.rgb(44, 44, 50) else Color.rgb(250, 250, 252), dp(8), stroke)
        for ((label, act) in items) {
            val t = tv(label, 14f, fg)
            t.setPadding(dp(14), dp(10), dp(24), dp(10))
            hover(t)
            t.setOnClickListener { ref[0]?.dismiss(); act() }
            col.addView(t)
        }
        col.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        val pw = PopupWindow(col, WRAP, WRAP, true)
        pw.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        pw.elevation = dp(10).toFloat()
        ref[0] = pw
        val dm = resources.displayMetrics
        val x = lx.coerceAtMost(dm.widthPixels - col.measuredWidth - dp(8)).coerceAtLeast(dp(8))
        val y = ly.coerceAtMost(dm.heightPixels - col.measuredHeight - dp(8)).coerceAtLeast(dp(8))
        pw.showAtLocation(root, Gravity.TOP or Gravity.START, x, y)
    }

    private fun appMenu(a: App) = showMenu(listOf<Pair<String, () -> Unit>>(
        "Open" to { launch(a) },
        (if (has("pin", a.id)) "Unpin from Start" else "Pin to Start") to { flip("pin", a.id) },
        (if (has("tb", a.id)) "Unpin from taskbar" else "Pin to taskbar") to { flip("tb", a.id) },
        (if (has("dt", a.id)) "Remove from desktop" else "Add to desktop") to { flip("dt", a.id) },
        "App info" to { go(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${a.pkg}"))) },
        "Uninstall" to { go(Intent(Intent.ACTION_DELETE, Uri.parse("package:${a.pkg}"))) }
    ))

    private fun desktopMenu() = showMenu(listOf<Pair<String, () -> Unit>>(
        "Refresh" to { loadApps(); buildUI() },
        "Personalize" to { go(Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Personalize")) },
        (if (useSys) "Use Windows 11 wallpaper" else "Use phone wallpaper") to {
            useSys = !useSys
            prefs.edit().putBoolean("sys", useSys).apply()
            buildUI()
        },
        (if (dark) "Switch to light mode" else "Switch to dark mode") to { setDark(!dark) },
        "Display settings" to { sett(Settings.ACTION_DISPLAY_SETTINGS) }
    ))

    // ---------- flyout ----------
    private fun showFly(name: String, v: View, lp: FrameLayout.LayoutParams, fromLeft: Boolean = false) {
        closeFlyout()
        val s = View(this)
        s.setOnClickListener { closeFlyout() }
        root.addView(s, 1, FrameLayout.LayoutParams(MATCH, MATCH))
        root.addView(v, lp)
        scrim = s; flyout = v; flyName = name
        v.alpha = 0f
        if (fromLeft) v.translationX = -dp(40).toFloat() else v.translationY = dp(40).toFloat()
        v.animate().alpha(1f).translationX(0f).translationY(0f).setDuration(160).start()
    }

    private fun closeFlyout() {
        flyout?.let { root.removeView(it) }
        scrim?.let { root.removeView(it) }
        flyout = null; scrim = null; flyName = null
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(root.windowToken, 0)
    }

    private fun fly(name: String, f: () -> Unit) { if (flyName == name) closeFlyout() else f() }

    // ---------- UI utama ----------
    private fun buildUI() {
        flyout = null; scrim = null; flyName = null
        root = FrameLayout(this)
        if (!useSys) {
            root.background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(5, 14, 64), Color.rgb(16, 68, 190), Color.rgb(90, 170, 250)))
        }
        root.setOnApplyWindowInsetsListener { v, ins ->
            v.setPadding(0, ins.systemWindowInsetTop, 0, ins.systemWindowInsetBottom)
            ins
        }
        root.addView(desktop(), FrameLayout.LayoutParams(MATCH, MATCH).apply { bottomMargin = tbH })
        root.addView(taskbar(), FrameLayout.LayoutParams(MATCH, tbH, Gravity.BOTTOM))
        setContentView(root)
        tick()
    }

    private fun tick() {
        val d = Date()
        clockTv?.text = android.text.format.DateFormat.getTimeFormat(this).format(d) + "\n" +
            android.text.format.DateFormat.getDateFormat(this).format(d)
        batGlyph?.let { it.level = battery().first / 100f; it.invalidate() }
    }

    private fun desktop(): View {
        val dm = resources.displayMetrics
        val cols = maxOf(4, dm.widthPixels / dp(88))
        val cw = (dm.widthPixels - dp(16)) / cols
        val g = GridLayout(this)
        g.columnCount = cols
        g.setPadding(dp(8), dp(12), dp(8), dp(8))
        g.addView(cell(Glyph(this, "pc", Color.rgb(120, 200, 255)), 34, "This PC", Color.WHITE, 11f, true,
            { openFiles() }, null), cellLp(cw))
        lst("dt").mapNotNull { byId(it) }.forEach { g.addView(appCell(it, 44, Color.WHITE, 11f, true), cellLp(cw)) }
        g.setOnLongClickListener { desktopMenu(); true }
        val sv = ScrollView(this)
        sv.isFillViewport = true
        sv.addView(g, FrameLayout.LayoutParams(MATCH, WRAP))
        sv.setOnLongClickListener { desktopMenu(); true }
        return sv
    }

    private fun taskbar(): View {
        val dm = resources.displayMetrics
        val wDp = dm.widthPixels / dm.density
        val room = ((wDp - 44 - 132 - 116 - 12) / 44).toInt().coerceIn(0, 6)
        val bar = LinearLayout(this)
        bar.gravity = Gravity.CENTER_VERTICAL
        bar.setPadding(dp(6), 0, dp(6), 0)
        bar.setBackgroundColor(taskbarBg)
        bar.elevation = dp(8).toFloat()
        bar.isClickable = true
        fun lp(w: Int = 44) = LinearLayout.LayoutParams(dp(w), dp(44)).apply { setMargins(dp(1), 0, dp(1), 0) }
        fun spacer() = bar.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))

        bar.addView(iconBtn(Glyph(this, "widgets", fg), 20) { fly("widgets") { showWidgets() } }, lp())
        spacer()
        bar.addView(iconBtn(Glyph(this, "win", winBlue), 20) { fly("start") { showStart() } }, lp())
        bar.addView(iconBtn(Glyph(this, "search", fg), 18) { showStart(true) }, lp())
        bar.addView(iconBtn(Glyph(this, "task", fg), 20) { fly("task") { showTask() } }, lp())
        val rec = lst("rec")
        lst("tb").mapNotNull { byId(it) }.take(room).forEach { a ->
            val f = FrameLayout(this)
            val iv = ImageView(this)
            iv.setImageDrawable(a.ic())
            f.addView(iv, FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER))
            if (a.id in rec) {
                val pill = View(this)
                pill.background = rounded(accent, dp(2))
                f.addView(pill, FrameLayout.LayoutParams(dp(12), dp(3), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
                    .apply { bottomMargin = dp(2) })
            }
            hover(f)
            f.setOnClickListener { launch(a) }
            f.setOnLongClickListener { appMenu(a); true }
            bar.addView(f, lp())
        }
        spacer()

        val tray = LinearLayout(this)
        tray.gravity = Gravity.CENTER_VERTICAL
        tray.setPadding(dp(4), 0, dp(4), 0)
        val bg = Glyph(this, "bat", fg)
        batGlyph = bg
        for (gl in listOf(Glyph(this, "wifi", fg), Glyph(this, "vol", fg), bg)) {
            tray.addView(gl, LinearLayout.LayoutParams(dp(16), dp(16)).apply { setMargins(dp(3), 0, dp(3), 0) })
        }
        hover(tray)
        tray.setOnClickListener { fly("quick") { showQuick() } }
        bar.addView(tray, LinearLayout.LayoutParams(WRAP, dp(44)))

        val clk = tv("", 11f, fg)
        clk.gravity = Gravity.END or Gravity.CENTER_VERTICAL
        clk.setPadding(dp(6), 0, dp(6), 0)
        hover(clk)
        clk.setOnClickListener { fly("cal") { showCalendar() } }
        clockTv = clk
        bar.addView(clk, LinearLayout.LayoutParams(WRAP, dp(44)))
        return bar
    }

    // ---------- Start menu ----------
    private fun showStart(focus: Boolean = false) {
        val dm = resources.displayMetrics
        val pw = minOf(dm.widthPixels - dp(16), dp(420))
        val inner = pw - dp(32)
        var all = false
        val panel = panelBox()

        val sr = LinearLayout(this)
        sr.gravity = Gravity.CENTER_VERTICAL
        sr.background = rounded(cardBg, dp(20), stroke)
        sr.setPadding(dp(14), 0, dp(14), 0)
        sr.addView(Glyph(this, "search", fg), LinearLayout.LayoutParams(dp(16), dp(16)))
        val q = EditText(this)
        q.hint = "Type here to search"
        q.textSize = 14f
        q.setTextColor(fg)
        q.setHintTextColor(sub)
        q.background = null
        q.isSingleLine = true
        q.setPadding(dp(10), dp(10), 0, dp(10))
        q.imeOptions = EditorInfo.IME_ACTION_SEARCH
        sr.addView(q, LinearLayout.LayoutParams(0, WRAP, 1f))
        panel.addView(sr, LinearLayout.LayoutParams(MATCH, dp(44)))

        val sv = ScrollView(this)
        val body = LinearLayout(this)
        body.orientation = LinearLayout.VERTICAL
        sv.addView(body)
        panel.addView(sv, LinearLayout.LayoutParams(MATCH, 0, 1f))

        fun section(title: String, right: String? = null, onRight: (() -> Unit)? = null) {
            val r = LinearLayout(this)
            r.gravity = Gravity.CENTER_VERTICAL
            r.addView(tv(title, 14f, fg, true), LinearLayout.LayoutParams(0, WRAP, 1f))
            if (right != null) {
                val b = tv(right, 12f, fg)
                b.setPadding(dp(10), dp(5), dp(10), dp(5))
                b.background = rounded(cardBg, dp(6), stroke)
                b.setOnClickListener { onRight?.invoke() }
                r.addView(b)
            }
            body.addView(r, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(16); bottomMargin = dp(6) })
        }

        fun row(a: App) {
            val r = LinearLayout(this)
            r.gravity = Gravity.CENTER_VERTICAL
            r.setPadding(dp(8), dp(6), dp(8), dp(6))
            val iv = ImageView(this)
            iv.setImageDrawable(a.ic())
            r.addView(iv, LinearLayout.LayoutParams(dp(32), dp(32)))
            r.addView(tv(a.label, 14f, fg), LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(14) })
            hover(r)
            r.setOnClickListener { launch(a) }
            r.setOnLongClickListener { appMenu(a); true }
            body.addView(r, LinearLayout.LayoutParams(MATCH, WRAP))
        }

        fun render() {
            body.removeAllViews()
            val t = q.text.toString().trim()
            if (t.isNotEmpty()) {
                val m = apps.filter { it.label.contains(t, true) }.sortedBy { if (it.label.startsWith(t, true)) 0 else 1 }
                section(if (m.isEmpty()) "No apps found" else "Apps")
                m.forEach { row(it) }
                val w = LinearLayout(this)
                w.gravity = Gravity.CENTER_VERTICAL
                w.setPadding(dp(8), dp(12), dp(8), dp(12))
                w.addView(Glyph(this, "search", fg), LinearLayout.LayoutParams(dp(18), dp(18)))
                w.addView(tv("Search the web for “$t”", 14f, fg), LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(14) })
                hover(w)
                w.setOnClickListener { webSearch(t) }
                body.addView(w, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(8) })
            } else if (all) {
                section("All apps", "‹ Back") { all = false; render() }
                var last = ""
                apps.forEach { a ->
                    val l = a.label.take(1).uppercase().ifEmpty { "#" }.let { if (it[0].isLetter()) it else "#" }
                    if (l != last) {
                        last = l
                        val hd = tv(l, 13f, fg, true)
                        hd.setPadding(dp(8), dp(10), 0, dp(4))
                        body.addView(hd)
                    }
                    row(a)
                }
            } else {
                section("Pinned", "All apps  ›") { all = true; render() }
                val g = GridLayout(this)
                g.columnCount = 5
                lst("pin").mapNotNull { byId(it) }.forEach { g.addView(appCell(it, 36, fg, 10.5f), cellLp(inner / 5)) }
                body.addView(g)
                section("Recommended")
                val rec = lst("rec").mapNotNull { byId(it) }.take(4)
                if (rec.isEmpty()) {
                    body.addView(tv("Apps you open will show up here", 12f, sub))
                } else {
                    val g2 = GridLayout(this)
                    g2.columnCount = 2
                    rec.forEach { a ->
                        val rc = LinearLayout(this)
                        rc.gravity = Gravity.CENTER_VERTICAL
                        rc.setPadding(dp(6), dp(6), dp(6), dp(6))
                        val iv = ImageView(this)
                        iv.setImageDrawable(a.ic())
                        rc.addView(iv, LinearLayout.LayoutParams(dp(28), dp(28)))
                        val col = LinearLayout(this)
                        col.orientation = LinearLayout.VERTICAL
                        val nm = tv(a.label, 12f, fg)
                        nm.maxLines = 1
                        nm.ellipsize = TextUtils.TruncateAt.END
                        col.addView(nm)
                        col.addView(tv("Recently opened", 10f, sub))
                        rc.addView(col, LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(8) })
                        hover(rc)
                        rc.setOnClickListener { launch(a) }
                        rc.setOnLongClickListener { appMenu(a); true }
                        g2.addView(rc, cellLp(inner / 2))
                    }
                    body.addView(g2)
                }
            }
        }

        q.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { render() }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        q.setOnEditorActionListener { _, _, _ ->
            val t = q.text.toString().trim()
            if (t.isNotEmpty()) webSearch(t)
            true
        }

        val foot = LinearLayout(this)
        foot.gravity = Gravity.CENTER_VERTICAL
        foot.setPadding(dp(8), dp(10), dp(8), dp(4))
        val av = TextView(this)
        av.text = "U"
        av.gravity = Gravity.CENTER
        av.setTextColor(Color.WHITE)
        val ov = GradientDrawable()
        ov.shape = GradientDrawable.OVAL
        ov.setColor(accent)
        av.background = ov
        foot.addView(av, LinearLayout.LayoutParams(dp(32), dp(32)))
        foot.addView(tv(Build.MODEL, 13f, fg), LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(10) })
        foot.addView(iconBtn(Glyph(this, "power", fg), 18) {
            showMenu(listOf<Pair<String, () -> Unit>>(
                "Settings" to { sett(Settings.ACTION_SETTINGS) },
                "Switch launcher (leave Windows 11)" to { sett(Settings.ACTION_HOME_SETTINGS) }
            ))
        }, LinearLayout.LayoutParams(dp(40), dp(40)))
        panel.addView(foot, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(8) })

        showFly("start", panel, FrameLayout.LayoutParams(pw, MATCH, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
            bottomMargin = tbH + dp(10)
            topMargin = (dm.heightPixels * 0.12f).toInt()
        })
        render()
        if (focus) panel.post {
            q.requestFocus()
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showSoftInput(q, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    // ---------- Quick settings ----------
    private fun slider(icon: View, max: Int, cur: Int, on: (Int) -> Unit): View {
        val r = LinearLayout(this)
        r.gravity = Gravity.CENTER_VERTICAL
        r.addView(icon, LinearLayout.LayoutParams(dp(20), dp(20)))
        val s = SeekBar(this)
        s.max = max
        s.progress = cur
        s.progressTintList = ColorStateList.valueOf(accent)
        s.thumbTintList = ColorStateList.valueOf(accent)
        s.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, user: Boolean) { if (user) on(p) }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        r.addView(s, LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(10) })
        return r
    }

    private fun showQuick() {
        val dm = resources.displayMetrics
        val pw = minOf(dm.widthPixels - dp(16), dp(360))
        val p = panelBox()
        val tiles = listOf<Triple<String, String, () -> Unit>>(
            Triple("📶", "Wi-Fi", { sett(Settings.Panel.ACTION_INTERNET_CONNECTIVITY) }),
            Triple("🔵", "Bluetooth", { sett(Settings.ACTION_BLUETOOTH_SETTINGS) }),
            Triple("✈️", "Airplane mode", { sett(Settings.ACTION_AIRPLANE_MODE_SETTINGS) }),
            Triple("🔋", "Battery saver", { sett(Settings.ACTION_BATTERY_SAVER_SETTINGS) }),
            Triple("🖥️", "Display", { sett(Settings.ACTION_DISPLAY_SETTINGS) }),
            Triple("🌙", "Dark mode", { setDark(!dark) })
        )
        val grid = GridLayout(this)
        grid.columnCount = 3
        val cw = (pw - dp(32)) / 3 - dp(6)
        for ((icon, label, act) in tiles) {
            val active = label == "Dark mode" && dark
            val t = LinearLayout(this)
            t.orientation = LinearLayout.VERTICAL
            t.gravity = Gravity.CENTER
            t.background = rounded(if (active) accent else cardBg, dp(8), stroke)
            t.addView(tv(icon, 20f, fg))
            t.addView(tv(label, 11f, if (active) Color.WHITE else fg))
            t.setOnClickListener { act() }
            grid.addView(t, GridLayout.LayoutParams().apply { width = cw; height = dp(68); setMargins(dp(3), dp(3), dp(3), dp(3)) })
        }
        p.addView(grid)

        val cur = try { Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS) } catch (e: Exception) { 128 }
        val bs = slider(tv("🔆", 14f, fg), 255, cur) { v ->
            if (Settings.System.canWrite(this)) {
                try {
                    Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
                    Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, maxOf(v, 1))
                } catch (e: Exception) {}
            } else {
                go(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName")))
            }
        }
        p.addView(bs, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(14) })

        val am = getSystemService(AUDIO_SERVICE) as AudioManager
        val vs = slider(Glyph(this, "vol", fg), am.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
            am.getStreamVolume(AudioManager.STREAM_MUSIC)) { am.setStreamVolume(AudioManager.STREAM_MUSIC, it, 0) }
        p.addView(vs, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(10) })

        val (lvl, chg) = battery()
        val foot = LinearLayout(this)
        foot.gravity = Gravity.CENTER_VERTICAL
        val bg = Glyph(this, "bat", fg)
        bg.level = lvl / 100f
        foot.addView(bg, LinearLayout.LayoutParams(dp(18), dp(18)))
        foot.addView(tv("$lvl%" + if (chg) "  (charging)" else "", 12f, fg), LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(8) })
        val st = tv("Settings", 12f, fg)
        st.setPadding(dp(10), dp(6), dp(10), dp(6))
        st.background = rounded(cardBg, dp(6), stroke)
        st.setOnClickListener { sett(Settings.ACTION_SETTINGS) }
        foot.addView(st)
        p.addView(foot, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(14) })

        showFly("quick", p, FrameLayout.LayoutParams(pw, WRAP, Gravity.BOTTOM or Gravity.END).apply {
            bottomMargin = tbH + dp(10); marginEnd = dp(8)
        })
    }

    // ---------- Kalender ----------
    private fun showCalendar() {
        val dm = resources.displayMetrics
        val pw = minOf(dm.widthPixels - dp(16), dp(340))
        val p = panelBox()
        val now = Date()
        p.addView(tv(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now), 16f, fg, true))
        p.addView(tv(android.text.format.DateFormat.getTimeFormat(this).format(now), 34f, fg))
        val head = LinearLayout(this)
        head.gravity = Gravity.CENTER_VERTICAL
        val title = tv("", 14f, fg, true)
        val prev = tv("‹", 24f, fg)
        val next = tv("›", 24f, fg)
        prev.setPadding(dp(14), 0, dp(14), 0)
        next.setPadding(dp(14), 0, dp(14), 0)
        head.addView(title, LinearLayout.LayoutParams(0, WRAP, 1f))
        head.addView(prev)
        head.addView(next)
        p.addView(head, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(14); bottomMargin = dp(6) })
        val grid = GridLayout(this)
        grid.columnCount = 7
        p.addView(grid)
        val cw = (pw - dp(32)) / 7
        var off = 0

        fun draw() {
            grid.removeAllViews()
            val cal = Calendar.getInstance()
            val today = cal.get(Calendar.DAY_OF_MONTH)
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.add(Calendar.MONTH, off)
            title.text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
            val first = cal.firstDayOfWeek
            val lead = (cal.get(Calendar.DAY_OF_WEEK) - first + 7) % 7
            val names = java.text.DateFormatSymbols.getInstance().shortWeekdays
            fun put1(s: String, c: Int, hi: Boolean) {
                val f = FrameLayout(this)
                val t = tv(s, 12f, c)
                t.gravity = Gravity.CENTER
                if (hi) {
                    val o = GradientDrawable()
                    o.shape = GradientDrawable.OVAL
                    o.setColor(accent)
                    t.background = o
                }
                f.addView(t, FrameLayout.LayoutParams(dp(34), dp(34), Gravity.CENTER))
                grid.addView(f, GridLayout.LayoutParams().apply { width = cw; height = dp(38) })
            }
            for (i in 0..6) put1(names[(first - 1 + i) % 7 + 1].take(2), sub, false)
            repeat(lead) { put1("", fg, false) }
            for (d in 1..cal.getActualMaximum(Calendar.DAY_OF_MONTH)) {
                val isToday = off == 0 && d == today
                put1(d.toString(), if (isToday) Color.WHITE else fg, isToday)
            }
        }
        prev.setOnClickListener { off--; draw() }
        next.setOnClickListener { off++; draw() }
        draw()
        showFly("cal", p, FrameLayout.LayoutParams(pw, WRAP, Gravity.BOTTOM or Gravity.END).apply {
            bottomMargin = tbH + dp(10); marginEnd = dp(8)
        })
    }

    // ---------- Widgets ----------
    private fun showWidgets() {
        val dm = resources.displayMetrics
        val pw = minOf(dm.widthPixels - dp(16), dp(380))
        val p = panelBox()
        val hr = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        p.addView(tv(if (hr < 12) "Good morning" else if (hr < 18) "Good afternoon" else "Good evening", 18f, fg, true))
        val sv = ScrollView(this)
        val body = LinearLayout(this)
        body.orientation = LinearLayout.VERTICAL
        sv.addView(body)
        p.addView(sv, LinearLayout.LayoutParams(MATCH, 0, 1f).apply { topMargin = dp(12) })

        val now = Date()
        val c0 = card()
        c0.addView(tv(android.text.format.DateFormat.getTimeFormat(this).format(now), 40f, fg))
        c0.addView(tv(SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(now), 13f, sub))
        body.addView(c0, LinearLayout.LayoutParams(MATCH, WRAP).apply { bottomMargin = dp(8) })

        fun meter(title: String, big: String, note: String, pct: Int) {
            val c = card()
            c.addView(tv(title, 12f, sub))
            c.addView(tv(big, 22f, fg, true))
            val pb = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
            pb.max = 100
            pb.progress = pct
            pb.progressTintList = ColorStateList.valueOf(accent)
            c.addView(pb, LinearLayout.LayoutParams(MATCH, dp(10)).apply { topMargin = dp(6) })
            c.addView(tv(note, 11f, sub))
            body.addView(c, LinearLayout.LayoutParams(MATCH, WRAP).apply { bottomMargin = dp(8) })
        }

        val (lvl, chg) = battery()
        meter("Battery", "$lvl%", if (chg) "Charging" else "On battery", lvl)
        val st = StatFs(Environment.getDataDirectory().path)
        val tot = st.totalBytes
        val free = st.availableBytes
        meter("Storage", Formatter.formatFileSize(this, tot - free),
            Formatter.formatFileSize(this, free) + " free of " + Formatter.formatFileSize(this, tot),
            ((tot - free) * 100 / tot).toInt())
        val mi = ActivityManager.MemoryInfo()
        (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mi)
        meter("Memory", Formatter.formatFileSize(this, mi.totalMem - mi.availMem),
            Formatter.formatFileSize(this, mi.availMem) + " available",
            ((mi.totalMem - mi.availMem) * 100 / mi.totalMem).toInt())

        showFly("widgets", p, FrameLayout.LayoutParams(pw, MATCH, Gravity.START or Gravity.BOTTOM).apply {
            bottomMargin = tbH + dp(10); topMargin = dp(12); marginStart = dp(8)
        }, true)
    }

    // ---------- Task view ----------
    private fun showTask() {
        val dm = resources.displayMetrics
        val p = LinearLayout(this)
        p.orientation = LinearLayout.VERTICAL
        p.setBackgroundColor(dim)
        p.setPadding(dp(16), dp(20), dp(16), dp(16))
        p.isClickable = true
        p.addView(tv("Task view", 20f, fg, true))
        val rec = lst("rec").mapNotNull { byId(it) }
        val sv = ScrollView(this)
        val body = LinearLayout(this)
        body.orientation = LinearLayout.VERTICAL
        sv.addView(body)
        p.addView(sv, LinearLayout.LayoutParams(MATCH, 0, 1f).apply { topMargin = dp(14) })
        if (rec.isEmpty()) {
            body.addView(tv("No recent apps yet. Open an app from Start and it will appear here.", 13f, sub))
        } else {
            val g = GridLayout(this)
            g.columnCount = 2
            val cw = (dm.widthPixels - dp(32)) / 2 - dp(8)
            rec.forEach { a ->
                val f = FrameLayout(this)
                f.background = rounded(cardBg, dp(10), stroke)
                val c = LinearLayout(this)
                c.orientation = LinearLayout.VERTICAL
                c.gravity = Gravity.CENTER
                val iv = ImageView(this)
                iv.setImageDrawable(a.ic())
                c.addView(iv, LinearLayout.LayoutParams(dp(48), dp(48)))
                val t = tv(a.label, 12f, fg)
                t.maxLines = 1
                t.ellipsize = TextUtils.TruncateAt.END
                t.setPadding(dp(8), dp(8), dp(8), 0)
                c.addView(t)
                f.addView(c, FrameLayout.LayoutParams(MATCH, MATCH))
                val x = tv("✕", 14f, sub)
                x.setPadding(dp(12), dp(8), dp(12), dp(8))
                x.setOnClickListener { put("rec", lst("rec").filter { it != a.id }); showTask() }
                f.addView(x, FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP or Gravity.END))
                f.setOnClickListener { launch(a) }
                g.addView(f, GridLayout.LayoutParams().apply { width = cw; height = dp(140); setMargins(dp(4), dp(4), dp(4), dp(4)) })
            }
            body.addView(g)
        }
        val chip = tv("Desktop 1", 12f, fg)
        chip.setPadding(dp(16), dp(8), dp(16), dp(8))
        chip.background = rounded(cardBg, dp(8), stroke)
        p.addView(chip, LinearLayout.LayoutParams(WRAP, WRAP).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(10) })
        showFly("task", p, FrameLayout.LayoutParams(MATCH, MATCH).apply { bottomMargin = tbH })
    }
}
