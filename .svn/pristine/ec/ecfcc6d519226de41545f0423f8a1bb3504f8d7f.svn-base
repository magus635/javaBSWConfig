package com.tongxin.swtools.model;

import java.util.List;


public class ChoiceContainerDef extends ContainerDef{

    public ChoiceContainerDef(String defName) {
        super(defName);
    }
    
    public ContainerDef getChoice(String shortName) {
        return (ContainerDef)this.identifierMap.get(shortName);
    }

    public List<ContainerDef> getChoices() {
        return this.subcontainers;
    }

    public void putChoice(ContainerDef def) {
        subcontainers.add(def);
        identifierMap.put(def.getName(), def);
        def.setParent(this);
    }

}
