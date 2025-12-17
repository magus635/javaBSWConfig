package com.tongxin.swtools;

import java.util.ArrayList;
import java.util.List;

import com.tongxin.swtools.editor.EnumerationEditable;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ParameterValue;
import com.tongxin.swtools.model.parameter.ParameterAttribute;
import com.tongxin.swtools.model.base.AutosarBaseDef;

public class CommonConfigEditor implements DisplayTextParameterValue, EnumerationEditable{
    ParameterValue config;
    IContext iContext;

    public CommonConfigEditor(IContext iContext, ParameterValue config) {
        this.config = config;
        this.iContext = iContext;
    }

    public String getValue() {
        return config.getDisplayValue();  //TBD, is there any more good way?
    }

    @Override
    public List<String> validate(String value) {
        if(config.getDef() instanceof ParameterAttribute) {
            return ((ParameterAttribute)config.getDef()).validate(value);
        }
        return new ArrayList<>();
    }

    public void setValue(String formatValue) {
        config.setDisplayValue(formatValue);
        
    }

    public AutosarBaseDef getDef(){
        return config.getDef();
    }

    public List<String> getEnumerations() {
        throw new UnsupportedOperationException("Unimplemented method 'getEnumerations'");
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
