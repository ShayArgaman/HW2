package com.example.hw1.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.hw1.R
import com.example.hw1.model.ScoreRecord
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

/** Fragment B: a Google Map that [focusLocation] centers on the chosen high score. */
class MapFragment : Fragment(R.layout.fragment_map), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null
    private var pendingRecord: ScoreRecord? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager
            .findFragmentById(R.id.map_FRAG_google) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        pendingRecord?.let {
            focusLocation(it)
            pendingRecord = null
        }
    }

    fun focusLocation(record: ScoreRecord) {
        val map = googleMap
        if (map == null) {
            pendingRecord = record
            return
        }
        if (!record.hasLocation) return

        val position = LatLng(record.latitude, record.longitude)
        map.clear()
        map.addMarker(
            MarkerOptions()
                .position(position)
                .title(getString(R.string.map_marker_title_format, record.playerName, record.score))
        )
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(position, MARKER_ZOOM))
    }

    companion object {
        private const val MARKER_ZOOM = 15f
    }
}
