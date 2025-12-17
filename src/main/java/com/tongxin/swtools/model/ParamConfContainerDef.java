package com.tongxin.swtools.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.tongxin.swtools.model.parameter.ParameterDef;

public class ParamConfContainerDef extends ContainerDef{

    Map<String, ParameterDef> nodes = new LinkedHashMap<>();
    

    public ParamConfContainerDef(String defName) {
        super(defName);
    }
    
    public ContainerDef getSubContainer(String shortName) {
        return (ContainerDef)this.identifierMap.get(shortName);
    }

    public List<ContainerDef> getSubContainers() {
        return this.subcontainers;
    }

    public List<ParameterDef> getParameters() {
        return parameters;
    }

    public List<ReferenceDef> getReferences() {
        return this.references;
    }

    public ReferenceDef getReference(String shortName) {
        return (ReferenceDef)this.identifierMap.get(shortName);
    }

    public ParameterDef getParam(String parameterName) {
        return nodes.get(parameterName);
    }

    public void putParam(ParameterDef parameter) {
        parameters.add(parameter);
        nodes.put(parameter.getName(), parameter);
        super.putAutosarBaseDef(parameter);   //containerDef is no no meaning for parameter, just a name is.
    }

    public void putSubContainer(ContainerDef def) {
        subcontainers.add(def);
        identifierMap.put(def.getName(), def);
        def.setParent(this);
    }

    public void putReference(ReferenceDef def) {
        references.add(def);
        identifierMap.put(def.getName(), def);
        def.setParent(this);
    }
}
