package com.dooz.app;

import android.app.KeyguardManager;
import android.app.NotificationManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class IncomingCallActivity extends AppCompatActivity {
    private static final String DOOZ_BASE_URL = "https://www.vandooz.online/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        turnScreenOnAndShowOverLockscreen();

        String caller = getIntent().getStringExtra("caller");
        String roomId = getIntent().getStringExtra("roomId");
        if (caller == null) caller = "Appel entrant Dooz";
        if (roomId == null) roomId = "";

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(64, 160, 64, 120);
        root.setBackgroundColor(0xFF0C0F12);

        TextView title = new TextView(this);
        title.setText(caller);
        title.setTextColor(0xFFEEF1F3);
        title.setTextSize(26f);

        TextView sub = new TextView(this);
        sub.setText("Appel entrant…");
        sub.setTextColor(0xFF8B949E);
        sub.setTextSize(16f);

        Button acceptBtn = new Button(this);
        acceptBtn.setText("Répondre");
        Button declineBtn = new Button(this);
        declineBtn.setText("Refuser");

        String finalRoomId = roomId;
        acceptBtn.setOnClickListener(v -> openDoozCall("accept", finalRoomId));
        declineBtn.setOnClickListener(v -> {
            cancelCallNotification();
            finish();
        });

        root.addView(title);
        root.addView(sub);
        root.addView(acceptBtn);
        root.addView(declineBtn);
        setContentView(root);
    }

    private void openDoozCall(String action, String roomId) {
        cancelCallNotification();
        Uri uri = Uri.parse(DOOZ_BASE_URL + "?call=1&roomId=" + Uri.encode(roomId) + "&action=" + action);
        Intent i = new Intent(Intent.ACTION_VIEW, uri);
        i.setPackage(getPackageName());
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
        finish();
    }

    private void cancelCallNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.cancel(2001);
    }

    private void turnScreenOnAndShowOverLockscreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager km = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
            if (km != null) km.requestDismissKeyguard(this, null);
        } else {
            getWindow().addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            );
        }
    }
}
