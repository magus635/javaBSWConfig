package com.tongxin.swtools.model.base;

public class VendorAdminData {
    public DefaultFormat   defaultFormat;
    /* not known whether OCT, BIN are supported  */
    public enum DefaultFormat {
        HEX,
        DEC,  
    }

}
