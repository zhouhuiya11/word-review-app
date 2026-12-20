package com.example.myapplication20.ui

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import com.example.myapplication20.R
import com.example.myapplication20.data.Word
import com.example.myapplication20.widget.WordWidgetProvider

/** 新增 / 编辑单词表单页 */
class WordEditActivity : BaseActivity() {

    companion object {
        const val EXTRA_WORD_ID = "word_id"
    }

    private val viewModel: WordEditViewModel by viewModels()
    private var wordId: Long = 0L
    private var existing: Word? = null

    private lateinit var etWord: EditText
    private lateinit var etMeaning: EditText
    private lateinit var etPhonetic: EditText
    private lateinit var etExample: EditText
    private lateinit var tvError: TextView
    private lateinit var tvTitle: TextView

    override fun layoutId(): Int = R.layout.activity_word_edit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wordId = intent.getLongExtra(EXTRA_WORD_ID, 0L)

        tvTitle = findViewById(R.id.tv_title)
        etWord = findViewById(R.id.et_word)
        etMeaning = findViewById(R.id.et_meaning)
        etPhonetic = findViewById(R.id.et_phonetic)
        etExample = findViewById(R.id.et_example)
        tvError = findViewById(R.id.tv_error)

        findViewById<View>(R.id.btn_back).setOnClickListener { goBack() }

        if (wordId > 0) {
            tvTitle.text = "编辑单词"
            viewModel.load(wordId) { w ->
                existing = w
                if (w != null) {
                    etWord.setText(w.word)
                    etMeaning.setText(w.meaning)
                    etPhonetic.setText(w.phonetic)
                    etExample.setText(w.example)
                }
            }
        }

        findViewById<View>(R.id.btn_save).setOnClickListener {
            viewModel.save(
                existing = existing,
                word = etWord.text.toString(),
                meaning = etMeaning.text.toString(),
                phonetic = etPhonetic.text.toString(),
                example = etExample.text.toString()
            ) { ok, message ->
                if (ok) {
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    WordWidgetProvider.refresh(this)
                    finish()
                } else {
                    tvError.text = message
                    tvError.visibility = View.VISIBLE
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}