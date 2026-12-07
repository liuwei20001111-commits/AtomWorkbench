
package com.example.atomworkbench

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import android.widget.LinearLayout.LayoutParams

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var appGrid: GridLayout
    private lateinit var search: EditText
    private var apps: List<ResolveInfo> = emptyList()

    private val ink = Color.rgb(27, 35, 48)
    private val muted = Color.rgb(112, 121, 137)
    private val bg = Color.rgb(244, 246, 250)
    private val accent = Color.rgb(30, 165, 126)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        buildUi()
        loadApps()
    }

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(20), dp(18), dp(20), dp(8))
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(content)

        val top = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }

        val title = TextView(this).apply {
            text = "原子工作台"
            textSize = 27f
            setTextColor(ink)
            typeface = Typeface.DEFAULT_BOLD
        }

        top.addView(title, LayoutParams(0, -2, 1f))

        top.addView(TextView(this).apply {
            text = "●  本机模式"
            textSize = 12f
            setTextColor(accent)
            setPadding(dp(10), dp(7), dp(10), dp(7))
            background = rounded(Color.rgb(225, 247, 239), 20)
        })

        content.addView(top)

        content.addView(TextView(this).apply {
            text = "把常用应用与快捷入口，放进一个轻盈的空间"
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(7), 0, dp(18))
        })

        content.addView(section("快捷空间"))

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(Color.rgb(225, 241, 237), 24)
        }

        hero.addView(TextView(this).apply {
            text = "随手启动 · 一触即达"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ink)
        })

        hero.addView(TextView(this).apply {
            text = "此版本提供应用启动与快捷工作区。系统级跨应用小窗和原子组件需要厂商系统权限，普通应用无法完全接管。"
            textSize = 13f
            setTextColor(Color.rgb(70, 95, 91))
            setPadding(0, dp(8), 0, dp(14))
        })

        val quick = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        quick.addView(
            quickButton("全部应用") {
                search.requestFocus()
                showKeyboard(search)
            },
            LayoutParams(0, dp(44), 1f)
        )

        quick.addView(View(this), LayoutParams(dp(10), 1))

        quick.addView(
            quickButton("刷新列表") {
                loadApps()
            },
            LayoutParams(0, dp(44), 1f)
        )

        hero.addView(quick)
        content.addView(hero)

        content.addView(section("应用库"))

        search = EditText(this).apply {
            hint = "搜索已安装应用"
            textSize = 15f
            setSingleLine(true)
            setTextColor(ink)
            setPadding(dp(14), 0, dp(14), 0)
            background = rounded(Color.WHITE, 16)
        }

        content.addView(
            search,
            LayoutParams(-1, dp(52)).apply {
                topMargin = dp(10)
                bottomMargin = dp(12)
            }
        )

        appGrid = GridLayout(this).apply {
            columnCount = 3
        }

        content.addView(appGrid)

        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                renderApps(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        content.addView(section("能力说明"))
        content.addView(
            infoCard(
                "快捷启动",
                "读取系统可见的启动器应用，点击图标即可打开。"
            )
        )
        content.addView(
            infoCard(
                "工作区",
                "当前为基础版；后续可加入收藏、分组和自定义卡片布局。"
            )
        )
        content.addView(
            infoCard(
                "系统限制",
                "不申请无障碍、悬浮窗或后台常驻等高风险权限。任意应用小窗取决于系统是否开放接口。"
            )
        )

        root.addView(scroll, LayoutParams(-1, 0, 1f))

        val bottom = TextView(this).apply {
            text = "工作台     ·     应用     ·     我的"
            gravity = Gravity.CENTER
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(12), 0, dp(8))
        }

        root.addView(bottom)
        setContentView(root)
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)

        apps = packageManager.queryIntentActivities(intent, 0)
            .filter {
                it.activityInfo.packageName != packageName
            }
            .distinctBy {
                it.activityInfo.packageName
            }
            .sortedBy {
                it.loadLabel(packageManager).toString().lowercase()
            }

        renderApps(search.text.toString())
    }

    private fun renderApps(query: String) {
        appGrid.removeAllViews()

        val filtered = apps.filter {
            it.loadLabel(packageManager)
                .toString()
                .contains(query, true)
        }

        if (filtered.isEmpty()) {
            val empty = TextView(this).apply {
                text = if (apps.isEmpty())
                    "暂未读取到可启动应用"
                else
                    "没有匹配的应用"

                textSize = 14f
                setTextColor(muted)
                setPadding(dp(8), dp(20), dp(8), dp(20))
            }

            appGrid.addView(empty)
            return
        }

        filtered.forEach { info ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(6), dp(12), dp(6), dp(12))
                background = rounded(Color.WHITE, 18)
                isClickable = true
                isFocusable = true

                setOnClickListener {
                    val launch =
                        packageManager.getLaunchIntentForPackage(
                            info.activityInfo.packageName
                        )

                    if (launch != null) {
                        try {
                            startActivity(launch)
                        } catch (_: Exception) {
                            Toast.makeText(
                                this@MainActivity,
                                "无法启动此应用",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }

            val icon = ImageView(this).apply {
                setImageDrawable(info.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            tile.addView(icon, LayoutParams(dp(48), dp(48)))

            tile.addView(
                TextView(this).apply {
                    text = info.loadLabel(packageManager)
                    textSize = 12f
                    setTextColor(ink)
                    gravity = Gravity.CENTER
                    maxLines = 2
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    setPadding(0, dp(8), 0, 0)
                },
                LayoutParams(-1, -2)
            )

            val lp = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(112)
                columnSpec = GridLayout.spec(
                    GridLayout.UNDEFINED,
                    1f
                )
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }

            appGrid.addView(tile, lp)
        }
    }

    private fun section(text: String) = TextView(this).apply {
        this.text = text
        textSize = 17f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(ink)
        setPadding(0, dp(20), 0, dp(8))
    }

    private fun infoCard(title: String, body: String): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = rounded(Color.WHITE, 18)
        }

        box.addView(TextView(this).apply {
            text = title
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ink)
        })

        box.addView(TextView(this).apply {
            text = body
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(5), 0, 0)
        })

        box.layoutParams = LayoutParams(-1, -2).apply {
            bottomMargin = dp(8)
        }

        return box
    }

    private fun quickButton(
        label: String,
        action: () -> Unit
    ) = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 14f
        setTextColor(ink)
        background = rounded(Color.WHITE, 14)
        isClickable = true
        setOnClickListener {
            action()
        }
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun dp(value: Int) =
        (value * resources.displayMetrics.density).toInt()

    private fun showKeyboard(view: View) {
        view.requestFocus()

        val imm = getSystemService(
            android.content.Context.INPUT_METHOD_SERVICE
        ) as android.view.inputmethod.InputMethodManager

        imm.showSoftInput(
            view,
            android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT
        )
    }
}
