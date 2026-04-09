package com.example.countries

import CountryAdapter
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class VisitedActivity : AppCompatActivity() {
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_visited)

        val toolbar: MaterialToolbar = findViewById(R.id.my_top_toolbar_visited)
        drawerLayout = findViewById(R.id.my_drawer_layout_visited)
        val emptyView = findViewById<TextView>(R.id.empty_view_visited)
        val recyclerView = findViewById<RecyclerView>(R.id.visited_recycler_view)

        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val navView: NavigationView = findViewById(R.id.my_navigation_view_visited)

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    startActivity(intent)
                }
                R.id.nav_visite -> {
                    drawerLayout.closeDrawers()
                }
                R.id.nav_parametre -> {
                    val intent = Intent(this, SettingsActivity::class.java)
                    startActivity(intent)
                }
            }
            true
        }

        recyclerView.layoutManager = LinearLayoutManager(this)

        val searchView = findViewById<androidx.appcompat.widget.SearchView>(R.id.search_view_visited)

        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                (recyclerView.adapter as? CountryAdapter)?.filter(newText ?: "")
                return true
            }
        })

        val sharedPrefLang = getSharedPreferences("prefs_langue", MODE_PRIVATE)
        val langue = sharedPrefLang.getString("langue_choisie", "fra") ?: "fra"

        val api = Retrofit.Builder()
            .baseUrl("https://restcountries.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CountryApi::class.java)

        api.getAllCountries().enqueue(object : Callback<List<Country>> {
            override fun onResponse(call: Call<List<Country>>, response: Response<List<Country>>) {
                if (response.isSuccessful) {
                    val allCountries = response.body() ?: emptyList()
                    val sharedPrefVisites = getSharedPreferences("prefs_visites", MODE_PRIVATE)

                    val visitedCountries = allCountries.filter { country ->
                        sharedPrefVisites.getBoolean(country.name.common, false)
                    }

                    if (visitedCountries.isEmpty()) {
                        emptyView.visibility = android.view.View.VISIBLE
                        recyclerView.visibility = android.view.View.GONE
                    } else {
                        emptyView.visibility = android.view.View.GONE
                        recyclerView.visibility = android.view.View.VISIBLE
                        recyclerView.adapter = CountryAdapter(visitedCountries, langue)
                    }
                }
            }

            override fun onFailure(call: Call<List<Country>>, t: Throwable) {
                t.printStackTrace()
            }
        })

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_visited)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}