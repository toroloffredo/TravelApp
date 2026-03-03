package com.example.travelapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.bottomsheet.BottomSheetBehavior

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var munichButton: Button
    private lateinit var augsburgButton: Button
    private lateinit var locationsButton: TextView
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<LinearLayout>
    private lateinit var locationsRecyclerView: RecyclerView
    private lateinit var locationsAdapter: LocationsAdapter

    // --- Points of Interest Data ---
    private val munichLocations = listOf(
        PointOfInterest("Marienplatz & The Glockenspiel", LatLng(48.137154, 11.575382)),
        PointOfInterest("Viktualienmarkt", LatLng(48.1352, 11.5768)),
        PointOfInterest("The English Garden", LatLng(48.1453, 11.5927)),
        PointOfInterest("Deutsches Museum", LatLng(48.1303, 11.5835)),
        PointOfInterest("Munich Residenz & Hofgarten", LatLng(48.1422, 11.5800))
    )

    private val augsburgLocations = listOf(
        PointOfInterest("The Fuggerei", LatLng(48.3692, 10.9030)),
        PointOfInterest("Augsburg Cathedral", LatLng(48.3725, 10.8983)),
        PointOfInterest("Rathausplatz", LatLng(48.3688, 10.8981)),
        PointOfInterest("Maximilianstraße", LatLng(48.3670, 10.8980)),
        PointOfInterest("Augsburg Canals", LatLng(48.3713, 10.9001))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawer_layout)
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        setupBottomSheet()

        // --- City Button Setup ---
        munichButton = findViewById(R.id.button_munich)
        augsburgButton = findViewById(R.id.button_augsburg)

        munichButton.setOnClickListener { selectCity(it) }
        augsburgButton.setOnClickListener { selectCity(it) }
    }

    private fun setupBottomSheet() {
        val bottomSheet: LinearLayout = findViewById(R.id.bottom_sheet)
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet)
        locationsButton = findViewById(R.id.button_locations)
        locationsRecyclerView = findViewById(R.id.locations_recycler_view)

        // Initialize the adapter and define what happens when an item is clicked
        locationsAdapter = LocationsAdapter { pointOfInterest ->
            // Update the map to the clicked location
            updateMapLocation(pointOfInterest.latLng, pointOfInterest.name, 15f)
            // And hide the bottom sheet
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            locationsButton.isSelected = false
            locationsRecyclerView.visibility = View.GONE
        }

        // Connect the adapter and a layout manager to the RecyclerView
        locationsRecyclerView.adapter = locationsAdapter
        locationsRecyclerView.layoutManager = LinearLayoutManager(this)

        bottomSheetBehavior.isHideable = true
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN

        val coordinatorLayout: CoordinatorLayout = findViewById(R.id.coordinator_layout)
        val appBarLayout: AppBarLayout = findViewById(R.id.app_bar)
        coordinatorLayout.post {
            val screenHeight = coordinatorLayout.height
            val appBarHeight = appBarLayout.height
            val buttonHeight = locationsButton.height
            bottomSheetBehavior.peekHeight = screenHeight - appBarHeight - buttonHeight + 70
        }

        locationsButton.setOnClickListener {
            if (bottomSheetBehavior.state == BottomSheetBehavior.STATE_HIDDEN) {
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
                locationsButton.isSelected = true
                locationsRecyclerView.visibility = View.VISIBLE
            } else {
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                locationsButton.isSelected = false
                locationsRecyclerView.visibility = View.GONE
            }
        }
    }

    private fun selectCity(selectedButton: View) {
        munichButton.isSelected = (selectedButton.id == R.id.button_munich)
        augsburgButton.isSelected = (selectedButton.id == R.id.button_augsburg)

        if (selectedButton.id == R.id.button_munich) {
            updateMapLocation(LatLng(48.1351, 11.5820), "Center of Munich", 10f)
            locationsAdapter.submitList(munichLocations)
        } else {
            updateMapLocation(LatLng(48.3705, 10.8978), "Center of Augsburg", 11f)
            locationsAdapter.submitList(augsburgLocations)
        }
    }

    private fun updateMapLocation(latLng: LatLng, title: String, zoomLevel: Float) {
        mMap.clear()
        mMap.addMarker(MarkerOptions().position(latLng).title(title))
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, zoomLevel))
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        // Set the initial state to Munich when the map is ready
        selectCity(munichButton)
    }
}
