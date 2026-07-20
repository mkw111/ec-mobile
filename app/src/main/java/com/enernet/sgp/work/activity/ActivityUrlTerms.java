package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.CaImage;
import com.enernet.sgp.work.R;

public class ActivityUrlTerms extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_url_terms);

        TextView tvSiteName=findViewById(R.id.tvSiteNameUrl);
        tvSiteName.setText(CaApplication.m_Info.m_strSiteName);

        if (CaApplication.m_Info.m_strSiteUrlTerms.isEmpty()) {
            ImageView ivQrCode=findViewById(R.id.ivQrCode);
            ivQrCode.setImageResource(R.drawable.qr_code_blank);
        }
        else {
            Bitmap bmp = CaImage.createQrCode(CaApplication.m_Info.m_strSiteUrlTerms);

            ImageView ivQrCode=findViewById(R.id.ivQrCode);
            ivQrCode.setImageBitmap(bmp);
        }

    }

    public void onClickBtnBack(View v) {
        finish();
    }

    public void onClickBtnMain(View v) {
        Intent it = new Intent(this, ActivityMain.class);
        startActivity(it);
    }
}