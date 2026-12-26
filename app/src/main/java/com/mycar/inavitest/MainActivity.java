package com.mycar.inavitest;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.usb.UsbManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity implements LocationListener {

    private TextView tvClock;
    private TextView tvSpeed;
    private TextView tvGpsStatus;
    private TextView tvCoords;
    private TextView tvDeviceInfo;
    private TextView tvKeyLog;
    private TextView tvTestCount;

    private LocationManager locationManager;
    private final Handler clockHandler = new Handler();
    private int touchCount = 0;

    private final Runnable clockRunnable = new Runnable() {
        @Override
        public void run() {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.KOREA);
            tvClock.setText(sdf.format(new Date()));
            clockHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // 전체 가로 화면 레이아웃 (800x480 아이나비 화면 최적화)
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0F172A"));
        root.setPadding(24, 18, 24, 18);

        // 상단 바: 제목 + 현재 시각
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("내 차 테스트 앱 (아이나비)");
        tvTitle.setTextColor(Color.parseColor("#38BDF8"));
        tvTitle.setTextSize(22);
        tvTitle.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        topBar.addView(tvTitle, titleParams);

        tvClock = new TextView(this);
        tvClock.setText("--:--:--");
        tvClock.setTextColor(Color.WHITE);
        tvClock.setTextSize(24);
        tvClock.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        topBar.addView(tvClock);

        root.addView(topBar);

        // 가운데 메인 영역 (왼쪽: 속도/GPS, 오른쪽: 기기정보/버튼감지)
        LinearLayout mainRow = new LinearLayout(this);
        mainRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mainParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        mainParams.setMargins(0, 16, 0, 16);

        // 왼쪽 카드: GPS 속도계
        LinearLayout leftCard = makeCard("#1E293B");
        leftCard.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        leftParams.setMargins(0, 0, 12, 0);

        tvSpeed = new TextView(this);
        tvSpeed.setText("0");
        tvSpeed.setTextColor(Color.parseColor("#F8FAFC"));
        tvSpeed.setTextSize(76);
        tvSpeed.setTypeface(null, Typeface.BOLD);
        tvSpeed.setGravity(Gravity.CENTER);
        leftCard.addView(tvSpeed);

        TextView tvUnit = new TextView(this);
        tvUnit.setText("km/h");
        tvUnit.setTextColor(Color.parseColor("#94A3B8"));
        tvUnit.setTextSize(18);
        tvUnit.setGravity(Gravity.CENTER);
        leftCard.addView(tvUnit);

        tvGpsStatus = new TextView(this);
        tvGpsStatus.setText("GPS 신호 찾는 중...");
        tvGpsStatus.setTextColor(Color.parseColor("#FBBF24"));
        tvGpsStatus.setTextSize(15);
        tvGpsStatus.setPadding(0, 14, 0, 4);
        tvGpsStatus.setGravity(Gravity.CENTER);
        leftCard.addView(tvGpsStatus);

        tvCoords = new TextView(this);
        tvCoords.setText("위도: - / 경도: -");
        tvCoords.setTextColor(Color.parseColor("#CBD5E1"));
        tvCoords.setTextSize(13);
        tvCoords.setGravity(Gravity.CENTER);
        leftCard.addView(tvCoords);

        mainRow.addView(leftCard, leftParams);

        // 오른쪽 카드: 내비 정보 & 핸들 버튼 신호 감지기
        LinearLayout rightCard = makeCard("#1E293B");
        LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1.1f);
        rightParams.setMargins(12, 0, 0, 0);

        TextView tvInfoTitle = new TextView(this);
        tvInfoTitle.setText("내비게이션 정보");
        tvInfoTitle.setTextColor(Color.parseColor("#38BDF8"));
        tvInfoTitle.setTextSize(16);
        tvInfoTitle.setTypeface(null, Typeface.BOLD);
        rightCard.addView(tvInfoTitle);

        tvDeviceInfo = new TextView(this);
        tvDeviceInfo.setText(buildDeviceInfo());
        tvDeviceInfo.setTextColor(Color.parseColor("#E2E8F0"));
        tvDeviceInfo.setTextSize(14);
        tvDeviceInfo.setPadding(0, 6, 0, 14);
        rightCard.addView(tvDeviceInfo);

        TextView tvKeyTitle = new TextView(this);
        tvKeyTitle.setText("핸들 버튼 신호 확인");
        tvKeyTitle.setTextColor(Color.parseColor("#34D399"));
        tvKeyTitle.setTextSize(16);
        tvKeyTitle.setTypeface(null, Typeface.BOLD);
        rightCard.addView(tvKeyTitle);

        tvKeyLog = new TextView(this);
        tvKeyLog.setText("핸들 버튼이나 볼륨 버튼을 눌러 보세요.");
        tvKeyLog.setTextColor(Color.parseColor("#FDE68A"));
        tvKeyLog.setTextSize(14);
        tvKeyLog.setPadding(0, 6, 0, 10);
        rightCard.addView(tvKeyLog);

        tvTestCount = new TextView(this);
        tvTestCount.setText("화면 터치 횟수: 0");
        tvTestCount.setTextColor(Color.parseColor("#CBD5E1"));
        tvTestCount.setTextSize(13);
        rightCard.addView(tvTestCount);

        mainRow.addView(rightCard, rightParams);
        root.addView(mainRow, mainParams);

        // 하단 버튼 바
        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);

        Button btnTouch = new Button(this);
        btnTouch.setText("터치 테스트 (+1)");
        btnTouch.setTextSize(16);
        btnTouch.setBackgroundColor(Color.parseColor("#0284C7"));
        btnTouch.setTextColor(Color.WHITE);
        btnTouch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                touchCount++;
                tvTestCount.setText("화면 터치 횟수: " + touchCount);
            }
        });
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        btnParams.setMargins(0, 0, 10, 0);
        bottomBar.addView(btnTouch, btnParams);

        Button btnClose = new Button(this);
        btnClose.setText("앱 닫기");
        btnClose.setTextSize(16);
        btnClose.setBackgroundColor(Color.parseColor("#475569"));
        btnClose.setTextColor(Color.WHITE);
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.5f);
        bottomBar.addView(btnClose, closeParams);

        root.addView(bottomBar);
        setContentView(root);

        startGps();
        clockHandler.post(clockRunnable);
    }

    private LinearLayout makeCard(String bgColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(Color.parseColor(bgColor));
        card.setPadding(20, 18, 20, 18);
        return card;
    }

    private String buildDeviceInfo() {
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);

        int usbCount = 0;
        try {
            UsbManager usb = (UsbManager) getSystemService(Context.USB_SERVICE);
            if (usb != null && usb.getDeviceList() != null) {
                usbCount = usb.getDeviceList().size();
            }
        } catch (Exception ignored) {
        }

        return "모델: " + Build.MODEL
                + "\n안드로이드: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                + "\n화면 크기: " + dm.widthPixels + " x " + dm.heightPixels
                + "\n연결된 USB 기기 수: " + usbCount + "개";
    }

    private void startGps() {
        try {
            locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            if (locationManager != null && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, this);
            } else {
                tvGpsStatus.setText("GPS가 꺼져 있습니다 (실내일 수 있음)");
            }
        } catch (SecurityException e) {
            tvGpsStatus.setText("위치 권한이 필요합니다");
        } catch (Exception e) {
            tvGpsStatus.setText("GPS 확인 실패: " + e.getMessage());
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        int kmh = Math.round(location.getSpeed() * 3.6f);
        tvSpeed.setText(String.valueOf(kmh));
        tvGpsStatus.setText("GPS 수신 정상!");
        tvGpsStatus.setTextColor(Color.parseColor("#34D399"));
        tvCoords.setText(String.format(Locale.KOREA,
                "위도: %.5f / 경도: %.5f",
                location.getLatitude(), location.getLongitude()));
    }

    @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
    @Override public void onProviderEnabled(String provider) {}
    @Override public void onProviderDisabled(String provider) {
        tvGpsStatus.setText("GPS 꺼짐");
        tvGpsStatus.setTextColor(Color.parseColor("#F87171"));
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        String name = KeyEvent.keyCodeToString(keyCode);
        tvKeyLog.setText("방금 누른 버튼\n코드: " + keyCode + "\n이름: " + name);
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        clockHandler.removeCallbacks(clockRunnable);
        if (locationManager != null) {
            try {
                locationManager.removeUpdates(this);
            } catch (Exception ignored) {
            }
        }
    }
}
