package com.example.travelapp

import android.os.Bundle
import android.widget.Button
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

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var munichButton: Button
    private lateinit var augsburgButton: Button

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

        // --- City Button Setup ---
        munichButton = findViewById(R.id.button_munich)
        augsburgButton = findViewById(R.id.button_augsburg)

        munichButton.setOnClickListener {
            selectCity(it as Button)
        }
        augsburgButton.setOnClickListener {
            selectCity(it as Button)
        }
    }

    private fun selectCity(selectedButton: Button) {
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
