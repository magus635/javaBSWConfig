package com.tongxin.swtools.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.tongxin.swtools.model.base.AutosarBaseDef;
import com.tongxin.swtools.model.base.AutosarIdentifiable;
import com.tongxin.swtools.model.base.AutosarReferrable;
import com.tongxin.swtools.model.parameter.ParameterDef;

public class ContainerDef extends AutosarBaseDef {
    //ContainerDef parent;
    String  defName = "";

    List<ReferenceDef> references = new ArrayList<>();
    List<ContainerDef> subcontainers = new ArrayList<>();
    List<ParameterDef> parameters = new ArrayList<>();

    /* also support for loopup accroding name */
    Map<String, AutosarIdentifiable> identifierMap = new LinkedHashMap<>();

    public ContainerDef(String defName) {
        this.defName = defName;
    }

    public ContainerDef() {
        this.defName = "xxxxxxx";
    }

    public String getDefName() {
        return defName;
    }

    public void putAutosarBaseDef(AutosarBaseDef def) {
        identifierMap.put(def.getName(), def);
        def.setParent(this);
    }

    public AutosarReferrable getParent() {
        return super.getParent();
    }

    @Override
    public AutosarIdentifiable getChild(String shortName) {
        return identifierMap.get(shortName);
    }
}
