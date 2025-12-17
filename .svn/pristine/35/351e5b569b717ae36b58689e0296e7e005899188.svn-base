package com.tongxin.swtools.model;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

import com.tongxin.swtools.model.base.AutosarIdentifiable;
import com.tongxin.swtools.model.base.AutosarReferrable;

public class IContext {
    String moduleName;
    String coreIndex;
    AutosarVersionManager autosarVersionManager= new AutosarVersionManager();
    Map<String, ParamConfigContainerConfig> moduleMaps = new LinkedHashMap<>();
    Map<String, ModuleDef> moduleDefMaps = new LinkedHashMap<>();
    Map<String, ARPackage> arPackageMaps = new LinkedHashMap<>();
    Map<String, String> moduleFilesMap = new LinkedHashMap<>();
    Map<String, BswImplementation> implementMap = new LinkedHashMap<>();
    

    public IContext(String moduleName, String coreIndex) {
        this.moduleName = moduleName;
        this.coreIndex = coreIndex;
    }

    public void  insertModule(String moduleName, ParamConfigContainerConfig adc) {
        moduleMaps.put(moduleName, adc);
    }

    public void  removeModule(ParamConfigContainerConfig module) {
        String moduleName = module.getDef().getName();
        moduleMaps.remove(moduleName, module);
    }

    public ParamConfigContainerConfig getModule(String moduleName) {
        return moduleMaps.get(moduleName);
    }

    public void  insertModuleDef(String moduleName, ModuleDef adc) {
        moduleDefMaps.put(moduleName, adc);
    }

    public ModuleDef getModuleDef(String moduleName) {
        return moduleDefMaps.get(moduleName);
    }

    public Map<String, ModuleDef> getModuleDefList() {
        return moduleDefMaps;
    }

    public Map<String, ParamConfigContainerConfig> getModuleList() {
        return moduleMaps;
    }

    public void  insertARPackage(String moduleName, ARPackage newPackage) {
        ARPackage mainArPackage = arPackageMaps.get(moduleName);
        if (mainArPackage == null) {
            arPackageMaps.put(moduleName, newPackage);
        }else {
            copyARPackage(mainArPackage, newPackage);
        }
        
    }

    public void  copyARPackage(ARPackage destPackage, ARPackage srcPackage) {
        
        //TBD, for elements content conflict.
        for (AutosarReferrable id : srcPackage.getElements()) {
            //TBD for ECUC-DEFINITION-COLLECTION information. 
            AutosarReferrable childDstId = destPackage.getChild(id.getName());
            if(childDstId == null) {
                destPackage.putElement(id);  
            }else {
                System.out.println("info : " + destPackage.getName() + " about " + id.getName() + " is updated");
                //System.out.println("package conflict ERROR: " + destPackage.getName() + " about " + id.getName());
                destPackage.putElement(id);  
            }
            
        }
        
        for (ARPackage childPackage : srcPackage.getChildren()) {
            AutosarReferrable id = destPackage.getChild(childPackage.getName());
            if(id != null && id instanceof ARPackage) {
                ARPackage childDstPackage = (ARPackage)id;
                copyARPackage(childDstPackage , childPackage);
            }else {
                destPackage.putChild(childPackage);
            }
            
        }
    }

    public ARPackage getARPackage(String moduleName) {
        return arPackageMaps.get(moduleName);
    }

    public Map<String, ARPackage> getARPackageList() {
        return arPackageMaps;
    }

    public void putModuleFileName(String moduleName, String fileName){
        moduleFilesMap.put(moduleName, fileName);
    }

    public String getModuleFileName(String moduleName){
        return moduleFilesMap.get(moduleName);
    }
    
    public void putImplementation(String moduleName, BswImplementation fileName){
        implementMap.put(moduleName, fileName);
    }

    public BswImplementation getImplementation(String moduleName){
        return implementMap.get(moduleName);
    }    

    public AutosarVersionManager getAutosarVersionManager() {
        return autosarVersionManager;
    }
}
