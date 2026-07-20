package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.enernet.sgp.work.R;

public class ActivityLogout extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logout);
    }

    public void onClickBtnMain(View v) {
        Intent it = new Intent(this, ActivityMain.class);
        startActivity(it);
    }

}