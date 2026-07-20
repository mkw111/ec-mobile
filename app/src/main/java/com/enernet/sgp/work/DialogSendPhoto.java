package com.enernet.sgp.work;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ViewFlipper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class DialogSendPhoto extends Dialog {

    public String m_strTitle="";
    public String m_strApt="";
    public String m_strWorker="";

    public ArrayList<Bitmap> m_BitmapList;
    public View.OnClickListener m_ClickListenerSend;
    private Context context;

    public DialogSendPhoto(Context ctx, ArrayList<Bitmap> bitmapList) {
        super(ctx, android.R.style.Theme_Translucent_NoTitleBar);

        context = ctx;
        m_BitmapList = bitmapList;

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowManager.LayoutParams lpWindow = new WindowManager.LayoutParams();
        lpWindow.flags = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        lpWindow.dimAmount = 0.7f;
        getWindow().setAttributes(lpWindow);

        setCancelable(false);
        getWindow().setGravity(Gravity.CENTER);

        setContentView(R.layout.dialog_send_photo);

        initView();

        TextView tvTitlePhoto=findViewById(R.id.tvTitleSendPhoto);
        tvTitlePhoto.setText(m_strTitle);

        TextView tvSiteDongHo=findViewById(R.id.tvSiteDongHoImageMeter);
        tvSiteDongHo.setText(m_strApt);

        TextView tvWorker=findViewById(R.id.tvWorkerImageMeter);
        tvWorker.setText(m_strWorker);
    }

    public void initView() {

        Button btnConfirm = findViewById(R.id.btnSendImageMeter);
        btnConfirm.setOnClickListener(m_ClickListenerSend);

        Button btnCancel = findViewById(R.id.btnCancelImageMeter);
        btnCancel.setOnClickListener(new Button.OnClickListener(){
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        ViewFlipper flipper = (ViewFlipper) findViewById(R.id.flpImageMeter);
        for(int i=0; i<m_BitmapList.size(); i++){
            ImageView img = new ImageView(context);
            img.setImageBitmap(m_BitmapList.get(i));
            flipper.addView(img);
        }

        ImageButton btnPrev = findViewById(R.id.ibPrev);
        btnPrev.setOnClickListener(new Button.OnClickListener(){
            @Override
            public void onClick(View v) {
                flipper.setInAnimation(context, R.anim.slide_in_left);
                flipper.setOutAnimation(context, R.anim.slide_out_right);
                flipper.showPrevious();
            }
        });

        ImageButton btnNext = findViewById(R.id.ibNext);
        btnNext.setOnClickListener(new Button.OnClickListener(){
            @Override
            public void onClick(View v) {
                flipper.setInAnimation(context, R.anim.slide_in_right);
                flipper.setOutAnimation(context, R.anim.slide_out_left);
                flipper.showNext();
            }
        });
    }

    @Override
    public void onBackPressed() {
        dismiss();
    }



}