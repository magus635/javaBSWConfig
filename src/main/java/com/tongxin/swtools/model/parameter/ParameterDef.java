package com.tongxin.swtools.model.parameter;

import java.util.ArrayList;
import java.util.List;

import com.tongxin.swtools.model.ParameterValue;
import com.tongxin.swtools.model.attribute.DefaultValueAttr;
import com.tongxin.swtools.model.base.AutosarBaseDef;

public class ParameterDef extends AutosarBaseDef implements ParameterAttribute{
    DefaultValueAttr   defaultValue;
    int attributeValue = 0;
    String  defName = "";

    public ParameterDef() {
    }

    public ParameterDef(String defName) {
        this.defName = defName;
    }

    public String getDefName() {
        return defName;
    }

    public void setAttribute(DefaultValueAttr   defaultValue) {
        this.defaultValue = defaultValue;
    }

    public DefaultValueAttr getDefaultValueAttr() {
        return defaultValue;
    }

    @Override
    public boolean isNumerical() {
        return (attributeValue & 0x1) == 1;
    }

    @Override
    public boolean isTextual() {
        return (attributeValue & 0x1) == 0;
    }

    @Override
    public String getDisplayValue(String rawValue) {
        return rawValue;
    }

    @Override
    public void setRawValue(ParameterValue parameterValue, String displayValue) {
        parameterValue.setValue(displayValue);
    }

    @Override
    public List<String> validate(String value){
        return new ArrayList<>();   
    }

}
