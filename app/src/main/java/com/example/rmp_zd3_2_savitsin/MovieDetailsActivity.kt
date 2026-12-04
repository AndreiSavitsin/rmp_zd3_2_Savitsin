package com.example.rmp_zd3_2_savitsin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MovieDetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_details)

        // Получаем ID фильма из Intent
        val movieId = intent.getStringExtra("MOVIE_ID")

        // Создаем фрагмент и передаем ему ID
        val fragment = MovieDetailsFragment()
        val bundle = Bundle()
        bundle.putString("MOVIE_ID", movieId)
        fragment.arguments = bundle

        // Вставляем фрагмент в контейнер (FrameLayout в activity_movie_details.xml)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}