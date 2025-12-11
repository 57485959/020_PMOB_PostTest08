package com.wahyu.myapplication

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference

class TaskAdapter(
    private var list: MutableList<Task>,
    private val taskRef: DatabaseReference,
    private val onDelete: (Task, Int) -> Unit,
    private val onEdit: (Task, Int) -> Unit,
    private val onToggleDone: (Task, Int, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val cardTask: CardView = v.findViewById(R.id.cardTask)
        val tvTitle: TextView = v.findViewById(R.id.tvTitleTask)
        val tvDesc: TextView = v.findViewById(R.id.tvDescTask)
        val tvDeadline: TextView = v.findViewById(R.id.tvDeadlineTask)
        val checkDone: CheckBox = v.findViewById(R.id.cbTaskDone)
        val btnDelete: ImageView = v.findViewById(R.id.ivDeleteTask)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(v)
    }

    override fun getItemCount(): Int = list.size

    private fun applyStyle(holder: TaskViewHolder, isDone: Boolean) {
        if (isDone) {
            holder.cardTask.setCardBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, android.R.color.darker_gray)
            )
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvDesc.paintFlags = holder.tvDesc.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.cardTask.setCardBackgroundColor(
                ContextCompat.getColor(holder.itemView.context, android.R.color.white)
            )
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvDesc.paintFlags = holder.tvDesc.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val item = list[position]

        holder.tvTitle.text = item.title
        holder.tvDesc.text = item.description
        holder.tvDeadline.text = item.deadline
        holder.checkDone.isChecked = item.isDone

        applyStyle(holder, item.isDone)

        holder.checkDone.setOnClickListener {
            val status = holder.checkDone.isChecked
            item.isDone = status

            onToggleDone(item, position, status)

            applyStyle(holder, status)

            list.removeAt(position)
            if (status) {
                list.add(item)
            } else {
                list.add(0, item)
            }

            notifyDataSetChanged()
        }

        holder.itemView.setOnClickListener { onEdit(item, position) }

        holder.btnDelete.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("Hapus Tugas?")
                .setMessage("Tugas '${item.title}' akan dihapus secara permanen.")
                .setPositiveButton("Hapus") { _, _ ->
                    onDelete(item, position)
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    fun updateList(newList: List<Task>) {

        val sorted = newList.sortedWith(
            compareBy<Task> { it.isDone }.thenBy { it.deadline }
        )

        list = sorted.toMutableList()
        notifyDataSetChanged()
    }
}
