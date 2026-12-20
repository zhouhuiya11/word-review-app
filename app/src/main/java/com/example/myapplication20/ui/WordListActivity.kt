package com.example.myapplication20.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication20.R
import com.example.myapplication20.data.BuiltinWords
import com.example.myapplication20.widget.WordWidgetProvider
import kotlinx.coroutines.launch

class WordListActivity : BaseActivity() {

    private val viewModel: WordListViewModel by viewModels()
    private lateinit var adapter: WordAdapter
    private lateinit var rvWords: RecyclerView
    private lateinit var pbLoading: ProgressBar
    private lateinit var llEmpty: View
    private lateinit var tvEmpty: TextView
    private lateinit var tvCount: TextView
    private lateinit var tvFilterAll: TextView
    private lateinit var tvFilterDue: TextView
    private lateinit var tvFilterMastered: TextView
    private lateinit var tvEmptyBtn: Button

    override fun layoutId(): Int = R.layout.activity_word_list

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        findViewById<View>(R.id.btn_back).setOnClickListener { goBack() }
        rvWords = findViewById(R.id.rv_words)
        pbLoading = findViewById(R.id.pb_loading)
        tvEmpty = findViewById(R.id.tv_empty)
        tvEmptyBtn = findViewById(R.id.btn_empty_add)
        tvCount = findViewById(R.id.tv_count)
        tvFilterAll = findViewById(R.id.tv_filter_all)
        tvFilterDue = findViewById(R.id.tv_filter_due)
        tvFilterMastered = findViewById(R.id.tv_filter_mastered)
        llEmpty = findViewById(R.id.ll_empty)

        adapter = WordAdapter { word ->
            val intent = Intent(this, WordDetailActivity::class.java)
            intent.putExtra(WordDetailActivity.EXTRA_WORD_ID, word.id)
            startActivity(intent)
        }
        rvWords.layoutManager = LinearLayoutManager(this)
        rvWords.adapter = adapter

        findViewById<View>(R.id.btn_add).setOnClickListener {
            startActivity(Intent(this, WordEditActivity::class.java))
        }
        tvEmptyBtn.setOnClickListener {
            startActivity(Intent(this, WordEditActivity::class.java))
        }

        val etSearch = findViewById<EditText>(R.id.et_search)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.setQuery(s?.toString().orEmpty())
            }
        })

        tvFilterAll.setOnClickListener { viewModel.setFilter(WordFilter.ALL) }
        tvFilterDue.setOnClickListener { viewModel.setFilter(WordFilter.DUE) }
        tvFilterMastered.setOnClickListener { viewModel.setFilter(WordFilter.MASTERED) }
        findViewById<View>(R.id.btn_import).setOnClickListener { showImportDialog() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.uiState.collect { render(it) } }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    private fun render(state: WordListUiState) {
        pbLoading.visibility = if (state.loading) View.VISIBLE else View.GONE
        adapter.submitList(state.words) {
            rvWords.scrollToPosition(0)
        }
        val empty = !state.loading && state.words.isEmpty()
        llEmpty.visibility = if (empty) View.VISIBLE else View.GONE
        rvWords.visibility = if (empty) View.GONE else View.VISIBLE
        if (empty) {
            tvEmpty.text = if (state.total == 0) "词库还是空的，先新增或导入词库吧"
            else "没有符合条件的单词"
            tvEmptyBtn.visibility = if (state.total == 0) View.VISIBLE else View.GONE
        }
        tvCount.text = "共 ${state.total} 词 · 当前显示 ${state.words.size} 词"

        setChipSelected(tvFilterAll, state.filter == WordFilter.ALL)
        setChipSelected(tvFilterDue, state.filter == WordFilter.DUE)
        setChipSelected(tvFilterMastered, state.filter == WordFilter.MASTERED)
    }

    private fun setChipSelected(view: TextView, selected: Boolean) {
        view.isSelected = selected
        view.setTextColor(
            ContextCompat.getColor(this, if (selected) R.color.white else R.color.text_primary)
        )
    }

    private fun showImportDialog() {
        val books = BuiltinWords.BOOKS.keys.toList()
        val items = books.map { "导入内置词库：$it" }.toTypedArray() + "粘贴文本导入"
        AlertDialog.Builder(this)
            .setTitle("导入词库")
            .setItems(items) { _, which ->
                if (which < books.size) {
                    viewModel.importBuiltin(books[which]) { n ->
                        Toast.makeText(this, "导入完成：新增 $n 个单词（重复已跳过）", Toast.LENGTH_SHORT).show()
                        WordWidgetProvider.refresh(this)
                    }
                } else {
                    showPasteDialog()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showPasteDialog() {
        val edit = EditText(this).apply {
            hint = "每行一个词条，例如：\napple,苹果\nabandon v.放弃"
            minLines = 5
            setTextSize(14f)
        }
        val density = resources.displayMetrics.density
        val container = FrameLayout(this)
        val pad = (20 * density).toInt()
        container.setPadding(pad, (8 * density).toInt(), pad, 0)
        container.addView(edit)
        AlertDialog.Builder(this)
            .setTitle("粘贴文本导入")
            .setView(container)
            .setPositiveButton("导入") { _, _ ->
                viewModel.importText(edit.text.toString()) { n ->
                    Toast.makeText(this, "导入完成：新增 $n 个单词", Toast.LENGTH_SHORT).show()
                    WordWidgetProvider.refresh(this)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
}