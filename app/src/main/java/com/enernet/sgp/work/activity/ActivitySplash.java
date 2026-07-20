package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.enernet.sgp.work.R;

public class ActivitySplash extends Activity_ {

    private Intent nextIntent; // 다음 화면으로 전환하기 위한 INTENT

    // LOGO 화면을 보여주기 위한 정보들
    protected int splashTime = 3000;
    protected Thread splashThread;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

      //  Utils.setStatusBarColor(this,Utils.StatusBarColorType.MAIN_STATUS_BAR);

        nextIntent = new Intent(this, ActivityLogin.class);
        splashThread = new Thread() {
            @Override
            public void run() {
                // MAIN 화면을 보여주기 위한 로직
                try {
                    int waited = 0;
                    while(waited < splashTime) {
                        sleep(1000);
                        waited += 1500;
                    }
                } catch (InterruptedException e) {
                } finally {
                    startActivity(nextIntent);
                    finish();
                }
            }
        };

        splashThread.start();


    }


}