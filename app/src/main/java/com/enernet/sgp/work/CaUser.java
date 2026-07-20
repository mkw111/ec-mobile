package com.enernet.sgp.work;

import android.content.Context;
import android.content.SharedPreferences;

public class CaUser {

    private static final String MDL_APP_PREFERENCES		= "mdlAppPreferences";
    private static final String MDL_C2DM 				= "mdlC2dm";
    private static final String MDL_REGISTRATION_ID		= "mdlRegistrationId";
    private static final String MDL_LOGIN_ID			= "loginId";
    private static final String MDL_ROLE_INFO			= "roleInfo";

    private String loginid			= "";
    private String roleInfo			= "";

    private String c2dm 			= "";
    private String registration_id	= "";

    public CaUser() {

    }

    public void load() {
        Context context 		= CaApplication.getContext();
        SharedPreferences pref 	= context.getSharedPreferences(MDL_APP_PREFERENCES, Context.MODE_PRIVATE);

        //	loginid			= pref.getString(MDL_LOGIN_ID, "");
        //	roleInfo		= pref.getString(MDL_ROLE_INFO, "");
        //	c2dm 			= pref.getString(MDL_C2DM, "N");
        //	registration_id	= pref.getString(MDL_REGISTRATION_ID, "");
    }

    public void save() {
        Context context = CaApplication.getContext();
        SharedPreferences pref = context.getSharedPreferences(MDL_APP_PREFERENCES, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();

        //	editor.putString(MDL_LOGIN_ID, loginid);
        //	editor.putString(MDL_ROLE_INFO, roleInfo);
        //	editor.putString(MDL_C2DM, c2dm);
        //	editor.putString(MDL_REGISTRATION_ID, registration_id);
        editor.commit();
    }

}
