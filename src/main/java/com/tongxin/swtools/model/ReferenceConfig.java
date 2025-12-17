package com.tongxin.swtools.model;

public class ReferenceConfig extends ParamConfigContainerConfig{
    ParamConfigContainerConfig valueRef;
    String value;
    public OptionalAttributeValue optionalAttrValue;

    public ReferenceConfig (ContainerDef def) {
        super("", def);
        optionalAttrValue = new OptionalAttributeValue(def);
    }

    public ReferenceConfig (ParamConfigContainerConfig value, ContainerDef def) {
        super("", def);
        this.valueRef = value;
        optionalAttrValue = new OptionalAttributeValue(def);
    }

    public ParamConfigContainerConfig getValueRef() {
        return this.valueRef;
    }

    public void setValue(String value) {
        this.value = value;
        optionalAttrValue.enable();
    }

    public String getValue() {
        return this.value;
    }

    public void setValueRef(ParamConfigContainerConfig valueRef) {
        optionalAttrValue.enable();
        this.valueRef = valueRef;
        this.value = AutosarPathProcessor.getAutosarPath(valueRef);

    }

}
