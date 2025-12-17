package com.tongxin.swtools.model;

import com.tongxin.swtools.model.attribute.MultiplicityAttr;
import com.tongxin.swtools.model.attribute.RangeAttr;
import com.tongxin.swtools.model.base.AutosarIdentifiable;
import com.tongxin.swtools.model.base.AutosarIndexable;
import com.tongxin.swtools.model.parameter.BooleanParamDef;
import com.tongxin.swtools.model.parameter.FloatParamDef;
import com.tongxin.swtools.model.parameter.NationalNumberDef;
import com.tongxin.swtools.model.parameter.ParameterDef;

public class ParameterValue implements AutosarIndexable{
    final String invalidString = "";
    ParameterDef def;
    String value;
    ParameterValueConfigGroup fatherGroup;
    public OptionalAttributeValue optionalAttrValue;
    public ParameterValue(ParameterDef def) {
        this.def = def;
        if (def.getDefaultValueAttr() != null) {
            value = def.getDefaultValueAttr().getDefaultValue();
        }else if(def instanceof NationalNumberDef) {
            RangeAttr rangeAttr = ((NationalNumberDef)def).getRangeAttr();
            if (rangeAttr != null) {
                value = rangeAttr.getMin();
            }else {
                value = "0";
            }
        }else {
            value = invalidString; //TBD
        }
        optionalAttrValue = new OptionalAttributeValue(def);
    }

    public ParameterValue(String value, ParameterDef def) {
        this.def = def;
        this.value = value;
        optionalAttrValue = new OptionalAttributeValue(def);
        if(value != null) {
            optionalAttrValue.enable();
        }
        
    }
    public boolean isExist() {
        return value == null || optionalAttrValue.isEnabled();
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
    
    public String getDisplayValue() {
        return def.getDisplayValue(value);
    }

    public void setDisplayValue(String value) {
        def.setRawValue(this, value);
        optionalAttrValue.enable();
    }

    public String fallback(String elseValue) {
        if (value == null || value.equals("")) {
            return elseValue;
        }
        return value;

    }

    public ParameterDef getDef() {
        return def;
    }

    @Override
    public int getIndex() {
        int index=0;
        if(fatherGroup != null && fatherGroup.def.equals(def) && fatherGroup.getConfigurations().contains(this))
        {
            index =  fatherGroup.getConfigurations().indexOf(this);
        }else if(def.isOptional()){
            /* for case of optional Container, such as  CryptoSHEKeys */
            index = 0;
        }else {
            //System.out.println("getIndex" + "Error for" + shortName);
        }
        
        return index;
        
    }

    @Override
    public void moveUp() {
        fatherGroup.moveUp(this);
    }

    @Override
    public void moveDown() {
        fatherGroup.moveDown(this);
    }

}
