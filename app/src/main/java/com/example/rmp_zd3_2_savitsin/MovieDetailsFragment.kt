package com.example.rmp_zd3_2_savitsin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MovieDetailsFragment : Fragment() {


    private val API_KEY = "c37c57a5"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_movie_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val movieId = arguments?.getString("MOVIE_ID") ?: return

        val titleView = view.findViewById<TextView>(R.id.details_title)
        val infoView = view.findViewById<TextView>(R.id.details_info)
        val plotView = view.findViewById<TextView>(R.id.details_plot)
        val posterView = view.findViewById<ImageView>(R.id.details_poster)

        titleView.text = "Загрузка..."
        infoView.text = ""
        plotView.text = ""

        thread {
            try {
                val url = URL("${BASE_URL}?i=$movieId&apikey=$API_KEY")
                val connection = url.openConnection() as HttpURLConnection
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(response)

                val title = json.optString("Title", "Нет названия")
                val year = json.optString("Year", "Неизвестно")
                val genre = json.optString("Genre", "Неизвестно")
                val plot = json.optString("Plot", "Описание отсутствует")
                val rating = json.optString("imdbRating", "Нет")

                activity?.runOnUiThread {
                    titleView.text = title
                    infoView.text = "Год: $year | Жанр: $genre | Рейтинг IMDb: $rating"
                    plotView.text = plot
                    posterView.setImageResource(R.drawable.logo)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                activity?.runOnUiThread {
                    titleView.text = "Ошибка загрузки"
                    plotView.text = "Проверьте интернет-соединение или ключ API."
                }
            }
        }
    }

    companion object {
        private const val BASE_URL = "https://www.omdbapi.com/"
    }
}