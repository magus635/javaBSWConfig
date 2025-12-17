package com.tongxin.swtools.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ChoiceContainerConfig extends ParamConfigContainerConfig{
    ParamConfigContainerConfig valueRef;
    String value = "";
    public OptionalAttributeValue optionalAttrValue;
    Map<String, ParamConfigContainerConfig> choices = new LinkedHashMap<>();

    public ChoiceContainerConfig (ContainerDef def) {
        this.def = def;
        optionalAttrValue = new OptionalAttributeValue(def);
    }

    public ChoiceContainerConfig (String shortName, ContainerDef def) {
        /* not call super constructor, to prevent sub node construct automatically */
        this.shortName = shortName;
        this.def = def;
        optionalAttrValue = new OptionalAttributeValue(def);
    }

    public ParamConfigContainerConfig getValueRef() {
        return this.valueRef;
    }

    public String getValue() {
        return value;
    }


    @Override
    public void put(ParamConfigContainerConfig item) {
        /* remove old one to keep only one choice */
        for(ParamConfigContainerConfig config : getAll()) {
            remove(config);
        }

        super.put(item);
        this.valueRef = item;
        this.value = AutosarPathProcessor.getAutosarPath(item.getDef());
        /* remember current one */
        choices.put(value, item);
        optionalAttrValue.enable();
    }

}
