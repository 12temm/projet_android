import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.countries.Country
import com.example.countries.R
import coil.load
import com.example.countries.DetailsActivity
import kotlin.jvm.java

class CountryAdapter(private var countries: List<Country>, private val langue: String) :
    RecyclerView.Adapter<CountryAdapter.ViewHolder>() {

    private var countriesFull: List<Country> = countries
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.country_name)
        val flagImageView: ImageView = view.findViewById(R.id.country_flag)
        val boutonDetails: Button = view.findViewById(R.id.bouton_details)
        val btnVisited: ImageView = view.findViewById(R.id.btn_visited)
    }

    fun filter(text: String) {
        if (text.isEmpty()) {
            countries = countriesFull
        } else {
            val filteredList = mutableListOf<Country>()
            for (country in countriesFull) {
                val name = if (langue == "fra") {
                    country.translations?.get("fra")?.common ?: country.name.common
                } else {
                    country.name.common
                }

                if (name.lowercase().contains(text.lowercase())) {
                    filteredList.add(country)
                }
            }
            countries = filteredList
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_country, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val country = countries[position]

        val context = holder.itemView.context
        val sharedPref = context.getSharedPreferences("prefs_visites", android.content.Context.MODE_PRIVATE)

        val nomAafficher = if (langue == "fra") {
            country.translations?.get("fra")?.common ?: country.name.common
        } else {
            country.name.common
        }

        holder.nameTextView.text = nomAafficher

        holder.flagImageView.load(country.flags.png){
            crossfade(true)
            placeholder(R.drawable.baseline_home_24)
        }

        holder.boutonDetails.setOnClickListener{
            val intent = Intent(holder.itemView.context, DetailsActivity::class.java)

            val currencyInfo = country.currencies?.values?.firstOrNull()?.let {
                "${it.name} (${it.symbol})"
            } ?: "N/A"

            val languagesString = country.languages?.values?.joinToString(", ") ?: "N/A"

            intent.putExtra("COUNTRY_NAME", nomAafficher)
            intent.putExtra("COUNTRY_CAPITAL", country.capital?.firstOrNull() ?: "N/A")
            intent.putExtra("COUNTRY_CURRENCY", currencyInfo)
            intent.putExtra("COUNTRY_FLAG", country.flags.png)
            intent.putExtra("COUNTRY_POPULATION", country.population)
            intent.putExtra("COUNTRY_REGION", country.region)
            intent.putExtra("COUNTRY_LANGUAGES", languagesString)
            intent.putExtra("COUNTRY_LATLNG", country.latlng?.toDoubleArray() ?: doubleArrayOf())
            holder.itemView.context.startActivity(intent)
        }
        val isVisited = sharedPref.getBoolean(country.name.common, false)

        if (isVisited) {
            holder.btnVisited.setColorFilter(android.graphics.Color.BLUE)
        } else {
            holder.btnVisited.setColorFilter(android.graphics.Color.GRAY)
        }

        holder.btnVisited.setOnClickListener {
            val currentState = sharedPref.getBoolean(country.name.common, false)
            val newState = !currentState

            sharedPref.edit().putBoolean(country.name.common, newState).apply()

            if (newState) {
                holder.btnVisited.setColorFilter(Color.BLUE)
            } else {
                holder.btnVisited.setColorFilter(Color.GRAY)
            }
        }
    }

    override fun getItemCount(): Int = countries.size
}