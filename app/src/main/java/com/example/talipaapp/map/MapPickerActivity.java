package com.example.talipaapp.map;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.events.MapEventsReceiver;

import com.example.talipaapp.R;

public class MapPickerActivity extends AppCompatActivity {

    private MapView map;
    private Marker marker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Use internal storage for OSMDroid cache to avoid storage permission issues
        Configuration.getInstance().setOsmdroidBasePath(getFilesDir());
        Configuration.getInstance().setOsmdroidTileCache(getFilesDir());
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_map_picker);

        map = findViewById(R.id.map_picker_root);
        map.setBuiltInZoomControls(true);
        map.setMultiTouchControls(true);

        // Get coordinates from intent
        double lat = getIntent().getDoubleExtra("latitude", 14.6042);
        double lon = getIntent().getDoubleExtra("longitude", 120.9822);

        GeoPoint initialPoint = new GeoPoint(lat, lon);

        map.getController().setZoom(15);
        map.getController().setCenter(initialPoint);

        // Add marker
        marker = new Marker(map);
        marker.setPosition(initialPoint);
        marker.setTitle("Selected Location");
        map.getOverlays().add(marker);

        // Tap listener
        MapEventsReceiver receiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                marker.setPosition(p);

                Intent result = new Intent();
                result.putExtra("latitude", p.getLatitude());
                result.putExtra("longitude", p.getLongitude());
                setResult(RESULT_OK, result);
                finish();
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        };
        map.getOverlays().add(new MapEventsOverlay(receiver));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (map != null) map.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (map != null) map.onPause();
    }
}
