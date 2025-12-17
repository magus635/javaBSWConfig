package com.tongxin.swtools.model.parameter;

import java.util.ArrayList;
import java.util.List;

import com.tongxin.swtools.model.ParameterValue;
import com.tongxin.swtools.model.base.VendorAdminData;
import com.tongxin.swtools.model.base.VendorAdminData.DefaultFormat;

public class IntegerParamDef extends NationalNumberDef{
    public IntegerParamDef(String defName) {
        super(defName);
    }

    @Override
    public String getDisplayValue(String rawValue) {
        String formatValue = rawValue;
        VendorAdminData adminData = getAdminData();
        if(adminData != null && adminData.defaultFormat != null) {
            if(adminData.defaultFormat == DefaultFormat.HEX) {
                formatValue = String.format("0x%x", Long.parseUnsignedLong(formatValue));
            }
        }
        return formatValue;
    }

    @Override
    public void setRawValue(ParameterValue parameterValue, String displayValue) {
        String rawValue = displayValue;
        VendorAdminData adminData = getAdminData();
        if(adminData != null && adminData.defaultFormat != null) {
            if(adminData.defaultFormat == DefaultFormat.HEX) {
                if(displayValue.startsWith("0x") || displayValue.startsWith("0x")){
                    rawValue = String.format("%d", Long.parseUnsignedLong(displayValue.substring(2), 16));
                }
            }
        }else {
            rawValue = String.format("%d", Long.parseUnsignedLong(displayValue));
        }
        parameterValue.setValue(rawValue);
    }

    @Override
    public List<String> validate(String value) {
        List<String> errors = new ArrayList<>();
        // 1. Parse check
        // TBD: handle radix
        try {
            Long val = Long.decode(value); 
            // 2. Range check
            String min = getMin();
            String max = getMax();
            if(min != null && !min.isEmpty()) {
                Long minVal = Long.decode(min);
                 if (val < minVal) {
                    errors.add("Value " + value + " is small than min " + min);
                 }
            }

            if(max != null && !max.isEmpty()) {
                Long maxVal = Long.decode(max);
                 if (val > maxVal) {
                    errors.add("Value " + value + " is greater than max " + max);
                 }
            }

           
        } catch (NumberFormatException e) {
            errors.add("Invalid integer format " + value);
        }
        return errors;
    }
}
