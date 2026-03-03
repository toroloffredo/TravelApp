package com.example.travelapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class LocationsAdapter(private val onItemClick: (PointOfInterest) -> Unit) :
    ListAdapter<PointOfInterest, LocationsAdapter.LocationViewHolder>(LocationDiffCallback()) {

    /**
     * Called by the RecyclerView when it needs a new "row" to display.
     * We inflate our list_item_location.xml layout here.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LocationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_location, parent, false)
        return LocationViewHolder(view)
    }

    /**
     * Called by the RecyclerView to display the data at a specific position.
     * We get the correct PointOfInterest from our list and tell the ViewHolder to bind it.
     */
    override fun onBindViewHolder(holder: LocationViewHolder, position: Int) {
        val poi = getItem(position)
        holder.bind(poi)
    }

    /**
     * An inner class that holds the view for a single list item.
     * This improves performance by avoiding repeated calls to findViewById.
     */
    inner class LocationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.location_name)

        fun bind(poi: PointOfInterest) {
            nameTextView.text = poi.name
            itemView.setOnClickListener {
                onItemClick(poi)
            }
        }
    }
}

/**
 * A helper class that allows the ListAdapter to efficiently calculate
 * the differences between two lists, enabling smooth animations.
 */
class LocationDiffCallback : DiffUtil.ItemCallback<PointOfInterest>() {
    override fun areItemsTheSame(oldItem: PointOfInterest, newItem: PointOfInterest): Boolean {
        return oldItem.name == newItem.name
    }

    override fun areContentsTheSame(oldItem: PointOfInterest, newItem: PointOfInterest): Boolean {
        return oldItem == newItem
    }
}
