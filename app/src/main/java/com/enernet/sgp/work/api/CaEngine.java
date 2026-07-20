package com.enernet.sgp.work.api;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;

import com.enernet.sgp.work.CaApplication;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

public class CaEngine {
    public static final int CB_NONE = 0;
    public static final int CB_GET_SITE_LIST = 1001;
    public static final int CB_CHECK_LOGIN= 1002;
    public static final int CB_GET_WORKER_INFO= 1003;
    public static final int CB_CHANGE_PASSWORD = 1004;
    public static final int CB_GET_DONG_LIST_BY_SITE = 1005;
    public static final int CB_GET_DCU_LIST_BY_SITE = 1006;
    public static final int CB_GET_HO_LIST_BY_DONG = 1007;
    public static final int CB_GET_HO_INFO = 1008;
    public static final int CB_GET_DCU_INFO = 1009;
    public static final int CB_SET_WORKER_SITE = 1010;
    public static final int CB_INSTALL_METER = 1011;
    public static final int CB_INSERT_METER_UNKNOWN = 1012;
    public static final int CB_INSERT_PHOTO_LIST_METER = 1013;
    public static final int CB_INSTALL_DCU = 1014;
    public static final int CB_INSERT_PHOTO_LIST_DCU = 1015;
    public static final int CB_GET_NOTICE_COUNT = 1016;
    public static final int CB_GET_NOTICE_LIST = 1017;
    public static final int CB_SET_NOTICE_LIST_AS_READ = 1018;
    public static final int CB_GET_DCU_LIST_BY_WORKER = 1019;
    public static final int CB_GET_METER_LIST_BY_WORKER = 1020;
    public static final int CB_GET_PHOTO_LIST_METER_BY_HO = 1021;
    public static final int CB_GET_PHOTO_LIST_DCU = 1022;
    public static final int CB_REQUEST_AUTH_CODE = 1023;
    public static final int CB_CHECK_AUTH_CODE = 1024;
    public static final int CB_CREATE_WORKER = 1025;
    public static final int CB_UNINSTALL_METER = 1026;
    public static final int CB_DELETE_IMAGE_METER = 1027;
    public static final int CB_DELETE_IMAGE_DCU = 1028;
    public static final int CB_GET_HO_INFO_BY_MID = 1029;
    public static final int CB_UNINSTALL_DCU = 1030;

    public static final int CB_CREATE_PLC_ID = 1031;
    public static final int CB_MODIFY_PLC = 1032;
    public static final int CB_GET_PLC_INFO = 1033;
    public static final int CB_INSERT_PHOTO_LIST_PLC = 1034;
    public static final int CB_GET_PHOTO_LIST_PLC = 1035;
    public static final int CB_DELETE_IMAGE_PLC = 1036;
    public static final int CB_DELETE_PLC = 1037;
    public static final int CB_GET_PLC_LIST_BY_SITE = 1038;
    public static final int CB_GET_PLC_LIST_BY_WORKER = 1039;

    public static final int PHOTO_FROM_CAMERA = 2100;
    public static final int PHOTO_FROM_GALLERY = 2101;

    public static final String[] NO_CMD_ARGS = new String[]{};

    public CaEngine() {

    }

    public final CaResult executeCommand(CaArg Arg, final int nCallMethod, final boolean bSync, final boolean bShowWaitDialog, Context Ctx, IaResultHandler ResultHandler) {

        CaTask Task = new CaTask(nCallMethod, bShowWaitDialog, Ctx, ResultHandler);
        Task = (CaTask) Task.execute(Arg);

        CaResult Result = null;

        if (bSync) {
            try {
                Result = Task.get();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        return Result;
    }

    public void GetSiteList(Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetSiteList", NO_CMD_ARGS, null);

        executeCommand(Arg, CB_GET_SITE_LIST, false, true, Ctx, ResultHandler);
    }

    public void GetDongListBySite(final int nSeqSite, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetDongListBySite", NO_CMD_ARGS, null);
        Arg.addArg("SeqSite", nSeqSite);

        executeCommand(Arg, CB_GET_DONG_LIST_BY_SITE, false, true, Ctx, ResultHandler);
    }

    public void GetHoListByDong(final int nSeqDong, final boolean bNotInstalledOnly, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetHoListByDong", NO_CMD_ARGS, null);

        Arg.addArg("SeqDong", nSeqDong);

        int nNotInstalledOnly=bNotInstalledOnly ? 1 : 0;
        Arg.addArg("NotInstalledOnly", nNotInstalledOnly);

        executeCommand(Arg, CB_GET_HO_LIST_BY_DONG, false, true, Ctx, ResultHandler);
    }

    public void GetHoInfo(final int nSeqHo, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetHoInfo", NO_CMD_ARGS, null);
        Arg.addArg("SeqHo", nSeqHo);

        executeCommand(Arg, CB_GET_HO_INFO, false, true, Ctx, ResultHandler);
    }

    public void CheckLogin(final String strWorkerId, final String strPassword, Context Ctx, IaResultHandler ResultHandler) {
       /*
        Calendar calToday = Calendar.getInstance();
        calToday.add(Calendar.DATE, 0);
        SimpleDateFormat myyyyMMddFormat = new SimpleDateFormat("yyMMdd");
        String strVersion = myyyyMMddFormat.format(calToday.getTime())+"1";
*/
        CaArg Arg = new CaArg("CheckLogin", NO_CMD_ARGS, null);
        Arg.addArg("WorkerId", strWorkerId);
        Arg.addArg("Password", strPassword);
        Arg.addArg("DeviceId", CaApplication.m_Info.m_strDeviceId);
        Arg.addArg("DeviceOs", "ANDROID");
        Arg.addArg("Version", 2207072);

        executeCommand(Arg, CB_CHECK_LOGIN, false, true, Ctx, ResultHandler);
    }

    public void ChangePassword(final int nSeqWorker, final String strPasswordNew, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("ChangePassword", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("PasswordNew", strPasswordNew);

        executeCommand(Arg, CB_CHANGE_PASSWORD, false, true, Ctx, ResultHandler);
    }

    public void GetWorkerInfo(final int nSeqWorker, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetWorkerInfo", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);

        executeCommand(Arg, CB_GET_WORKER_INFO, false, true, Ctx, ResultHandler);
    }

    public void SetWorkerSite(final int nSeqWorker, final int nSeqSite, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("SetWorkerSite", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("SeqSite", nSeqSite);

        executeCommand(Arg, CB_SET_WORKER_SITE, false, true, Ctx, ResultHandler);
    }

    public void InstallMeter(final int nSeqHo, final int nSeqWorker, final String strMid, final int nValueStart, final String strMidPrev, final int nValueLastPrev, final boolean bBoundToModem, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("InstallMeter", NO_CMD_ARGS, null);
        Arg.addArg("SeqHo", nSeqHo);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("Mid", strMid);
        Arg.addArg("ValueStart", nValueStart);
        Arg.addArg("MidPrev", strMidPrev);
        Arg.addArg("ValueLastPrev", nValueLastPrev);
        Arg.addArg("BoundToModem", bBoundToModem);

        executeCommand(Arg, CB_INSTALL_METER, false, true, Ctx, ResultHandler);
    }

    public void UninstallMeter(final int nSeqWorker, final int nSeqHo, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("UninstallMeter", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("SeqHo", nSeqHo);

        executeCommand(Arg, CB_UNINSTALL_METER, false, true, Ctx, ResultHandler);
    }

    public void UninstallDcu(final int nSeqWorker, final int nSeqDcu, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("UninstallDcu", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("SeqDcu", nSeqDcu);

        executeCommand(Arg, CB_UNINSTALL_DCU, false, true, Ctx, ResultHandler);
    }

    public void InsertMeterUnknown(final String strMid, final int nSeqWorker, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("InsertMeterUnknown", NO_CMD_ARGS, null);
        Arg.addArg("Mid", strMid);
        Arg.addArg("SeqWorker", nSeqWorker);

        executeCommand(Arg, CB_INSERT_METER_UNKNOWN, false, true, Ctx, ResultHandler);
    }

    public void InsertPhotoListMeter(final int nSeqWorker, final int nSeqHo, final ArrayList<Bitmap> alBitmap, Context Ctx, IaResultHandler ResultHandler) {
		CaArg Arg = new CaArg("InsertPhotoListMeter", NO_CMD_ARGS, null);

		Arg.addArg("SeqWorker", nSeqWorker);
		Arg.addArg("SeqHo", nSeqHo);
		Arg.m_alBitmap.addAll(alBitmap);

		executeCommand(Arg, CB_INSERT_PHOTO_LIST_METER, false, true, Ctx, ResultHandler);
	}

    public void GetDcuListBySite(final int nSeqSite, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetDcuListBySite", NO_CMD_ARGS, null);

        Arg.addArg("SeqSite", nSeqSite);

        executeCommand(Arg, CB_GET_DCU_LIST_BY_SITE, false, true, Ctx, ResultHandler);
    }

    public void GetDcuInfo(final int nSeqDcu, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetDcuInfo", NO_CMD_ARGS, null);
        Arg.addArg("SeqDcu", nSeqDcu);

        executeCommand(Arg, CB_GET_DCU_INFO, false, true, Ctx, ResultHandler);
    }

    public void InstallDcu(final int nSeqSite, final int nSeqDcu, final int nSeqWorker, final String strLocation, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("InstallDcu", NO_CMD_ARGS, null);
        Arg.addArg("SeqSite", nSeqSite);
        Arg.addArg("SeqDcu", nSeqDcu);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("Location", strLocation);

        executeCommand(Arg, CB_INSTALL_DCU, false, true, Ctx, ResultHandler);
    }

    public void InsertPhotoListDcu(final int nSeqWorker, final int nSeqDcu, final ArrayList<Bitmap> alBitmap, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("InsertPhotoListDcu", NO_CMD_ARGS, null);

        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("SeqDcu", nSeqDcu);
        Arg.m_alBitmap.addAll(alBitmap);

        Log.i("CaEngine", "InsertPhotoListDcu count_photo="+Arg.m_alBitmap.size());

        executeCommand(Arg, CB_INSERT_PHOTO_LIST_DCU, false, true, Ctx, ResultHandler);
    }

    public void GetNoticeCount(Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetNoticeCount", NO_CMD_ARGS, null);

        executeCommand(Arg, CB_GET_NOTICE_COUNT, false, true, Ctx, ResultHandler);
    }

    public void GetNoticeList(final int nSeqWorker, final String strTimeCreatedMax, final int nCountMax, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetNoticeList", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("TimeCreatedMax", strTimeCreatedMax);
        Arg.addArg("CountMax", nCountMax);

        executeCommand(Arg, CB_GET_NOTICE_LIST, false, true, Ctx, ResultHandler);
    }

    public void SetNoticeListAsRead(final int nSeqWorker, final String strSeqNoticeList, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("SetNoticeListAsRead", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("SeqNoticeList", strSeqNoticeList);

        executeCommand(Arg, CB_SET_NOTICE_LIST_AS_READ, false, true, Ctx, ResultHandler);
    }

    public void GetDcuListByWorker(final int nSeqWorker, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetDcuListByWorker", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);

        executeCommand(Arg, CB_GET_DCU_LIST_BY_WORKER, false, true, Ctx, ResultHandler);
    }

    public void GetMeterListByWorker(final int nSeqWorker, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetMeterListByWorker", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);

        executeCommand(Arg, CB_GET_METER_LIST_BY_WORKER, false, true, Ctx, ResultHandler);
    }

    public void GetPhotoListMeterByHo(final int nSeqHo, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetPhotoListMeterByHo", NO_CMD_ARGS, null);
        Arg.addArg("SeqHo", nSeqHo);

        executeCommand(Arg, CB_GET_PHOTO_LIST_METER_BY_HO, false, true, Ctx, ResultHandler);
    }

    public void GetPhotoListDcu(final int nSeqDcu, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetPhotoListDcu", NO_CMD_ARGS, null);
        Arg.addArg("SeqDcu", nSeqDcu);

        executeCommand(Arg, CB_GET_PHOTO_LIST_DCU, false, true, Ctx, ResultHandler);
    }

    public void RequestAuthCode(final String strName, final String strPhone, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("RequestAuthCode", NO_CMD_ARGS, null);
        Arg.addArg("Name", strName);
        Arg.addArg("Phone", strPhone);

        executeCommand(Arg, CB_REQUEST_AUTH_CODE, false, true, Ctx, ResultHandler);
    }

    public void CheckAuthCode(final String strPhone, final int nAuthCode, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("CheckAuthCode", NO_CMD_ARGS, null);
        Arg.addArg("Phone", strPhone);
        Arg.addArg("AuthCode", nAuthCode);

        executeCommand(Arg, CB_CHECK_AUTH_CODE, false, true, Ctx, ResultHandler);
    }

    public void CreateWorker(final String strId, final String strPassword, final String strPhone, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("CreateWorker", NO_CMD_ARGS, null);
        Arg.addArg("Id", strId);
        Arg.addArg("Password", strPassword);
        Arg.addArg("Phone", strPhone);

        executeCommand(Arg, CB_CREATE_WORKER, false, true, Ctx, ResultHandler);
    }

    public void DeleteImageMeter(final int nSeqWorker, final int nSeqImageMeter, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("DeleteImageMeter", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("SeqImageMeter", nSeqImageMeter);

        executeCommand(Arg, CB_DELETE_IMAGE_METER, false, true, Ctx, ResultHandler);
    }

    public void DeleteImageDcu(final int nSeqImageDcu, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("DeleteImageDcu", NO_CMD_ARGS, null);
        Arg.addArg("SeqImageDcu", nSeqImageDcu);

        executeCommand(Arg, CB_DELETE_IMAGE_DCU, false, true, Ctx, ResultHandler);
    }

    public void GetHoInfoByMid(final String strMid, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetHoInfoByMid", NO_CMD_ARGS, null);
        Arg.addArg("Mid", strMid);

        executeCommand(Arg, CB_GET_HO_INFO_BY_MID, false, true, Ctx, ResultHandler);
    }

    public void CreatePlcId(final int nSeqSite, final int nSeqWorker, final String strPlcId, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("CreatePlcId", NO_CMD_ARGS, null);
        Arg.addArg("SeqSite", nSeqSite);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("PlcId", strPlcId);

        executeCommand(Arg, CB_CREATE_PLC_ID, false, true, Ctx, ResultHandler);
    }

    public void ModifyPlc(final int nSeqPlc, final String strInfo, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("ModifyPlc", NO_CMD_ARGS, null);
        Arg.addArg("SeqPlc", nSeqPlc);
        Arg.addArg("Info", strInfo);

        executeCommand(Arg, CB_MODIFY_PLC, false, true, Ctx, ResultHandler);
    }

    public void GetPlcInfo(final int nSeqPlc, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetPlcInfo", NO_CMD_ARGS, null);
        Arg.addArg("SeqPlc", nSeqPlc);

        executeCommand(Arg, CB_GET_PLC_INFO, false, true, Ctx, ResultHandler);
    }

    public void InsertPhotoListPlc(final int nSeqWorker, final int nSeqPlc, final ArrayList<Bitmap> alBitmap, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("InsertPhotoListPlc", NO_CMD_ARGS, null);

        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("SeqPlc", nSeqPlc);
        Arg.m_alBitmap.addAll(alBitmap);

        Log.i("CaEngine", "InsertPhotoListPlc count_photo="+Arg.m_alBitmap.size());

        executeCommand(Arg, CB_INSERT_PHOTO_LIST_PLC, false, true, Ctx, ResultHandler);
    }
    public void GetPhotoListPlc(final int nSeqPlc, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetPhotoListPlc", NO_CMD_ARGS, null);
        Arg.addArg("SeqPlc", nSeqPlc);

        executeCommand(Arg, CB_GET_PHOTO_LIST_PLC, false, true, Ctx, ResultHandler);
    }
    public void DeleteImagePlc(final int nSeqImagePlc, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("DeleteImagePlc", NO_CMD_ARGS, null);
        Arg.addArg("SeqImagePlc", nSeqImagePlc);

        executeCommand(Arg, CB_DELETE_IMAGE_PLC, false, true, Ctx, ResultHandler);
    }
    public void DeletePlc(final int nSeqWorker, final int nSeqPlc, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("DeletePlc", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);
        Arg.addArg("SeqPlc", nSeqPlc);

        executeCommand(Arg, CB_DELETE_PLC, false, true, Ctx, ResultHandler);
    }

    public void GetPlcListBySite(final int nSeqSite, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetPlcListBySite", NO_CMD_ARGS, null);
        Arg.addArg("SeqSite", nSeqSite);

        executeCommand(Arg, CB_GET_PLC_LIST_BY_SITE, false, true, Ctx, ResultHandler);
    }
    public void GetPlcListByWorker(final int nSeqWorker, Context Ctx, IaResultHandler ResultHandler) {
        CaArg Arg = new CaArg("GetPlcListByWorker", NO_CMD_ARGS, null);
        Arg.addArg("SeqWorker", nSeqWorker);

        executeCommand(Arg, CB_GET_PLC_LIST_BY_WORKER, false, true, Ctx, ResultHandler);
    }

}
