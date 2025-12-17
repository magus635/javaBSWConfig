package com.tongxin.swtools;

import java.util.ArrayList;
import java.util.List;

import com.tongxin.swtools.editor.EnumerationEditable;
import com.tongxin.swtools.model.AutosarPathProcessor;
import com.tongxin.swtools.model.EcucChoiceReferenceDef;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ParamConfigContainerConfig;

import com.tongxin.swtools.model.ReferenceConfig;
import com.tongxin.swtools.model.ReferenceDef;
import com.tongxin.swtools.model.base.AutosarBaseDef;

public class ReferenceConfigEditor implements DisplayTextParameterValue, EnumerationEditable{
    ReferenceConfig config;
    IContext iContext;

    public ReferenceConfigEditor(IContext iContext, ReferenceConfig config) {
        this.config = config;
        this.iContext = iContext;
    }

    public String getValue() {
        String value = config.getValue();
        if(value == null) {
            value = "";
        }
        return value;
    }

    public void setValue(String value) {
        config.setValue(value);
        ParamConfigContainerConfig destConfig = (ParamConfigContainerConfig)AutosarPathProcessor.findAutosarIdentifiable(iContext, value);
        config.setValueRef(destConfig);
    }

    public AutosarBaseDef getDef(){
        return config.getDef();
    }

    public List<String> getEnumerations() {
        List<String> literals = new ArrayList<>();
        
        switch(config.getDef()){
            case EcucChoiceReferenceDef referenceDef -> {
                for(String autosarPath : referenceDef.getDestinationRefList()) {
                    List<String> list2 = AutosarPathProcessor.getAll(iContext, autosarPath, config);
                    literals.addAll(list2);
                }
            }
            case ReferenceDef referenceDef -> {
                literals = AutosarPathProcessor.getAll(iContext, referenceDef.getDestinationRef(), config);
            }
            default -> {}
        }
        
        return literals;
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
