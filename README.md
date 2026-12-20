# 单词记忆（word-review-app）

Android 开发技术 · 期末项目 **B4 单词记忆 App** + 伴生模块 **P1 桌面小组件**。

基于艾宾浩斯遗忘曲线安排复习计划，支持词库管理、复习队列、四选一测试模式、单词预览（TTS 朗读 + 在线词典英文释义），并通过桌面小组件在系统桌面展示待复习数据、一键进入复习。

## 两个版本（基础版 / 增强版）

> **增强版 = 基础版 + 伴生模块**

| 版本 | 位置 | 说明 | 对应文档 |
| --- | --- | --- | --- |
| 基础版 | `basic/` 目录（独立 Android 工程，可直接用 Android Studio 打开） | 仅主 App：首页、词库、详情、编辑、复习、测试、每日提醒；不含任何小组件代码与注册 | `docs/单词记忆App开发文档-基础版.docx`、`docs/单词记忆App答辩PPT-基础版.pptx` |
| 增强版 | 仓库根目录（本 README 所在工程） | 基础版全部功能 + P1 桌面小组件（AppWidgetProvider + RemoteViews） | `docs/单词记忆App开发文档-增强版.docx`、`docs/单词记忆App答辩PPT-增强版.pptx` |

两版本包名均为 `com.example.myapplication20`，主 App 业务代码一致，差异只在小组件相关文件（`widget/WordWidgetProvider.kt`、`widget_word.xml`、`word_widget_info.xml`、`bg_widget*.xml`、Manifest 中 receiver、各页面 `refresh()` 调用）。代码问答卷、演示录屏两个版本共用一份：`docs/代码问答卷.docx`、`docs/单词记忆App演示录屏.mp4`。

## 功能

- **首页仪表盘**：待复习 / 已掌握 / 词库总数 / 今日已复习统计，今日待复习预览，每日提醒开关
- **词库管理**：搜索、按「全部 / 待复习 / 已掌握」筛选、新增、导入内置词库或粘贴文本导入
- **单词详情（预览单词）**：释义、音标、例句、复习阶段与下次复习时间、TTS 朗读、在线词典英文释义、编辑、删除
- **艾宾浩斯复习**：到期队列逐张卡片复习，按「忘记了 / 模糊 / 认识」更新复习阶段（5 分钟 → 30 分钟 → 12 小时 → 1 天 → 2 天 → 4 天 → 7 天 → 15 天）
- **测试模式**：四选一选择题，答错的单词自动重置为第 0 阶段并立即进入复习队列
- **每日提醒**：WorkManager 每天 20:00 检查待复习数量并发送通知；未授予通知权限时自动降级、App 仍可正常使用
- **伴生模块 P1 桌面小组件**：桌面展示「待复习 N 词 / 已掌握 M / T」，点击「开始复习」直接进入复习页、「词库」进入词库管理

## 技术栈

| 方向 | 实现 |
| --- | --- |
| 语言 | Kotlin |
| 数据持久化 | Room（`word_review.db`，表 `words`）+ SharedPreferences（提醒设置） |
| 异步与生命周期 | Kotlin 协程 + ViewModel + StateFlow + `repeatOnLifecycle` |
| 网络请求 | `HttpURLConnection` 调用 `api.dictionaryapi.dev` 在线词典（JSON 解析） |
| 后台任务 | WorkManager 周期任务（每日 20:00 提醒） |
| 设备能力 | TextToSpeech 语音朗读 |
| 权限与降级 | Android 13+ `POST_NOTIFICATIONS` 运行时申请，拒绝后关闭系统提醒并 Toast 提示 |
| 自定义业务逻辑 | `SpacedRepetition` 艾宾浩斯间隔调度、`QuizGenerator` 干扰项题目生成 |
| 伴生模块 | AppWidgetProvider + RemoteViews |

## 模块结构

```
app/src/main/java/com/example/myapplication20/
├── WordApp.kt                 Application，全局仓库/设置入口
├── data/                      Room 实体、DAO、数据库、仓库、内置词库、导入解析、设置
├── domain/                    SpacedRepetition（艾宾浩斯算法）、QuizGenerator（出题）
├── net/                       DictionaryApi 在线词典
├── reminder/                  Notifications / ReminderWorker / ReminderScheduler
├── ui/                        BaseActivity + 6 个 Activity 及其 ViewModel、WordAdapter
└── widget/                    WordWidgetProvider 桌面小组件
```

## 运行

1. 用 Android Studio 打开工程，等待 Gradle 同步完成；
2. 选择模拟器或真机（Android 7.0+，API 24+），点击 Run；
3. 首次启动自动导入「四级核心词库」（20 词）；
4. 桌面长按 → 小组件 → 单词记忆 → 复习小组件，拖到桌面即可查看。

## 测试

- 单元测试：`./gradlew testDebugUnitTest`（`SpacedRepetitionTest` 覆盖艾宾浩斯算法各评分分支）
- 运行截图见 `docs/screenshots/`

## 代码问答卷（三题）

1. **数据是如何存储的？** 单词、复习阶段、下次复习时间等保存在 Room 数据库 `word_review.db` 的 `words` 表中（`AppDatabase` + `WordDao` + `WordRepository`）；提醒开关保存在 SharedPreferences `word_settings` 中。
2. **UI 是如何设计的？** 使用 XML 布局 + 6 个 Activity（首页、词库列表、单词详情、新增/编辑、复习、测试），统一继承 `BaseActivity` 处理状态栏内边距；列表使用 RecyclerView + ListAdapter；所有页面通过 ViewModel 暴露的 `StateFlow` 驱动加载态 / 空态 / 错误态。
3. **本 App 哪部分功能需要联网？** 单词详情页的「在线预览」会请求 `https://api.dictionaryapi.dev` 获取英文释义（失败时提示错误，不影响本地释义与其他功能）；每日提醒通知由 WorkManager 本地调度。