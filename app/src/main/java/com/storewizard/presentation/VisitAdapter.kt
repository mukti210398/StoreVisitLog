package com.storewizard.presentation

import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.storewizard.R
import com.storewizard.databinding.ItemVisitBinding
import com.storewizard.domain.SyncStatus
import com.storewizard.domain.Visit

internal class VisitAdapter(private val retry: (String) -> Unit) :
    ListAdapter<Visit, VisitAdapter.Holder>(object : DiffUtil.ItemCallback<Visit>() {
        override fun areItemsTheSame(oldItem: Visit, newItem: Visit) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Visit, newItem: Visit) = oldItem == newItem
    }) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        ItemVisitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(getItem(position), retry)

    class Holder(private val binding: ItemVisitBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(visit: Visit, retry: (String) -> Unit) = with(binding) {
            shop.text = visit.shopName
            outcome.text = visit.outcome.name.replace('_', ' ')
            note.text = visit.note
            note.isVisible = visit.note.isNotBlank()
            when (visit.syncStatus) {
                SyncStatus.PENDING -> badge(R.drawable.ic_pending, R.string.pending, R.color.pending, R.color.pending_fill)
                SyncStatus.SYNCED -> badge(R.drawable.ic_synced, R.string.synced, R.color.synced, R.color.synced_fill)
                SyncStatus.FAILED -> badge(R.drawable.ic_failed, R.string.retry, R.color.failed, R.color.failed_fill)
            }
            val failed = visit.syncStatus == SyncStatus.FAILED
            sync.contentDescription = if (failed) root.context.getString(R.string.failed) else null
            sync.setOnClickListener(if (failed) View.OnClickListener { retry(visit.id) } else null)
            sync.isClickable = failed
            sync.isFocusable = failed
        }

        private fun badge(icon: Int, label: Int, color: Int, fill: Int) = with(binding.sync) {
            setText(label)
            setTextColor(context.getColor(color))
            backgroundTintList = context.getColorStateList(fill)
            setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0)
        }
    }
}

internal class VisitDivider(resources: Resources) : RecyclerView.ItemDecoration() {
    private val line = Paint().apply {
        color = resources.getColor(R.color.divider, null)
        strokeWidth = resources.getDimensionPixelSize(R.dimen.rule).toFloat()
    }

    override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        for (index in 0 until parent.childCount) {
            val child = parent.getChildAt(index)
            if (parent.getChildAdapterPosition(child) <= 0) continue
            val y = child.y + line.strokeWidth / 2
            c.drawLine(child.left.toFloat(), y, child.right.toFloat(), y, line)
        }
    }
}
