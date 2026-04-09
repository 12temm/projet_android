package com.example.countries

import CountryAdapter
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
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
import kotlin.jvm.java



class MainActivity : AppCompatActivity() {
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPref = getSharedPreferences("prefs_langue", android.content.Context.MODE_PRIVATE)
        val langue = sharedPref.getString("langue_choisie", "fra") ?: "fra"
        println("VÉRIFICATION : Langue récupérée = $langue")

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar: MaterialToolbar = findViewById(R.id.my_top_toolbar)
        drawerLayout = findViewById(R.id.my_drawer_layout)

        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val navView: NavigationView = findViewById(R.id.my_navigation_view)

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    drawerLayout.closeDrawers()
                }
                R.id.nav_visite -> {
                    val intent = Intent(this, VisitedActivity::class.java)
                    startActivity(intent)
                }
                R.id.nav_parametre -> {
                    val intent = Intent(this, SettingsActivity::class.java)
                    startActivity(intent)
                }
            }
            true
        }



        val recyclerView = findViewById<RecyclerView>(R.id.countries_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val api = Retrofit.Builder()
            .baseUrl("https://restcountries.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CountryApi::class.java)

        api.getAllCountries().enqueue(object : Callback<List<Country>> {
            override fun onResponse(call: Call<List<Country>>, response: Response<List<Country>>) {
                println("DEBUG_API: Code de réponse = ${response.code()}")
                if (response.isSuccessful) {
                    val countries = response.body() ?: emptyList()

                    val sharedPref = getSharedPreferences("prefs_langue", android.content.Context.MODE_PRIVATE)
                    val langueSauvegardee = sharedPref.getString("langue_choisie", "fra") ?: "fra"

                    recyclerView.adapter = CountryAdapter(countries, langueSauvegardee)
                }
            }
            override fun onFailure(call: Call<List<Country>>, t: Throwable) {
                println("DEBUG_API: ECHEC TOTAL = ${t.message}")
                t.printStackTrace()
            }
        })
        val searchView = findViewById<androidx.appcompat.widget.SearchView>(R.id.search_view_param)

        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                (recyclerView.adapter as? CountryAdapter)?.filter(newText ?: "")
                return true
            }
        })
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (::drawerLayout.isInitialized) {
            val toggle = ActionBarDrawerToggle(this, drawerLayout, R.string.navigation_drawer_open, R.string.navigation_drawer_close)
            if (toggle.onOptionsItemSelected(item)) {
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }
}