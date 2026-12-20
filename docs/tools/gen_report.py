# -*- coding: utf-8 -*-
"""生成《单词记忆 App 开发文档》Word 文档、PPT、代码问答卷。"""
import os
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))  # docs/
SHOTS = os.path.join(BASE, "screenshots")
PRIMARY = RGBColor(0x43, 0x43, 0xB8)


def set_cn_font(run, name="宋体", size=10.5, bold=False, color=None, mono=False):
    run.font.name = "Consolas" if mono else name
    run._element.rPr.rFonts.set(qn("w:eastAsia"), name)
    run.font.size = Pt(size)
    run.bold = bold
    if color is not None:
        run.font.color.rgb = color


def shade(paragraph, color="F2F3F7"):
    pPr = paragraph._p.get_or_add_pPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), color)
    pPr.append(shd)


class Builder:
    def __init__(self, path):
        self.doc = Document()
        sec = self.doc.sections[0]
        sec.left_margin = Cm(2.2)
        sec.right_margin = Cm(2.2)
        sec.top_margin = Cm(2.0)
        sec.bottom_margin = Cm(2.0)
        style = self.doc.styles["Normal"]
        style.font.name = "宋体"
        style.font.size = Pt(10.5)
        style.element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")
        self.out = path

    def title(self, text, sub=None):
        p = self.doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r = p.add_run(text)
        set_cn_font(r, "微软雅黑", 22, True, PRIMARY)
        if sub:
            p2 = self.doc.add_paragraph()
            p2.alignment = WD_ALIGN_PARAGRAPH.CENTER
            r2 = p2.add_run(sub)
            set_cn_font(r2, "微软雅黑", 10.5, False, RGBColor(0x6B, 0x72, 0x80))

    def h1(self, text):
        p = self.doc.add_paragraph()
        p.paragraph_format.space_before = Pt(14)
        p.paragraph_format.space_after = Pt(6)
        r = p.add_run(text)
        set_cn_font(r, "微软雅黑", 15, True, PRIMARY)

    def h2(self, text):
        p = self.doc.add_paragraph()
        p.paragraph_format.space_before = Pt(8)
        p.paragraph_format.space_after = Pt(4)
        r = p.add_run(text)
        set_cn_font(r, "微软雅黑", 12, True, RGBColor(0x1F, 0x23, 0x33))

    def p(self, text, bold=False):
        p = self.doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.35
        p.paragraph_format.space_after = Pt(4)
        r = p.add_run(text)
        set_cn_font(r, "宋体", 10.5, bold)
        return p

    def bullet(self, text):
        p = self.doc.add_paragraph(style="List Bullet")
        p.paragraph_format.line_spacing = 1.3
        p.paragraph_format.space_after = Pt(2)
        r = p.add_run(text)
        set_cn_font(r, "宋体", 10.5)

    def code(self, text):
        for line in text.strip("\n").split("\n"):
            p = self.doc.add_paragraph()
            p.paragraph_format.line_spacing = 1.0
            p.paragraph_format.space_after = Pt(0)
            p.paragraph_format.left_indent = Cm(0.4)
            shade(p)
            r = p.add_run(line if line else " ")
            set_cn_font(r, "宋体", 9, mono=True)
        self.doc.add_paragraph().paragraph_format.space_after = Pt(2)

    def table(self, headers, rows, widths=None):
        t = self.doc.add_table(rows=1, cols=len(headers))
        t.style = "Table Grid"
        t.alignment = WD_TABLE_ALIGNMENT.CENTER
        hdr = t.rows[0].cells
        for i, h in enumerate(headers):
            hdr[i].text = ""
            r = hdr[i].paragraphs[0].add_run(h)
            set_cn_font(r, "微软雅黑", 9.5, True, RGBColor(0xFF, 0xFF, 0xFF))
            tcPr = hdr[i]._tc.get_or_add_tcPr()
            shd = OxmlElement("w:shd")
            shd.set(qn("w:val"), "clear")
            shd.set(qn("w:fill"), "5B5BD6")
            tcPr.append(shd)
        for row in rows:
            cells = t.add_row().cells
            for i, val in enumerate(row):
                cells[i].text = ""
                r = cells[i].paragraphs[0].add_run(str(val))
                set_cn_font(r, "宋体", 9.5)
        if widths:
            for row in t.rows:
                for i, w in enumerate(widths):
                    row.cells[i].width = Cm(w)
        self.doc.add_paragraph().paragraph_format.space_after = Pt(2)
        return t

    def img(self, name, caption, width_cm=6.6):
        path = os.path.join(SHOTS, name)
        if not os.path.exists(path):
            return
        p = self.doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_after = Pt(2)
        p.add_run().add_picture(path, width=Cm(width_cm))
        c = self.doc.add_paragraph()
        c.alignment = WD_ALIGN_PARAGRAPH.CENTER
        c.paragraph_format.space_after = Pt(8)
        r = c.add_run(caption)
        set_cn_font(r, "宋体", 9, False, RGBColor(0x6B, 0x72, 0x80))

    def save(self):
        self.doc.save(self.out)
        print("saved", self.out)


def build_report(variant="enhanced"):
    enh = variant == "enhanced"
    out_name = "单词记忆App开发文档-增强版.docx" if enh else "单词记忆App开发文档-基础版.docx"
    b = Builder(os.path.join(BASE, out_name))
    if enh:
        b.title("《单词记忆》Android 期末项目开发文档（增强版）",
                "题目 B4 单词记忆 App ＋ 伴生模块 P1 桌面小组件 ｜ Kotlin + Room + WorkManager + AppWidget")
    else:
        b.title("《单词记忆》Android 期末项目开发文档（基础版）",
                "题目 B4 单词记忆 App（基础版，仅主 App，不含伴生模块） ｜ Kotlin + Room + WorkManager")
    import sys
    if len(sys.argv) > 2:
        b.p("姓　名：" + sys.argv[1] + "　　学　号：" + sys.argv[2] + "　　班　级：物联网241班")
    b.p("项目仓库：https://github.com/zhouhuiya11/word-review-app　　开发工具：Android Studio　　"
        "语言：Kotlin　　最低运行版本：Android 7.0（API 24），targetSdk 37")

    # 一、项目概述
    b.h1("一、项目概述")
    if enh:
        b.p("本工程为「单词记忆」增强版，包含一个主 App（《Android 移动终端应用开发技术》，2 学分）与一个伴生模块（《实战》，1 学分），"
            "即：增强版 = 基础版 + 伴生模块。主 App 基于艾宾浩斯遗忘曲线安排每个单词的复习时间，提供词库管理、复习队列、"
            "测试模式与单词预览（朗读发音 + 在线英文释义）；伴生模块为桌面小组件（AppWidget），"
            "在系统主屏展示今日待复习词数与已掌握进度，并提供「开始复习」「词库」两个一键入口。"
            "基础版与本增强版的完整差异见第七章「版本说明」。")
    else:
        b.p("本工程为「单词记忆」基础版，只包含主 App（《Android 移动终端应用开发技术》，2 学分），不含伴生模块。"
            "App 基于艾宾浩斯遗忘曲线安排每个单词的复习时间，提供词库管理、复习队列、"
            "测试模式与单词预览（朗读发音 + 在线英文释义），以及基于 WorkManager 的每日复习提醒。"
            "增强版 = 基础版 + 伴生模块 P1 桌面小组件，基础版与增强版的差异见第七章「版本说明」。")
    b.h2("1. 开发环境")
    b.table(["项目", "版本 / 说明"], [
        ["开发工具", "Android Studio（AGP 9.4.0，Gradle 9.6.0，内置 Kotlin 2.2.10）"],
        ["compileSdk / targetSdk / minSdk", "37 / 37 / 24"],
        ["主要依赖", "Room 2.8.5（KSP 2.3.16）、Lifecycle 2.9.4、WorkManager 2.11.2、Coroutines 1.10.2、Material 1.10.0"],
        ["测试设备", "Android 模拟器 Medium Phone（API 37，1080×2400）"],
        ["包名", "com.example.myapplication20"],
    ], widths=[4.6, 11.4])

    # 二、需求分析
    b.h1("二、需求分析")
    b.h2("1. 功能需求")
    req_rows = [
        ["首页仪表盘", "统计 / 预览 / 提醒", "待复习、已掌握、词库总数、今日已复习；预览最多 3 个到期单词；每日提醒开关与测试提醒"],
        ["词库管理", "列表 / 搜索 / 筛选 / 导入", "RecyclerView 列表；按全部/待复习/已掌握筛选；关键词搜索；导入内置词库或粘贴文本导入"],
        ["单词详情（预览单词）", "预览 / 朗读 / 在线释义", "显示音标、释义、例句、复习阶段与下次复习时间；TTS 朗读；调用在线词典获取英文释义；编辑、删除"],
        ["新增 / 编辑", "表单校验", "单词、释义必填，为空或重名时拒绝保存并提示"],
        ["艾宾浩斯复习", "复习队列 / 评分调度", "到期单词逐张卡片复习，回忆后显示释义，按「忘记了 / 模糊 / 认识」计算下次复习时间"],
        ["测试模式", "四选一选择题", "随机抽词生成题目，答错立即重置为第 0 阶段并进入复习队列，结束显示答对数"],
        ["每日提醒", "WorkManager 后台任务", "每天 20:00 检查到期数量并发送通知，未授权通知权限时静默降级"],
        ["伴生模块 P1", "桌面小组件", "桌面展示待复习词数、已掌握进度，一键跳转复习页 / 词库页"],
    ]
    if enh:
        b.table(["模块", "功能点", "说明"], req_rows, widths=[3.0, 3.4, 9.6])
    else:
        b.table(["模块", "功能点", "说明"], [r for r in req_rows if r[0] != "伴生模块 P1"], widths=[3.0, 3.4, 9.6])

    b.h2("2. 最低复杂度标准对照")
    b.table(["要求", "本项目实现"], [
        ["① ≥4 个界面，含「列表→详情」导航", "6 个 Activity：MainActivity（首页）、WordListActivity（列表）、WordDetailActivity（详情）、WordEditActivity（新增/编辑）、ReviewActivity（复习）、QuizActivity（测试）；词库列表点击条目进入单词详情"],
        ["② 数据持久化", "Room 数据库 word_review.db（表 words）+ SharedPreferences（提醒开关）"],
        ["③ 至少一项硬能力", "网络请求：api.dictionaryapi.dev 真实在线词典；后台任务：WorkManager 每日提醒；设备能力：TextToSpeech 朗读"],
        ["④ 协程 + ViewModel，生命周期正确", "6 个 ViewModel 均暴露 StateFlow；Activity 在 lifecycleScope + repeatOnLifecycle(STARTED) 中收集；数据库/网络操作在 Dispatchers.IO 执行"],
        ["⑤ 权限申请与降级处理", "Android 13+ 申请 POST_NOTIFICATIONS；拒绝后关闭系统提醒、开关复位并 Toast 说明「仍可在 App 内查看待复习单词」，其余功能不受影响"],
        ["⑥ 自定义业务逻辑模块", "SpacedRepetition（艾宾浩斯 8 阶段间隔调度，含单元测试）、QuizGenerator（干扰项题目生成）"],
        ["⑦ 加载态 / 空态 / 错误态", "列表/复习/测试有 ProgressBar 加载态与空状态视图；在线释义失败显示红色错误提示；复习完成有完成态；词库为空引导新增"],
    ], widths=[4.6, 11.4])

    # 三、功能结构
    b.h1("三、功能结构")
    tree = """单词记忆 App（com.example.myapplication20）
├── 首页 MainActivity ─────────── 统计卡片 · 开始复习 · 词库管理 · 测试模式 · 新增单词 · 每日提醒 · 待复习预览
├── 词库 WordListActivity ─────── 搜索框 · 全部/待复习/已掌握筛选 · 导入词库 · 新增 · 列表 → 单词详情
├── 详情 WordDetailActivity ───── 音标/释义/例句 · 朗读发音(TTS) · 在线预览(网络) · 编辑 · 删除
├── 编辑 WordEditActivity ─────── 新增 / 编辑表单（单词、释义必填校验，重名校验）
├── 复习 ReviewActivity ───────── 到期队列卡片 · 显示释义 · 忘记了/模糊/认识 → 更新阶段与下次复习时间
├── 测试 QuizActivity ─────────── 四选一答题 · 对错反馈 · 结果页（答对数）"""
    if enh:
        tree += """
└── 伴生模块 P1  WordWidgetProvider ─ 桌面小组件：待复习 N 词 · 已掌握 M/T · 开始复习 · 词库
        └── 数据层：WordRepository ←→ Room(AppDatabase / WordDao) ； SettingsPrefs(SharedPreferences)"""
    else:
        tree += """
└── 数据层：WordRepository ←→ Room(AppDatabase / WordDao) ； SettingsPrefs(SharedPreferences)"""
    b.code(tree)

    # 四、系统设计
    b.h1("四、系统设计")
    b.h2("1. 分层架构")
    b.p("工程采用单模块 :app，按职责分包，UI 层只依赖 ViewModel，ViewModel 只依赖仓库与业务算法，便于单元测试与维护：")
    arch_rows = [
        ["表现层 UI", "ui/：BaseActivity、6 个 Activity、5 个 ViewModel、WordAdapter", "页面渲染、用户交互、状态收集；BaseActivity 统一处理 Edge-to-Edge 状态栏内边距"],
        ["业务逻辑 domain", "SpacedRepetition、QuizGenerator", "艾宾浩斯间隔计算、选择题生成，纯 Kotlin 无 Android 依赖，可跑 JVM 单元测试"],
        ["数据层 data", "Word、WordDao、AppDatabase、WordRepository、BuiltinWords、WordImporter、SettingsPrefs", "Room 实体/DAO/数据库、仓库封装、内置词库与导入解析、提醒设置"],
        ["网络 net", "DictionaryApi", "HttpURLConnection 请求在线词典并解析 JSON"],
        ["后台 reminder", "Notifications、ReminderWorker、ReminderScheduler", "通知渠道、每日 20:00 周期任务、测试提醒"],
    ]
    if enh:
        arch_rows.append(["伴生模块 widget", "WordWidgetProvider", "AppWidgetProvider + RemoteViews，读取 Room 数据刷新桌面组件"])
    b.table(["层次", "包 / 类", "职责"], arch_rows, widths=[2.8, 5.4, 7.8])

    b.h2("2. 页面与导航关系")
    if enh:
        nav_rows = [
            ["MainActivity 首页", "启动页 / 桌面小组件", "复习、词库列表、测试模式、新增单词、单词详情（点击预览项）"],
            ["WordListActivity 词库", "首页「词库管理」/ 小组件「词库」", "单词详情、新增单词、导入词库对话框"],
            ["WordDetailActivity 详情", "词库列表 / 首页预览", "编辑、删除（确认后返回）、TTS 朗读、在线释义"],
            ["WordEditActivity 编辑", "首页 / 词库 / 详情「编辑」", "保存成功返回，失败停留并提示"],
            ["ReviewActivity 复习", "首页「开始复习」/ 小组件「开始复习」/ 通知点击", "评分后自动切换下一张卡片，完成显示完成态"],
            ["QuizActivity 测试", "首页「测试模式」", "答题 → 下一题 → 结果页 → 再测一次 / 返回首页"],
        ]
    else:
        nav_rows = [
            ["MainActivity 首页", "启动页", "复习、词库列表、测试模式、新增单词、单词详情（点击预览项）"],
            ["WordListActivity 词库", "首页「词库管理」", "单词详情、新增单词、导入词库对话框"],
            ["WordDetailActivity 详情", "词库列表 / 首页预览", "编辑、删除（确认后返回）、TTS 朗读、在线释义"],
            ["WordEditActivity 编辑", "首页 / 词库 / 详情「编辑」", "保存成功返回，失败停留并提示"],
            ["ReviewActivity 复习", "首页「开始复习」/ 通知点击", "评分后自动切换下一张卡片，完成显示完成态"],
            ["QuizActivity 测试", "首页「测试模式」", "答题 → 下一题 → 结果页 → 再测一次 / 返回首页"],
        ]
    b.table(["页面", "入口", "去向"], nav_rows, widths=[3.4, 5.2, 7.4])

    # 五、数据库与接口设计
    b.h1("五、数据库与接口设计")
    b.h2("1. Room 数据库 word_review.db（version = 1）")
    b.p("表 words 结构（word 字段唯一索引，防止重复单词）：")
    b.table(["字段", "类型", "说明"], [
        ["id", "Long（主键自增）", "单词 ID"],
        ["word", "String（唯一索引）", "英文单词"],
        ["meaning", "String", "中文释义"],
        ["phonetic", "String", "音标（可空）"],
        ["example", "String", "例句（可空）"],
        ["book", "String", "所属词库：自定义 / 四级核心词库 / 考研高频词库 / 导入词库"],
        ["stage", "Int", "艾宾浩斯阶段：0~7 为复习阶段，8 = 已掌握"],
        ["nextReviewAt", "Long", "下次复习时间戳（毫秒），0 表示新词立即到期"],
        ["reviewCount", "Int", "累计复习次数"],
        ["wrongCount", "Int", "累计遗忘（答错）次数"],
        ["createdAt / lastReviewedAt", "Long", "添加时间 / 最近一次复习时间"],
    ], widths=[4.0, 4.2, 7.8])

    b.h2("2. WordDao 主要接口")
    b.table(["方法", "SQL 语义 / 作用"], [
        ["observeAll(): Flow<List<Word>>", "SELECT * FROM words ORDER BY id DESC，列表与首页统计实时刷新"],
        ["observeById(id): Flow<Word?>", "单词详情页实时观察"],
        ["getDue(now, masteredStage)", "SELECT * WHERE stage < 8 AND nextReviewAt <= now ORDER BY nextReviewAt，取到期复习队列"],
        ["findByWord(word)", "唯一性校验（新增/编辑查重）"],
        ["getAll() / countAll() / countMastered() / countReviewedSince()", "统计与首页仪表盘数据来源" + ("，也是桌面小组件的数据来源" if enh else "")],
        ["insert / insertIgnore / update / delete", "增删改；导入词库用 IGNORE 冲突策略跳过重复词"],
    ], widths=[6.0, 10.0])

    b.h2("3. SharedPreferences")
    b.p("文件名 word_settings，键 reminder_enabled（Boolean）：记录用户是否开启每日 20:00 提醒。")

    b.h2("4. 网络接口：在线词典")
    b.p("接口地址：GET https://api.dictionaryapi.dev/api/v2/entries/en/{word}（免费、无需 Key）。返回 JSON 数组，"
        "取前 2 条词条的 phonetic 以及前 3 个 meanings 的 partOfSpeech + definitions[0].definition，"
        "整理为「音标 + · [词性] 释义」多行文本。连接/读取超时 8 秒，非 200 状态抛出异常并在页面显示红色错误文案。")

    b.h2("5. 后台任务")
    b.p("WorkManager 唯一周期任务 daily_review_reminder：周期 1 天，首次延迟到最近一个 20:00，策略 UPDATE。"
        "ReminderWorker 在 IO 线程查询到期数量；若未授权 POST_NOTIFICATIONS 或系统通知被关闭则直接成功返回（静默降级）；"
        "否则发出通知「今日有 N 个单词待复习」，点击通知进入 ReviewActivity。")

    # 六、关键实现
    b.h1("六、关键实现")
    b.h2("1. 艾宾浩斯遗忘曲线调度（SpacedRepetition）")
    b.p("8 个复习阶段对应间隔：5 分钟 → 30 分钟 → 12 小时 → 1 天 → 2 天 → 4 天 → 7 天 → 15 天；再前进一次即达到第 8 阶段「已掌握」。"
        "用户每次复习后按评分计算新阶段与下次复习时间：")
    b.bullet("认识（KNOW）：阶段 +1（上限 8），间隔取「当前阶段」对应的间隔；")
    b.bullet("有点模糊（FUZZY）：停留在当前阶段，间隔减半（最少 5 分钟）；")
    b.bullet("忘记了（FORGOT）：阶段重置为 0，5 分钟后重新复习，wrongCount +1；")
    b.bullet("测试模式答错的单词调用 markWrong()，同样重置为第 0 阶段并立即到期。")
    b.code(
"""fun nextState(stage: Int, rating: ReviewRating, now: Long): Pair<Int, Long> {
    val current = stage.coerceAtLeast(0)
    return when (rating) {
        ReviewRating.KNOW -> {
            val nextStage = (current + 1).coerceAtMost(MASTERED_STAGE)
            val interval = if (current >= MASTERED_STAGE) INTERVALS_MINUTES.last()
                           else INTERVALS_MINUTES[current]
            nextStage to (now + interval * 60_000L)
        }
        ReviewRating.FUZZY -> {
            val interval = (intervalMinutes(current) / 2).coerceAtLeast(5L)
            current to (now + interval * 60_000L)
        }
        ReviewRating.FORGOT -> 0 to (now + INTERVALS_MINUTES[0] * 60_000L)
    }
}""")

    b.h2("2. 测试题生成器（QuizGenerator）")
    b.p("从词库中随机抽取最多 8 个词作为题干，为每个词随机挑 3 个其它词的释义作为干扰项，打乱顺序组成四选一；"
        "词库不足 4 个词时返回空列表，页面展示空状态并引导去词库管理。")
    b.code(
"""fun generate(words: List<Word>, count: Int = 8, random: Random = Random.Default): List<QuizQuestion> {
    val pool = words.filter { it.meaning.isNotBlank() }
    if (pool.size < 4) return emptyList()
    val picked = pool.shuffled(random).take(count)
    return picked.map { target ->
        val distractors = pool.asSequence()
            .filter { it.id != target.id && it.meaning != target.meaning }
            .map { it.meaning }.distinct().shuffled(random).take(3).toList()
        val options = (distractors + target.meaning).shuffled(random)
        QuizQuestion(target, options, options.indexOf(target.meaning))
    }
}""")

    b.h2("3. 协程 + ViewModel + StateFlow")
    b.p("以首页 MainViewModel 为例：把 Room 的 Flow 与「当前时间」StateFlow 用 combine 组合，"
        "输出 HomeUiState（加载中、待复习数、已掌握数、总数、今日已复习数、预览列表）。"
        "Room 数据变化时自动重新计算，无需手动刷新；Activity 只在 STARTED 状态收集，避免后台更新 UI。")
    b.code(
"""val uiState: StateFlow<HomeUiState> =
    combine(repository.allWords, now) { words, current ->
        val due = words.filter { !SpacedRepetition.isMastered(it.stage) && it.nextReviewAt <= current }
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        HomeUiState(loading = false, dueCount = due.size,
            masteredCount = words.count { SpacedRepetition.isMastered(it.stage) },
            totalCount = words.size,
            todayReviewed = words.count { it.lastReviewedAt >= startOfDay },
            preview = due.take(3))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

// Activity 中：
lifecycleScope.launch {
    repeatOnLifecycle(Lifecycle.State.STARTED) { launch { viewModel.uiState.collect { render(it) } } }
}""")

    b.h2("4. 通知权限申请与降级处理")
    b.p("在首页打开「每日复习提醒（20:00）」开关或点击「立即测试提醒」时，若为 Android 13 及以上且未授权 POST_NOTIFICATIONS，"
        "先通过 ActivityResultContracts.RequestPermission 申请；用户拒绝后不崩溃、不反复弹窗：关闭提醒开关、取消周期任务并 Toast 提示，"
        "App 内复习列表与统计仍完全可用（App 内置的复习队列不依赖通知）。")
    b.code(
"""private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    if (granted) {
        enableReminder()
    } else {
        val app = application as WordApp
        app.settings.reminderEnabled = false
        swReminder.isChecked = false
        Toast.makeText(this, "未授予通知权限：已关闭系统提醒，仍可在 App 内查看待复习单词", Toast.LENGTH_LONG).show()
    }
}""")

    b.h2("5. 在线释义与错误态")
    b.code(
"""fun fetchOnline(word: String) {
    _online.value = OnlineState(loading = true)
    viewModelScope.launch {
        try {
            val text = withContext(Dispatchers.IO) { DictionaryApi.fetch(word) }
            _online.value = OnlineState(text = text)
        } catch (e: Exception) {
            _online.value = OnlineState(text = "加载失败：${e.message ?: "网络异常"}，请检查网络后重试", isError = true)
        }
    }
}""")
    b.p("页面同时具备加载态（ProgressBar +「正在请求在线词典…」）、错误态（红色失败文案）与本地空态（「暂无例句」）。")

    b.h2("6. 其他细节")
    b.bullet("BaseActivity 统一在 root 上通过 ViewCompat.setOnApplyWindowInsetsListener 加上状态栏/导航栏内边距，适配 Android 15+ 强制 Edge-to-Edge。")
    b.bullet("WordImporter 支持两种导入格式：JSON 数组 [{word, meaning, phonetic, example}] 或每行「word,释义[,音标[,例句]]」文本。")
    b.bullet("新增/编辑页必填校验：单词或释义为空提示「单词和释义不能为空」；重名提示「该单词已存在于词库中」，均以红色行内错误 + Toast 双重提示。")
    b.bullet("单词详情使用设备本地 TextToSpeech 朗读；设备没有英文语音包时 Toast 提示「设备暂无英文语音包，无法朗读」。")

    # 七、版本说明
    b.h1("七、版本说明（基础版与增强版）")
    b.p("本项目按要求分为基础版与增强版两套源码，关系为：增强版 = 基础版 + 伴生模块（P1 桌面小组件）。两套工程的主 App 代码完全相同，"
        "差异只在于是否包含伴生模块及其注册与刷新调用：")
    b.table(["对比项", "基础版（主 App，2 学分）", "增强版（基础版 ＋ 伴生模块）"], [
        ["包含内容", "仅主 App：首页、词库、详情、编辑、复习、测试、每日提醒", "主 App 全部功能 ＋ P1 桌面小组件"],
        ["工程位置", "仓库 basic/ 目录 → 对应《单词记忆App开发文档-基础版.docx》", "仓库根目录 → 对应《单词记忆App开发文档-增强版.docx》"],
        ["伴生模块代码", "无 widget 包、无小组件布局与描述资源、Manifest 无 receiver", "widget/WordWidgetProvider.kt、widget_word.xml、word_widget_info.xml、bg_widget*.xml"],
        ["页面联动", "无", "首页/词库/详情/编辑/复习/测试在数据变化后调用 WordWidgetProvider.refresh()"],
        ["功能差异", "主屏无小组件", "主屏可添加「复习小组件」：待复习 N 词、已掌握 M/T，一键开始复习 / 词库"],
        ["代码规模", "Kotlin 文件 24 个（主 App）", "Kotlin 文件 25 个（多 WordWidgetProvider.kt）"],
    ], widths=[2.8, 6.6, 6.6])

    if enh:
        b.h2("1. 伴生模块设计（P1 桌面小组件）")
        b.p("伴生模块以 AppWidget + RemoteViews 实现，注册在系统桌面（Launcher），与主 App 位于同一工程、同一仓库：")
        b.bullet("入口：桌面长按空白处 → 小组件 → 单词记忆 → 复习小组件（3×2），独立运行在桌面；")
        b.bullet("展示：今日待复习词数 N、已掌握进度 M/T，数据直接读取主 App 的 Room 数据库（同一进程内通过 WordRepository.getAll() 计算）；")
        b.bullet("一键快捷入口：点击「开始复习」进入主 App 的 ReviewActivity，点击「词库」进入 WordListActivity（PendingIntent）；")
        b.bullet("刷新时机：onUpdate / onEnabled、主 App onResume、新增/编辑/删除/复习/测试答题后调用 WordWidgetProvider.refresh()；同时配置 updatePeriodMillis 30 分钟定时刷新兜底；")
        b.bullet("伴生模块独立可演示：可单独在主屏添加、展示和点击跳转，不依赖主 App 界面先打开；增强版 = 基础版主 App + 伴生模块，两者差异见下文。")
        b.code(
    """companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        fun refresh(context: Context) {
            val appContext = context.applicationContext
            scope.launch {
                val manager = AppWidgetManager.getInstance(appContext)
                val ids = manager.getAppWidgetIds(ComponentName(appContext, WordWidgetProvider::class.java))
                if (ids.isEmpty()) return@launch
                val all = appContext.wordRepository().getAll()
                val now = System.currentTimeMillis()
                val due = all.count { !SpacedRepetition.isMastered(it.stage) && it.nextReviewAt <= now }
                val mastered = all.count { SpacedRepetition.isMastered(it.stage) }
                manager.updateAppWidget(ids, buildViews(appContext, due, mastered, all.size))
            }
        }
    }""")
        b.h2("2. 主 App 与伴生模块的差异")
        b.table(["对比项", "主 App（单词记忆）", "伴生模块（桌面小组件）"], [
            ["运行位置", "独立 App 进程页面（6 个 Activity）", "系统桌面（Launcher 主屏）"],
            ["核心职责", "词库管理、艾宾浩斯复习、测试、预览单词", "展示待复习/已掌握核心数据 + 一键入口"],
            ["强制技术点", "Room、ViewModel、协程、WorkManager、网络", "AppWidgetProvider + RemoteViews + PendingIntent"],
            ["数据来源", "自己维护 Room 数据库", "读取主 App 的 Room 数据库"],
            ["可独立演示", "是", "是（添加到桌面即可展示、点击跳转）"],
        ], widths=[2.8, 6.6, 6.6])

    else:
        b.p("基础版工程只保留主 App 的全部功能：删除 widget 包（WordWidgetProvider.kt）与小组件布局、描述、背景资源（widget_word.xml、word_widget_info.xml、bg_widget.xml、bg_widget_button.xml）；"
            "移除 AndroidManifest 中的小组件 receiver 注册、strings.xml 中的小组件文案，以及各页面与 ViewModel 中调用 WordWidgetProvider.refresh() 的代码。"
            "基础版其余业务代码、Room 数据库结构与复习算法与增强版完全一致。")
        b.p("基础版已单独执行 ./gradlew assembleDebug 与 testDebugUnitTest（编译通过、6 个单元测试全部通过），并在模拟器上安装实测：启动后首页统计（待复习 21 / 已掌握 0 / 词库总数 21）与词库列表页均正常显示，见附录基础版实测截图。"
            "如需桌面小组件功能，请使用增强版工程（增强版 = 基础版 + 伴生模块）。")

    # 八、测试
    b.h1("八、测试与问题记录")
    b.h2("1. 单元测试")
    b.p("app/src/test/.../SpacedRepetitionTest.kt 共 6 个用例，执行 ./gradlew testDebugUnitTest 全部通过：")
    b.bullet("know_advancesStageAndUsesCurrentInterval：认识后阶段 +1 且取当前阶段间隔；")
    b.bullet("know_capsAtMasteredStage：阶段 7 认识后达到已掌握（8），再认识仍保持 8；")
    b.bullet("fuzzy_staysAtStageAndHalvesInterval：模糊停留原阶段、间隔减半，最小 5 分钟；")
    b.bullet("forgot_resetsToStageZero：忘记重置为 0 阶段、5 分钟后复习；")
    b.bullet("applyReview_updatesCounters：复习次数、错误次数、最近复习时间更新正确；")
    b.bullet("labels_areHumanReadable：阶段与间隔的中文文案。")

    b.h2("2. 模拟器功能测试")
    test_rows = [
        ["首次启动", "安装后打开", "自动导入四级核心词库 20 词，显示统计与预览", "通过"],
        ["新增单词", "首页→新增单词，输入 serendipity / n. lucky discovery 保存", "Toast「已添加」，首页词库总数 20→21，预览出现新词", "通过"],
        ["必填校验", "空表单点击保存", "红色行内提示 + Toast「单词和释义不能为空」，未写入", "通过"],
        ["持久化", "adb force-stop 后重新打开", "数据仍为 21 词，重启后保留", "通过"],
        ["词库管理", "进入词库列表、筛选、导入", "列表、筛选标签、导入对话框正常", "通过"],
        ["在线预览", "详情页点击「在线预览」", "显示音标与英文释义；断网/404 显示红色失败文案", "通过"],
        ["艾宾浩斯复习", "开始复习→显示释义→点「认识」", "Toast「「abandon」→ 第 1 阶段，5 分钟后再复习」，进度 1/21→2/21", "通过"],
        ["测试模式", "测试模式答题 8 题", "答对高亮绿色、答错红色并提示正确答案，结果页显示得分", "通过"],
        ["权限降级", "点击立即测试提醒→拒绝通知权限", "Toast 降级说明、开关复位、App 其余功能正常", "通过"],
        ["桌面小组件", "长按桌面→小组件→单词记忆→拖到桌面；点「开始复习」", "显示待复习 21 词 / 已掌握 0/21，点击进入复习页", "通过"],
    ]
    if enh:
        b.table(["测试场景", "操作步骤", "实际结果", "结论"], test_rows, widths=[2.4, 5.0, 6.4, 1.6])
    else:
        basic_rows = [r for r in test_rows if r[0] != "桌面小组件"] + [
            ["基础版安装运行", "安装基础版 APK 后启动首页，点击「词库管理」", "首页显示待复习 21 / 已掌握 0 / 词库总数 21；WordListActivity 正常显示 21 词列表，无崩溃", "通过"],
        ]
        b.table(["测试场景", "操作步骤", "实际结果", "结论"], basic_rows, widths=[2.4, 5.0, 6.4, 1.6])

    b.h2("3. 开发问题与解决记录")
    issue_rows = [
        ["首次编译报错 Unresolved reference 'wordRepository'", "扩展函数 wordRepository() 定义在根包 com.example.myapplication20，ViewModel 中误写为 data 包导入", "统一改为 import com.example.myapplication20.wordRepository 后编译通过"],
        ["页面内容被状态栏遮挡风险", "targetSdk 37（Android 15+）强制 Edge-to-Edge", "BaseActivity 监听 WindowInsets，为 root 设置 padding（水平 16dp、垂直 8dp + 系统栏）"],
        ["本机没有 Git", "新电脑未安装 Git", "通过 winget 安装 Git 2.56，配置 user.name / user.email 后初始化仓库"],
        ["git fetch/push 连接 github.com 超时", "本机 DNS 将 github.com 解析到不可达的 IP", "在 hosts 中为 github.com 指定可连接的 GitHub IP，并重试推送"],
        ["推送时要求认证", "本机未保存 GitHub 凭据", "Git 凭据管理器弹出 GitHub 登录窗口，用户授权后推送成功"],
        ["小组件选择器预览图是默认安卓图标", "word_widget_info.xml 的 previewImage 暂用 ic_launcher", "功能不受影响；后续可替换为组件实际布局截图作为预览图"],
        ["单词详情页朗读不生效", "部分设备没有英文 TTS 语音包", "初始化 TTS 时检测 LANG_MISSING_DATA / LANG_NOT_SUPPORTED，不可用时 Toast 提示"],
    ]
    if enh:
        b.table(["问题", "原因", "解决办法"], issue_rows, widths=[4.6, 5.4, 6.0])
    else:
        b.table(["问题", "原因", "解决办法"], [r for r in issue_rows if not r[0].startswith("小组件")], widths=[4.6, 5.4, 6.0])

    # 九、总结
    b.h1("九、总结")
    if enh:
        b.p("本项目完整实现了题目 B4「单词记忆」App 与 P1 桌面小组件伴生模块（增强版 = 基础版 + 伴生模块）。通过 Room + Flow + ViewModel + 协程"
            "构建了响应式的数据驱动界面，核心的艾宾浩斯间隔算法与题目生成器被抽为纯 Kotlin 模块并配有单元测试；"
            "接入了真实在线词典接口，使用 WorkManager 完成后台提醒并正确处理了 Android 13+ 通知权限的拒绝降级；"
            "桌面小组件直接复用主 App 的数据库和页面入口，做到了「主 App 管数据、小组件看数据+一键进入」。"
            "开发中也遇到了 KSP 版本适配、Edge-to-Edge 适配、Git 网络等问题，均通过查资料与实验逐一解决，"
            "进一步巩固了 Kotlin、Jetpack 组件与 Android 工程化的实践能力。")
        b.p("本增强版在基础版（仅主 App）的基础上只增加了伴生模块：widget 包、小组件布局与资源、Manifest receiver 注册，"
            "以及各页面数据变化后刷新小组件的调用；主 App 其余代码与基础版一致。")
    else:
        b.p("本项目完整实现了题目 B4「单词记忆」App（基础版，仅主 App）。通过 Room + Flow + ViewModel + 协程"
            "构建了响应式的数据驱动界面，核心的艾宾浩斯间隔算法与题目生成器被抽为纯 Kotlin 模块并配有单元测试；"
            "接入了真实在线词典接口，使用 WorkManager 完成后台提醒并正确处理了 Android 13+ 通知权限的拒绝降级。"
            "开发中也遇到了 KSP 版本适配、Edge-to-Edge 适配、Git 网络等问题，均通过查资料与实验逐一解决，"
            "进一步巩固了 Kotlin、Jetpack 组件与 Android 工程化的实践能力。")
        b.p("基础版与增强版（基础版 + 伴生模块 P1 桌面小组件）共用同一主 App 代码，基础版去掉了全部小组件相关文件与注册，"
            "可独立编译运行；增强版在基础版之上增加桌面小组件，详见《单词记忆App开发文档-增强版.docx》。")
    b.p("后续可扩展方向：在线发音（Media3 播放音频）、词库文件选择器导入、复习统计图表、深色模式适配。")

    b.h1("附录：运行截图")
    shots = [
        ("01_home.png", "首页仪表盘（首次启动自动导入 20 词）"),
        ("02_edit_empty.png", "新增单词表单"),
        ("10_edit_validation.png", "空表单保存校验提示（行内提示 + Toast）"),
        ("03_home_after_add.png", "新增 serendipity 后首页词库总数 21"),
        ("04_restart_persist.png", "杀掉进程重新打开 App，数据仍保留"),
        ("05_word_list.png", "词库管理列表页（搜索 / 筛选 / 导入）"),
        ("06_word_detail.png", "单词详情（预览单词）"),
        ("07_online_preview.png", "在线预览英文释义（网络接口）"),
        ("08_review_card.png", "艾宾浩斯复习卡片（1/21）"),
        ("08b_review_revealed.png", "显示释义后选择「忘记了 / 模糊 / 认识」"),
        ("09_review_rated.png", "评分后提示下次复习时间并进入下一词"),
        ("11_quiz_question.png", "测试模式四选一"),
        ("12_quiz_feedback.png", "答题反馈"),
        ("13_quiz_result.png", "测试结果页"),
        ("15_permission_dialog.png", "通知权限申请（Android 13+）"),
        ("16_permission_denied_toast.png", "拒绝权限后的降级提示，App 仍可用"),
    ]
    if enh:
        shots += [
            ("17_widget_home.png", "伴生模块 P1：桌面小组件展示待复习数据"),
            ("18_widget_jump_review.png", "小组件「开始复习」一键进入复习页"),
        ]
    else:
        shots += [
            ("19_basic_home.png", "基础版安装实测：首页统计正常（无小组件）"),
            ("20_basic_list.png", "基础版安装实测：词库列表正常显示 21 词"),
        ]
    for idx, (name, cap) in enumerate(shots, start=1):
        b.img(name, "图 %d %s" % (idx, cap), width_cm=5.6)
    b.save()


def build_qa():
    b = Builder(os.path.join(BASE, "代码问答卷.docx"))
    b.title("《单词记忆》期末项目 · 代码问答卷", "基础版 / 增强版通用 ｜ 题目 B4 单词记忆 App ＋ 伴生模块 P1 桌面小组件（增强版）")
    b.h2("1. 数据是如何存储的？")
    b.p("主数据使用 Room 数据库 word_review.db 中的 words 表存储，每条记录包括单词、释义、音标、例句、所属词库、艾宾浩斯阶段 stage、"
        "下次复习时间 nextReviewAt、复习次数、错误次数、添加时间、最近复习时间；word 字段建了唯一索引防止重复。"
        "通过 WordDao 的挂起函数和 Flow 读写（增删改查、按到期时间查询、统计），由 WordRepository 统一封装给 ViewModel 使用。"
        "提醒开关这类简单配置保存在 SharedPreferences（word_settings → reminder_enabled）。")
    b.h2("2. UI 是如何设计的？")
    b.p("使用 XML 布局文件 + Activity 的方式。共有 6 个页面：MainActivity 首页仪表盘、WordListActivity 词库列表、WordDetailActivity 单词详情、"
        "WordEditActivity 新增/编辑表单、ReviewActivity 复习卡片、QuizActivity 测试答题；所有 Activity 继承 BaseActivity，"
        "由其统一处理状态栏/导航栏的 Edge-to-Edge 内边距。词库列表使用 RecyclerView + ListAdapter；每个页面配一个 ViewModel，"
        "对外暴露 StateFlow 状态（加载中/数据/空/错误），Activity 在 lifecycleScope + repeatOnLifecycle(STARTED) 中收集并渲染，"
        "因此加载态、空态、错误态和完成态都由状态驱动切换。")
    b.h2("3. 本 APP 哪部分功能需要联网？")
    b.p("只有单词详情页的「在线预览」需要联网：它通过 HttpURLConnection 请求免费的在线词典接口 "
        "https://api.dictionaryapi.dev/api/v2/entries/en/{word}，解析返回的 JSON 得到音标和英文释义显示在页面上；"
        "请求失败或单词不存在时显示错误提示，不影响本地的释义、复习、测试等功能。其余功能（词库、艾宾浩斯复习、测试模式、语音朗读 TTS、"
        "每日提醒通知，以及增强版中的桌面小组件）均为本地实现，不需要联网。")
    b.save()


if __name__ == "__main__":
    build_report("basic")
    build_report("enhanced")
    build_qa()
