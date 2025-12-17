package com.tongxin.swtools;


import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.Node;
import org.dom4j.io.SAXReader;

import com.tongxin.swtools.model.ARPackage;
import com.tongxin.swtools.model.BswImplementation;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ModuleDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;


import java.io.File;
import java.util.function.Consumer;

public class ArPackageParser {

    EcucModuleDefParser ecucModuleDefParser = new EcucModuleDefParser();
    EcucModuleConfigParser ecucModuleConfigParser = new EcucModuleConfigParser();
    BswImplementationParser bswImplementationParser = new BswImplementationParser();

    final IContext defContext;
    boolean parameterDef = true;
    String moduleName;

    public ArPackageParser(boolean parameterDef) {
        this.defContext = null;
        this.parameterDef = parameterDef;
    }
    public ArPackageParser(IContext defContext, boolean parameterDef) {
        this.defContext = defContext;
        this.parameterDef = parameterDef;
    }    
    public void watchPoint(Element element) {
        String name = element.getName();
        String value = element.getText();
        String valueTrime = element.getTextTrim();
    }

    public void parseAutosar(Element element, IContext builder) {
        watchPoint(element);

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "ADMIN-DATA" -> System.out.println("omit ADMIN-DATA");
                case "AR-PACKAGES" -> parseTopArPackages(childElement, builder);
            }
        });

        ecucModuleConfigParser.processReferenceTask();
    }

    public void parseTopArPackages(Element element, IContext builder){
        watchPoint(element);
        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "AR-PACKAGE" -> parseTopArPackage(childElement, builder);
            }
        });

    }

    public void parseTopArPackage(Element element, IContext builder){
        watchPoint(element);

        ARPackage arPackage = new ARPackage();
        nodeWalk(element, (childElement) -> {
            switch(childElement.getName()) {
                case "SHORT-NAME" -> {
                    arPackage.setName(childElement.getText());
                    builder.insertARPackage(arPackage.getName(),arPackage);
                }
                case "AR-PACKAGES" -> parseArPackages(childElement, arPackage, builder);
                case "ELEMENTS" -> parseElements(childElement, arPackage, builder); /* for ADC case */
            }
        });
        
    }

    public void parseArPackages(Element element, ARPackage arPackageDef, IContext builder){
        nodeWalk(element, (childElement) -> {
            switch(childElement.getName()) {
                case "AR-PACKAGE" -> parseArPackage(childElement, arPackageDef, builder);
            }
        });
    }

    public void parseArPackage(Element element, ARPackage arPackageDef, IContext builder){
        watchPoint(element);

        ARPackage arPackage = new ARPackage();
        nodeWalk(element, (childElement) -> {
            switch(childElement.getName()) {
                case "SHORT-NAME" -> {
                    arPackage.setName(childElement.getText());
                    arPackageDef.putChild(arPackage);
                }
                case "ELEMENTS" -> parseElements(childElement, arPackage, builder);
                case "AR-PACKAGES" -> parseArPackages(childElement, arPackage, builder);
            }
        });

        
    }

    public void parseElements(Element element, ARPackage arPackageDef, IContext builder){
        watchPoint(element);
        nodeWalk(element, (childElement) -> {
            switch(childElement.getName()) {
                case "ECUC-MODULE-DEF" -> {
                    if(parameterDef) {
                        ModuleDef def =ecucModuleDefParser.parse(childElement);
                        arPackageDef.putElement(def);
                        builder.insertModuleDef(def.getName(), def);
                        moduleName = def.getName();
                    }
                    
                }
                case "ECUC-MODULE-CONFIGURATION-VALUES" -> {
                    if(!parameterDef) {
                        ParamConfigContainerConfig config =ecucModuleConfigParser.parse(childElement, defContext);
                        arPackageDef.putElement(config);
                        builder.insertModule(config.getName(), config);
                        moduleName = config.getName();
                        String uuid = childElement.attributeValue("UUID");
                        if(uuid != null) {
                            config.setUUID(uuid);
                        }
                    }
                    
                }
                case "BSW-IMPLEMENTATION" -> {
                    if(parameterDef) {
                        BswImplementation config =bswImplementationParser.parse(childElement, defContext);
                        arPackageDef.putElement(config);
                        builder.putImplementation(config.getName(), config);
                        moduleName = config.getName();
                        String uuid = childElement.attributeValue("UUID");
                        if(uuid != null) {
                            config.setUUID(uuid);
                        }
                    }
                    
                }
            }
        });

        

    }


    public void nodeWalk(Element element, Consumer<Element> consumer) {
        for (int i = 0, size = element.nodeCount(); i < size; i++) {
            Node node = element.node(i);
            if (node instanceof Element) {
                consumer.accept((Element)node);
            }
        }
    }

    public void loadAutosarDef(File file, IContext context) {
        SAXReader reader = new SAXReader();

        try {
            Document document = reader.read(file);
            Element rootElement = document.getRootElement();
            
            if(rootElement.getName().equals("AUTOSAR")) {
                parseAutosar(rootElement, context);
            }
            if(moduleName != null) {
                context.putModuleFileName(moduleName, file.getName());
            }
            
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        //books.forEach(System.out::println);
    }

    public static void loadConfiguration(IContext iContext, File file, IContext builderContex) {
        ArPackageParser packageParser = new ArPackageParser(iContext, false);
        packageParser.loadAutosarDef(file, builderContex);
    }

    public static IContext loadConfiguration(File file) {
        ArPackageParser packageParser = new ArPackageParser(false);
        IContext context = new IContext("Adc", "0");
        packageParser.loadAutosarDef(file, context);

        return context;
    }

    public static IContext loadDefinition(File file) {
        ArPackageParser packageParser = new ArPackageParser(true);
        IContext context = new IContext("Adc", "0");
        packageParser.loadAutosarDef(file, context);

        return context;
    }
}
