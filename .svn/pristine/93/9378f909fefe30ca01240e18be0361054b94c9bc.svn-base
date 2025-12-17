package com.tongxin.swtools;


import org.dom4j.Element;
import org.dom4j.Node;


import com.tongxin.swtools.model.AutosarPathProcessor;
import com.tongxin.swtools.model.BswImplementation;
import com.tongxin.swtools.model.ChoiceContainerConfig;
import com.tongxin.swtools.model.ContainerDef;

import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ModuleConfig;
import com.tongxin.swtools.model.ParamConfigContainerConfig;

import com.tongxin.swtools.model.base.AutosarIdentifiable;


import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BswImplementationParser {

    List<ReferenceParseTask> delayedReferenceParseTasks = new ArrayList<>();

    class ReferenceParseTask {
        XmlNumericalParamValue xmlData;
        ParamConfigContainerConfig parentConfig;
        IContext iContext;
        ReferenceParseTask(XmlNumericalParamValue xmlData, ParamConfigContainerConfig parentConfig, IContext iContext) {
            this.xmlData = xmlData;
            this.parentConfig = parentConfig;
            this.iContext = iContext;

        }
    }

    class XmlNumericalParamValue {
        String defRef;
        String autosarPath;
        String value;
        String valueRef;   /* only for reference */
    }

    public class XmlContainerValue {
        String shortName;
        AutosarIdentifiable newConfig;

        public String getName() {
            return this.shortName;
        }
    
        public void setName(String shortName){
            this.shortName = shortName;
        }

        public void parseDestinationRef(Element element, Object builder, IContext iContext) {
            String autosarPath = element.getTextTrim();
            String destRef = element.attributeValue("DEST");
            ContainerDef def = AutosarPathProcessor.findAutosarDef(iContext, autosarPath);

            switch(destRef) {
                case "ECUC-MODULE-DEF" -> {
                    ModuleConfig config = new ModuleConfig(shortName, def);
                    newConfig = config;
                }
                case "ECUC-PARAM-CONF-CONTAINER-DEF" -> {
                    ParamConfigContainerConfig config = new ParamConfigContainerConfig(shortName, def);
                    newConfig = config;
                }
                case "ECUC-CHOICE-CONTAINER-DEF" -> {
                    ChoiceContainerConfig config = new ChoiceContainerConfig(shortName, def);
                    newConfig = config;
                }
            }

        }
    }

    public void watchpoint(Element element) {
        if(element.getName().equals("SHORT-NAME") && element.getTextTrim().equals("CryptoKeyElement_0")){
            System.out.println("watchpoint " + element.getName() + ", " + element.getTextTrim());
        }
    }

    public BswImplementation parse(Element element, IContext iContext){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();

        XmlContainerValue xmlContainerValue = new XmlContainerValue();
        BswImplementation implementation = new BswImplementation();
        nodeWalk(element,  childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "SHORT-NAME" -> implementation.setName(childElement.getText());
                case "DEFINITION-REF" -> xmlContainerValue.parseDestinationRef(childElement, null, iContext);
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        return implementation;
        //System.out.println("parse parseModuleDef " + def.getName());
    }


    public void nodeWalk(Element element, Consumer<Element> consumer) {
        for (int i = 0, size = element.nodeCount(); i < size; i++) {
            Node node = element.node(i);
            if (node instanceof Element) {
                consumer.accept((Element)node);
            }
        }
    }

}
