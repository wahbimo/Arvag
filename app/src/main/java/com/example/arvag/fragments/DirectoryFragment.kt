package com.example.arvag.fragments

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.arvag.R
import com.example.arvag.directory.PlaceEntry
import org.json.JSONObject

/**
 * Keyless directory: assets are searchable offline; a tap opens a selected
 * location in a mapping app (or a browser if no geo handler is installed).
 * The original MapsFragment is kept for future integration with a map provider.
 */
class DirectoryFragment : Fragment(R.layout.fragment_directory) {
    private data class Source(val file: String, val key: String, val category: String)

    private val sources = listOf(
        Source("superu.json", "lll", "Super U"),
        Source("biocoop.json", "bbb", "Biocoop"),
        Source("belle_iloise.json", "bbb", "Belle-Îloise"),
        Source("ports_data.json", "ports", "Ports")
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val search = view.findViewById<EditText>(R.id.directory_search)
        val categories = view.findViewById<Spinner>(R.id.directory_categories)
        val list = view.findViewById<ListView>(R.id.directory_list)
        val summary = view.findViewById<TextView>(R.id.directory_summary)
        val all = mutableListOf<PlaceEntry>()
        var failed = false
        for (source in sources) {
            try {
                val json = requireContext().assets.open(source.file).bufferedReader().use { it.readText() }
                val rows = JSONObject(json).getJSONArray(source.key)
                for (i in 0 until rows.length()) {
                    val row = rows.optJSONObject(i)
                    if (row == null) {
                        failed = true
                        continue
                    }
                    val name = row.optString("Address").trim()
                    val address = row.optString("loc").trim()
                    if (name.isBlank() && address.isBlank()) {
                        failed = true
                        continue
                    }
                    all += PlaceEntry(name.ifBlank { address }, address, source.category,
                        row.optDouble("lat").takeUnless { it.isNaN() },
                        row.optDouble("lon").takeUnless { it.isNaN() })
                }
            } catch (e: Exception) {
                failed = true
            }
        }
        all.sortBy { it.name.lowercase() }
        val categoryLabels = listOf(getString(R.string.directory_all)) + sources.map { it.category }
        categories.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categoryLabels)
            .apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        val rowsAdapter = PlacesAdapter(requireContext())
        list.adapter = rowsAdapter
        fun refresh() {
            val category = categoryLabels.getOrNull(categories.selectedItemPosition)
                ?.takeUnless { categories.selectedItemPosition == 0 }
            val visible = all.filter { it.matches(search.text.toString(), category) }
            rowsAdapter.replace(visible)
            val info = if (visible.isEmpty()) getString(R.string.directory_empty)
                else resources.getQuantityString(R.plurals.directory_count, visible.size, visible.size)
            summary.text = if (failed) getString(R.string.directory_partial, info) else info
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = refresh()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        categories.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = refresh()
            override fun onNothingSelected(parent: AdapterView<*>?) = refresh()
        }
        list.setOnItemClickListener { _, _, position, _ ->
            rowsAdapter.getItem(position)?.let(::openLocation)
        }
        refresh()
    }

    private fun openLocation(place: PlaceEntry) {
        val target = if (place.hasCoordinates()) "${place.latitude},${place.longitude}" else
            "${place.name} ${place.address}"
        val geoUri = if (place.hasCoordinates())
            Uri.parse("geo:0,0?q=" + Uri.encode("$target (${place.name})"))
        else Uri.parse("geo:0,0?q=" + Uri.encode(target))
        try {
            startActivity(Intent(Intent.ACTION_VIEW, geoUri))
        } catch (_: ActivityNotFoundException) {
            val browserUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(target))
            try {
                startActivity(Intent(Intent.ACTION_VIEW, browserUri))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(requireContext(), R.string.directory_no_map_app, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private class PlacesAdapter(context: Context) :
        ArrayAdapter<PlaceEntry>(context, android.R.layout.simple_list_item_2, mutableListOf()) {

        fun replace(items: List<PlaceEntry>) {
            setNotifyOnChange(false)
            clear()
            addAll(items)
            notifyDataSetChanged()
        }

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val row = convertView ?: LayoutInflater.from(context)
                .inflate(android.R.layout.simple_list_item_2, parent, false)
            val item = getItem(position) ?: return row
            row.findViewById<TextView>(android.R.id.text1).text = item.name
            row.findViewById<TextView>(android.R.id.text2).text = "${item.category} · ${item.address}"
            return row
        }
    }
}
