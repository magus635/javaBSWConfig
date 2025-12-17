package com.tongxin.swtools.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.tongxin.swtools.model.base.AutosarReferrable;

public class ARPackage implements AutosarReferrable{
    String shortName;
    private ARPackage parent;

    Map<String, AutosarReferrable> elementMap = new LinkedHashMap<>();
    Map<String, ARPackage> packageMap = new LinkedHashMap<>();
    List<ARPackage> packageList = new ArrayList<>();
    List<AutosarReferrable> elementList = new ArrayList<>();

    public void putChild(ARPackage arPackage) {
        packageMap.put(arPackage.getName(), arPackage);
        packageList.add(arPackage);
        arPackage.setParent(this);
    }

    public void putElement(AutosarReferrable element) {
        elementMap.put(element.getName(), element);
        elementList.add(element);
        element.setParent(this);
    }

    public List<ARPackage> getChildren() {
        return packageList;
    }

    public List<AutosarReferrable> getElements() {
        return elementList;
    }

    @Override
    public String getName() {
        return shortName;
    }
    @Override
    public void setName(String shortName) {
        this.shortName = shortName;
    }
    @Override
    public AutosarReferrable getChild(String shortName) {
        AutosarReferrable element = elementMap.get(shortName);
        if(element == null) {
            element = packageMap.get(shortName);
        }
        return element;
    }
    @Override
    public AutosarReferrable getParent() {
        return parent;
    }

    @Override
    public void setParent(AutosarReferrable parentId) {
        this.parent = (ARPackage)parentId;
    }

}
