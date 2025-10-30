package com.example.ap_poligonos_29_10;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TopBarFragment extends Fragment {

    public interface TopBarListener {
        void onProvinceSelected(String name, LatLng center);
        void onIrProvincia();
        void onTrazarPoligono();
    }

    private TopBarListener listener;

    private Spinner spProvincias;
    private Button btnIrProvincia, btnTrazarPoligono;

    private static class Province {
        final String name;
        final LatLng center;
        Province(String name, LatLng center) { this.name = name; this.center = center; }
        @Override public String toString() { return name; }
    }

    private final List<Province> provinces = new ArrayList<>(Arrays.asList(
            new Province("Andrés Ibáñez",        new LatLng(-17.7833, -63.1821)),
            new Province("Warnes",               new LatLng(-17.5167, -63.1667)),
            new Province("Obispo Santistevan",   new LatLng(-17.3167, -63.3667)),
            new Province("Ichilo",               new LatLng(-17.0333, -63.4000)),
            new Province("Sara",                 new LatLng(-17.3000, -63.7000)),
            new Province("Cordillera",           new LatLng(-19.0000, -63.5000)),
            new Province("Chiquitos",            new LatLng(-17.9000, -60.9000)),
            new Province("Ñuflo de Chávez",      new LatLng(-16.8500, -61.9000)),
            new Province("Velasco",              new LatLng(-15.6000, -60.9500)),
            new Province("Ángel Sandoval",       new LatLng(-16.6000, -58.3000)),
            new Province("Germán Busch",         new LatLng(-18.3000, -59.8000)),
            new Province("Guarayos",             new LatLng(-15.9000, -63.0000)),
            new Province("Vallegrande",          new LatLng(-18.5000, -64.1000)),
            new Province("Florida",              new LatLng(-18.8000, -63.7000)),
            new Province("Manuel M. Caballero",  new LatLng(-18.1000, -64.3500))
    ));

    private ArrayAdapter<String> adapter;
    private static final String PLACEHOLDER = "Selecciona una provincia";

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof TopBarListener) {
            listener = (TopBarListener) context;
        } else {
            throw new IllegalStateException("La Activity debe implementar TopBarListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_top_bar, container, false);
        spProvincias = view.findViewById(R.id.spProvincias);
        btnIrProvincia = view.findViewById(R.id.btnIrProvincia);
        btnTrazarPoligono = view.findViewById(R.id.btnTrazarPoligono);

        adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, buildDisplayNames());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProvincias.setAdapter(adapter);

        spProvincias.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                // posición 0 es el placeholder
                if (position == 0) return;

                int realIndex = position - 1;
                if (realIndex < 0 || realIndex >= provinces.size()) return;
                Province selected = provinces.get(realIndex);
                if (listener != null) listener.onProvinceSelected(selected.name, selected.center);
                provinces.remove(realIndex);
                adapter.clear();
                adapter.addAll(buildDisplayNames());
                adapter.notifyDataSetChanged();
                if (provinces.isEmpty()) {
                    spProvincias.setEnabled(false);
                } else {
                    // vuelve al placeholder
                    spProvincias.post(() -> spProvincias.setSelection(0, false));
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        btnIrProvincia.setOnClickListener(v -> { if (listener != null) listener.onIrProvincia(); });
        btnTrazarPoligono.setOnClickListener(v -> { if (listener != null) listener.onTrazarPoligono(); });

        return view;
    }

    private List<String> extractNames(List<Province> list) {
        List<String> names = new ArrayList<>();
        for (Province p : list) names.add(p.name);
        return names;
    }

    private List<String> buildDisplayNames() {
        List<String> display = new ArrayList<>();
        display.add(PLACEHOLDER);
        display.addAll(extractNames(provinces));
        return display;
    }
}


