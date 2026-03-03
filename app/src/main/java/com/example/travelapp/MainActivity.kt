package com.example.travelapp

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var munichButton: Button
    private lateinit var augsburgButton: Button
    private lateinit var locationsButton: TextView // Changed from Button to TextView
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<LinearLayout>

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

        munichButton.setOnClickListener {
            selectCity(it)
        }
        augsburgButton.setOnClickListener {
            selectCity(it)
        }
    }

    private fun setupBottomSheet() {
        val bottomSheet: LinearLayout = findViewById(R.id.bottom_sheet)
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet)
        locationsButton = findViewById(R.id.button_locations)

        // Set the peek height to match the button's height
        locationsButton.post {
            bottomSheetBehavior.peekHeight = locationsButton.height
        }

        // We'll add click logic here later
    }

    private fun selectCity(selectedButton: android.view.View) {
        // Update button visual state
        munichButton.isSelected = (selectedButton.id == R.id.button_munich)
        augsburgButton.isSelected = (selectedButton.id == R.id.button_augsburg)

        // Update the map based on the selection
        if (selectedButton.id == R.id.button_munich) {
            updateMapLocation(LatLng(48.1351, 11.5820), "Marker in Munich", 10f)
        } else {
            updateMapLocation(LatLng(48.3705, 10.8978), "Marker in Augsburg", 11f)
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
