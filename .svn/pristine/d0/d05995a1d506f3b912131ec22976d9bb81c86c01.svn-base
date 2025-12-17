package com.tongxin.swtools.model;

import java.util.ArrayList;
import java.util.List;

import com.tongxin.swtools.model.base.AutosarIndexable;

public class ConfigNodeGroup {
    ContainerDef def;
    ParamConfigContainerConfig parent;
    List<ParamConfigContainerConfig> group = new ArrayList<ParamConfigContainerConfig>();

    public ConfigNodeGroup (ContainerDef def) {
        this.def = def;
    }

    public void put(ParamConfigContainerConfig item) {
        group.add(item);
        item.fatherGroup = this;
    }

    public void moveUp(ParamConfigContainerConfig item) {
        int index = group.indexOf(item);
        if(index >= 1 && index < group.size()) {
            group.remove(index);
            group.add(index-1, item);
        }
    }

    public void moveDown(ParamConfigContainerConfig item) {
        int index = group.indexOf(item);
        if(index >= 0 && index < (group.size()-1)) {
            group.remove(index);
            group.add(index+1, item);
        }
    }

    public ParamConfigContainerConfig getParent() {
        return this.parent;
    }

    public List<ParamConfigContainerConfig> getConfigurations() {
        return this.group;
    }

}
