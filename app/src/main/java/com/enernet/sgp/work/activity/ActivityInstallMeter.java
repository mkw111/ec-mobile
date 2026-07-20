package com.enernet.sgp.work.activity;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.CaImage;
import com.enernet.sgp.work.DialogConfirm;
import com.enernet.sgp.work.DialogSendPhoto;
import com.enernet.sgp.work.DialogYn;
import com.enernet.sgp.work.GifSizeFilter;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;
import com.enernet.sgp.work.data.CaImageMeter;
import com.enernet.sgp.work.data.CaInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.zhihu.matisse.Matisse;
import com.zhihu.matisse.MimeType;
import com.zhihu.matisse.engine.impl.GlideEngine;
import com.zhihu.matisse.filter.Filter;

public class ActivityInstallMeter extends Activity_ implements IaResultHandler {

    final ActivityInstallMeter This = this;
    public IaResultHandler m_ResultHandler;

    public String m_strPathNamePhoto;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_install_meter);

        m_ResultHandler=this;

        Intent it=getIntent();
        CaApplication.m_Info.m_Ho.m_nSeqHo=it.getIntExtra("seq_ho", -1);
        CaApplication.m_Engine.GetHoInfo(CaApplication.m_Info.m_Ho.m_nSeqHo, this, this);
    }

    public void onClickBtnBack(View v) {
        finish();
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    public void onClickBtnMain(View v) {
        Intent it = new Intent(this, ActivityMain.class);
        startActivity(it);
    }

    public void onClickBtnSave(View v) {
        EditText etMidOld=findViewById(R.id.etMidOld);
        String strMidOld=etMidOld.getText().toString();

        EditText etValueLastPrev=findViewById(R.id.etValueLastPrev);
        String strValueLastPrev=etValueLastPrev.getText().toString();

        CheckBox cbBoundToModem=findViewById(R.id.cbBoundToModem);
        boolean bBoundToModem=cbBoundToModem.isChecked();

        EditText etMidNew=findViewById(R.id.etMidNew);
        String strMidNew=etMidNew.getText().toString();

        EditText etValueStart=findViewById(R.id.etValueStart);
        String strValueStart=etValueStart.getText().toString();

        String strDlgMessage="";

        if (strValueStart.length() == 0) strDlgMessage="신규 계량기의 시작지침을 입력하세요";
        if (strMidNew.length() != 11) strDlgMessage="신규 계량기 MID를 11자리로 입력하세요";
        if (strValueLastPrev.length() == 0) strDlgMessage="기존 계량기의 최종지침을 입력하세요";
        if (strMidOld.length() != 11) strDlgMessage="기존 계량기 MID를 11자리로 입력하세요";

        if (strDlgMessage.isEmpty()) {
            int nValueLastPrev=Integer.parseInt(strValueLastPrev);
            int nValueStart=Integer.parseInt(strValueStart);

            CaApplication.m_Engine.InstallMeter(CaApplication.m_Info.m_Ho.m_nSeqHo, CaApplication.m_Info.m_nSeqWorker, strMidNew, nValueStart, strMidOld, nValueLastPrev,
                    bBoundToModem, this, this);
        }
        else {
            DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, strDlgMessage);
            dlg.m_ClickListener=new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();
                }
            };
            dlg.show();
        }

    }

    public void onClickBtnUninstallMeter(View v) {

        DialogYn dlg=new DialogYn(this, R.layout.dialog_yn,"설치된 계량기를 제거하시겠습니까 ? 등록된 사진도 모두 삭제됩니다.");
        dlg.m_ClickListenerYes=new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();

                CaApplication.m_Engine.UninstallMeter(CaApplication.m_Info.m_nSeqWorker, CaApplication.m_Info.m_Ho.m_nSeqHo, This, This);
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

    public void onClickBtnPhotoList(View v) {
        Intent it=new Intent(this, ActivityPhotoListMeter.class);
        startActivity(it);
    }

    public void onClickBtnPhotoFromCameraMidOld(View v) {
        PhotoFromCamera();
    }

    public void onClickBtnPhotoFromCameraValueLastPrev(View v) {
        PhotoFromCamera();
    }

    public void onClickBtnPhotoFromCameraMidNew(View v) {
        PhotoFromCamera();
    }

    public void onClickBtnPhotoFromCameraValueStart(View v) {
        PhotoFromCamera();
    }

    public void onClickBtnRegisterPhotoFromGallery(View v) {
        PhotoFromGallery();
    }

    public void onClickBtnRegisterPhotoFromCamera(View v) {
        PhotoFromCamera();
    }

    public void PhotoFromGallery(){
        Matisse.from(ActivityInstallMeter.this)
                .choose(MimeType.ofImage(), false)
                .countable(true)
                .maxSelectable(9)
                .addFilter(new GifSizeFilter(320, 320, 5 * Filter.K * Filter.K))
                .gridExpectedSize(getResources().getDimensionPixelSize(R.dimen.grid_expected_size))
                .restrictOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
                .thumbnailScale(0.85f)
                .imageEngine(new GlideEngine())
                .showPreview(false) // Default is `true`
                .forResult(CaEngine.PHOTO_FROM_GALLERY);
    }

    public void PhotoFromCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (intent.resolveActivity(getPackageManager()) != null) {
            // Create the File where the photo should go
            File photoFile = null;
            try {
                photoFile = createImageFile();
            }
            catch (IOException ex) {
                // Error occurred while creating the File
            }
            // Continue only if the File was successfully created
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        "com.enernet.sgp.work.fileprovider",
                        photoFile);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(intent, CaEngine.PHOTO_FROM_CAMERA);
            }
        }

    }

    private File createImageFile() throws IOException {

        String timeStamp = new SimpleDateFormat("HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";

        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );

        m_strPathNamePhoto = image.getAbsolutePath();

        return image;
    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_HO_INFO:
                onResultGetHoInfo(Result);
                break;

            case CaEngine.CB_INSTALL_METER:
                onResultInstallMeter(Result);
                break;

            case CaEngine.CB_UNINSTALL_METER:
                onResultUninstallMeter(Result);
                break;

            case CaEngine.CB_GET_HO_INFO_BY_MID:
                onResultGetHoInfoByMid(Result);
                break;

            default:
                Log.i("InstallMeter", "Unknown type result received");
                break;
        }
    }

    public void onResultGetHoInfo(CaResult Result) {

        try {
            CaApplication.m_Info.m_Ho.clearHo();

            JSONObject jo = Result.object;
            JSONObject joHoInfo = jo.getJSONObject("ho_info");

            CaApplication.m_Info.m_Ho.m_nSeqSite=joHoInfo.getInt("seq_site");
            CaApplication.m_Info.m_Ho.m_nSeqDong=joHoInfo.getInt("seq_dong");
            CaApplication.m_Info.m_Ho.m_nSeqHo=joHoInfo.getInt("seq_ho");

            CaApplication.m_Info.m_Ho.m_strSiteName=joHoInfo.getString("site_name");
            CaApplication.m_Info.m_Ho.m_strDongName=joHoInfo.getString("dong_name");
            CaApplication.m_Info.m_Ho.m_strHoName=joHoInfo.getString("ho_name");

            CaApplication.m_Info.m_Ho.m_strCandidateName=joHoInfo.getString("candidate_name");
            CaApplication.m_Info.m_Ho.m_strCandidatePhone=joHoInfo.getString("candidate_phone");

            CaApplication.m_Info.m_Ho.m_nSeqModem=joHoInfo.getInt("seq_modem");
            CaApplication.m_Info.m_Ho.m_strModemMac=joHoInfo.getString("modem_mac");

            CaApplication.m_Info.m_Ho.m_bBoundToModem=joHoInfo.getBoolean("bound_to_modem");
            CaApplication.m_Info.m_Ho.m_nSeqMeter=joHoInfo.getInt("seq_meter");
            CaApplication.m_Info.m_Ho.m_strMid=joHoInfo.getString("mid");
            CaApplication.m_Info.m_Ho.m_nValueStart=joHoInfo.getInt("value_start");

            CaApplication.m_Info.m_Ho.m_strMidPrev=joHoInfo.getString("mid_prev");
            CaApplication.m_Info.m_Ho.m_nValueLastPrev=joHoInfo.getInt("value_prev_last");

            CaApplication.m_Info.m_Ho.m_nSeqWorker=joHoInfo.getInt("seq_worker");
            CaApplication.m_Info.m_Ho.m_strWorkerId=joHoInfo.getString("worker_id");
            CaApplication.m_Info.m_Ho.m_strWorkerName=joHoInfo.getString("worker_name");
            CaApplication.m_Info.m_Ho.m_strWorkerPhone=joHoInfo.getString("worker_phone");
            CaApplication.m_Info.m_Ho.m_dtMeterInstalled=parseDate(joHoInfo.getString("time_meter_installed"));

            JSONArray jaImage=jo.getJSONArray("list_image_meter");
            for (int i=0; i<jaImage.length(); i++) {
                JSONObject joImage=jaImage.getJSONObject(i);
                CaImageMeter img=new CaImageMeter();
                img.m_nSeqImageMeter=joImage.getInt("seq_image_meter");
                img.m_nSeqWorker=joImage.getInt("seq_worker");
                img.m_strUrlImage=joImage.getString("url_image");
                img.m_strUrlThumbnail=joImage.getString("url_thumbnail");
                img.m_strWorkerId=joImage.getString("worker_id");
                img.m_strWorkerName=joImage.getString("worker_name");
                img.m_strWorkerPhone=joImage.getString("worker_phone");
                img.m_dtImageAdded=parseDate(joImage.getString("time_image_added"));

                CaApplication.m_Info.m_Ho.m_alImageMeter.add(img);
            }
        }
        catch (JSONException e) {
            e.printStackTrace();
        }

        TextView tvSiteDongHo=findViewById(R.id.tvSiteDongHo);
        tvSiteDongHo.setText(CaApplication.m_Info.m_Ho.m_strSiteName + " " + CaApplication.m_Info.m_Ho.m_strDongName + "동 " + CaApplication.m_Info.m_Ho.m_strHoName + "호");

        TextView tvSub1=findViewById(R.id.tvSub1);
        if (CaApplication.m_Info.m_Ho.m_strCandidateName.isEmpty()) {
            tvSub1.setText("세대 대표 정보 없음");
        }
        else {
            String strPhone= CaInfo.getDecoPhoneNumber(CaApplication.m_Info.m_Ho.m_strCandidatePhone);
            tvSub1.setText("세대 대표 : " + CaApplication.m_Info.m_Ho.m_strCandidateName + " (" + strPhone + ")");
        }

        TextView tvSub2=findViewById(R.id.tvSub2);
        if (CaApplication.m_Info.m_Ho.m_nSeqWorker==0) {
            tvSub2.setText("설치 작업 미진행");
        }
        else {
            SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String strTimeMeterInstalled=sdf.format(CaApplication.m_Info.m_Ho.m_dtMeterInstalled);
            tvSub2.setText("설치작업 : " + CaApplication.m_Info.m_Ho.m_strWorkerName + " (" + CaApplication.m_Info.m_Ho.m_strWorkerId + ") " + strTimeMeterInstalled);
        }

        EditText etMidOld=findViewById(R.id.etMidOld);
        etMidOld.setText(CaApplication.m_Info.m_Ho.m_strMidPrev);

        EditText etValueLastPrev=findViewById(R.id.etValueLastPrev);
        if (CaApplication.m_Info.m_Ho.m_strMidPrev.isEmpty()) etValueLastPrev.setText("");
        else etValueLastPrev.setText(String.valueOf(CaApplication.m_Info.m_Ho.m_nValueLastPrev));

        CheckBox cbBoundToModem=findViewById(R.id.cbBoundToModem);
        cbBoundToModem.setChecked(CaApplication.m_Info.m_Ho.m_bBoundToModem);

        EditText etMidNew=findViewById(R.id.etMidNew);
        etMidNew.setText(CaApplication.m_Info.m_Ho.m_strMid);

        EditText etValueStart=findViewById(R.id.etValueStart);
        if (CaApplication.m_Info.m_Ho.m_strMid.isEmpty()) etValueStart.setText("");
        else etValueStart.setText(String.valueOf(CaApplication.m_Info.m_Ho.m_nValueStart));

        Button btnSave=findViewById(R.id.btnSave);
        Button btnUninstallMeter=findViewById(R.id.btnUninstallMeter);

        if (CaApplication.m_Info.m_bDirector || CaApplication.m_Info.m_Ho.m_nSeqWorker==0 || (CaApplication.m_Info.m_Ho.m_nSeqWorker==CaApplication.m_Info.m_nSeqWorker)) {
            etMidOld.setClickable(true);
            etValueLastPrev.setClickable(true);
            cbBoundToModem.setClickable(true);
            etMidNew.setClickable(true);
            etValueStart.setClickable(true);
            btnSave.setClickable(true);

            etMidOld.setTextColor(ContextCompat.getColor(this, R.color.black));
            etValueLastPrev.setTextColor(ContextCompat.getColor(this, R.color.black));
            cbBoundToModem.setTextColor(ContextCompat.getColor(this, R.color.black));
            etMidNew.setTextColor(ContextCompat.getColor(this, R.color.black));
            etValueStart.setTextColor(ContextCompat.getColor(this, R.color.black));
            btnSave.setBackgroundColor(ContextCompat.getColor(this, R.color.sgp_main));
        }
        else {
            etMidOld.setClickable(false);
            etValueLastPrev.setClickable(false);
            cbBoundToModem.setClickable(false);
            etMidNew.setClickable(false);
            etValueStart.setClickable(false);
            btnSave.setClickable(false);

            etMidOld.setTextColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
            etValueLastPrev.setTextColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
            cbBoundToModem.setTextColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
            etMidNew.setTextColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
            etValueStart.setTextColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
            btnSave.setBackgroundColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
        }

        // 삭제 버튼 상태
        if (CaApplication.m_Info.m_bDirector && CaApplication.m_Info.m_Ho.m_nSeqWorker>0) {
            btnUninstallMeter.setClickable(true);
            btnUninstallMeter.setBackgroundColor(ContextCompat.getColor(this, R.color.sgp_main));
        }
        else {
            btnUninstallMeter.setClickable(false);
            btnUninstallMeter.setBackgroundColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
        }

    }

    public void onResultInstallMeter(CaResult Result) {

        try {
            JSONObject jo = Result.object;

            int nResultCode=jo.getInt("result_code");
            Log.i("InstallMeter", "result_code="+nResultCode);

            String strMidNew=jo.getString("mid_new");

            String strMsg="";

            switch (nResultCode) {
                case 1:
                    strMsg="정상적으로 신규 계량기가 등록되었습니다.";
                    break;

                case 2:
                    strMsg="정상적으로 계량기 정보가 변경되었습니다.";
                    break;

                case -1:
                    strMsg="미등록 계량기 입니다";
                    break;

                case -2:
                    strMsg="동일한 계량기가 다른 세대에 이미 설치되었습니다.";
                    break;

                case -3:
                    strMsg="다른 작업자가 입력한 정보를 수정할수 없습니다.";
                    break;

                default:
                    strMsg="Unknown Result Code...";
                    break;
            }

            if (nResultCode==-1) { // 미등록 계량기
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, strMsg);
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();

                        Intent it=new Intent(getApplicationContext(), ActivityInsertMeterUnknown.class);
                        it.putExtra("mid_unknown", strMidNew);
                        startActivity(it);
                    }
                };
                dlg.show();
            }
            else if (nResultCode==-2) { // 이미 등록된 계량기
                DialogYn dlg=new DialogYn(this, R.layout.dialog_yn,"이미 설치된 세대를 확인하시겠습니까?");
                dlg.m_ClickListenerYes=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();

                        CaApplication.m_Engine.GetHoInfoByMid(strMidNew, This, This);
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
            else {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, strMsg);
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();

                        if (nResultCode==1 || nResultCode==2) {
                            CaApplication.m_Engine.GetHoInfo(CaApplication.m_Info.m_Ho.m_nSeqHo, This, This);
                        }
                    }
                };
                dlg.show();
            }

        }
        catch (JSONException e) {
            e.printStackTrace();
        }

    }

    public void onResultUninstallMeter(CaResult Result) {
        CaApplication.m_Engine.GetHoInfo(CaApplication.m_Info.m_Ho.m_nSeqHo, This, This);
    }

    public void onResultGetHoInfoByMid(CaResult Result) {
        try {
            JSONObject jo = Result.object;

            int nResult=jo.getInt("result_code");
            if (nResult==0) {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "설치되지 않은 계량기입니다");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();
                    }
                };
                dlg.show();
            }
            else {
                JSONObject joHoInfo=jo.getJSONObject("ho_info");

                String strSiteName=joHoInfo.getString("site_name");
                String strDongName=joHoInfo.getString("dong_name");
                String strHoName=joHoInfo.getString("ho_name");

                int nSeqSite=joHoInfo.getInt("seq_site");
                int nSeqDong=joHoInfo.getInt("seq_dong");
                int nSeqHo=joHoInfo.getInt("seq_ho");
                int nSeqMeter=joHoInfo.getInt("seq_meter");

                CaApplication.m_Info.m_Ho.m_nSeqHo=nSeqHo;
                CaApplication.m_Engine.GetHoInfo(CaApplication.m_Info.m_Ho.m_nSeqHo, this, this);
            }

        }
        catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void showDialogSendImageMeter(ArrayList<Bitmap> bitmapList) {

        DialogSendPhoto dlg = new DialogSendPhoto(ActivityInstallMeter.this, bitmapList);

        View.OnClickListener LsnConfirmSend=new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();
                CaApplication.m_Engine.InsertPhotoListMeter(CaApplication.m_Info.m_nSeqWorker, CaApplication.m_Info.m_Ho.m_nSeqHo, dlg.m_BitmapList, This, m_ResultHandler);
            }
        };

        dlg.m_ClickListenerSend=LsnConfirmSend;

        dlg.m_strTitle="계량기 설치 사진 보내기";
        dlg.m_strApt=CaApplication.m_Info.m_Ho.m_strSiteName + " " + CaApplication.m_Info.m_Ho.m_strDongName + "동 " + CaApplication.m_Info.m_Ho.m_strHoName + "호";

        if (CaApplication.m_Info.m_Ho.m_nSeqWorker==0) {
            dlg.m_strWorker="설치 작업 미진행";
        }
        else {
            SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String strTimeMeterInstalled=sdf.format(CaApplication.m_Info.m_Ho.m_dtMeterInstalled);
            dlg.m_strWorker=CaApplication.m_Info.m_Ho.m_strWorkerName + " (" + CaApplication.m_Info.m_Ho.m_strWorkerId + ") " + strTimeMeterInstalled;
        }

        dlg.show();

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int displayWidth = displayMetrics.widthPixels;
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.copyFrom(dlg.getWindow().getAttributes());
        int dialogWindowWidth = (int) (displayWidth * 0.9f);
        layoutParams.width = dialogWindowWidth;

        dlg.getWindow().setAttributes(layoutParams);

        dlg.getWindow().setWindowAnimations(R.style.DialogFadeOut);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK) {
            return;
        }

        ArrayList<Bitmap> alBitmap = new ArrayList<>();
        alBitmap.clear();

        if (requestCode == CaEngine.PHOTO_FROM_CAMERA) {
            File file = new File(m_strPathNamePhoto);
            Bitmap bitmap = null;
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), Uri.fromFile(file));
            }
            catch (IOException e) {
                e.printStackTrace();
            }

            Bitmap bitmap_new=CaImage.bitmapEncode(bitmap, m_strPathNamePhoto);

            alBitmap.add(bitmap_new);

            showDialogSendImageMeter(alBitmap);
        }
        else if (requestCode == CaEngine.PHOTO_FROM_GALLERY) {

            List<Uri> uriList = Matisse.obtainResult(data);
            for (int i = 0; i < uriList.size(); i++) {
                InputStream in = null;

                try {
                    in = getContentResolver().openInputStream(uriList.get(i));
                }
                catch (FileNotFoundException e) {
                    e.printStackTrace();
                }

                m_strPathNamePhoto = getRealPathFromURI(uriList.get(i));
                Bitmap bitmap = BitmapFactory.decodeStream(in);
                bitmap = CaImage.bitmapEncode(bitmap, m_strPathNamePhoto);
                alBitmap.add(bitmap);
            }

            showDialogSendImageMeter(alBitmap);
        }
        else {

        }

    }

    private String getRealPathFromURI(Uri contentURI) {
        String result;
        Cursor cursor = getContentResolver().query(contentURI, null, null, null, null);
        if (cursor == null) {
            // Source is Dropbox or other similar local file path
            result = contentURI.getPath();
        } else {
            cursor.moveToFirst();
            int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            result = cursor.getString(idx);
            cursor.close();
        }
        Log.i("Path", "Absolute path is " + result);
        return result;
    }

}