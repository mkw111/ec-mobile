package com.enernet.sgp.work;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

public class DialogYn extends Dialog {
    public int m_nResourceLayout;
    private TextView m_tvContent;
    private Button m_BtnYes;
    private Button m_BtnNo;
    private String m_strContent;
    public View.OnClickListener m_ClickListenerYes;
    public View.OnClickListener m_ClickListenerNo;

    public DialogYn(Context ctx, int nResoureId, String strContent) {
        super(ctx, android.R.style.Theme_Translucent_NoTitleBar);

        m_nResourceLayout=nResoureId;
        m_strContent=strContent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 다이얼로그 외부 화면 흐리게 표현
        WindowManager.LayoutParams lpWindow = new WindowManager.LayoutParams();
        lpWindow.flags = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        lpWindow.dimAmount = 0.7f;
        getWindow().setAttributes(lpWindow);

        setCancelable(false);
        getWindow().setGravity(Gravity.CENTER);

        setContentView(m_nResourceLayout);

        if (!m_strContent.isEmpty()) {
            m_tvContent = findViewById(R.id.tvContentYn);
            m_tvContent.setText(m_strContent);
        }

        m_BtnYes = findViewById(R.id.btnYes);
        m_BtnNo = findViewById(R.id.btnNo);

        if (m_ClickListenerYes != null) {
            m_BtnYes.setOnClickListener(m_ClickListenerYes);
        }

        if (m_ClickListenerNo != null) {
            m_BtnNo.setOnClickListener(m_ClickListenerNo);
        }

    }

}
