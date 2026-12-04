package com.example.rmp_zd3_2_savitsin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AdapterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_quests)

        val rec : RecyclerView = findViewById(R.id.recyclers)
        rec.layoutManager = GridLayoutManager(this, 3)
        rec.adapter = QuestRecycler(this, MyObj().list)
    }
}