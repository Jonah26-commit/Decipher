package com.example.decipher

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {

    private lateinit var listHistory: ListView
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        listHistory = findViewById(R.id.listHistory)
        db = DatabaseHelper(this)

        loadData()
    }

    private fun loadData() {

        val data = db.getAllScans()

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            data
        )

        listHistory.adapter = adapter
    }
}