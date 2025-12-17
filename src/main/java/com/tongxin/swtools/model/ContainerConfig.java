package com.tongxin.swtools.model;

import java.util.ArrayList;
import java.util.List;

public class ContainerConfig {
    List<ContainerConfig> configurations = new ArrayList<>();
    ContainerDef def;
    String shortName;
    public ContainerConfig(String shortName, ContainerDef def) {
        this.shortName = shortName;
        this.def = def;
    }

    public void put(ContainerConfig item) {
        configurations.add(item);
    }

    public String getName() {
        return this.shortName;
    }

    public List<ContainerConfig> getConfigurations() {
        return this.configurations;
    }

    public ContainerDef getDef() {
        return this.def;
    }

}
