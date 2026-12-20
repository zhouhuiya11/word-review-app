package com.example.myapplication20.data

/** 内置词库：点击“导入词库”时可一键导入，便于离线演示。 */
object BuiltinWords {

    data class Entry(val word: String, val phonetic: String, val meaning: String, val example: String)

    val BOOKS: Map<String, List<Entry>> = linkedMapOf(
        "四级核心词库" to listOf(
            Entry("abandon", "/əˈbændən/", "v. 放弃；抛弃", "He abandoned the plan at last."),
            Entry("ability", "/əˈbɪləti/", "n. 能力；才能", "She has the ability to solve it."),
            Entry("absorb", "/əbˈzɔːrb/", "v. 吸收；使专注", "Plants absorb water from soil."),
            Entry("achieve", "/əˈtʃiːv/", "v. 实现；达到", "We achieved our goal."),
            Entry("adapt", "/əˈdæpt/", "v. 适应；改编", "He adapted to the new life."),
            Entry("advocate", "/ˈædvəkeɪt/", "v. 提倡；拥护", "They advocate a healthy diet."),
            Entry("benefit", "/ˈbenɪfɪt/", "n. 益处 v. 有益于", "Reading benefits us a lot."),
            Entry("challenge", "/ˈtʃælɪndʒ/", "n. 挑战 v. 向…挑战", "It is a big challenge for me."),
            Entry("conclude", "/kənˈkluːd/", "v. 得出结论；结束", "We concluded the meeting early."),
            Entry("consequence", "/ˈkɑːnsəkwens/", "n. 后果；结果", "Think about the consequences."),
            Entry("contribute", "/kənˈtrɪbjuːt/", "v. 贡献；促成", "Everyone can contribute to it."),
            Entry("efficient", "/ɪˈfɪʃnt/", "adj. 高效的；有效率的", "This is an efficient method."),
            Entry("emphasize", "/ˈemfəsaɪz/", "v. 强调", "He emphasized the importance of it."),
            Entry("fundamental", "/ˌfʌndəˈmentl/", "adj. 基本的；根本的", "It is a fundamental rule."),
            Entry("generate", "/ˈdʒenəreɪt/", "v. 产生；生成", "The sun generates heat."),
            Entry("illustrate", "/ˈɪləstreɪt/", "v. 说明；举例说明", "Let me illustrate with an example."),
            Entry("maintain", "/meɪnˈteɪn/", "v. 维持；保养", "We should maintain a good habit."),
            Entry("participate", "/pɑːrˈtɪsɪpeɪt/", "v. 参加；参与", "She participated in the contest."),
            Entry("significant", "/sɪɡˈnɪfɪkənt/", "adj. 重要的；显著的", "It made a significant difference."),
            Entry("transform", "/trænsˈfɔːrm/", "v. 转变；改造", "The city was transformed."),
        ),
        "考研高频词库" to listOf(
            Entry("accomplish", "/əˈkɑːmplɪʃ/", "v. 完成；实现", "He accomplished the task on time."),
            Entry("accumulate", "/əˈkjuːmjəleɪt/", "v. 积累；积聚", "She accumulated much experience."),
            Entry("adequate", "/ˈædɪkwət/", "adj. 充足的；适当的", "We have adequate time to prepare."),
            Entry("apparent", "/əˈpærənt/", "adj. 显然的；表面上的", "It is apparent that he is tired."),
            Entry("approach", "/əˈproʊtʃ/", "n. 方法 v. 接近", "We need a new approach."),
            Entry("assess", "/əˈses/", "v. 评估；评定", "Teachers assess our progress."),
            Entry("complex", "/ˈkɑːmpleks/", "adj. 复杂的", "It is a complex problem."),
            Entry("crucial", "/ˈkruːʃl/", "adj. 至关重要的", "Sleep is crucial to health."),
            Entry("decline", "/dɪˈklaɪn/", "v. 下降；拒绝", "Sales declined last year."),
            Entry("demonstrate", "/ˈdemənstreɪt/", "v. 证明；演示", "He demonstrated the method."),
        )
    )
}