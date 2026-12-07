package com.example.atomworkbench

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private data class AppEntry(val label: String, val packageName: String)

    private val apps = mutableListOf<AppEntry>()
    private val selected = linkedSetOf<String>()
    private val prefs by lazy {
        getSharedPreferences("atom_workbench", MODE_PRIVATE)
    }

    private var layoutMode = "左右分屏"

    private val bg = Color.rgb(244, 246, 250)
    private val ink = Color.rgb(29, 35, 48)
    private val blue = Color.rgb(48, 105, 232)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        layoutMode = prefs.getString("layout", "左右分屏") ?: "左右分屏"
        selected.addAll(
            prefs.getStringSet("selected", emptySet()) ?: emptySet()
        )

        loadApps()
        buildScreen()
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN, null)
            .addCategory(Intent.CATEGORY_LAUNCHER)

        packageManager.queryIntentActivities(
            intent,
            PackageManager.MATCH_ALL
        )
            .map {
                AppEntry(
                    it.loadLabel(packageManager).toString(),
                    it.activityInfo.packageName
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .forEach { apps.add(it) }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(20))
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(page)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val top = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
        }

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        heading.addView(label("原子工作台", 26, ink, true))
        heading.addView(
            label("把常用应用组合在一个工作空间", 13, Color.GRAY)
        )

        top.addView(
            heading,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        top.addView(
            pill("＋ 添加应用", blue) {
                showAppPicker()
            }
        )

        page.addView(top)
        page.addView(space(18))

        val hero = panel(Color.rgb(232, 239, 255), 22)

        hero.addView(label("我的工作空间", 17, ink, true))
        hero.addView(
            label(
                "自由组合应用卡片，快速进入你的工作状态",
                13,
                Color.rgb(83, 98, 128)
            )
        )

        hero.addView(space(12))

        val modes = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        listOf("左右分屏", "上下分屏", "自由布局").forEach { mode ->
            modes.addView(
                pill(
                    mode,
                    if (layoutMode == mode) blue else Color.WHITE
                ) {
                    layoutMode = mode
                    prefs.edit()
                        .putString("layout", mode)
                        .apply()
                    buildScreen()
                },
                LinearLayout.LayoutParams(0, dp(38), 1f).apply {
                    marginEnd = dp(6)
                }
            )
        }

        hero.addView(modes)
        page.addView(hero)
        page.addView(space(16))

        val titleRow = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
        }

        titleRow.addView(
            label("应用组合", 18, ink, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        titleRow.addView(
            label(selected.size.toString() + " 个应用", 12, Color.GRAY)
        )

        page.addView(titleRow)
        page.addView(space(10))

        val cards = LinearLayout(this).apply {
            orientation =
                if (this@MainActivity.layoutMode == "上下分屏") {
                    LinearLayout.VERTICAL
                } else {
                    LinearLayout.HORIZONTAL
                }
            gravity = Gravity.TOP
        }

        if (selected.isEmpty()) {
            val empty = panel(Color.WHITE, 20)
            empty.gravity = Gravity.CENTER

            empty.addView(
                label("还没有添加应用", 16, ink, true)
            )

            empty.addView(
                label(
                    "点击右上角「添加应用」开始创建工作空间",
                    12,
                    Color.GRAY
                )
            )

            cards.addView(
                empty,
                LinearLayout.LayoutParams(-1, dp(150))
            )
        } else {
            selected.toList().forEach { pkg ->
                val app = apps.firstOrNull {
                    it.packageName == pkg
                }

                if (app != null) {
                    val card = appCard(app)

                    val lp = LinearLayout.LayoutParams(
                        if (layoutMode == "上下分屏") -1 else 0,
                        dp(174),
                        if (layoutMode == "上下分屏") 0f else 1f
                    )

                    lp.setMargins(
                        0,
                        0,
                        if (layoutMode == "上下分屏") 0 else dp(9),
                        dp(9)
                    )

                    cards.addView(card, lp)
                }
            }
        }

        page.addView(cards)
        page.addView(space(8))

        val note = panel(Color.WHITE, 16)

        note.addView(label("功能说明", 14, ink, true))

        note.addView(
            label(
                "当前版本支持应用选择、快捷启动、布局切换和组合保存。" +
                "受 Android/HyperOS 权限限制，普通应用暂不能把其他应用的" +
                "实时界面直接嵌入卡片；这里的卡片用于组织和快速启动应用，" +
                "不代表系统级真实分屏。",
                12,
                Color.GRAY
            )
        )

        page.addView(note)

        setContentView(root)
    }

    private fun appCard(app: AppEntry): LinearLayout {
        val card = panel(Color.WHITE, 20)

        val row = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
        }

        val image = ImageView(this)

        try {
            image.setImageDrawable(
                packageManager.getApplicationIcon(app.packageName)
            )
        } catch (_: Exception) {
        }

        row.addView(
            image,
            LinearLayout.LayoutParams(dp(42), dp(42))
        )

        val names = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        names.addView(label(app.label, 14, ink, true))
        names.addView(label("应用卡片", 11, Color.GRAY))

        row.addView(
            names,
            LinearLayout.LayoutParams(0, -2, 1f).apply {
                marginStart = dp(9)
            }
        )

        row.addView(
            pill("移除", Color.rgb(245, 246, 249)) {
                selected.remove(app.packageName)
                saveSelection()
                buildScreen()
            }
        )

        card.addView(row)
        card.addView(space(14))

        card.addView(
            pill("打开应用", Color.rgb(235, 241, 255)) {
                packageManager
                    .getLaunchIntentForPackage(app.packageName)
                    ?.let {
                        startActivity(it)
                    }
                    ?: Toast.makeText(
                        this,
                        "无法启动此应用",
                        Toast.LENGTH_SHORT
                    ).show()
            },
            LinearLayout.LayoutParams(-1, dp(38))
        )

        card.setOnLongClickListener {
            AlertDialog.Builder(this)
                .setTitle(app.label)
                .setItems(
                    arrayOf("上移", "下移", "移除")
                ) { _, which ->

                    val list = selected.toMutableList()
                    val at = list.indexOf(app.packageName)

                    when (which) {
                        0 -> if (at > 0) {
                            val v = list.removeAt(at)
                            list.add(at - 1, v)
                        }

                        1 -> if (at < list.lastIndex) {
                            val v = list.removeAt(at)
                            list.add(at + 1, v)
                        }

                        2 -> selected.remove(app.packageName)
                    }

                    if (which != 2) {
                        selected.clear()
                        selected.addAll(list)
                    }

                    saveSelection()
                    buildScreen()
                }
                .show()

            true
        }

        return card
    }

    private fun showAppPicker() {
        val choices = apps.filter {
            it.packageName != packageName
        }

        val checked = BooleanArray(choices.size) {
            selected.contains(choices[it].packageName)
        }

        AlertDialog.Builder(this)
            .setTitle("选择要加入的应用")
            .setMultiChoiceItems(
                choices.map { it.label }.toTypedArray(),
                checked
            ) { _, i, on ->
                if (on) {
                    selected.add(choices[i].packageName)
                } else {
                    selected.remove(choices[i].packageName)
                }
            }
            .setPositiveButton("完成") { _, _ ->
                saveSelection()
                buildScreen()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun saveSelection() {
        prefs.edit()
            .putStringSet("selected", selected.toSet())
            .apply()
    }

    private fun panel(
        color: Int,
        radius: Int
    ) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL

        setPadding(
            dp(16),
            dp(16),
            dp(16),
            dp(16)
        )

        background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun pill(
        text: String,
        color: Int,
        action: () -> Unit
    ) = TextView(this).apply {
        this.text = text
        textSize = 12f

        setTextColor(
            if (color == blue) Color.WHITE else ink
        )

        gravity = Gravity.CENTER
        setPadding(dp(12), 0, dp(12), 0)

        background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(18).toFloat()
        }

        setOnClickListener {
            action()
        }
    }

    private fun label(
        text: String,
        size: Int,
        color: Int,
        bold: Boolean = false
    ) = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color)

        if (bold) {
            setTypeface(typeface, Typeface.BOLD)
        }
    }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            1,
            dp(height)
        )
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
