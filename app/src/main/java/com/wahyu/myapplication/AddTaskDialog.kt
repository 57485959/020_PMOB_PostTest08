package com.wahyu.myapplication

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.wahyu.myapplication.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val onSaved: (() -> Unit)? = null
) {

    fun show(existing: Task? = null, nodeKey: String? = null) {
        val binding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        existing?.let {
            binding.etTitleTask.setText(it.title)
            binding.etDescTask.setText(it.description)
            binding.etDeadlineTask.setText(it.deadline)
        }

        binding.etDeadlineTask.setOnClickListener {
            val cal = Calendar.getInstance()
            val dialog = DatePickerDialog(
                context,
                { _, y, m, d ->
                    val sel = Calendar.getInstance()
                    sel.set(y, m, d)
                    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    binding.etDeadlineTask.setText(fmt.format(sel.time))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            dialog.datePicker.minDate = System.currentTimeMillis()
            dialog.show()
        }

        MaterialAlertDialogBuilder(context)
            .setTitle(if (existing == null) "Tambah Tugas" else "Edit Tugas")
            .setView(binding.root)
            .setPositiveButton("Simpan") { _, _ ->

                val title = binding.etTitleTask.text.toString().trim()
                val desc = binding.etDescTask.text.toString().trim()
                val deadline = binding.etDeadlineTask.text.toString().trim()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Judul & deadline wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (nodeKey == null) {
                    val id = tasksRef.push().key ?: return@setPositiveButton // Cek id
                    val task = Task(id, title, desc, deadline, false)

                    tasksRef.child(id).setValue(task)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Tugas ditambahkan", Toast.LENGTH_SHORT).show()
                            onSaved?.invoke()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Gagal menambahkan: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                } else {
                    val task = Task(
                        id = existing!!.id,
                        title = title,
                        description = desc,
                        deadline = deadline,
                        isDone = existing.isDone
                    )

                    tasksRef.child(nodeKey).setValue(task)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
                            onSaved?.invoke()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Gagal memperbarui: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}