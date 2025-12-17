package com.tongxin.swtools;

import com.tongxin.swtools.model.base.AutosarBaseDef;
import com.tongxin.swtools.model.parameter.NationalNumberDef;
import com.tongxin.swtools.model.parameter.ParameterDef;
import com.tongxin.swtools.model.attribute.DefaultValueAttr;
import com.tongxin.swtools.model.attribute.MultiplicityAttr;
import com.tongxin.swtools.model.attribute.RangeAttr;

public class AttrBuider {
	String shortName;
    String longName;
	String desc;
	String introduction;
	String introduction_attr;
	String traceRef;
	String lowerMultiplicity;
	String upperMultiplicity;
	String upperMultiplicityInfinite;
	String origin;
	String postBuildVariantValue;
	String postBuildVariantMulitiplicity;
	String multiplicityConfigClasses;
	String valueConfigClasses;
	String supportedConfigVariants;
	String postBuildVariantSupport;
	String refinedModuleDefRef;
	String symbolNameValue;
	String requiresIndex;
	String defaultValue;
	String min;
	String max;
	String scope;
	String tag;
	String uuid;
	String revisions;
	String parameterParent;
	String attributeFlag;
	String xdmParameter;

    public void convert(String itemName, String itemValue) {
        switch(itemName) {
            case "SHORT-NAME" -> shortName = itemValue;
            case "DESC" -> desc = itemValue;
            case "INTRODUCTION" -> introduction = itemValue;
            case "LONG-NAME" -> longName = itemValue;
            case "LOWER-MULTIPLICITY" -> lowerMultiplicity = itemValue;
            case "UPPER-MULTIPLICITY" -> upperMultiplicity = itemValue;
            case "UPPER-MULTIPLICITY-INFINITE" -> upperMultiplicityInfinite = itemValue;
            case "POST-BUILD-VARIANT-SUPPORT" -> postBuildVariantSupport = itemValue;
            case "SCOPE" -> scope = itemValue;
            case "ORIGIN" -> origin = itemValue;
            case "POST-BUILD-VARIANT-VALUE" -> postBuildVariantValue = itemValue;
            case "SYMBOLIC-NAME-VALUE" -> symbolNameValue = itemValue;
            case "DEFAULT-VALUE" -> defaultValue = itemValue;
            case "SUPPORTED-CONFIG-VARIANTS" -> supportedConfigVariants = itemValue;
            case "VALUE-CONFIG-CLASSES" -> valueConfigClasses = itemValue;
            case "MULTIPLICITY-CONFIG-CLASSES" -> multiplicityConfigClasses = itemValue;
            case "RELATED-TRACE-ITEM-REF" -> traceRef = itemValue;
            case "MAX" -> max = itemValue;
            case "MIN" -> min = itemValue;
            case "REFINED-MODULE-DEF-REF" -> refinedModuleDefRef = itemValue;
            case "POST-BUILD-VARIANT-MULTIPLICITY" -> postBuildVariantMulitiplicity = itemValue;
            case "REQUIRES-INDEX" -> requiresIndex = itemValue;
            default -> 
                System.out.println("transformAttribute error " + itemName +", " + itemValue);
        }
    }

    void bindDefinition(AutosarBaseDef def) {
        if(shortName != null) {
            def.setName(shortName);
        }

        if(desc != null) {
            def.setDesc(desc);
        }

        if(lowerMultiplicity != null ){
            if(upperMultiplicityInfinite != null){
                //System.out.println("test");
            }
            def.setAttribute(MultiplicityAttr.build(lowerMultiplicity, upperMultiplicity, upperMultiplicityInfinite));
        }
        
        if(def instanceof ParameterDef){
            ParameterDef parameterDef = (ParameterDef)def;
            if(defaultValue != null) {
                parameterDef.setAttribute(new DefaultValueAttr(defaultValue));
            }
        }
        
        if(def instanceof NationalNumberDef) {
            NationalNumberDef nationalNumberDef = (NationalNumberDef)def;
            if(min != null) {
                nationalNumberDef.setAttribute(new RangeAttr(min, max));
            }
        }
    }
}
