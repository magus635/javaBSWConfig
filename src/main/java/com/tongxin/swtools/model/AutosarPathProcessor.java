package com.tongxin.swtools.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.tongxin.swtools.model.base.AutosarIdentifiable;
import com.tongxin.swtools.model.base.AutosarReferrable;

public class AutosarPathProcessor {
    IContext iContext;
    String autosarPath;
    String moduleName;
    String childPath;
    ModuleDef  module;
    boolean successFlag = false;

    public AutosarPathProcessor(IContext iContext, String autosarPath) {
        this.iContext = iContext;
        this.autosarPath = autosarPath;
    }
	
	static public String[] splitAbsolutePath(String autosarPath) {
		String  autosarPath1= autosarPath.substring(1);
        String[] nodeNames = autosarPath1.split("/");
        return nodeNames;
	}

    public static List<String> getAll(IContext iContext, String autosarPath, ParamConfigContainerConfig currentConfig) {
        ModuleDef  module = null;
        int index = 0;
        List<ParamConfigContainerConfig> literals = new ArrayList<>();
        
        ParamConfigContainerConfig moduleConfig = ModuleBuilderHelper.getModuleConfig(currentConfig);
        String[] nodeNames = splitAbsolutePath(autosarPath);
        
        if(nodeNames[0].equals("AUTOSAR") && nodeNames[1].equals("EcucDefs")) {
            module = iContext.getModuleDef(nodeNames[2]);
            if(module != null) {
                moduleConfig = iContext.getModule(module.getName());
                index = 2;
            }else {
                moduleConfig = null;
            }
            
        }else {
            // assume customer ecuc definition.
            AutosarReferrable id = null;
            id = iContext.getARPackage(nodeNames[0]);
            index = 1;
            while(id != null) {
                id = id.getChild(nodeNames[index]);
                if(id instanceof ModuleDef) {
                    module = (ModuleDef)id;
                    break;
                }
                index++;
            }
        }

        if(moduleConfig != null)
        {
            literals.add(moduleConfig);
            for(int i = index+1; i< nodeNames.length; i++) {
                final String nodeName = nodeNames[i];
                List<ParamConfigContainerConfig> list = literals.stream().map(config -> config.get(nodeName)).flatMap(List::stream).collect(Collectors.toList());
                literals = list;
                if(literals.size() == 0)
                    break;
            }
        }else {
            System.out.println("Warning: getAll not found " + autosarPath);
        }

        List<String> paths = literals.stream().map(x -> AutosarPathProcessor.getAutosarPath(x)).collect(Collectors.toList());

        return paths;
        
    }

    public static ContainerDef findAutosarDef(IContext iContext, String autosarPath) {
        ContainerDef  module = null;
        
        String[] nodeNames = splitAbsolutePath(autosarPath);

        AutosarReferrable node = iContext.getARPackage(nodeNames[0]);
        
        for(int i=1; i< nodeNames.length;i++) {
            if(node != null){
                node = node.getChild(nodeNames[i]);
            }
        }

        if(node != null) {
            module = (ContainerDef)node;
        }      
        return module;
    }

    public static AutosarReferrable findAutosarIdentifiable(IContext iContext, String autosarPath) {
        AutosarReferrable  module = null;
        
        String[] nodeNames = splitAbsolutePath(autosarPath);

        AutosarReferrable node = iContext.getARPackage(nodeNames[0]);
        
        for(int i=1; i< nodeNames.length;i++) {
            if(node != null){
                node = node.getChild(nodeNames[i]);
            }
        }

        if(node != null) {
            module = node;
        }      
        return module;
    }

    public static AutosarReferrable getRoot(AutosarReferrable node) {
        AutosarReferrable id = node;
        while(id != null) {
            id = id.getParent();
        }
        return id;
    }

    public static String getAutosarPath(AutosarReferrable node) {
        String text = node.getName();
        AutosarReferrable id = node.getParent();
        while( id != null) {
            text = id.getName() + "/" + text;
            id = id.getParent();
        }
        return "/" + text;
    }
}
