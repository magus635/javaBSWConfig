package com.tongxin.swtools.model.parameter;

import java.util.ArrayList;
import java.util.List;

import com.tongxin.swtools.model.attribute.BooleanAttr;


public class BooleanParamDef extends ParameterDef{
    public BooleanParamDef(String defName) {
        super(defName);
        super.attributeValue = 1;
    }
    @Override
    public String getDisplayValue(String rawValue) {
        return rawValue;
    }

    @Override
    public List<String> validate(String value) {
        List<String> errors = new ArrayList<>();
        if(!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false") &&
           !value.equals("1") && !value.equals("0") &&
           !value.equalsIgnoreCase("yes") && !value.equalsIgnoreCase("no")) {
            errors.add("Invalid boolean value: " + value);
        }
        return errors;
    }
}
