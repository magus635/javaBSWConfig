package com.tongxin.swtools;


import org.dom4j.Element;
import org.dom4j.Node;

import com.tongxin.swtools.model.ARPackage;
import com.tongxin.swtools.model.AutosarPathProcessor;
import com.tongxin.swtools.model.ChoiceContainerConfig;
import com.tongxin.swtools.model.ContainerDef;
import com.tongxin.swtools.model.EcucChoiceReferenceDef;
import com.tongxin.swtools.model.EcucSymbolicNameReferenceDef;
import com.tongxin.swtools.model.EcucUriReferenceDef;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ModuleConfig;
import com.tongxin.swtools.model.ParamConfigContainerConfig;
import com.tongxin.swtools.model.ParameterValue;
import com.tongxin.swtools.model.ReferenceConfig;
import com.tongxin.swtools.model.ReferenceDef;
import com.tongxin.swtools.model.attribute.BooleanAttr;
import com.tongxin.swtools.model.attribute.MultiplicityAttr;
import com.tongxin.swtools.model.base.AutosarIdentifiable;
import com.tongxin.swtools.model.base.AutosarReferrable;
import com.tongxin.swtools.model.parameter.AddInfoParamDef;
import com.tongxin.swtools.model.parameter.BooleanParamDef;
import com.tongxin.swtools.model.parameter.EnumerationParamDef;
import com.tongxin.swtools.model.parameter.FloatParamDef;
import com.tongxin.swtools.model.parameter.FunctionParamDef;
import com.tongxin.swtools.model.parameter.IntegerParamDef;
import com.tongxin.swtools.model.parameter.LinkerSymbolDef;
import com.tongxin.swtools.model.parameter.MultilineStringParamDef;
import com.tongxin.swtools.model.parameter.StringParamDef;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class EcucModuleConfigParser {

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
        ParamConfigContainerConfig newConfig;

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

    public ParamConfigContainerConfig parse(Element element, IContext iContext){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();

        XmlContainerValue xmlContainerValue = new XmlContainerValue();

        nodeWalk(element,  childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "SHORT-NAME" -> xmlContainerValue.setName(childElement.getText());
                case "DEFINITION-REF" -> xmlContainerValue.parseDestinationRef(childElement, null, iContext);
                case "CONTAINERS" -> parseContainers(childElement, (ParamConfigContainerConfig)xmlContainerValue.newConfig, iContext);
                case "IMPLEMENTATION-CONFIG-VARIANT" -> {
                    ModuleConfig config = (ModuleConfig)xmlContainerValue.newConfig;
                    config.setImplementationConfigVariant(childElement.getTextTrim());
                }
                case "MODULE-DESCRIPTION-REF" -> {
                    ModuleConfig config = (ModuleConfig)xmlContainerValue.newConfig;
                    config.setModuleDescription(childElement.getTextTrim());   //TBD need pass ojbect reference
                }
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        ModuleConfig config = (ModuleConfig)xmlContainerValue.newConfig;

        return config;
        //System.out.println("parse parseModuleDef " + def.getName());
    }

    public void processReferenceTask() {
        for(ReferenceParseTask task : delayedReferenceParseTasks) {
            buildReferenceValue(task.xmlData, task.parentConfig, task.iContext);
        }
    }

    public void parseContainers(Element element, ParamConfigContainerConfig builder, IContext iContext){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "ECUC-CONTAINER-VALUE" ->  parseParamConfContainerDef(childElement, builder, iContext);
            }
        });
    }

    public void parseParamConfContainerDef(Element element, ParamConfigContainerConfig builder, IContext iContext){
       
        AttrBuider attrBuilder = new AttrBuider();
        XmlContainerValue xmlContainerValue = new XmlContainerValue();

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            watchpoint(childElement);
            switch(childName) {
                case "SHORT-NAME" -> xmlContainerValue.setName(childElement.getText());
                case "DEFINITION-REF" -> xmlContainerValue.parseDestinationRef(childElement, null, iContext);
                case "SUB-CONTAINERS" -> parseSubContainers(childElement, xmlContainerValue.newConfig, iContext);
                case "PARAMETER-VALUES" ->  parseParameters(childElement, xmlContainerValue.newConfig, iContext);
                case "REFERENCE-VALUES" ->  parseReferences(childElement, xmlContainerValue.newConfig, iContext);
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        builder.put(xmlContainerValue.newConfig);

        String uuid = element.attributeValue("UUID");
        if(uuid != null) {
            xmlContainerValue.newConfig.setUUID(uuid);
        }

        if(xmlContainerValue.newConfig != null) {
            List<String> errors = xmlContainerValue.newConfig.validate();
            if(!errors.isEmpty()) {
                System.out.println("Validation Error for Container " + xmlContainerValue.newConfig.getName() + ": " + errors);
            }
        }

    }

    public void parseSubContainers(Element element, ParamConfigContainerConfig builder, IContext iContext){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "ECUC-CONTAINER-VALUE" ->  parseParamConfContainerDef(childElement, builder, iContext);
            }
        });

    }

    public void parseParameters(Element element, ParamConfigContainerConfig builder, IContext iContext){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "ECUC-NUMERICAL-PARAM-VALUE" ->  parseNumericalParamValue(childElement, builder, iContext);
                case "ECUC-TEXTUAL-PARAM-VALUE" ->  parseTextualParamValue(childElement, builder, iContext);
            }
        });
    }

    public void parseReferences(Element element, ParamConfigContainerConfig builder, IContext iContext){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "ECUC-REFERENCE-VALUE" ->  parseReferenceValue(childElement, builder, iContext);
            }
        });
    }


    public void parseNumericalParamValue(Element element, ParamConfigContainerConfig builder, IContext iContext) {
        watchpoint(element);

        XmlNumericalParamValue xmlData = new XmlNumericalParamValue();

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "DEFINITION-REF" ->  parseDefinitionRef(childElement, xmlData);
                case "VALUE" ->  xmlData.value = childElement.getTextTrim();
            }
        });

        buildNumericalParameterValue(xmlData, builder, iContext);
        
    }

    public void parseTextualParamValue(Element element, ParamConfigContainerConfig builder, IContext iContext) {
        watchpoint(element);

        XmlNumericalParamValue xmlData = new XmlNumericalParamValue();

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "DEFINITION-REF" ->  parseDefinitionRef(childElement, xmlData);
                case "VALUE" ->  xmlData.value = childElement.getTextTrim();
            }
        });

        buildTextualParameterValue(xmlData, builder, iContext);
        
    }

    public void parseReferenceValue(Element element, ParamConfigContainerConfig builder, IContext iContext) {
        watchpoint(element);

        XmlNumericalParamValue xmlData = new XmlNumericalParamValue();

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "DEFINITION-REF" ->  parseDefinitionRef(childElement, xmlData);
                case "VALUE-REF" ->  {
                    xmlData.value = childElement.getTextTrim();
                    xmlData.valueRef = childElement.attributeValue("DEST");
                }
            }
        });

        delayedReferenceParseTasks.add(new ReferenceParseTask(xmlData, builder, iContext));

    }

    public void parseDefinitionRef(Element element, XmlNumericalParamValue xmlData) {
        xmlData.defRef = element.attributeValue("DEST");
        xmlData.autosarPath = element.getTextTrim();
    }

    public void buildNumericalParameterValue(XmlNumericalParamValue xmlData, ParamConfigContainerConfig builder, IContext iContext) {
        AutosarReferrable identiable = AutosarPathProcessor.findAutosarIdentifiable(iContext, xmlData.autosarPath);
        ParameterValue paramValue = null;
        switch(xmlData.defRef) {
            case "ECUC-BOOLEAN-PARAM-DEF" ->  {
                paramValue = new ParameterValue(xmlData.value, (BooleanParamDef)identiable);
            }
            case "ECUC-INTEGER-PARAM-DEF" ->  paramValue = new ParameterValue(xmlData.value, (IntegerParamDef)identiable);
            case "ECUC-FLOAT-PARAM-DEF" ->  paramValue = new ParameterValue(xmlData.value, (FloatParamDef)identiable);
        }
        if(paramValue != null) {
            validate(paramValue);
            builder.putParam(paramValue);
        }
    }

    public void buildTextualParameterValue(XmlNumericalParamValue xmlData, ParamConfigContainerConfig builder, IContext iContext) {
        AutosarReferrable identiable = AutosarPathProcessor.findAutosarIdentifiable(iContext, xmlData.autosarPath);
        ParameterValue paramValue = null;
        switch(xmlData.defRef) {
            case "ECUC-ENUMERATION-PARAM-DEF" ->  paramValue = new ParameterValue(xmlData.value, (EnumerationParamDef)identiable);
            case "ECUC-FUNCTION-NAME-DEF" ->  paramValue = new ParameterValue(xmlData.value, (FunctionParamDef)identiable);
            case "ECUC-STRING-PARAM-DEF" ->  paramValue = new ParameterValue(xmlData.value, (StringParamDef)identiable);
            case "ECUC-LINKER-SYMBOL-DEF" ->  paramValue = new ParameterValue(xmlData.value, (LinkerSymbolDef)identiable);
            case "ECUC-MULTILINE-STRING-PARAM-DEF" ->  paramValue = new ParameterValue(xmlData.value, (MultilineStringParamDef)identiable);
            case "ECUC-ADD-INFO-PARAM-DEF" ->  paramValue = new ParameterValue(xmlData.value, (AddInfoParamDef)identiable);

        }
        if(paramValue != null) {
            validate(paramValue);
            builder.putParam(paramValue);
        }
    }

    private void validate(ParameterValue val) {
         List<String> errors = ((com.tongxin.swtools.model.parameter.ParameterAttribute)val.getDef()).validate(val.getValue());
         if(!errors.isEmpty()) {
             System.out.println("Validation Error for " + val.getDef().getDefName() + ": " + errors);
         }
    }

    public void buildReferenceValue(XmlNumericalParamValue xmlData, ParamConfigContainerConfig builder, IContext iContext) {
        AutosarReferrable identiable = AutosarPathProcessor.findAutosarIdentifiable(iContext, xmlData.autosarPath);
        ReferenceConfig newConfig = null;
        ReferenceDef def = (ReferenceDef)identiable;
        switch(xmlData.defRef) {
            case "ECUC-CHOICE-REFERENCE-DEF" ->  newConfig = new ReferenceConfig(def);
            case "ECUC-FOREIGN-REFERENCE-DEF" ->  newConfig = new ReferenceConfig(def);
            case "ECUC-REFERENCE-DEF" ->  newConfig = new ReferenceConfig(def);
            case "ECUC-SYMBOLIC-NAME-REFERENCE-DEF" ->  newConfig = new ReferenceConfig(def);
            case "ECUC-URI-REFERENCE-DEF" ->  newConfig = new ReferenceConfig(def);
            default -> {}
        }

        if(xmlData.value != null && !xmlData.value.isEmpty()) {
            //ParamConfigContainerConfig destConfig = (ParamConfigContainerConfig)AutosarPathProcessor.findAutosarIdentifiable(iContext, xmlData.value);
            newConfig.setValue(xmlData.value);
         }else {
             System.out.println("empty value for " + def.getName() + "in " +builder.getName() );
         }
         
         builder.put(newConfig);
    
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
