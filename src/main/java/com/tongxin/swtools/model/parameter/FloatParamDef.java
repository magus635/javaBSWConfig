package com.tongxin.swtools.model.parameter;
import java.util.ArrayList;
import java.util.List;


public class FloatParamDef extends NationalNumberDef{

    public FloatParamDef(String defName) {
        super(defName);
    }

    @Override
    public String getDisplayValue(String rawValue) {
        String formatValue = rawValue;
        if (formatValue.equals("0")){
            formatValue = "0.0";
        }
        return formatValue;
    }

    @Override
    public List<String> validate(String value) {
        List<String> errors = new ArrayList<>();
        // 1. Parse check
        // TBD: handle radix
        try {
            Double val = Double.valueOf(value); 
            // 2. Range check
            String min = getMin();
            String max = getMax();
            if(min != null && !min.isEmpty()) {
                Double minVal = Double.valueOf(min);
                 if (val < minVal) {
                    errors.add("Value " + value + " is small than min " + min);
                 }
            }

            if(max != null && !max.isEmpty()) {
                Double maxVal = Double.valueOf(max);
                 if (val > maxVal) {
                    errors.add("Value " + value + " is greater than max " + max);
                 }
            }
        
        } catch (NumberFormatException e) {
            errors.add("Invalid float format " + value);
        }
        return errors;
    }
}
