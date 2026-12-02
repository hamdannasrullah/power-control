package com.example.powercontrol;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        status = new TextView(this);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        root.addView(status);

        Button off = new Button(this);
        off.setText("Matikan (Power off)");
        off.setOnClickListener(v -> run(PowerService.ACTION_POWER_OFF));
        root.addView(off);

        Button restart = new Button(this);
        restart.setText("Mulai ulang (Restart)");
        restart.setOnClickListener(v -> run(PowerService.ACTION_RESTART));
        root.addView(restart);

        Button settings = new Button(this);
        settings.setText("Buka pengaturan Aksesibilitas");
        settings.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(settings);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        status.setText(PowerService.instance != null
                ? "Layanan aktif. Siap digunakan."
                : "Layanan belum aktif.\nAktifkan 'Power Control' di Pengaturan > Aksesibilitas > Aplikasi terinstal.");
    }

    private void run(int action) {
        if (!PowerService.request(action)) {
            Toast.makeText(this, "Aktifkan layanan Aksesibilitas dulu", Toast.LENGTH_LONG).show();
        }
    }
}
