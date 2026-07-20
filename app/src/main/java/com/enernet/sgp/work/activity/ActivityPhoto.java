package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.DialogYn;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;
import com.github.chrisbanes.photoview.PhotoView;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;

public class ActivityPhoto extends Activity_ implements IaResultHandler {
    final ActivityPhoto This = this;
    public Bitmap m_bmp;

    public int m_nSeqImageMeter=0;
    public int m_nSeqImageDcu=0;
    public int m_nSeqImagePlc=0;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo);

        Intent it=getIntent();
        String strTitle=it.getStringExtra("title");
        String strApt=it.getStringExtra("apt");
        String strDeviceId=it.getStringExtra("device_id");
        String strWorkerInstall=it.getStringExtra("worker_install");
        String strDateInstall=it.getStringExtra("date_install");
        String strUrlPhoto=it.getStringExtra("url_photo");
        String strWorkerPhoto=it.getStringExtra("worker_photo");
        String strDatePhoto=it.getStringExtra("date_photo");
        m_nSeqImageMeter=it.getIntExtra("seq_image_meter", 0);
        m_nSeqImageDcu=it.getIntExtra("seq_image_dcu", 0);
        m_nSeqImagePlc=it.getIntExtra("seq_image_plc", 0);

        TextView tvTitle=findViewById(R.id.tvTitlePhoto);
        TextView tvApt=findViewById(R.id.tvAptPhoto);
        TextView tvDeviceId=findViewById(R.id.tvDeviceIdPhoto);
        TextView tvWorkerInstall=findViewById(R.id.tvWorkerInstall);
        TextView tvDateInstall=findViewById(R.id.tvDateInstall);
        TextView tvWorkerPhoto=findViewById(R.id.tvWorkerPhoto);
        TextView tvDatePhoto=findViewById(R.id.tvDatePhoto);

        PhotoView pvPhoto=findViewById(R.id.ivPhoto);
        pvPhoto.setImageBitmap(getImage(strUrlPhoto));

        tvTitle.setText(strTitle);
        tvApt.setText(strApt);
        tvDeviceId.setText(strDeviceId);
        tvWorkerInstall.setText(strWorkerInstall);
        tvDateInstall.setText(strDateInstall);
        tvWorkerPhoto.setText(strWorkerPhoto);
        tvDatePhoto.setText(strDatePhoto);

        Button btnDeleteImage=findViewById(R.id.btnDeleteImage);
        if (m_nSeqImageMeter==0 && m_nSeqImageDcu==0 && m_nSeqImagePlc==0) {
            btnDeleteImage.setClickable(false);
            btnDeleteImage.setBackgroundColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
        }
        else {
            btnDeleteImage.setClickable(true);
            btnDeleteImage.setBackgroundColor(ContextCompat.getColor(this, R.color.sgp_red));
        }
    }

    public Bitmap getImage(final String strUrlImage){

        Thread uThread = new Thread() {
            @Override
            public void run() {
                try {
                    URL url = new URL(strUrlImage);

                    HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();

                    conn.setDoInput(true);
                    conn.connect();

                    InputStream is = conn.getInputStream();
                    m_bmp = BitmapFactory.decodeStream(is);
                }
                catch (MalformedURLException e) {
                    e.printStackTrace();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        };

        uThread.start();

        try {
            uThread.join();
        }
        catch (InterruptedException e) {
            e.printStackTrace();
        }

        return m_bmp;
    }

    public void onClickBtnMain(View v) {
        Intent it = new Intent(this, ActivityMain.class);
        startActivity(it);
    }

    public void onClickBtnBack(View v) {
        finish();
    }

    public void onClickBtnDelete(View v) {
        DialogYn dlg=new DialogYn(this, R.layout.dialog_yn,"사진을 삭제하시겠습니까 ?");
        dlg.m_ClickListenerYes=new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                  dlg.dismiss();

                if (This.m_nSeqImageMeter>0) CaApplication.m_Engine.DeleteImageMeter(CaApplication.m_Info.m_nSeqWorker, This.m_nSeqImageMeter, This, This);
                if (This.m_nSeqImageDcu>0) CaApplication.m_Engine.DeleteImageDcu(This.m_nSeqImageDcu, This, This);
                if (This.m_nSeqImagePlc>0) CaApplication.m_Engine.DeleteImagePlc(This.m_nSeqImagePlc, This, This);
            }
        };

        dlg.m_ClickListenerNo=new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                dlg.dismiss();
            }
        };

        dlg.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode==KeyEvent.KEYCODE_BACK) {
                    dialog.dismiss();
                    return true;
                }
                return false;
            }
        });

        dlg.show();
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object == null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_DELETE_IMAGE_METER:
            case CaEngine.CB_DELETE_IMAGE_DCU:
            case CaEngine.CB_DELETE_IMAGE_PLC:
                finish();
                break;

            default:
                Log.i("Photo", "Unknown type result received");
                break;
        }

    }

}