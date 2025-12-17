package com.tongxin.swtools;


import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.Node;
import org.dom4j.io.SAXReader;

import com.tongxin.swtools.model.ARPackage;
import com.tongxin.swtools.model.ChoiceContainerDef;
import com.tongxin.swtools.model.EcucChoiceReferenceDef;
import com.tongxin.swtools.model.EcucForeignReferenceDef;
import com.tongxin.swtools.model.EcucSymbolicNameReferenceDef;
import com.tongxin.swtools.model.EcucUriReferenceDef;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ModuleDef;
import com.tongxin.swtools.model.ParamConfContainerDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;
import com.tongxin.swtools.model.ReferenceConfig;
import com.tongxin.swtools.model.ReferenceDef;
import com.tongxin.swtools.model.base.VendorAdminData;
import com.tongxin.swtools.model.base.VendorAdminData.DefaultFormat;
import com.tongxin.swtools.model.parameter.AddInfoParamDef;
import com.tongxin.swtools.model.parameter.BooleanParamDef;
import com.tongxin.swtools.model.parameter.EnumerationParamDef;
import com.tongxin.swtools.model.parameter.FloatParamDef;
import com.tongxin.swtools.model.parameter.FunctionParamDef;
import com.tongxin.swtools.model.parameter.IntegerParamDef;
import com.tongxin.swtools.model.parameter.LinkerSymbolDef;
import com.tongxin.swtools.model.parameter.MultilineStringParamDef;
import com.tongxin.swtools.model.parameter.StringParamDef;

import java.io.File;
import java.util.function.Consumer;

public class EcucModuleDefParser {

    public void watchpoint(Element element) {
        if(element.getName().equals("SHORT-NAME") && element.getTextTrim().equals("CryptoKeyElementInitValue")){
            System.out.println("watchpoint " + element.getName() + ", " + element.getTextTrim());
        }
    }

    public ModuleDef parse(Element element){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        ModuleDef def = new ModuleDef(element.getName());
        nodeWalk(element,  childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "SHORT-NAME" -> def.setName(childElement.getText());
                case "CONTAINERS" -> parseContainers(childElement, def);
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        return def;
        //System.out.println("parse parseModuleDef " + def.getName());
    }

    public void parseContainers(Element element, ModuleDef builder){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "ECUC-PARAM-CONF-CONTAINER-DEF" ->  builder.putSubContainer(parseParamConfContainerDef(childElement));
            }
        });
    }

    public ParamConfContainerDef parseParamConfContainerDef(Element element){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        ParamConfContainerDef def = new ParamConfContainerDef(element.getName());

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "SUB-CONTAINERS" ->  parseSubContainers(childElement, def);
                case "PARAMETERS" ->  parseParameters(childElement, def);
                case "REFERENCES" ->  parseReferences(childElement, def);
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        return def;
    }

    public void parseSubContainers(Element element, ParamConfContainerDef builder){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "ECUC-PARAM-CONF-CONTAINER-DEF" ->  builder.putSubContainer(parseParamConfContainerDef(childElement));
                case "ECUC-CHOICE-CONTAINER-DEF" ->  parseChoiceContainerDef(childElement, builder);
            }
        });
    }

    public void parseParameters(Element element, ParamConfContainerDef builder){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "ECUC-ENUMERATION-PARAM-DEF" ->  {
                        EnumerationParamDef def = new EnumerationParamDef(childElement.getName());
                        parseEnumerationParamDef(def, childElement, builder);
                    }
                case "ECUC-BOOLEAN-PARAM-DEF" ->  {
                    BooleanParamDef def = new BooleanParamDef(childElement.getName());
                    parseBooleanParamDef(def, childElement, builder);
                }
                case "ECUC-INTEGER-PARAM-DEF" ->  {
                    IntegerParamDef def = new IntegerParamDef(childElement.getName());
                    parseIntegerParamDef(def, childElement, builder);
                }
                case "ECUC-FLOAT-PARAM-DEF" ->  {
                    FloatParamDef def = new FloatParamDef(childElement.getName());
                    parseFloatParamDef(def, childElement, builder);
                }
                case "ECUC-FUNCTION-NAME-DEF" ->  {
                    FunctionParamDef def = new FunctionParamDef(childElement.getName());
                    parseFunctionParamDef(def, childElement, builder);
                }
                case "ECUC-STRING-PARAM-DEF" ->  {
                    StringParamDef def = new StringParamDef(childElement.getName());
                    parseStringParamDef(def, childElement, builder);
                }
                case "ECUC-LINKER-SYMBOL-DEF" ->  {
                    LinkerSymbolDef def = new LinkerSymbolDef(childElement.getName());
                    parseLinkerSymbolDef(def, childElement, builder);
                }
                case "ECUC-MULTILINE-STRING-PARAM-DEF" ->  {
                    MultilineStringParamDef def = new MultilineStringParamDef(childElement.getName());
                    parseMultilineStringParamDef(def, childElement, builder);
                }
                case "ECUC-ADD-INFO-PARAM-DEF" ->  {
                    AddInfoParamDef def = new AddInfoParamDef(childElement.getName());
                    parseAddInfoParamDef(def, childElement, builder);
                }

            }
        });

    }

    public void parseEnumerationParamDef(EnumerationParamDef def, Element element, ParamConfContainerDef builder) {
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        

        /* LITERALS >  ECUC-ENUMERATION-LITERAL-DEF > SHORT-NAME*/
        Consumer<Element> consumer3 = (childElement) -> {
            String childName = childElement.getName();
            switch(childName) {
                case "SHORT-NAME" -> def.putEnumeration(childElement.getText());
            }
        };

        Consumer<Element> consumer2 = (childElement) -> {
            String childName = childElement.getName();
            switch(childName) {
                case "ECUC-ENUMERATION-LITERAL-DEF" -> nodeWalk(childElement, consumer3);
            }
        };

        Consumer<Element> consumer1 = (childElement) -> {
            String childName = childElement.getName();
            switch(childName) {
                case "LITERALS" ->  nodeWalk(childElement, consumer2);
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        };

        nodeWalk(element, consumer1);
        attrBuilder.bindDefinition(def);
        builder.putParam(def);
        //System.out.println("parse parseEnumerationParamDef " + def.getName());
    }

    public void parseIntegerParamDef(IntegerParamDef def, Element element, ParamConfContainerDef builder){
        watchpoint(element);
        
        AttrBuider attrBuilder = new AttrBuider();
        

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "ADMIN-DATA" -> parseAdminData(def, childElement);
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        builder.putParam(def);
        //System.out.println("parse parseIntegerParamDef "  + def.getName());
    }

    public void parseAdminData(IntegerParamDef def, Element element){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "SDGS" -> parseVendorSDGS(def, childElement);
            }
        });
    }

    public void parseVendorSDGS(IntegerParamDef def, Element element){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "SDG" -> parseVendorSDG(def, childElement);
            }
        });
    }

    public void parseVendorSDG(IntegerParamDef def, Element element){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "SD" -> parseVendorSD(def, childElement);
            }
        });
    }

    public void parseVendorSD(IntegerParamDef def, Element element){
        watchpoint(element);

        String attr = element.attributeValue("GID");
        if(attr != null && attr.equals("DV:DefaultFormat")) {
            DefaultFormat defaultFormat = DefaultFormat.valueOf(element.getTextTrim());
            VendorAdminData adminData = def.getAdminData();
            if(adminData == null) {
                adminData = new VendorAdminData();
                def.setAdminData(adminData);
            }
            adminData.defaultFormat = defaultFormat;
        }
    }

    public void parseBooleanParamDef(BooleanParamDef def, Element element, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        builder.putParam(def);
        //System.out.println("parse parseBooleanParamDef "  + def.getName());
    }
    
    public void parseFloatParamDef(FloatParamDef def, Element element, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            watchpoint(childElement);
            switch(childName) {
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        builder.putParam(def);
        //System.out.println("parse parseFloatParamDef "  + def.getName());
    }

    public void parseFunctionParamDef(FunctionParamDef def, Element element, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        builder.putParam(def);

    }

    public void parseStringParamDef(StringParamDef def, Element element, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
    

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        builder.putParam(def);

    }

    public void parseLinkerSymbolDef(LinkerSymbolDef def, Element element, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        builder.putParam(def);
    }

    public void parseMultilineStringParamDef(MultilineStringParamDef def, Element element, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        builder.putParam(def);
    }

    public void parseAddInfoParamDef( AddInfoParamDef def, Element element, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        builder.putParam(def);
    }

    public void parseReferences(Element element, ParamConfContainerDef builder){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "ECUC-CHOICE-REFERENCE-DEF" ->  {
                    EcucChoiceReferenceDef def = new EcucChoiceReferenceDef(childElement.getName());
                    parseDestinationRefs(childElement, def, builder);
                }
                case "ECUC-FOREIGN-REFERENCE-DEF" ->  {
                    EcucForeignReferenceDef def = new EcucForeignReferenceDef(childElement.getName());
                    parseForeignReferenceDef(childElement, def, builder);
                }
                case "ECUC-REFERENCE-DEF" ->  {
                    ReferenceDef def = new ReferenceDef(childElement.getName());
                    parseReferenceDef(childElement, def, builder);
                }
                case "ECUC-SYMBOLIC-NAME-REFERENCE-DEF" ->  {
                    EcucSymbolicNameReferenceDef def = new EcucSymbolicNameReferenceDef(childElement.getName());
                    parseReferenceDef(childElement, def, builder);
                }
                case "ECUC-URI-REFERENCE-DEF" ->  {
                    EcucUriReferenceDef def = new EcucUriReferenceDef(childElement.getName());
                    parseReferenceDef(childElement, def, builder);
                }
            }
        });

    }

    public void parseReferenceDef(Element element, ReferenceDef def, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        
        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "DESTINATION-REF" -> def.setDestinationRef(childElement.getText());
                default -> attrBuilder.convert(childName, childElement.getText());

            }
        });

        attrBuilder.bindDefinition(def);
        builder.putReference(def);

    }

    public void parseDestinationRefs(Element element, EcucChoiceReferenceDef def, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        
        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "DESTINATION-REFS" -> parseChoiceReferenceDef(childElement, def, builder);
                default -> attrBuilder.convert(childName, childElement.getText());

            }
        });

        attrBuilder.bindDefinition(def);
        builder.putReference(def);

    }

    public void parseChoiceReferenceDef(Element element, EcucChoiceReferenceDef def, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        
        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "DESTINATION-REF" -> def.addDestinationRef(childElement.getText());
                default -> attrBuilder.convert(childName, childElement.getText());

            }
        });
    }

    public void parseForeignReferenceDef(Element element, ReferenceDef def, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        
        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "DESTINATION-TYPE" -> def.setDestinationRef(childElement.getText());
                default -> attrBuilder.convert(childName, childElement.getText());

            }
        });

        attrBuilder.bindDefinition(def);
        builder.putReference(def);

    }


    public void parseChoiceContainerDef(Element element, ParamConfContainerDef builder){
        watchpoint(element);

        AttrBuider attrBuilder = new AttrBuider();
        ChoiceContainerDef def = new ChoiceContainerDef(element.getName());

        nodeWalk(element, childElement -> {
            String childName = childElement.getName();
            switch(childName) {
                case "CHOICES" ->  parseChoices(childElement, def);
                default -> attrBuilder.convert(childName, childElement.getText());
            }
        });

        attrBuilder.bindDefinition(def);
        builder.putSubContainer(def);

    }

    public void parseChoices(Element element, ChoiceContainerDef builder){
        watchpoint(element);

        nodeWalk(element, childElement -> {
            switch(childElement.getName()) {
                case "ECUC-PARAM-CONF-CONTAINER-DEF" ->  builder.putChoice(parseParamConfContainerDef(childElement));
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

}
