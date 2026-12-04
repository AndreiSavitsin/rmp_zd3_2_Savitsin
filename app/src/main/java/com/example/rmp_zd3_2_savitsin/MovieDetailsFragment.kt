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

    private val API_KEY = "b1fa276d"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_movie_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Получаем ID фильма, переданный из Activity
        val movieId = arguments?.getString("MOVIE_ID") ?: return

        val titleView = view.findViewById<TextView>(R.id.details_title)
        val infoView = view.findViewById<TextView>(R.id.details_info)
        val plotView = view.findViewById<TextView>(R.id.details_plot)
        val posterView = view.findViewById<ImageView>(R.id.details_poster)

        // Показываем индикатор загрузки
        titleView.text = "Загрузка..."
        infoView.text = ""
        plotView.text = ""

        // Запускаем запрос в фоновом потоке
        thread {
            try {
                val url = URL("https://www.omdbapi.com/?i=$movieId&apikey=$API_KEY")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"

                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(response)

                val title = json.optString("Title", "Нет названия")
                val year = json.optString("Year", "Неизвестно")
                val genre = json.optString("Genre", "Неизвестно")
                val plot = json.optString("Plot", "Описание отсутствует")
                val rating = json.optString("imdbRating", "Нет")

                // Обновляем UI в главном потоке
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
                    plotView.text = "Проверьте интернет-соединение."
                }
            }
        }
    }
}