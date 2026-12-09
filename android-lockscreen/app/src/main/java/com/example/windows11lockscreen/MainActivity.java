package com.example.windows11lockscreen;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private DevicePolicyManager dpm;
    private ComponentName admin;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        dpm = (DevicePolicyManager)getSystemService(Context.DEVICE_POLICY_SERVICE);
        admin = new ComponentName(this, LockAdminReceiver.class);
        render();
    }

    private TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(Color.WHITE);
        t.setTextSize(size);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        return b;
    }

    private void render() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 32, 28, 32);
        root.setBackgroundColor(Color.rgb(13, 35, 70));

        TextView brand = text("Windows 11", 18);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(brand);

        TextView clock = text(new SimpleDateFormat("HH:mm", Locale.KOREA).format(new Date()), 68);
        root.addView(clock);
        TextView date = text(new SimpleDateFormat("yyyy년 M월 d일 E요일", Locale.KOREA).format(new Date()), 18);
        root.addView(date);

        TextView explanation = text(
            "\nAndroid 보안 잠금 기능을 유지하는 잠금 도우미입니다.\n" +
            "일반 앱은 삼성 시스템 잠금화면 자체를 교체할 수 없습니다.\n" +
            "아래 버튼은 Android의 공식 화면 잠금 기능을 실행합니다.", 14);
        root.addView(explanation);

        Button adminButton = button(dpm.isAdminActive(admin) ? "기기 관리자 활성화됨" : "기기 관리자 활성화");
        adminButton.setOnClickListener(v -> {
            if (!dpm.isAdminActive(admin)) {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin);
                intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "잠금 버튼을 눌렀을 때 Android의 공식 잠금 기능을 사용합니다. 원할 때 설정에서 관리자 권한을 해제할 수 있습니다.");
                startActivity(intent);
            } else {
                Toast.makeText(this, "이미 활성화되어 있습니다.", Toast.LENGTH_SHORT).show();
            }
        });
        root.addView(adminButton);

        Button lockButton = button("지금 화면 잠그기");
        lockButton.setOnClickListener(v -> {
            if (dpm.isAdminActive(admin)) {
                dpm.lockNow();
            } else {
                Toast.makeText(this, "먼저 기기 관리자 권한을 활성화하세요.", Toast.LENGTH_LONG).show();
            }
        });
        root.addView(lockButton);

        TextView note = text("\n중요: 잠금화면 디자인은 삼성 시스템이 표시합니다.\n앱에서 만든 화면은 미리보기이며 실제 시스템 잠금화면을 대체하지 않습니다.", 12);
        root.addView(note);

        setContentView(root);
    }
}
