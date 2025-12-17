package com.tongxin.swtools.model.parameter;

import java.util.ArrayList;
import java.util.List;

public class EnumerationParamDef extends ParameterDef{
    List<String> literals = new ArrayList<>();

    public EnumerationParamDef(String defName) {
        super(defName);
    }
    
    public void putEnumeration(String enumItem){
        literals.add(enumItem);
    }

    public List<String> getEnumerations() {
        return literals;
    }

    @Override
    public List<String> validate(String value) {
        List<String> errors = new ArrayList<>();
        if(!literals.contains(value)) {
            errors.add("Value " + value + " is not in the enumeration list " + literals);
        }
        return errors;
    }

}
