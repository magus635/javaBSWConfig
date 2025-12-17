package com.tongxin.swtools;

import java.util.ArrayList;
import java.util.List;

import com.tongxin.swtools.editor.EnumerationEditable;
import com.tongxin.swtools.model.AutosarPathProcessor;
import com.tongxin.swtools.model.ChoiceContainerConfig;
import com.tongxin.swtools.model.ChoiceContainerDef;
import com.tongxin.swtools.model.ContainerDef;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ModuleBuilderHelper;
import com.tongxin.swtools.model.ParamConfContainerDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;

import com.tongxin.swtools.model.ReferenceConfig;
import com.tongxin.swtools.model.ReferenceDef;
import com.tongxin.swtools.model.base.AutosarBaseDef;

public class ChoiceContainerConfigEditor implements DisplayTextParameterValue, EnumerationEditable{
    ChoiceContainerConfig config;
    IContext iContext;

    public ChoiceContainerConfigEditor(IContext iContext, ChoiceContainerConfig config) {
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
        //config.setValue(value);
        if(value != null) {
            ContainerDef def = AutosarPathProcessor.findAutosarDef(iContext, value);
            if(def != null) {
                if(config.get(def).size() == 0) {
                    //ParamConfigContainerConfig choiceConfig = new ParamConfigContainerConfig(def.getName(), def);
                    ModuleBuilderHelper.createParamConfigContainerConfig(config, (ParamConfContainerDef)def);
                    
                }
                
            }
        }
        
    }

    public AutosarBaseDef getDef(){
        return config.getDef();
    }

    public List<String> getEnumerations() {
        List<String> literals = new ArrayList<>();
        ChoiceContainerDef choiceContainerDef = (ChoiceContainerDef)config.getDef();
        for(ContainerDef def : choiceContainerDef.getChoices()) {
            String autosarPath = AutosarPathProcessor.getAutosarPath(def);
            literals.add(autosarPath);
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
