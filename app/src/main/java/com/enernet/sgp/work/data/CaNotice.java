package com.enernet.sgp.work.data;

import java.text.SimpleDateFormat;
import java.util.Date;

public class CaNotice {
    public int m_nSeqNotice=0;
    public String m_strTitle="";
    public String m_strContent="";

    public Date m_dtCreated=null;
    public Date m_dtRead=null;

    public int m_nSeqAdmin=0;
    public String m_strAdminName="";
    public String m_strAdminId="";

    public boolean m_bRead=true;

    public String getTimeCreated() {
        SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if(m_dtCreated == null) return null;
        else{
            return df.format(m_dtCreated);
        }

    }
}
