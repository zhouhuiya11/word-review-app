package com.example.myapplication20.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication20.R
import com.example.myapplication20.data.Word
import com.example.myapplication20.domain.SpacedRepetition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 词库列表适配器 */
class WordAdapter(
    private val onClick: (Word) -> Unit
) : ListAdapter<Word, WordAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Word>() {
            override fun areItemsTheSame(oldItem: Word, newItem: Word): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Word, newItem: Word): Boolean = oldItem == newItem
        }
        private val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
    }

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvWord: TextView = itemView.findViewById(R.id.tv_word)
        val tvPhonetic: TextView = itemView.findViewById(R.id.tv_phonetic)
        val tvMeaning: TextView = itemView.findViewById(R.id.tv_meaning)
        val tvStage: TextView = itemView.findViewById(R.id.tv_stage)
        val tvDueInfo: TextView = itemView.findViewById(R.id.tv_due_info)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_word, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val word = getItem(position)
        val now = System.currentTimeMillis()
        holder.tvWord.text = word.word
        holder.tvPhonetic.text = word.phonetic.ifBlank { "—" }
        holder.tvMeaning.text = word.meaning
        holder.tvStage.text = SpacedRepetition.stageLabel(word.stage)
        holder.tvDueInfo.text = when {
            SpacedRepetition.isMastered(word.stage) -> "已掌握 · 共复习 ${word.reviewCount} 次"
            word.nextReviewAt <= now -> "待复习 · 已复习 ${word.reviewCount} 次"
            else -> "下次复习：" + dateFormat.format(Date(word.nextReviewAt))
        }
        holder.itemView.setOnClickListener { onClick(word) }
    }
}