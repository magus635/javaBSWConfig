package com.tongxin.swtools.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.tongxin.swtools.model.base.AutosarIdentifiable;
import com.tongxin.swtools.model.base.AutosarIndexable;
import com.tongxin.swtools.model.base.AutosarReferrable;
import com.tongxin.swtools.model.parameter.ParameterDef;
import com.tongxin.swtools.model.attribute.MultiplicityAttr;

public class ParamConfigContainerConfig implements AutosarIdentifiable, AutosarIndexable{
    String shortName;
    String uuid;
    ContainerDef def;
    ConfigNodeGroup fatherGroup;    /* for configuration of same defition  */
    Map<String, ConfigNodeGroup> childrenGroups = new LinkedHashMap<>();

    AutosarReferrable parent; /* for directly configration tree , not valid when in group*/

    Map<String, ParamConfigContainerConfig> childrenSingles = new LinkedHashMap<>();
    List<ParamConfigContainerConfig> orderedSubContainers = new LinkedList<>();

    Map<String, ParameterValue> parametersSingles = new LinkedHashMap<>();
    Map<String, ParameterValueConfigGroup> parametersGroups = new LinkedHashMap<>();

    
    public ParamConfigContainerConfig() {
    }

    public ParamConfigContainerConfig(ContainerDef def) {
        setDef(def);
    }

    public ParamConfigContainerConfig(String shortName, ContainerDef def) {
        this.shortName = shortName;
        if(def != null) {
            setDef(def);
        }
        
    }

    public void setUUID(String uuid) {
        this.uuid = uuid;
    }

    public String getUUID() {
        return uuid;
    }

    public void setDef(ContainerDef def) {
        this.def = def;
        constructNodeContent();
    }

    public String getName() {
        if(shortName == null) {
            int index = getIndex();
            if(index > -1) {
                shortName = def.getName() + "_" + index;
            }else {
                shortName = def.getName();
            }
        }
        return this.shortName;
    }

    public boolean isEmpty() {
        if(parametersSingles.isEmpty() && parametersGroups.isEmpty() && childrenSingles.isEmpty() && childrenGroups.isEmpty()) {
            return true;
        }else {
            return false;
        }
    }

    public boolean isNodeExist(String shortName) {
        if(childrenGroups.get(shortName)!= null|| childrenSingles.get(shortName)!= null ){
            return true;
        }else {
            return false;
        }
    }

    public List<ParamConfigContainerConfig> getSubContainersWithOrigionalOrder() {
        return orderedSubContainers;
    }

    public List<ParamConfigContainerConfig> getSubContainers() {
        List<ParamConfigContainerConfig> defOrderedList = new ArrayList<>();

        /* choice config should be support */
        for(ContainerDef childDef : def.subcontainers) {
            if(childDef.isMultiple()) {
                List<ParamConfigContainerConfig> configGroups = childrenGroups.get(childDef.getName()).getConfigurations();
                defOrderedList.addAll(configGroups);
            }else {
                ParamConfigContainerConfig config = childrenSingles.get(childDef.getName());
                if(config != null) {
                    defOrderedList.add(config);
                }
            }
        }

        return defOrderedList;
    }

    public ConfigNodeGroup getChildrenGroup(String name) {
        return childrenGroups.get(name);
    }

    public List<ReferenceConfig> getReferences() {
        List<ReferenceConfig> defOrderedList = new ArrayList<>();
        for (Map.Entry<String, ConfigNodeGroup> entry : childrenGroups.entrySet()) {
            if (entry.getValue().def instanceof ReferenceDef) {
                for(ParamConfigContainerConfig config : entry.getValue().getConfigurations()) {
                    defOrderedList.add((ReferenceConfig) config);
                }
                
            }
            
        }

        for (Map.Entry<String, ParamConfigContainerConfig> entry : childrenSingles.entrySet()) {
            if (entry.getValue().getDef() instanceof ReferenceDef) {
                defOrderedList.add((ReferenceConfig)entry.getValue());
            }
        }
        return (List<ReferenceConfig>)defOrderedList;
    }

    public ReferenceConfig getReference(String  def) {
        List<ReferenceConfig> defOrderedList = new ArrayList<>();
        for (Map.Entry<String, ConfigNodeGroup> entry : childrenGroups.entrySet()) {
            ContainerDef referenceDef = entry.getValue().def;
            if ((referenceDef instanceof ReferenceDef) && referenceDef.getName().equals(def)) {
                for(ParamConfigContainerConfig config : entry.getValue().getConfigurations()) {
                    defOrderedList.add((ReferenceConfig) config);
                }
                
            }
            
        }

        for (Map.Entry<String, ParamConfigContainerConfig> entry : childrenSingles.entrySet()) {
            ContainerDef referenceDef = entry.getValue().def;
            if ((referenceDef instanceof ReferenceDef) && referenceDef.getName().equals(def)) {
                defOrderedList.add((ReferenceConfig)entry.getValue());
            }
        }
        if(defOrderedList.size() > 0) {
            return defOrderedList.get(0);
        }else {
            return null;
        }
        
    }

    private void constructNodeContent() {
        /* prepare necessary strucutres, include ConfigNodeGroup. */
        for(ContainerDef childDef : def.subcontainers) {
            if(childDef.isMultiple()){
                ConfigNodeGroup groups = new ConfigNodeGroup(childDef);
                put(groups);   /* doesn't create multipe instance */
            }
        }

        for(ReferenceDef x : def.references) {
            ReferenceDef childDef = (ReferenceDef)x;
            if(childDef.isMultiple()){
                ConfigNodeGroup groups = new ConfigNodeGroup(childDef);
                put(groups);   /* doesn't create multipe instance */
            }
        }

        for(ParameterDef x : def.parameters) {
            ParameterDef childDef = (ParameterDef)x;
            if(childDef.isMultiple()){
                ParameterValueConfigGroup groups = new ParameterValueConfigGroup(childDef);
                put(groups);   /* doesn't create multipe instance */
            }
        }
    }


    public void putParam(ParameterValue value) {
        if(value.getDef().isMultiple()){
            parametersGroups.get(value.def.getName()).put(value);
        }else {
            parametersSingles.put(value.def.getName(), value);
        }
        
    }

    public ParameterValue getParam(String name) {
        return parametersSingles.get(name);
    }

    public ParameterValueConfigGroup getParamGroup(String name) {
        return parametersGroups.get(name);
    }

    public Map<String, ParameterValue> getSingleParameters() {
        return parametersSingles;
    }

    public Map<String, ParameterValueConfigGroup> getGroupParameters() {
        return parametersGroups;
    }

    public List<ParameterValue> getParameters() {
        List<ParameterValue> list = new ArrayList<>();
        for (ParameterDef parameterDef : ((ParamConfContainerDef)def).getParameters()) {
            if(parameterDef.isMultiple()) {
                ParameterValueConfigGroup parameterValueGroup = getParamGroup(parameterDef.getName());
                if(parameterValueGroup != null ) {
                    list.addAll(parameterValueGroup.getConfigurations());
                }
            }else {
                ParameterValue parameterValue = getParam(parameterDef.getName());
                if(parameterValue != null && parameterValue.isExist()) {
                    list.add(parameterValue);
                }
            }
        }

        return list;
    }

    public void put(ParamConfigContainerConfig item) {
        ContainerDef childDef = item.getDef();
        if(childDef.isMultiple()){
            ConfigNodeGroup groups = childrenGroups.get(childDef.getName());
            if( groups == null) {
                groups = new ConfigNodeGroup(childDef);
            }
            groups.put(item);
            put(groups);
        } else {
            childrenSingles.put(item.getDef().getName(), item);
            item.parent = this;
        }

        orderedSubContainers.add(item);
        
    }

    /* should be handle by internal? to simplity node construction */
    public void put(ConfigNodeGroup group) {
        childrenGroups.put(group.def.getName(), group);
        group.parent = this;
    }
    
    public void put(ParameterValueConfigGroup group) {
        parametersGroups.put(group.def.getName(), group);
        group.parent = this;
    }

    public void put(ReferenceConfig item) {
        ContainerDef childDef = item.getDef();
        if(childDef.isMultiple()){
            ConfigNodeGroup groups = childrenGroups.get(childDef.getName());
            if( groups == null) {
                groups = new ConfigNodeGroup(childDef);
            }
            groups.put(item);
            put(groups);
        } else {
            childrenSingles.put(item.getDef().getName(), item);
            item.parent = this;
        }
    }

    /* only for those with multiplicity > 1 */
    public void remove(ParamConfigContainerConfig item) {
        boolean deleteFlag = false;
        ConfigNodeGroup nodeGroup = childrenGroups.get(item.getDef().getName());
        if(nodeGroup != null && nodeGroup.getConfigurations().contains(item)) {
            nodeGroup.getConfigurations().remove(item);
            deleteFlag = true;
        }

        if(deleteFlag == false) {
            ParamConfigContainerConfig config = childrenSingles.get(item.getDef().getName());
            if(config != null) {
                childrenSingles.remove(item.getDef().getName());
                deleteFlag = true;
            }
        }

        orderedSubContainers.remove(item);
    }

    /* only for those with multiplicity > 1 */
    public void remove(ParameterValue item) {
        boolean deleteFlag = false;
        ParameterValueConfigGroup nodeGroup = parametersGroups.get(item.getDef().getName());
        if(nodeGroup != null && nodeGroup.getConfigurations().contains(item)) {
            nodeGroup.getConfigurations().remove(item);
            deleteFlag = true;
        }

        if(deleteFlag == false) {
            throw new UnsupportedOperationException("Unimplemented method 'remove' on the value");
        }

    }

    public void setName(String shortName) {
        this.shortName = shortName;
    }

    public ContainerDef getDef() {
        return this.def;
    }

    /* for configuration tree */
    public AutosarReferrable getParent() {
        if(parent == null && fatherGroup != null ) {
            return fatherGroup.getParent();
        }
        return this.parent;
    }

    /* group for same definition */
    public ConfigNodeGroup getGroup() {
        return this.fatherGroup;
    }

    public List<ParamConfigContainerConfig> get(String  def) {
        
        List<ParamConfigContainerConfig> list = getSubContainers().stream()
            .filter(config -> 
            config.getDef().getName().equals(def))
            .collect(Collectors.toList());
        list.stream().forEach(config -> System.out.println("get: " + config.getName()));
        return list;
    }

    public List<ParamConfigContainerConfig> get(ContainerDef  def) {
        
        List<ParamConfigContainerConfig> list = getSubContainers().stream()
            .filter(config -> 
            config.getDef() == def)
            .collect(Collectors.toList());
        list.stream().forEach(config -> System.out.println("get: " + config.getName()));
        return list;
    }

    public List<ParamConfigContainerConfig> getAll() {
        List<ParamConfigContainerConfig> list = getSubContainers().stream()
            .collect(Collectors.toList());
        list.stream().forEach(config -> System.out.println("get: " + config.getName()));
        return list;
    }

    public ParamConfigContainerConfig getValueRef() {
        System.out.println("Error in ParamConfigContainerConfig.getValueRef()!");
        return null;
    }
    
    //public ParamConfigContainerConfig getValue() {
    //    System.out.println("Error in ParamConfigContainerConfig.getValue()!");
    //    return null;
    //}

    public ParamConfigContainerConfig getSingle(String parameterName) {
        List<ParamConfigContainerConfig> configs = get(parameterName);
        if(configs.isEmpty()){
            return null;
        }else {
            return configs.get(0);
        }
        
    }

    public boolean checkParameterValue(String parameterName, String parameterValue) {
        return getParam(parameterName).getValue().equals(parameterValue);
    }

    @Override
    public AutosarIdentifiable getChild(String shortName) {
        ParamConfigContainerConfig childConfig = null;
        Optional<ParamConfigContainerConfig> found = getAll().stream().filter(x -> x.getName().equals(shortName)).findFirst();
        if(found.isPresent()){
            childConfig = found.get();
        }
        return childConfig;
    }

    @Override
    public void setParent(AutosarReferrable parentId) {
        this.parent = parentId;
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

    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        if (!(def instanceof ParamConfContainerDef)) {
            return errors;
        }
        ParamConfContainerDef confDef = (ParamConfContainerDef) def;

        // 1. Check Parameters
        for (ParameterDef paramDef : confDef.getParameters()) {
            MultiplicityAttr mult = paramDef.getMultiplicityAttr();
            if (mult == null) continue;

            int count = 0;
            if (paramDef.isMultiple()) {
                ParameterValueConfigGroup group = getParamGroup(paramDef.getName());
                count = (group != null) ? group.getConfigurations().size() : 0;
            } else {
                if(getParam(paramDef.getName()) != null && getParam(paramDef.getName()).isExist()) {
                    count = 1;
                }
            }
            
            if (count < mult.getLower() || (mult.getUpper() != MultiplicityAttr.infinite_value && count > mult.getUpper())) {
                errors.add("Parameter " + paramDef.getName() + " count " + count + " out of bounds [" + mult.getLower() + ".." + (mult.getUpper() == MultiplicityAttr.infinite_value ? "*" : mult.getUpper()) + "]");
            }
        }

        // 2. Check SubContainers
        for (ContainerDef subDef : confDef.getSubContainers()) {
            MultiplicityAttr mult = subDef.getMultiplicityAttr();
            if (mult == null) continue;

            int count = 0;
            if (subDef.isMultiple()) {
                ConfigNodeGroup group = childrenGroups.get(subDef.getName());
                count = (group != null) ? group.getConfigurations().size() : 0;
            } else {
                 if(childrenSingles.containsKey(subDef.getName())) {
                     count = 1;
                 }
            }

            if (count < mult.getLower() || (mult.getUpper() != MultiplicityAttr.infinite_value && count > mult.getUpper())) {
                errors.add("Container " + subDef.getName() + " count " + count + " out of bounds [" + mult.getLower() + ".." + (mult.getUpper() == MultiplicityAttr.infinite_value ? "*" : mult.getUpper()) + "]");
            }
        }

        return errors;
    }
}
