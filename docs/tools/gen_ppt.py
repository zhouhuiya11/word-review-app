# -*- coding: utf-8 -*-
"""生成期末项目答辩 PPT：基础版（11 页）/ 增强版（12 页），均 16:9。

用法：python gen_ppt.py 姓名 学号
"""
import os
import sys
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SHOTS = os.path.join(BASE, "screenshots")

PRIMARY = RGBColor(0x5B, 0x5B, 0xD6)
DARK = RGBColor(0x1F, 0x23, 0x33)
GRAY = RGBColor(0x6B, 0x72, 0x80)
LIGHT = RGBColor(0xEE, 0xEE, 0xFF)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)
FONT = "微软雅黑"

STUDENT = sys.argv[1] if len(sys.argv) > 1 else "XXX"
STUDENT_ID = sys.argv[2] if len(sys.argv) > 2 else "XXXXXXXXXX"


def tb(slide, left, top, width, height, text, size=18, color=DARK, bold=False, align=PP_ALIGN.LEFT, spacing=1.15):
    box = slide.shapes.add_textbox(Inches(left), Inches(top), Inches(width), Inches(height))
    tf = box.text_frame
    tf.word_wrap = True
    lines = text.split("\n")
    for i, line in enumerate(lines):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.alignment = align
        p.line_spacing = spacing
        r = p.add_run()
        r.text = line
        r.font.size = Pt(size)
        r.font.bold = bold
        r.font.color.rgb = color
        r.font.name = FONT
    return box


def rect(slide, left, top, width, height, fill, line=None, rounded=False):
    from pptx.enum.shapes import MSO_SHAPE
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE if rounded else MSO_SHAPE.RECTANGLE,
                                   Inches(left), Inches(top), Inches(width), Inches(height))
    shape.fill.solid()
    shape.fill.fore_color.rgb = fill
    if line is None:
        shape.line.fill.background()
    else:
        shape.line.color.rgb = line
        shape.line.width = Pt(1)
    shape.shadow.inherit = False
    return shape


def header(slide, title, no):
    rect(slide, 0, 0, 13.333, 0.95, PRIMARY)
    tb(slide, 0.55, 0.18, 10.5, 0.6, title, size=26, color=WHITE, bold=True)
    tb(slide, 11.6, 0.28, 1.3, 0.5, f"{no:02d}", size=18, color=LIGHT, bold=True, align=PP_ALIGN.RIGHT)


def bullets(slide, left, top, width, height, items, size=17, gap=8):
    box = slide.shapes.add_textbox(Inches(left), Inches(top), Inches(width), Inches(height))
    tf = box.text_frame
    tf.word_wrap = True
    for i, item in enumerate(items):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.space_after = Pt(gap)
        p.line_spacing = 1.25
        r = p.add_run()
        r.text = "●  " + item if not item.startswith("  ") else "      " + item.strip()
        r.font.size = Pt(size if not item.startswith("  ") else size - 3)
        r.font.color.rgb = DARK if not item.startswith("  ") else GRAY
        r.font.name = FONT
    return box


def pic(slide, name, left, top, height=None, width=None):
    path = os.path.join(SHOTS, name)
    if not os.path.exists(path):
        return None
    if height is not None:
        return slide.shapes.add_picture(path, Inches(left), Inches(top), height=Inches(height))
    return slide.shapes.add_picture(path, Inches(left), Inches(top), width=Inches(width))


def card(slide, left, top, width, height, title, body, title_color=PRIMARY):
    rect(slide, left, top, width, height, WHITE, line=RGBColor(0xDD, 0xDE, 0xEA), rounded=True)
    rect(slide, left, top + 0.22, 0.08, 0.42, PRIMARY)
    tb(slide, left + 0.25, top + 0.18, width - 0.4, 0.5, title, size=17, bold=True, color=title_color)
    tb(slide, left + 0.25, top + 0.72, width - 0.45, height - 0.85, body, size=13, color=GRAY, spacing=1.3)


def build(enh):
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)
    BLANK = prs.slide_layouts[6]

    # 1 封面
    s = prs.slides.add_slide(BLANK)
    rect(s, 0, 0, 13.333, 7.5, RGBColor(0xF5, 0xF6, 0xFA))
    rect(s, 0, 0, 0.35, 7.5, PRIMARY)
    tb(s, 1.1, 1.5, 11, 0.6, "Android 开发技术 · 期末项目", size=20, color=PRIMARY, bold=True)
    if enh:
        tb(s, 1.1, 2.2, 11, 1.1, "单词记忆 App（B4）· 增强版", size=50, color=DARK, bold=True)
        tb(s, 1.1, 3.3, 11, 0.8, "基础版主 App ＋ 伴生模块 P1 桌面小组件", size=30, color=PRIMARY, bold=True)
        tech = "Kotlin · Room · ViewModel · 协程 · WorkManager · AppWidget"
    else:
        tb(s, 1.1, 2.2, 11, 1.1, "单词记忆 App（B4）· 基础版", size=50, color=DARK, bold=True)
        tb(s, 1.1, 3.3, 11, 0.8, "仅主 App（不含伴生模块） ｜ 2 学分", size=30, color=PRIMARY, bold=True)
        tech = "Kotlin · Room · ViewModel · 协程 · WorkManager"
    tb(s, 1.1, 4.45, 11, 0.6, "艾宾浩斯遗忘曲线复习 · 词库管理 · 测试模式 · 预览单词", size=18, color=GRAY)
    rect(s, 1.1, 5.25, 2.2, 0.05, PRIMARY)
    tb(s, 1.1, 5.5, 11, 1.0,
       "汇报人：" + STUDENT + "（物联网241班）    学号：" + STUDENT_ID + "\n" + tech +
       "\n仓库：https://github.com/zhouhuiya11/word-review-app",
       size=15, color=GRAY, spacing=1.35)

    # 2 背景与目标
    s = prs.slides.add_slide(BLANK)
    header(s, "项目背景与目标", len(prs.slides))
    goal_items = [
        "背单词最大的问题是「记了又忘」",
        "遗忘有规律：学完后遗忘先快后慢",
        "艾宾浩斯遗忘曲线给出复习时间点",
        "",
        "项目目标",
        "  用艾宾浩斯曲线自动安排每个单词的复习时间",
        "  词库可增删改查、可导入、可按状态筛选",
        "  复习与测试两种模式检验记忆效果",
        "  单词可朗读、可在线预览英文释义",
    ]
    if enh:
        goal_items.append("  桌面小组件随时看到待复习数据并一键进入")
    bullets(s, 0.7, 1.35, 6.1, 5.5, goal_items, size=18)
    if enh:
        card(s, 7.1, 1.4, 5.55, 2.3, "主 App（2 学分）", "题目 B4 单词记忆\n必做：词库管理 / 艾宾浩斯复习\n自选：预览单词（TTS + 在线释义）")
        card(s, 7.1, 3.95, 5.55, 2.3, "伴生模块（1 学分）", "题目 P1 桌面小组件\n强制技术点：AppWidget + RemoteViews\n读取主 App 数据 + 一键快捷入口")
    else:
        card(s, 7.1, 1.4, 5.55, 2.3, "主 App（2 学分 · 基础版）", "题目 B4 单词记忆\n必做：词库管理 / 艾宾浩斯复习\n自选：预览单词（TTS + 在线释义）")
        card(s, 7.1, 3.95, 5.55, 2.3, "基础版与增强版", "基础版：仅主 App（即本 PPT 内容）\n增强版 = 基础版 + 伴生模块\n增强版多：P1 桌面小组件（AppWidget + RemoteViews）")

    # 3 功能结构
    s = prs.slides.add_slide(BLANK)
    header(s, "功能总览", len(prs.slides))
    card(s, 0.6, 1.35, 3.95, 2.55, "首页仪表盘",
         "待复习 / 已掌握 / 词库总数 / 今日已复习\n今日待复习预览（点击进详情）\n每日 20:00 提醒开关 + 测试提醒")
    card(s, 4.7, 1.35, 3.95, 2.55, "词库管理",
         "RecyclerView 列表 + 搜索\n全部 / 待复习 / 已掌握 筛选\n导入内置词库 / 粘贴文本导入 / 空状态")
    card(s, 8.8, 1.35, 3.95, 2.55, "单词详情（预览）",
         "音标 · 释义 · 例句 · 复习阶段\nTTS 朗读发音\n在线词典英文释义 · 编辑 / 删除")
    card(s, 0.6, 4.15, 3.95, 2.55, "艾宾浩斯复习",
         "到期单词逐张卡片复习\n先回忆 → 显示释义 → 评分\n忘记 / 模糊 / 认识 → 计算下次时间")
    card(s, 4.7, 4.15, 3.95, 2.55, "测试模式",
         "四选一：英文选中文释义\n随机干扰项，即时对错反馈\n答错自动重置并进入复习队列")
    if enh:
        card(s, 8.8, 4.15, 3.95, 2.55, "P1 桌面小组件",
             "主屏展示待复习词数、已掌握进度\n「开始复习」「词库」一键入口\n数据变化自动刷新")
    else:
        card(s, 8.8, 4.15, 3.95, 2.55, "每日提醒（WorkManager）",
             "每天 20:00 检查待复习数量并发通知\n点击通知直达复习页\n未授权通知权限时静默降级")

    # 4 技术架构
    s = prs.slides.add_slide(BLANK)
    header(s, "技术架构", len(prs.slides))
    layers = [
        ("表现层 UI", "6 个 Activity（继承 BaseActivity）+ 5 个 ViewModel + WordAdapter\nStateFlow 状态驱动：加载态 / 空态 / 错误态 / 完成态", PRIMARY),
        ("业务层 domain", "SpacedRepetition 艾宾浩斯算法（含单元测试）  ·  QuizGenerator 四选一题目生成\n纯 Kotlin，无 Android 依赖", RGBColor(0x43, 0x43, 0xB8)),
        ("数据层 data", "Room：Word / WordDao / AppDatabase / WordRepository\nSharedPreferences：SettingsPrefs · 内置词库 BuiltinWords · 导入解析 WordImporter", RGBColor(0x6D, 0x6D, 0xE0)),
        ("能力层", "网络 DictionaryApi（dictionaryapi.dev） · WorkManager 每日提醒 · TextToSpeech 朗读", RGBColor(0x85, 0x85, 0xE8)),
    ]
    if enh:
        layers.append(("伴生模块", "WordWidgetProvider（AppWidgetProvider + RemoteViews + PendingIntent）读取 Room 数据", RGBColor(0x9A, 0x9A, 0xEE)))
    y = 1.3
    for name, desc, color in layers:
        rect(s, 0.7, y, 2.4, 0.95, color, rounded=True)
        tb(s, 0.7, y + 0.24, 2.4, 0.5, name, size=16, color=WHITE, bold=True, align=PP_ALIGN.CENTER)
        rect(s, 3.25, y, 9.35, 0.95, WHITE, line=RGBColor(0xDD, 0xDE, 0xEA), rounded=True)
        tb(s, 3.5, y + 0.1, 9.0, 0.8, desc, size=13, color=DARK, spacing=1.25)
        y += 1.12
    tb(s, 0.7, 6.95, 12, 0.4, "Kotlin 2.2 · AGP 9.4 · Room 2.8.5（KSP）· Lifecycle 2.9.4 · WorkManager 2.11.2 · Coroutines 1.10.2", size=13, color=GRAY)

    # 5 数据设计
    s = prs.slides.add_slide(BLANK)
    header(s, "数据设计：Room + SharedPreferences", len(prs.slides))
    rows = [
        ("id", "Long 主键自增", "单词 ID"),
        ("word", "String 唯一索引", "英文单词（防重复）"),
        ("meaning / phonetic / example", "String", "释义 / 音标 / 例句"),
        ("book", "String", "自定义 / 四级核心词库 / 考研高频词库 / 导入词库"),
        ("stage", "Int", "艾宾浩斯阶段 0~7，8 = 已掌握"),
        ("nextReviewAt", "Long", "下次复习时间戳，0 表示新词立即到期"),
        ("reviewCount / wrongCount", "Int", "复习次数 / 遗忘次数"),
        ("createdAt / lastReviewedAt", "Long", "添加时间 / 最近复习时间"),
    ]
    table_shape = s.shapes.add_table(len(rows) + 1, 3, Inches(0.7), Inches(1.35), Inches(8.3), Inches(4.7))
    tbl = table_shape.table
    tbl.columns[0].width = Inches(2.9)
    tbl.columns[1].width = Inches(1.9)
    tbl.columns[2].width = Inches(3.5)
    heads = ["字段", "类型", "说明"]
    for j, h in enumerate(heads):
        c = tbl.cell(0, j)
        c.text = h
        c.fill.solid(); c.fill.fore_color.rgb = PRIMARY
        for p in c.text_frame.paragraphs:
            for r in p.runs:
                r.font.size = Pt(13); r.font.bold = True; r.font.color.rgb = WHITE; r.font.name = FONT
    for i, row in enumerate(rows, start=1):
        for j, val in enumerate(row):
            c = tbl.cell(i, j)
            c.text = val
            c.fill.solid(); c.fill.fore_color.rgb = WHITE if i % 2 else RGBColor(0xF4, 0xF4, 0xFB)
            for p in c.text_frame.paragraphs:
                for r in p.runs:
                    r.font.size = Pt(12); r.font.color.rgb = DARK; r.font.name = FONT
    card(s, 9.3, 1.35, 3.4, 2.2, "数据库", "word_review.db\nversion = 1\n表 words（word 唯一索引）", title_color=PRIMARY)
    card(s, 9.3, 3.8, 3.4, 2.2, "SharedPreferences", "word_settings\nkey: reminder_enabled\n记录每日提醒开关", title_color=PRIMARY)

    # 6 核心算法
    s = prs.slides.add_slide(BLANK)
    header(s, "核心算法：艾宾浩斯复习调度", len(prs.slides))
    tb(s, 0.7, 1.25, 12, 0.5, "8 个复习阶段间隔：5 分钟 → 30 分钟 → 12 小时 → 1 天 → 2 天 → 4 天 → 7 天 → 15 天 →（已掌握）", size=17, color=DARK, bold=True)
    stages = ["5 分钟", "30 分钟", "12 小时", "1 天", "2 天", "4 天", "7 天", "15 天", "已掌握"]
    x = 0.7
    for i, st in enumerate(stages):
        color = PRIMARY if i < 8 else RGBColor(0x16, 0xA3, 0x4A)
        rect(s, x, 1.95, 1.22, 0.85, color if i % 2 == 0 else RGBColor(0x43, 0x43, 0xB8) if i < 8 else color, rounded=True)
        tb(s, x, 2.12, 1.22, 0.5, st, size=14, color=WHITE, bold=True, align=PP_ALIGN.CENTER)
        x += 1.36
    card(s, 0.7, 3.2, 3.95, 3.3, "认识  KNOW", "阶段 +1（上限 8 = 已掌握）\n下次复习间隔 = 当前阶段对应的间隔\n例：新词认识 → 第 1 阶段，5 分钟后再复习")
    card(s, 4.7, 3.2, 3.95, 3.3, "有点模糊  FUZZY", "停留在当前阶段\n间隔减半，最少 5 分钟\n例：第 3 阶段（1 天）→ 12 小时后")
    card(s, 8.7, 3.2, 3.95, 3.3, "忘记了  FORGOT", "阶段重置为 0\n5 分钟后重新复习\nwrongCount +1；测试答错同样重置")
    tb(s, 0.7, 6.7, 12, 0.5, "单元测试 SpacedRepetitionTest（6 个用例）全部通过 · 纯 Kotlin 逻辑，无 Android 依赖", size=14, color=PRIMARY, bold=True)

    # 7 界面演示 1
    s = prs.slides.add_slide(BLANK)
    header(s, "界面演示 ① 首页 · 词库 · 新增校验", len(prs.slides))
    pic(s, "01_home.png", 0.55, 1.25, height=5.95)
    tb(s, 0.55, 7.15, 3.2, 0.3, "首页仪表盘", size=12, color=GRAY, align=PP_ALIGN.CENTER)
    pic(s, "05_word_list.png", 4.15, 1.25, height=5.95)
    tb(s, 4.15, 7.15, 3.2, 0.3, "词库管理列表", size=12, color=GRAY, align=PP_ALIGN.CENTER)
    pic(s, "10_edit_validation.png", 7.75, 1.25, height=5.95)
    tb(s, 7.75, 7.15, 3.2, 0.3, "新增表单校验", size=12, color=GRAY, align=PP_ALIGN.CENTER)
    bullets(s, 11.15, 1.6, 2.1, 5.5, ["自动导入", "内置词库", "", "筛选", "搜索", "", "必填", "校验", "Toast", "", "重启", "数据", "仍在"], size=15)

    # 8 界面演示 2
    s = prs.slides.add_slide(BLANK)
    header(s, "界面演示 ② 详情 · 在线释义 · 复习 · 测试", len(prs.slides))
    pic(s, "07_online_preview.png", 0.45, 1.25, height=5.95)
    tb(s, 0.4, 7.15, 3.1, 0.3, "在线预览英文释义", size=12, color=GRAY, align=PP_ALIGN.CENTER)
    pic(s, "09_review_rated.png", 3.85, 1.25, height=5.95)
    tb(s, 3.8, 7.15, 3.1, 0.3, "复习评分与下次时间", size=12, color=GRAY, align=PP_ALIGN.CENTER)
    pic(s, "12_quiz_feedback.png", 7.25, 1.25, height=5.95)
    tb(s, 7.05, 7.15, 3.1, 0.3, "测试模式答题反馈", size=12, color=GRAY, align=PP_ALIGN.CENTER)
    pic(s, "13_quiz_result.png", 10.3, 1.25, height=5.95)
    tb(s, 10.25, 7.15, 3.0, 0.3, "测试结果页", size=12, color=GRAY, align=PP_ALIGN.CENTER)

    # 9 后台任务与权限
    s = prs.slides.add_slide(BLANK)
    header(s, "后台提醒 · 网络请求 · 权限降级", len(prs.slides))
    card(s, 0.6, 1.35, 6.0, 2.4, "WorkManager 每日提醒",
         "每天 20:00 周期任务 ReminderWorker\n查询到期待复习数量 → 发通知（点击进入复习页）\n未授权通知权限 / 通知被关闭 → 静默降级，App 仍可用")
    card(s, 6.85, 1.35, 6.0, 2.4, "在线词典（真实网络 API）",
         "GET api.dictionaryapi.dev/api/v2/entries/en/{word}\nHttpURLConnection + JSON 解析 → 音标 + 词性 + 英文释义\n失败时红色错误文案，不影响本地功能")
    pic(s, "15_permission_dialog.png", 1.15, 4.0, height=3.35)
    pic(s, "16_permission_denied_toast.png", 4.35, 4.0, height=3.35)
    bullets(s, 7.2, 4.1, 5.6, 3.0, [
        "Android 13+ 运行时申请 POST_NOTIFICATIONS",
        "拒绝后：关闭提醒开关、取消周期任务、Toast 说明",
        "不崩溃、不重复弹窗，复习列表与统计照常使用",
        "加载态：ProgressBar",
        "空态：词库为空 / 筛选无结果 / 测试词不足 4 个",
        "错误态：在线释义失败提示",
    ], size=15)

    # 伴生模块（仅增强版）
    if enh:
        s = prs.slides.add_slide(BLANK)
        header(s, "伴生模块 P1：桌面小组件", len(prs.slides))
        pic(s, "17_widget_home.png", 0.8, 1.25, height=5.95)
        tb(s, 0.7, 7.15, 3.5, 0.3, "主屏小组件：待复习 21 词 / 已掌握 0/21", size=12, color=GRAY, align=PP_ALIGN.CENTER)
        pic(s, "18_widget_jump_review.png", 4.4, 1.25, height=5.95)
        tb(s, 4.2, 7.15, 3.2, 0.3, "点击「开始复习」一键进入复习页", size=12, color=GRAY, align=PP_ALIGN.CENTER)
        bullets(s, 7.9, 1.45, 5.0, 5.6, [
            "技术点：AppWidgetProvider + RemoteViews + PendingIntent",
            "展示：待复习词数、已掌握进度（直接读取主 App 的 Room 数据）",
            "一键入口：「开始复习」→ ReviewActivity；「词库」→ WordListActivity",
            "刷新：onUpdate / 主 App 页面 onResume / 增删改、复习、答题后手动 refresh / 30 分钟定时兜底",
            "独立运行在系统桌面，可独立演示",
            "增强版 = 基础版主 App + 伴生模块，两者差异清晰",
        ], size=15)

    # 测试与 Git
    s = prs.slides.add_slide(BLANK)
    header(s, "测试与 Git 开发记录", len(prs.slides))
    if enh:
        test_text = ("单元测试：SpacedRepetitionTest 6 个用例全部通过\n模拟器实测：新增、必填校验、force-stop 重启持久化、\n"
                     "导入、在线预览、复习评分、测试模式、\n权限拒绝降级、桌面小组件添加与跳转")
    else:
        test_text = ("单元测试：SpacedRepetitionTest 6 个用例全部通过\n模拟器实测：新增、必填校验、force-stop 重启持久化、\n"
                     "导入、在线预览、复习评分、测试模式、\n权限拒绝降级；基础版 APK 单独编译并实测首页/词库正常")
    card(s, 0.6, 1.3, 6.0, 2.6, "测试", test_text)
    card(s, 6.85, 1.3, 6.0, 2.6, "问题与解决",
         "wordRepository 包名导入错误 → 修正 import 后编译通过\nEdge-to-Edge 遮挡 → BaseActivity 统一处理 insets\n本机无 Git → winget 安装 Git 2.56\ngithub.com 解析不可达 → hosts 指定可达 IP 后推送成功")
    git_body = ("chore: 初始化 Android 工程与 Gradle 依赖配置\n"
                "feat(data): 添加单词实体、Room 数据库与仓库\n"
                "feat(domain): 实现艾宾浩斯遗忘曲线复习调度算法 · test: 添加艾宾浩斯算法单元测试\n"
                "feat(ui): 实现首页仪表盘 / 词库管理列表页 / 单词详情预览页 / 新增与编辑表单页\n"
                "feat(ui): 实现艾宾浩斯复习页与复习队列 · 实现测试模式页面\n"
                "feat(widget): 添加伴生模块 P1 桌面小组件 · docs: 添加 README 与运行截图")
    if not enh:
        git_body += "\n基础版源码位于仓库 basic/ 目录（与根目录增强版共用同一提交历史）"
    card(s, 0.6, 4.1, 12.25, 2.5, "Git 提交记录（节选，共 25 次有意义的提交）", git_body)

    # 总结
    s = prs.slides.add_slide(BLANK)
    header(s, "总结与展望", len(prs.slides))
    if enh:
        sum_items = [
            "完整实现 B4 单词记忆 App 与 P1 桌面小组件",
            "Room + Flow + ViewModel + 协程的响应式数据流",
            "艾宾浩斯算法 / 出题器独立成模块并配单元测试",
            "真实网络 API + WorkManager 后台任务 + 权限降级",
            "小组件读取主 App 数据，一键进入核心页面",
        ]
        future = "在线发音（Media3 播放音频）\n词库文件选择器导入\n复习统计图表 / 深色模式\n小组件自定义预览图"
    else:
        sum_items = [
            "完整实现 B4 单词记忆 App（基础版，仅主 App）",
            "Room + Flow + ViewModel + 协程的响应式数据流",
            "艾宾浩斯算法 / 出题器独立成模块并配单元测试",
            "真实网络 API + WorkManager 后台任务 + 权限降级",
            "基础版可独立编译运行；增强版 = 基础版 + 桌面小组件",
        ]
        future = "在线发音（Media3 播放音频）\n词库文件选择器导入\n复习统计图表 / 深色模式"
    bullets(s, 0.7, 1.4, 6.0, 5.4, sum_items, size=18)
    card(s, 7.0, 1.4, 5.7, 2.5, "后续可扩展", future)
    tb(s, 7.0, 4.3, 5.7, 1.2, "谢谢观看！", size=40, color=PRIMARY, bold=True)
    tb(s, 7.0, 5.5, 5.7, 0.8, "仓库：github.com/zhouhuiya11/word-review-app", size=14, color=GRAY)

    out = os.path.join(BASE, "单词记忆App答辩PPT-增强版.pptx" if enh else "单词记忆App答辩PPT-基础版.pptx")
    prs.save(out)
    print("saved", out, "slides =", len(prs.slides))


if __name__ == "__main__":
    build(False)
    build(True)