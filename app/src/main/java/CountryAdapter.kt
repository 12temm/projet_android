import android.content.Intent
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

class CountryAdapter(private val countries: List<Country>) :
    RecyclerView.Adapter<CountryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.country_name)
        val flagImageView: ImageView = view.findViewById(R.id.country_flag)

        val boutonDetails: Button = view.findViewById(R.id.bouton_details)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_country, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val country = countries[position]
        holder.nameTextView.text = country.name.common

        holder.flagImageView.load(country.flags.png){
            crossfade(true)
            placeholder(R.drawable.baseline_home_24)
        }

        holder.boutonDetails.setOnClickListener{
            val intent = Intent(holder.itemView.context, DetailsActivity::class.java)

            val currencyInfo = country.currencies?.values?.firstOrNull()?.let {
                "${it.name} (${it.symbol})"
            } ?: "N/A"

            intent.putExtra("COUNTRY_NAME", country.name.common)
            intent.putExtra("COUNTRY_CAPITAL", country.capital?.firstOrNull() ?: "N/A")
            intent.putExtra("COUNTRY_CURRENCY", currencyInfo)
            intent.putExtra("COUNTRY_FLAG", country.flags.png)
            intent.putExtra("COUNTRY_POPULATION", country.population)
            intent.putExtra("COUNTRY_REGION", country.region)

            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = countries.size
}