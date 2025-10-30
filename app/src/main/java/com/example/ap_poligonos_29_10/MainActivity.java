package com.example.ap_poligonos_29_10;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.PolygonOptions;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback, TopBarFragment.TopBarListener {

    private GoogleMap myMap;

    // Estado de la selección
    private final List<LatLng> selectedCenters = new ArrayList<>();
    private LatLng lastSelectedCenter = null;
    private Polygon polygon; // polígono que une los centros seleccionados

    // Referencia al polígono de demostración (sin uso ahora)
    private Polygon demoPolygon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Mapa
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;

        // Centro inicial: Santa Cruz de la Sierra
        LatLng scz = new LatLng(-17.778895255637625, -63.1606723916897);
        myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(scz, 11f));
        // Sin marcador inicial

        // Sin polígono de demostración para evitar líneas superpuestas
        demoPolygon = null;
    }

    public void anadirMarker(LatLng latLng, String titulo, String snippet, float hue) {
        myMap.addMarker(new MarkerOptions()
                .position(latLng)
                .title(titulo)
                .snippet(snippet)
                .icon(BitmapDescriptorFactory.defaultMarker(hue)));
    }

    // Callbacks del fragment superior
    @Override
    public void onProvinceSelected(String name, LatLng center) {
        if (myMap == null || center == null) return;
        anadirMarker(center, name, "Provincia", BitmapDescriptorFactory.HUE_AZURE);
        selectedCenters.add(center);
        lastSelectedCenter = center;
        updatePolygon();
    }

    @Override
    public void onIrProvincia() {
        if (myMap != null && lastSelectedCenter != null) {
            myMap.animateCamera(CameraUpdateFactory.newLatLngZoom(lastSelectedCenter, 11.5f));
        }
    }

    @Override
    public void onTrazarPoligono() {
        if (myMap == null || selectedCenters.size() < 3) return;
        updatePolygon();
        LatLngBounds.Builder b = new LatLngBounds.Builder();
        for (LatLng p : selectedCenters) b.include(p);
        myMap.animateCamera(CameraUpdateFactory.newLatLngBounds(b.build(), 80));
    }

    // Ordena por ángulo respecto al centroide y dibuja un único polígono
    private void updatePolygon() {
        if (myMap == null) return;
        if (selectedCenters.size() < 3) {
            if (polygon != null) { polygon.remove(); polygon = null; }
            return;
        }

        double sumLat = 0, sumLng = 0;
        for (LatLng p : selectedCenters) { sumLat += p.latitude; sumLng += p.longitude; }
        final double cx = sumLat / selectedCenters.size();
        final double cy = sumLng / selectedCenters.size();

        java.util.List<LatLng> ordered = new java.util.ArrayList<>(selectedCenters);
        ordered.sort((a, b) -> {
            double angA = Math.atan2(a.latitude - cx, a.longitude - cy);
            double angB = Math.atan2(b.latitude - cx, b.longitude - cy);
            return Double.compare(angA, angB);
        });

        if (polygon != null) { polygon.remove(); }
        polygon = myMap.addPolygon(new PolygonOptions()
                .addAll(ordered)
                .strokeColor(0xFF1E88E5)
                .strokeWidth(6f)
                .fillColor(0x332196F3));
    }
}
