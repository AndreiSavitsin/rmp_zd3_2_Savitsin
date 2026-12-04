package com.example.rmp_zd3_2_savitsin

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.ArrayList

data class Quests(val image: Int, val title: String, val text: String)

class MyObj{ val list = arrayListOf(Quests(R.drawable.kazan, "Welcome to Kazan", "Now you must go to Kazan Expo and " +
        "find next key. And there are many more interesting information."),
    Quests(R.drawable.kazan, "Welcome to Kazan", "Now you must go to Kazan Expo and " +
            "find next key. And there are many more interesting information."),
    Quests(R.drawable.kazan, "Welcome to Kazan", "Now you must go to Kazan Expo and " +
            "find next key. And there are many more interesting information."),
    Quests(R.drawable.kazan, "Welcome to Kazan", "Now you must go to Kazan Expo and " +
            "find next key. And there are many more interesting information."),
    Quests(R.drawable.kazan, "Welcome to Kazan", "Now you must go to Kazan Expo and " +
            "find next key. And there are many more interesting information."))

}

class QuestRecycler(val context: Context, val list: ArrayList<Quests>) :
        RecyclerView.Adapter<QuestRecycler.MyVH> () {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestRecycler.MyVH {
        val root = LayoutInflater.from(parent.context).inflate(R.layout.activity_adapter, parent, false)
        return MyVH(root)
    }

    class MyVH(val itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView : ImageView = itemView.findViewById(R.id.image_quests)
        val title : TextView = itemView.findViewById(R.id.title_quests)
        val descr : TextView = itemView.findViewById(R.id.descr)
    }

    override fun onBindViewHolder(holder: MyVH, position: Int) {
        holder.imageView.setImageResource(list[position].image)
        holder.title.setText(list[position].title)
        holder.descr.setText(list[position].text)
    }

    override fun getItemCount(): Int {
        return list.size
    }
}
