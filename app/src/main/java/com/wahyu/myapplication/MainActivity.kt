package com.wahyu.myapplication

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import com.wahyu.myapplication.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tasksRef: DatabaseReference
    private lateinit var adapter: TaskAdapter
    private val taskList = mutableListOf<Task>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        adapter = TaskAdapter(
            taskList,
            tasksRef,
            onDelete = { task, _ -> deleteTask(task) },
            onEdit = { task, pos -> editTask(task, pos) },
            onToggleDone = { task, _, status -> toggleDone(task, status) }
        )

        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        binding.fabAddTask.setOnClickListener {
            AddTaskDialog(this, tasksRef) { fetchData() }.show()
        }

        fetchData()
    }

    private fun fetchData() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val newTaskList = mutableListOf<Task>()

                for (data in snapshot.children) {
                    val task = data.getValue(Task::class.java)
                    if (task != null) newTaskList.add(task)
                }

                val sortedList = newTaskList.sortedWith(
                    compareBy { it.isDone }
                )

                adapter.updateList(sortedList)

                binding.emptyState.visibility =
                    if (newTaskList.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        })
    }

    private fun deleteTask(task: Task) {
        tasksRef.child(task.id!!).removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Tugas berhasil dihapus!", Toast.LENGTH_SHORT).show()
            }
    }


    private fun editTask(task: Task, pos: Int) {
        AddTaskDialog(this, tasksRef, onSaved = { fetchData() })
            .show(task, task.id)
    }

    private fun toggleDone(task: Task, status: Boolean) {
        task.id?.let {
            tasksRef.child(it).child("isDone").setValue(status)
        }
    }
}