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
                    finish()
                }
                R.id.nav_visite -> {
                    val intent = Intent(this, VisitedActivity::class.java)
                    startActivity(intent)
                }
                R.id.nav_parametre -> {
                    drawerLayout.closeDrawers()
                }
            }
            true
        }
        val textField = findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.menu_langue)
        val items = listOf("Français", "Anglais")
        val adapter = ArrayAdapter(this, R.layout.list_item, items)
        (textField.editText as? AutoCompleteTextView)?.setAdapter(adapter)

        (textField.editText as? AutoCompleteTextView)?.setOnItemClickListener { _, _, position, _ ->
            val langueSelectionnee = items[position]
            // faire ici le changement de langue
            android.widget.Toast.makeText(this, "Langue choisie : $langueSelectionnee", android.widget.Toast.LENGTH_SHORT).show()
        }

    }
}