package com.tongxin.swtools.model;

import com.tongxin.swtools.model.parameter.ParameterDef;

public class ModuleBuilderHelper {

    private static void insertChildConfig(ParamConfigContainerConfig fatherConfig, ParamConfigContainerConfig childConfig) {
        ContainerDef childDef = childConfig.getDef();
        if(childDef.isMultiple()) {
            ConfigNodeGroup group = fatherConfig.childrenGroups.get(childDef.getName());
            if(group == null){
                System.out.println("insertNode Error, father def " + fatherConfig.getDef().getName() + ", def" +childDef.getName());
            }
            group.put(childConfig);
        }else {
            fatherConfig.put(childConfig);
        }
    }

    private static ParamConfigContainerConfig createNode(ParamConfContainerDef def) {
        ParamConfigContainerConfig config = new ParamConfigContainerConfig(def);
        constructNodeContent(config, def);
        return config;
    }

    private static ParamConfigContainerConfig constructNodeContent(ParamConfigContainerConfig config, ParamConfContainerDef def) {
        /* prepare parameters */
        for(ParameterDef parameterDef : def.parameters) {
            ParameterValue parameterValue;
            parameterValue = new ParameterValue(parameterDef);
            config.putParam(parameterValue);
        }

        /* prepare necessary strucutres. */
        for(ContainerDef x : def.subcontainers) {
            ParamConfContainerDef childDef = (ParamConfContainerDef)x;
            if(!childDef.isOptional()){
                ParamConfigContainerConfig subConfig = createNode(childDef);
                config.put(subConfig);
            }
        }

        for(ReferenceDef x : def.references) {
            ReferenceDef childDef = (ReferenceDef)x;
            if(!childDef.isOptional()){
                ReferenceConfig subConfig = new ReferenceConfig(null, x); //TBD
                config.put(subConfig);
            }
        }

        return config;
    }

    public static ParamConfigContainerConfig createParamConfigContainerConfig(ParamConfigContainerConfig fatherConfig, ParamConfContainerDef def) {
        ParamConfigContainerConfig config = createNode(def);
        insertChildConfig(fatherConfig, config);
        return config;
    }

    public static ChoiceContainerConfig createChoiceContainerConfig(ParamConfigContainerConfig fatherConfig, ChoiceContainerDef def) {
        ChoiceContainerConfig config = new ChoiceContainerConfig(def);
        insertChildConfig(fatherConfig, config);
        return config;
    }

    public static ParamConfigContainerConfig createModuleDefConfig(IContext iContext, String moduleName) {
        ModuleDef moduleDef = iContext.getModuleDef(moduleName);

        ParamConfigContainerConfig config = new ParamConfigContainerConfig(moduleName, moduleDef);
        constructNodeContent(config, moduleDef);

        ARPackage configPackage = new ARPackage();
        configPackage.setName(moduleName);
        configPackage.putElement(config);

        iContext.insertModule(moduleName, config);
        iContext.insertARPackage(moduleName, configPackage);
        return config;
    }

    public static void removeModuleConfig(IContext iContext, ParamConfigContainerConfig config) {
        iContext.removeModule(config);
    }

    public static void moveUpModuleConfig(ParamConfigContainerConfig fatherConfig, ParamConfigContainerConfig config) {
        config.fatherGroup.moveUp(config);
    }

    public static void moveDownModuleConfig(ParamConfigContainerConfig fatherConfig, ParamConfigContainerConfig config) {
        config.fatherGroup.moveDown(config);
    }

    public static ReferenceConfig createReferenceConfig(ParamConfigContainerConfig fatherConfig, ReferenceDef def) {
        //select default one according to def.
        ReferenceConfig config = new ReferenceConfig(null, def);
		insertChildConfig(fatherConfig, config);
        return config;
    }
    public static ParameterValue createParameterValue(ParamConfigContainerConfig fatherConfig, ParameterDef def) {
        //select default one according to def.
        ParameterValue value = new ParameterValue(def);
        fatherConfig.putParam(value);
        return value;
    }
    
    public static ParamConfigContainerConfig getModuleConfig(ParamConfigContainerConfig config) {
        while( config.getParent() != null && !(config.getDef() instanceof ModuleDef)) {
            config = (ParamConfigContainerConfig)config.getParent();
        }
 
        return config;
    }

    public static ParamConfigContainerConfig getParentConfigWithinModule(ParamConfigContainerConfig config) {
        ParamConfigContainerConfig parentConfig = null;
        if(!(config.getDef() instanceof ModuleDef)) {
            parentConfig = (ParamConfigContainerConfig)config.getParent();
        }
 
        return parentConfig;
    }

}
