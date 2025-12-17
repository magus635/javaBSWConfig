package com.tongxin.swtools;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ParamConfContainerDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;
import com.tongxin.swtools.model.ParameterValue;
import com.tongxin.swtools.model.ReferenceConfig;
import com.tongxin.swtools.model.ReferenceDef;
import com.tongxin.swtools.model.parameter.ParameterDef;

public class DisplayHelper {

    public static Map<String, DisplayParameterValue> getDisplayParameter(IContext iContext, ParamConfigContainerConfig config, ParamConfContainerDef parameterContainerDef){
        Map<String, DisplayParameterValue> parameters = new LinkedHashMap<>();
        for (ParameterDef parameterDef : parameterContainerDef.getParameters()) {
            if(parameterDef.isMultiple()) {
                continue;
            }
            
            ParameterValue value = config.getParam(parameterDef.getName());
            if(value == null) {
                value = new ParameterValue(parameterDef);
                config.putParam(value);
            }
            DisplayParameterValue newValue = new CommonConfigEditor(iContext, value);
            parameters.put(parameterDef.getName(), newValue);

        }
        
        List<ReferenceDef> referenceDefList = parameterContainerDef.getReferences().stream().filter(def -> !def.isMultiple()).collect(Collectors.toList());
        for (ReferenceDef referenceDef : referenceDefList) {
            ReferenceConfig referenceConfig = config.getReference(referenceDef.getName());
            if(referenceConfig == null) {
                referenceConfig = new ReferenceConfig(null, referenceDef);
                config.put(referenceConfig);
            }

            DisplayParameterValue newValue = new ReferenceConfigEditor(iContext, referenceConfig);
            parameters.put(referenceDef.getName(),newValue );
        }

        return parameters;
    }
}
