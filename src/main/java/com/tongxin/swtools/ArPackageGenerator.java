package com.tongxin.swtools;


import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;

import org.dom4j.io.OutputFormat;

import org.dom4j.io.XMLWriter;

import com.tongxin.swtools.model.ARPackage;
import com.tongxin.swtools.model.AutosarPathProcessor;
import com.tongxin.swtools.model.AutosarVersionManager;
import com.tongxin.swtools.model.ChoiceContainerDef;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ModuleConfig;
import com.tongxin.swtools.model.ParamConfContainerDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;
import com.tongxin.swtools.model.ParameterValue;
import com.tongxin.swtools.model.ParameterValueConfigGroup;
import com.tongxin.swtools.model.ReferenceConfig;
import com.tongxin.swtools.model.ReferenceDef;
import com.tongxin.swtools.model.base.AutosarReferrable;
import com.tongxin.swtools.model.parameter.ParameterDef;

import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ArPackageGenerator {
    boolean strictOrder = true;
    static Map<String, String> nameSpace_422 = new LinkedHashMap<>();

    EcucModuleDefParser ecucModuleDefParser = new EcucModuleDefParser();
    EcucModuleConfigParser ecucModuleConfigParser = new EcucModuleConfigParser();

    static {
        buildNameSpace();
    }

    public ArPackageGenerator(boolean strictOrder){
        this.strictOrder = strictOrder;
    }

public class StandaloneWriter extends XMLWriter {

    public StandaloneWriter(FileOutputStream fileOutputStream, OutputFormat format)
    throws UnsupportedEncodingException {
        super(fileOutputStream, format);
    }

    public StandaloneWriter(FileWriter fileWriter, OutputFormat format)
    throws UnsupportedEncodingException {
        super(fileWriter, format);
    }

    @Override
    protected void writeDeclaration() throws IOException {
        OutputFormat format = getOutputFormat();

        String encoding = format.getEncoding();

        if (!format.isSuppressDeclaration()) {
            if (encoding.equals("UTF8")) {
                writer.write("<?xml version=\"1.0\"");

                if (!format.isOmitEncoding()) {
                    writer.write(" encoding=\"UTF-8\"");
                }

                writer.write(" standalone=\"no\"");
                writer.write("?>");
            } else {
                writer.write("<?xml version=\"1.0\"");

                if (!format.isOmitEncoding()) {
                    writer.write(" encoding=\"" + encoding + "\"");
                }

                writer.write(" standalone=\"no\"");
                writer.write("?>");
            }

            if (format.isNewLineAfterDeclaration()) {
                println();
            }
        }
    }
}

    public static void buildNameSpace() {
        nameSpace_422.put("xmlns", "http://autosar.org/schema/r4.0");
        nameSpace_422.put("xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance");
        nameSpace_422.put("xsi:schemaLocation", "http://autosar.org/schema/r4.0 AUTOSAR_4-2-2.xsd");
    }

    public List<ParamConfigContainerConfig> getSubContainersForOutput(ParamConfigContainerConfig config) {
        List<ParamConfigContainerConfig> list = null;
        if(strictOrder){
            list = config.getSubContainers();
            list = sortConfigList(list);
        }else {
            list = config.getSubContainersWithOrigionalOrder();
        }
        return list;
    }

    public List<ParameterValue> getParametersForOutput(ParamConfigContainerConfig config) {
        List<ParameterValue> list = new ArrayList<>();
        if(strictOrder){
            list = sortParameterValueList(config.getParameters());
        }else {
            for(Map.Entry<String, ParameterValue> entry : config.getSingleParameters().entrySet()){
                ParameterValue parameterValue = entry.getValue();
                if(parameterValue != null && parameterValue.isExist()) {
                    list.add(parameterValue);
                }
            }
            for(Map.Entry<String, ParameterValueConfigGroup> entry : config.getGroupParameters().entrySet()){
                ParameterValueConfigGroup parameterGroup = entry.getValue();
                if(parameterGroup != null) {
                    list.addAll(parameterGroup.getConfigurations());
                }
            }
        }
        return list;
    }

    public List<ParameterValue> getParametersWithStrictMode(ParamConfigContainerConfig config, List<ParameterValue> list) {
        ParamConfContainerDef paramConfigContainerDef = (ParamConfContainerDef)config.getDef();
        if(paramConfigContainerDef.getParameters().size() > 0) {
            for (ParameterDef parameterDef : sortDefList(paramConfigContainerDef.getParameters())) {
                ParameterValue parameterValue = config.getParam(parameterDef.getName());
                if(parameterValue != null && parameterValue.isExist()) {
                    list.add(parameterValue);
                }
                ParameterValueConfigGroup parameterValueGroup = config.getParamGroup(parameterDef.getName());
                if(parameterValueGroup != null ) {
                    list.addAll(parameterValueGroup.getConfigurations());
                }

            }
        }
        return list;
    }

    public List<ParamConfigContainerConfig> sortConfigList(List<ParamConfigContainerConfig>  confgiList) {
        List<ParamConfigContainerConfig> sortedList = confgiList.stream()
            .sorted((a, b) ->  a.getDef().compareTo(b.getDef()) )
            .collect(Collectors.toList());
        return sortedList;  //compare with origional.
    } 

    public List<ParamConfigContainerConfig> sortConfigListByName(List<ParamConfigContainerConfig>  confgiList) {
        List<ParamConfigContainerConfig> sortedList = confgiList.stream()
            .sorted((a, b) ->  a.getName().compareTo(b.getName()) )
            .collect(Collectors.toList());
        return sortedList;  //compare with origional.
    } 

    public List<ParameterValue> sortParameterValueList(List<ParameterValue>  confgiList) {
        List<ParameterValue> sortedList = confgiList.stream()
            .sorted((a, b) ->  a.getDef().compareTo(b.getDef()) )
            .collect(Collectors.toList());
        return sortedList;  //compare with origional.
    } 

    public <T> List<T> sortDefList(List<T>  confgiList) {
        List<T> sortedList = confgiList.stream()
            .sorted()
            .collect(Collectors.toList());
        return sortedList;
    } 

    public void outpuNumericalParamValue(ParameterValue parameterValue, Element element) {
        Element definitionRefElement = element.addElement("DEFINITION-REF");
        String paramDefName = parameterValue.getDef().getDefName();
        String paramDefPath = AutosarPathProcessor.getAutosarPath(parameterValue.getDef());
        definitionRefElement.addAttribute("DEST", paramDefName);
        definitionRefElement.setText(paramDefPath);

        String  value = parameterValue.getValue();
        if(value != null) {
            Element valueElement = element.addElement("VALUE");
            valueElement.setText(value);
        }

    }

    public void outputReferenceValue(ReferenceConfig referenceValue, Element element) {
        Element definitionRefElement = element.addElement("DEFINITION-REF");
        String paramDefName = referenceValue.getDef().getDefName();
        String paramDefPath = AutosarPathProcessor.getAutosarPath(referenceValue.getDef());
        definitionRefElement.addAttribute("DEST", paramDefName);
        definitionRefElement.setText(paramDefPath);

        String value = referenceValue.getValue();
        Element valueElement = element.addElement("VALUE-REF");
        valueElement.addAttribute("DEST", "ECUC-CONTAINER-VALUE");
        valueElement.setText(value);

    }


    public void outpuChoiceContainerContent(IContext context, ParamConfigContainerConfig config, Element element) {
        Element shortNameElement = element.addElement("SHORT-NAME");
        shortNameElement.setText(config.getName());

        Element definitionRefElement = element.addElement("DEFINITION-REF");
        String paramDefName = "ECUC-CHOICE-CONTAINER-DEF";
        String paramDefPath = AutosarPathProcessor.getAutosarPath(config.getDef());
        definitionRefElement.addAttribute("DEST", paramDefName);
        definitionRefElement.setText(paramDefPath);

        if(config.getSubContainersWithOrigionalOrder().size() > 0) {
            Element containersElement = element.addElement("SUB-CONTAINERS");
            for( ParamConfigContainerConfig childConfig : sortConfigList(config.getSubContainersWithOrigionalOrder())) {
                Element childElement = containersElement.addElement("ECUC-CONTAINER-VALUE");
                if(childConfig.getUUID() != null){
                    childElement.addAttribute("UUID", childConfig.getUUID());
                }
                switch (childConfig.getDef()) {
                    case ParamConfContainerDef def -> outpuParamConfigContainerContent(context, (ParamConfigContainerConfig)childConfig, childElement);
                    default -> {}
                }
            }   
        }
         
    }

    public void outpuParamConfigContainerContent(IContext context, ParamConfigContainerConfig config, Element element) {
        Element shortNameElement = element.addElement("SHORT-NAME");
        shortNameElement.setText(config.getName());

        ParamConfContainerDef paramConfigContainerDef = (ParamConfContainerDef)config.getDef();

        Element definitionRefElement = element.addElement("DEFINITION-REF");
        //String paramDefName = "ECUC-PARAM-CONF-CONTAINER-DEF";
        String paramDefPath = AutosarPathProcessor.getAutosarPath(config.getDef());
        definitionRefElement.addAttribute("DEST", paramConfigContainerDef.getDefName());
        definitionRefElement.setText(paramDefPath);

        List<ParameterValue> parametersList = getParametersForOutput(config);

        if(parametersList.size() > 0) {
            Element parameterValuesElement = element.addElement("PARAMETER-VALUES");
            for(ParameterValue parameterValue: parametersList ){
                ParameterDef parameterDef = parameterValue.getDef();
                if(parameterDef.isNumerical()){
                    if(parameterValue != null && parameterValue.isExist()) {
                        Element childElement = parameterValuesElement.addElement("ECUC-NUMERICAL-PARAM-VALUE");
                        outpuNumericalParamValue(parameterValue, childElement);
                    }
                }else if(parameterDef.isTextual()){
                    if(parameterValue != null && parameterValue.isExist()) {
                        Element childElement = parameterValuesElement.addElement("ECUC-TEXTUAL-PARAM-VALUE");
                        outpuNumericalParamValue(parameterValue, childElement);
                    }
                }
            }

        }

        List<ReferenceConfig> newReferenceValueList = new ArrayList<>();
        if(paramConfigContainerDef.getReferences().size() > 0) {
            for (ReferenceDef referencerDef : sortDefList(paramConfigContainerDef.getReferences())) {
                List<ReferenceConfig> referenceValueList = config.getReferences().stream().filter(childConfig -> 
                childConfig.getDef() == referencerDef).collect(Collectors.toList());
                //List<ParamConfigContainerConfig> referenceValueList = config.get(referencerDef.getName());
                
                newReferenceValueList.addAll(referenceValueList);
                
            }
        }

        if(newReferenceValueList.size() > 0 ) {
            Element referenceValuesElement = element.addElement("REFERENCE-VALUES");
            for(ParamConfigContainerConfig childConfig: newReferenceValueList) {
                ReferenceConfig referenceConfig = (ReferenceConfig)childConfig;
                String value = referenceConfig.getValue();
                if(value != null && !value.isEmpty()) {
                    Element childElement = referenceValuesElement.addElement("ECUC-REFERENCE-VALUE");
                    outputReferenceValue(referenceConfig, childElement);
                }
                
            }
        }

        List<ParamConfigContainerConfig> sucontainers = getSubContainersForOutput(config);
        if(sucontainers.size() > 0) {
            Element containersElement = element.addElement("SUB-CONTAINERS");
            for( ParamConfigContainerConfig childConfig : sucontainers) {
                Element childElement = containersElement.addElement("ECUC-CONTAINER-VALUE");
                if(childConfig.getUUID() != null){
                    childElement.addAttribute("UUID", childConfig.getUUID());
                }
                switch (childConfig.getDef()) {
                    case ParamConfContainerDef def -> outpuParamConfigContainerContent(context, (ParamConfigContainerConfig)childConfig, childElement);
                    case ChoiceContainerDef def -> outpuChoiceContainerContent(context, (ParamConfigContainerConfig)childConfig, childElement);
                    default -> {}
                }
                
            }   
        }
         
    }

    public void outputModuleConfigContent(IContext context, ModuleConfig moduleConfig, Element element) {
        Element shortNameElement = element.addElement("SHORT-NAME");
        shortNameElement.setText(moduleConfig.getName());

        Element definitionRefElement = element.addElement("DEFINITION-REF");
        String paramDefName = "ECUC-MODULE-DEF";
        String paramDefPath = AutosarPathProcessor.getAutosarPath(moduleConfig.getDef());
        definitionRefElement.addAttribute("DEST", paramDefName);
        definitionRefElement.setText(paramDefPath);

        String implementationConfigVariant = moduleConfig.getImplementationConfigVariant();
        if(implementationConfigVariant != null){
            Element implementationConfigVariantElement = element.addElement("IMPLEMENTATION-CONFIG-VARIANT");
            implementationConfigVariantElement.setText(implementationConfigVariant);
        }

        String moduleDescription = moduleConfig.getModuleDescription();
        if(moduleDescription != null){
            Element moduleDescriptionElement = element.addElement("MODULE-DESCRIPTION-REF");
            moduleDescriptionElement.addAttribute("DEST", "BSW-IMPLEMENTATION");
            moduleDescriptionElement.setText(moduleDescription);
        }

        Element containersElement = element.addElement("CONTAINERS");
        for( ParamConfigContainerConfig childConfig : getSubContainersForOutput(moduleConfig)) {
            Element childElement = containersElement.addElement("ECUC-CONTAINER-VALUE");
            if(childConfig.getUUID() != null){
                childElement.addAttribute("UUID", childConfig.getUUID());
            }
            outpuParamConfigContainerContent(context, (ParamConfigContainerConfig)childConfig, childElement);
        }
        
    }

    public void outputArPackage(IContext context, ARPackage arPackage, Element arPackagesElement, String[] packagePath, int deepLevel) {
        Element element = arPackagesElement.addElement("AR-PACKAGE");
        Element shortNameElement = element.addElement("SHORT-NAME");
        shortNameElement.setText(arPackage.getName());

        AutosarReferrable node = arPackage.getChild(packagePath[deepLevel]);
        if ( node != null) {
            if(node instanceof  ModuleConfig) {
                Element elementsElement = element.addElement("ELEMENTS");
                Element moduleConfigElement = elementsElement.addElement("ECUC-MODULE-CONFIGURATION-VALUES");
                ModuleConfig childConfig = (ModuleConfig)node;
                if(childConfig.getUUID() != null){
                    moduleConfigElement.addAttribute("UUID", childConfig.getUUID());
                }
                outputModuleConfigContent(context, childConfig, moduleConfigElement);
            }else if(node instanceof ARPackage) {
                Element childArPackagesElement = element.addElement("AR-PACKAGES");
                outputArPackage(context, (ARPackage)node, childArPackagesElement, packagePath, deepLevel+1);
            }
        }
    }

    public static void putElementAtts(Element element, Map<String, String> map ) {
        for (Map.Entry<String, String> entry : map.entrySet()) {
            element.addAttribute(entry.getKey(), entry.getValue());
        }
    }

    public void outputAutosarDef(IContext context, String[] packagePath, String filename) {

        // 创建 Document 对象
        Document document = DocumentHelper.createDocument();

        // 创建根节点并添加子节点
        Element autosarElement = document.addElement("AUTOSAR", nameSpace_422.get("xmlns"));
        autosarElement.addAttribute("xmlns:xsi", nameSpace_422.get("xmlns:xsi"));
        AutosarVersionManager versionManager = context.getAutosarVersionManager();
        String schemaLocation = versionManager.getArxmlSchemaLocation(versionManager.getLevel());
        autosarElement.addAttribute("xsi:schemaLocation", schemaLocation);

        Element arPackagesElement = autosarElement.addElement("AR-PACKAGES");

        ARPackage arPackage = context.getARPackage(packagePath[0]);
        outputArPackage(context, arPackage, arPackagesElement, packagePath, 1);

        try {
            // 设置格式化输出
            OutputFormat format = OutputFormat.createPrettyPrint();
            XMLWriter writer = new XMLWriter(new FileOutputStream(filename), format);

            if(versionManager.getScope().equals("full")) {
                format.setEncoding("UTF-8"); // 设置编码
                writer = new StandaloneWriter(new FileOutputStream(filename), format);
            }else {
                format.setOmitEncoding(true);
            }
            format.setNewLineAfterDeclaration(false);

            //
            format.setIndent("  "); // 设置缩进

            // 输出为字符串
            //StringWriter stringWriter = new StringWriter();
            
            writer.write(document);
            writer.close();

            // 打印格式化后的 XML
            //System.out.println(stringWriter.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }

}

    public static void outputConfiguration(IContext context, String[] packagePath, String filename) {
        ArPackageGenerator generator = new ArPackageGenerator(context.getAutosarVersionManager().isStrictOutput());
        generator.outputAutosarDef(context, packagePath, filename);
    }

}
