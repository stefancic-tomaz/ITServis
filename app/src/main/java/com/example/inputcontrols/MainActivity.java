package com.example.inputcontrols;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Apply window insets for edge-to-edge support
        View headerLayout = findViewById(R.id.header_layout);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            headerLayout.setPadding(
                    headerLayout.getPaddingLeft(),
                    systemBars.top + 16,
                    headerLayout.getPaddingRight(),
                    headerLayout.getPaddingBottom()
            );
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Setup click listeners for all three devices (ImageView and Card)
        setupDeviceSelection(R.id.image_computer, R.id.card_computer, getString(R.string.device_computer));
        setupDeviceSelection(R.id.image_phone, R.id.card_phone, getString(R.string.device_phone));
        setupDeviceSelection(R.id.image_printer, R.id.card_printer, getString(R.string.device_printer));
    }

    private void setupDeviceSelection(int imageId, int cardId, String deviceName) {
        View.OnClickListener clickListener = v -> openReservationActivity(deviceName);

        ImageView imageView = findViewById(imageId);
        if (imageView != null) {
            imageView.setOnClickListener(clickListener);
        }

        View cardView = findViewById(cardId);
        if (cardView != null) {
            cardView.setOnClickListener(clickListener);
        }
    }

    private void openReservationActivity(String deviceName) {
        Intent intent = new Intent(MainActivity.this, RezervacijaActivity.class);
        intent.putExtra(RezervacijaActivity.EXTRA_DEVICE, deviceName);
        startActivity(intent);
    }
}
