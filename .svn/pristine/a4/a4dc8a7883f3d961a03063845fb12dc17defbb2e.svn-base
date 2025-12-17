package com.tongxin.swtools.model;

import java.util.ArrayList;
import java.util.List;

import com.tongxin.swtools.model.base.AutosarIndexable;
import com.tongxin.swtools.model.parameter.ParameterDef;

public class ParameterValueConfigGroup {
    ParameterDef def;
    ParamConfigContainerConfig parent;
    List<ParameterValue> group = new ArrayList<ParameterValue>();

    public ParameterValueConfigGroup (ParameterDef def) {
        this.def = def;
    }

    public void put(ParameterValue item) {
        group.add(item);
        item.fatherGroup = this;
    }

    public void moveUp(ParameterValue item) {
        int index = group.indexOf(item);
        if(index >= 1 && index < group.size()) {
            group.remove(index);
            group.add(index-1, item);
        }
    }

    public void moveDown(ParameterValue item) {
        int index = group.indexOf(item);
        if(index >= 0 && index < (group.size()-1)) {
            group.remove(index);
            group.add(index+1, item);
        }
    }

    public ParamConfigContainerConfig getParent() {
        return this.parent;
    }
    
    public List<ParameterValue> getConfigurations() {
        return this.group;
    }

}
