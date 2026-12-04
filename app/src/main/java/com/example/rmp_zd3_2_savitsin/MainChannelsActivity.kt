package com.example.rmp_zd3_2_savitsin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainChannelsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var searchInput: EditText
    private lateinit var searchButton: Button

    // Токен для тестирования
    private val API_KEY = "b1fa276d"
    private val BASE_URL = "https://www.omdbapi.com/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_channels)

        recyclerView = findViewById(R.id.movies_recycler)
        progressBar = findViewById(R.id.progressBar)
        searchInput = findViewById(R.id.search_input)
        searchButton = findViewById(R.id.search_button)

        recyclerView.layoutManager = GridLayoutManager(this, 3)

        // Кнопки каналов
        findViewById<Button>(R.id.btn_action).setOnClickListener { loadMovies("Action") }
        findViewById<Button>(R.id.btn_comedy).setOnClickListener { loadMovies("Comedy") }
        findViewById<Button>(R.id.btn_scifi).setOnClickListener { loadMovies("Sci-Fi") }

        // Кнопка поиска
        searchButton.setOnClickListener {
            val query = searchInput.text.toString().trim()
            if (query.isNotEmpty()) {
                searchMovies(query)
            }
        }

        // Загружаем дефолтный канал (Action)
        loadMovies("Action")
    }

    private fun loadMovies(genre: String) {
        val urlStr = "${BASE_URL}?s=$genre&type=movie&apikey=$API_KEY"
        fetchMovies(urlStr)
    }

    private fun searchMovies(query: String) {
        val urlStr = "${BASE_URL}?s=$query&type=movie&apikey=$API_KEY"
        fetchMovies(urlStr)
    }

    private fun fetchMovies(urlStr: String) {
        progressBar.visibility = View.VISIBLE

        thread {
            try {
                val url = URL(urlStr)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"

                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonObject = JSONObject(response)

                // Парсим список фильмов
                val moviesList = mutableListOf<Movie>()
                if (jsonObject.has("Search")) {
                    val searchArray = jsonObject.getJSONArray("Search")
                    for (i in 0 until searchArray.length()) {
                        val movieObj = searchArray.getJSONObject(i)
                        moviesList.add(
                            Movie(
                                imdbID = movieObj.getString("imdbID"),
                                title = movieObj.getString("Title"),
                                year = movieObj.getString("Year"),
                                poster = movieObj.getString("Poster")
                            )
                        )
                    }
                }

                // Обновляем UI в главном потоке
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    if (moviesList.isEmpty()) {
                        recyclerView.adapter = null
                    } else {
                        recyclerView.adapter = MovieAdapter(moviesList) { movie ->
                            // Переход на экран деталей
                            val intent = Intent(this, MovieDetailsActivity::class.java)
                            intent.putExtra("MOVIE_ID", movie.imdbID)
                            startActivity(intent)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread { progressBar.visibility = View.GONE }
            }
        }
    }
}