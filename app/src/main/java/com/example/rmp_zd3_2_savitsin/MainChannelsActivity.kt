package com.example.rmp_zd3_2_savitsin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.Collator
import java.util.Locale
import kotlin.concurrent.thread

class MainChannelsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var searchInput: EditText
    private lateinit var searchButton: Button

    private val API_KEY = "c37c57a5"
    private val BASE_URL = "https://www.omdbapi.com/"

    private var currentMovies: List<Movie> = emptyList()
    private var sortAscending: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_channels)

        recyclerView = findViewById(R.id.movies_recycler)
        progressBar = findViewById(R.id.progressBar)
        searchInput = findViewById(R.id.search_input)
        searchButton = findViewById(R.id.search_button)

        recyclerView.layoutManager = GridLayoutManager(this, 3)

        val spinner = findViewById<Spinner>(R.id.channel_spinner)
        val channels = arrayOf("Боевики (Action)", "Комедии (Comedy)", "Фантастика (Sci-Fi)")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, channels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> searchMovies("War")
                    1 -> searchMovies("Funny")
                    2 -> searchMovies("Star")
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val sortSpinner = findViewById<Spinner>(R.id.sort_spinner)
        val sortOptions = arrayOf("А-Я (по возрастанию)", "Я-А (по убыванию)")
        val sortAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, sortOptions)
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        sortSpinner.adapter = sortAdapter

        sortSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                sortAscending = (position == 0)
                applySort()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        searchButton.setOnClickListener {
            val query = searchInput.text.toString().trim()
            if (query.isNotEmpty()) {
                searchMovies(query)
            } else {
                Toast.makeText(this, "Введите название фильма", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun applySort() {
        if (currentMovies.isEmpty()) return

        val collator = Collator.getInstance(Locale.getDefault())
        val comparator = Comparator<Movie> { a, b -> collator.compare(a.title, b.title) }
        val sorted = if (sortAscending) {
            currentMovies.sortedWith(comparator)
        } else {
            currentMovies.sortedWith(comparator.reversed())
        }

        recyclerView.adapter = MovieAdapter(sorted) { movie ->
            val intent = Intent(this, MovieDetailsActivity::class.java)
            intent.putExtra("MOVIE_ID", movie.imdbID)
            startActivity(intent)
        }
    }

    private fun searchMovies(query: String) {
        val urlStr = "${BASE_URL}?s=$query&type=movie&apikey=$API_KEY"

        progressBar.visibility = View.VISIBLE
        recyclerView.adapter = null

        thread {
            try {
                val url = URL(urlStr)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"

                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonObject = JSONObject(response)

                if (jsonObject.has("Error")) {
                    val errorMsg = jsonObject.getString("Error")
                    runOnUiThread {
                        progressBar.visibility = View.GONE
                        Toast.makeText(this, "Ошибка API: $errorMsg", Toast.LENGTH_LONG).show()
                    }
                    return@thread
                }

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
                                poster = ""
                            )
                        )
                    }
                }

                runOnUiThread {
                    progressBar.visibility = View.GONE
                    if (moviesList.isEmpty()) {
                        currentMovies = emptyList()
                        recyclerView.adapter = null
                        Toast.makeText(this, "По запросу '$query' ничего не найдено", Toast.LENGTH_SHORT).show()
                    } else {
                        currentMovies = moviesList
                        applySort()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this, "Ошибка: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}