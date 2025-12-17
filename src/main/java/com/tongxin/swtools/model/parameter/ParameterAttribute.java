package com.tongxin.swtools.model.parameter;

import java.util.List;

import com.tongxin.swtools.model.ParameterValue;

public interface ParameterAttribute {
    public boolean isNumerical();
    public boolean isTextual();
    public String  getDisplayValue(String rawValue);
    public void  setRawValue(ParameterValue parameterValue, String displayValue);
    
    public List<String> validate(String value);
}
