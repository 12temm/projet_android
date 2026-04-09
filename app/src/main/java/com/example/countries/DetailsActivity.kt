package com.example.countries

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import coil.load

class DetailsActivity : AppCompatActivity() {
    private lateinit var drawerLayout: DrawerLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_details)

        val toolbar: MaterialToolbar = findViewById(R.id.my_top_toolbar_details)
        drawerLayout = findViewById(R.id.my_drawer_layout_details)

        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()


        val navView: NavigationView = findViewById(R.id.my_navigation_view_details)

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                }

                R.id.nav_visite -> {
                    val intent = Intent(this, VisitedActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    startActivity(intent)
                    finish()
                }

                R.id.nav_parametre -> {
                    val intent = Intent(this, SettingsActivity::class.java)
                    startActivity(intent)
                }
            }
            true
        }

        val nameTextView = findViewById<TextView>(R.id.detail_name)
        val regionTextView = findViewById<TextView>(R.id.detail_region)
        val capitalTextView = findViewById<TextView>(R.id.detail_capital)
        val flagImageView = findViewById<android.widget.ImageView>(R.id.detail_flag)
        val currencyTextView = findViewById<TextView>(R.id.detail_currency)
        val populationTextView = findViewById<TextView>(R.id.detail_population)
        val languagesTextView = findViewById<TextView>(R.id.detail_languages)


        val name = intent.getStringExtra("COUNTRY_NAME")
        val capital = intent.getStringExtra("COUNTRY_CAPITAL")
        val region = intent.getStringExtra("COUNTRY_REGION")
        val currency = intent.getStringExtra("COUNTRY_CURRENCY")
        val flagUrl = intent.getStringExtra("COUNTRY_FLAG")
        val popul = intent.getLongExtra("COUNTRY_POPULATION", 0)
        val language = intent.getStringExtra("COUNTRY_LANGUAGES")



        nameTextView.text = name ?: getString(R.string.nom_inconnu)
        capitalTextView.text = getString(R.string.capitale, capital ?: getString(R.string.aucune_info))
        regionTextView.text = getString(R.string.r_gion, region ?: getString(R.string.aucune_info))
        currencyTextView.text = getString(R.string.monnaie, currency)

        flagImageView.load(flagUrl) {
            crossfade(true)
            placeholder(R.drawable.baseline_home_24)
        }

        if (popul > 0) {
            val formatPopulation = java.text.NumberFormat.getInstance().format(popul)
            populationTextView.text = getString(R.string.population, formatPopulation)
        } else {
            populationTextView.text = getString(R.string.population, getString(R.string.aucune_info))
        }

        languagesTextView.text = getString(R.string.langues_officielles, language ?: getString(R.string.aucune_info))

        val latlng = intent.getDoubleArrayExtra("COUNTRY_LATLNG")
        val btnMap = findViewById<Button>(R.id.btn_open_map)

        if (latlng != null && latlng.size == 2) {
            btnMap.visibility = View.VISIBLE
            btnMap.setOnClickListener {

            }
        } else {
            btnMap.visibility = View.GONE
        }

        btnMap.setOnClickListener {
            if (latlng != null && latlng.size == 2) {
                val latitude = latlng[0]
                val longitude = latlng[1]

                val gmmIntentUri = android.net.Uri.parse("geo:$latitude,$longitude?q=${Uri.encode(name)}")

                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")

                if (mapIntent.resolveActivity(packageManager) != null) {
                    startActivity(mapIntent)
                } else {
                    val mapIntentFallback = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                    startActivity(mapIntentFallback)
                }
            }
        }
    }
}