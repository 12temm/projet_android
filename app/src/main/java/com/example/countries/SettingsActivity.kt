package com.example.countries

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class SettingsActivity : AppCompatActivity() {
    private lateinit var drawerLayout: DrawerLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPref = getSharedPreferences("prefs_langue", MODE_PRIVATE)

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        val toolbar: MaterialToolbar = findViewById(R.id.my_top_toolbar_param)
        drawerLayout = findViewById(R.id.my_drawer_layout_param)

        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()


        val navView: NavigationView = findViewById(R.id.my_navigation_view_param)

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    startActivity(intent)
                }
                R.id.nav_visite -> {
                    val intent = Intent(this, VisitedActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    startActivity(intent)
                    finish()
                }
                R.id.nav_parametre -> {
                    drawerLayout.closeDrawers()
                }
            }
            true
        }
        val textField = findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.menu_langue)
        val items = listOf("Français", "Anglais")
        val autoComplete = (textField.editText as? AutoCompleteTextView)

        autoComplete?.setAdapter(ArrayAdapter(this, R.layout.list_item, items))

        val savedLang = sharedPref.getString("langue_choisie", "fra")
        autoComplete?.setText(if (savedLang == "fra") "Français" else "Anglais", false)

        autoComplete?.setOnItemClickListener { _, _, position, _ ->
            val selection = items[position]
            val codeAndroid = if (selection == "Français") "fr" else "en"
            val codePourAdapter = if (selection == "Français") "fra" else "eng"

            val sharedPref = getSharedPreferences("prefs_langue", MODE_PRIVATE)
            sharedPref.edit().putString("langue_choisie", codePourAdapter).apply()

            val appLocale = androidx.core.os.LocaleListCompat.forLanguageTags(codeAndroid)
            androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(appLocale)
        }
    }
}