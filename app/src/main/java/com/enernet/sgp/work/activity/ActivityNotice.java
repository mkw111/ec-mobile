package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.data.CaNotice;

public class ActivityNotice extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice);

        Intent it = getIntent();
        int position = it.getIntExtra("position", -1);
        if (position >= 0) {
            CaNotice notice = CaApplication.m_Info.m_alNotice.get(position);

            TextView tvTitle = findViewById(R.id.tvTitleNotice);
            tvTitle.setText(notice.m_strTitle);

            TextView tvAdmin = findViewById(R.id.tvAdminNotice);
            tvAdmin.setText("작성자 : " + notice.m_strAdminName + " (" + notice.m_strAdminId + ")");

            TextView tvDate = findViewById(R.id.tvDateNotice);
            tvDate.setText(notice.getTimeCreated());

            WebView wvContent = findViewById(R.id.wvContentNotice);
            wvContent.loadData(notice.m_strContent, "text/html; charset=utf-8", "UTF-8");

        }

    }

    public void onClickBtnBack(View v) {
        finish();
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}