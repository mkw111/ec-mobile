package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;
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
import android.widget.EditText;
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
import com.enernet.sgp.work.data.CaImageDcu;
import com.enernet.sgp.work.data.CaImagePlc;
import com.zhihu.matisse.Matisse;
import com.zhihu.matisse.MimeType;
import com.zhihu.matisse.engine.impl.GlideEngine;
import com.zhihu.matisse.filter.Filter;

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

public class ActivityInstallPlc extends Activity_ implements IaResultHandler {

    final ActivityInstallPlc This = this;
    public IaResultHandler m_ResultHandler;

    public String m_strPathNamePhoto;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_install_plc);

        m_ResultHandler=this;

        Intent it=getIntent();
        CaApplication.m_Info.m_Plc.m_nSeqPlc=it.getIntExtra("seq_plc", -1);
        CaApplication.m_Engine.GetPlcInfo(CaApplication.m_Info.m_Plc.m_nSeqPlc, this, this);
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    public void onClickBtnBack(View v) {
        finish();
    }
    public void onClickBtnMain(View v) {
        Intent it = new Intent(this, ActivityMain.class);
        startActivity(it);
    }

    public void onClickBtnSave(View v) {
        EditText etPlcInfo=findViewById(R.id.etPlcInfoInstall);
        String strPlcInfo=etPlcInfo.getText().toString();

        if (strPlcInfo.isEmpty()) {
            DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "동간 PLC 설치 정보를 입력하세요");
            dlg.m_ClickListener=new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();
                }
            };
            dlg.show();
        }
       else {
            CaApplication.m_Engine.ModifyPlc(CaApplication.m_Info.m_Plc.m_nSeqPlc, strPlcInfo, this, this);
        }
    }

    public void onClickBtnDeletePlc(View v) {

        DialogYn dlg=new DialogYn(this, R.layout.dialog_yn,"설치된 동간 PLC를 제거하시겠습니까 ? 등록된 사진도 모두 삭제됩니다.");
        dlg.m_ClickListenerYes=new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();

                CaApplication.m_Engine.DeletePlc(CaApplication.m_Info.m_nSeqWorker, CaApplication.m_Info.m_Plc.m_nSeqPlc, This, This);

                finish();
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
        Intent it=new Intent(this, ActivityPhotoListPlc.class);
        startActivity(it);
    }

    public void onClickBtnRegisterPhotoFromGallery(View v) {
        PhotoFromGallery();
    }

    public void onClickBtnRegisterPhotoFromCamera(View v) {
        PhotoFromCamera();
    }

    public void PhotoFromGallery(){
        Matisse.from(ActivityInstallPlc.this)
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
            case CaEngine.CB_GET_PLC_INFO:
                onResultGetPlcInfo(Result);
                break;

            case CaEngine.CB_MODIFY_PLC:
                onResultModifyPlc(Result);
                break;

            default:
                Log.i("InstallDcuList", "Unknown type result received");
                break;
        }
    }

    public void onResultGetPlcInfo(CaResult Result) {

        try {
            CaApplication.m_Info.m_Plc.clearPlc();

            JSONObject jo = Result.object;
            JSONObject joPlcInfo = jo.getJSONObject("plc_info");

            CaApplication.m_Info.m_Plc.m_nSeqPlc=joPlcInfo.getInt("seq_plc");
            CaApplication.m_Info.m_Plc.m_strPlcId=joPlcInfo.getString("plc_id");
            CaApplication.m_Info.m_Plc.m_strMac=joPlcInfo.getString("plc_mac");
            CaApplication.m_Info.m_Plc.m_strInfo=joPlcInfo.getString("plc_info");
            CaApplication.m_Info.m_Plc.m_dtInstalled=parseDate(joPlcInfo.getString("time_installed"));
            CaApplication.m_Info.m_Plc.m_nSeqWorker=joPlcInfo.getInt("seq_worker");
            CaApplication.m_Info.m_Plc.m_strWorkerId=joPlcInfo.getString("worker_id");
            CaApplication.m_Info.m_Plc.m_strWorkerName=joPlcInfo.getString("worker_name");
            CaApplication.m_Info.m_Plc.m_strWorkerPhone=joPlcInfo.getString("worker_phone");
            CaApplication.m_Info.m_Plc.m_nSeqSite=joPlcInfo.getInt("seq_site");
            CaApplication.m_Info.m_Plc.m_strSiteName=joPlcInfo.getString("site_name");

            JSONArray jaImage=jo.getJSONArray("list_image_plc");
            for (int i=0; i<jaImage.length(); i++) {
                JSONObject joImage=jaImage.getJSONObject(i);
                CaImagePlc img=new CaImagePlc();
                img.m_nSeqImagePlc=joImage.getInt("seq_image_plc");
                img.m_nSeqWorker=joImage.getInt("seq_worker");
                img.m_strUrlImage=joImage.getString("url_plc_image");
                img.m_strUrlThumbnail=joImage.getString("url_plc_thumb");
                img.m_strWorkerId=joImage.getString("worker_id");
                img.m_strWorkerName=joImage.getString("worker_name");
                img.m_strWorkerPhone=joImage.getString("worker_phone");
                img.m_dtImageAdded=parseDate(joImage.getString("time_image_added"));

                CaApplication.m_Info.m_Plc.m_alImagePlc.add(img);
            }
        }
        catch (JSONException e) {
            e.printStackTrace();
        }

        TextView tvSite=findViewById(R.id.tvSiteNameInstallPlc);
        tvSite.setText(CaApplication.m_Info.m_Plc.m_strSiteName);

        TextView tvWorker=findViewById(R.id.tvWorkerInstallPlc);
        if (CaApplication.m_Info.m_Plc.m_nSeqWorker==0) {
            tvWorker.setText("설치 작업 미진행");
        }
        else {
            SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String strTimeInstalled=sdf.format(CaApplication.m_Info.m_Plc.m_dtInstalled);
            tvWorker.setText("설치작업 : " + CaApplication.m_Info.m_Plc.m_strWorkerName + " (" + CaApplication.m_Info.m_Plc.m_strWorkerId + ") " + strTimeInstalled);
        }

        TextView tvPlcIdInstall=findViewById(R.id.tvPlcIdInstall);
        tvPlcIdInstall.setText(CaApplication.m_Info.m_Plc.m_strPlcId);

        EditText etPlcInfo=findViewById(R.id.etPlcInfoInstall);
        etPlcInfo.setText(CaApplication.m_Info.m_Plc.m_strInfo);

        Button btnSave=findViewById(R.id.btnSaveInstallPlc);
        Button btnUninstallPlc=findViewById(R.id.btnUninstallPlc);

        if (CaApplication.m_Info.m_bDirector || CaApplication.m_Info.m_Plc.m_nSeqWorker==0 || (CaApplication.m_Info.m_Plc.m_nSeqWorker==CaApplication.m_Info.m_nSeqWorker)) {
            etPlcInfo.setClickable(true);
            etPlcInfo.setFocusable(true);
            btnSave.setEnabled(true);

            etPlcInfo.setTextColor(ContextCompat.getColor(this, R.color.black));
            btnSave.setBackgroundColor(ContextCompat.getColor(this, R.color.sgp_main));
        }
        else {
            etPlcInfo.setClickable(false);
            etPlcInfo.setFocusable(false);
            btnSave.setEnabled(false);

            etPlcInfo.setTextColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
            btnSave.setBackgroundColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
        }

        // 삭제 버튼 상태
        if (CaApplication.m_Info.m_bDirector && CaApplication.m_Info.m_Plc.m_nSeqWorker>0) {
            btnUninstallPlc.setClickable(true);
            btnUninstallPlc.setBackgroundColor(ContextCompat.getColor(this, R.color.sgp_main));
        }
        else {
            btnUninstallPlc.setClickable(false);
            btnUninstallPlc.setBackgroundColor(ContextCompat.getColor(this, R.color.md_blue_grey_200));
        }

    }

    public void onResultModifyPlc(CaResult Result) {
        try {
            JSONObject jo = Result.object;
            int nResultCode=jo.getInt("result_code");

            if (nResultCode==1) {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "동간 PLC 설치정보가 등록되었습니다");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();
                        CaApplication.m_Engine.GetPlcInfo(CaApplication.m_Info.m_Plc.m_nSeqPlc, This, This);
                    }
                };
                dlg.show();
            }
            else {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "알수 없는 에러코드입니다");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();
                    }
                };
                dlg.show();
            }
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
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

            Bitmap bitmap_new= CaImage.bitmapEncode(bitmap, m_strPathNamePhoto);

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

    public void showDialogSendImageMeter(ArrayList<Bitmap> bitmapList) {

        DialogSendPhoto dlg = new DialogSendPhoto(ActivityInstallPlc.this, bitmapList);

        View.OnClickListener LsnConfirmSend=new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();
                CaApplication.m_Engine.InsertPhotoListPlc(CaApplication.m_Info.m_nSeqWorker, CaApplication.m_Info.m_Plc.m_nSeqPlc, dlg.m_BitmapList, This, m_ResultHandler);
            }
        };

        dlg.m_ClickListenerSend=LsnConfirmSend;

        dlg.m_strTitle="동간 PLC 설치 사진 보내기";
        dlg.m_strApt=CaApplication.m_Info.m_Plc.m_strSiteName;

        if (CaApplication.m_Info.m_Plc.m_nSeqWorker==0) {
            dlg.m_strWorker="설치 작업 미진행";
        }
        else {
            SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String strTimeInstalled=sdf.format(CaApplication.m_Info.m_Plc.m_dtInstalled);
            dlg.m_strWorker=CaApplication.m_Info.m_Plc.m_strWorkerName + " (" + CaApplication.m_Info.m_Plc.m_strWorkerId + ") " + strTimeInstalled;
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

}