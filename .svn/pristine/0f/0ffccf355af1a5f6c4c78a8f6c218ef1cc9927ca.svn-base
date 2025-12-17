package com.tongxin.swtools.model;

import com.tongxin.swtools.model.base.AutosarBaseDef;
import com.tongxin.swtools.model.parameter.ParameterDef;

public class OptionalAttributeValue implements OptionalValue{
    boolean optionaEnable = true;
    public OptionalAttributeValue(AutosarBaseDef def) {
        if(def.isOptional()) {
            optionaEnable = false;
        }
    }

    public boolean isExist() {
        return optionaEnable == true;
    }

    @Override
    public boolean isEnabled() {
        return optionaEnable == true;
    }

    @Override
    public void enable() {
        optionaEnable = true;
    }

    @Override
    public void disable() {
        optionaEnable = false;
    }
}
