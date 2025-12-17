package com.tongxin.swtools;

import java.util.List;

import com.tongxin.swtools.editor.EnumerationEditable;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ParameterValue;
import com.tongxin.swtools.model.base.AutosarBaseDef;
import com.tongxin.swtools.model.parameter.EnumerationParamDef;

public class EnumerationParamConfigEditor implements DisplayTextParameterValue, EnumerationEditable{
    ParameterValue config;
    IContext iContext;

    public EnumerationParamConfigEditor(IContext iContext, ParameterValue config) {
        this.config = config;
        this.iContext = iContext;
    }

    public String getValue() {
        return config.getValue();
    }

    public void setValue(String value) {
        config.setValue(value);
    }

    public AutosarBaseDef getDef(){
        return config.getDef();
    }

    public List<String> getEnumerations() {
        EnumerationParamDef enumParamDef = (EnumerationParamDef)config.getDef();
        return enumParamDef.getEnumerations();
    }

    @Override
    public boolean isOptional() {
        return config.getDef().isOptional();
    }

    @Override
    public boolean isEnabled() {
        boolean flag = true;
        if (config.getDef().isOptional())
        {
            flag = config.optionalAttrValue.isEnabled();
        }
        return flag;
    }

    @Override
    public void enable() {
        config.optionalAttrValue.enable();
    }

    @Override
    public void disable() {
        config.optionalAttrValue.disable();
    }

    @Override
    public boolean verify(String textValue) {
        // TODO Auto-generated method stub
        if(textValue.length() < 1)
            return false;
        return true;
    }

}
