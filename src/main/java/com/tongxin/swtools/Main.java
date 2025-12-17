package com.tongxin.swtools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ModuleDef;
import com.tongxin.swtools.model.ParamConfContainerDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;
import com.tongxin.swtools.model.parameter.ParameterDef;
import com.tongxin.swtools.model.ParameterValue;
import com.tongxin.swtools.model.ReferenceConfig;
import com.tongxin.swtools.model.ReferenceDef;
import com.tongxin.swtools.model.attribute.MultiplicityAttr;
import com.tongxin.swtools.model.ConfigNodeGroup;

public class Main {
 
    public static void main(String[] args) {
        ArPackageParser saradcConfig = new ArPackageParser(true);
        //saradcConfig.test("Adc.epc");
        
        IContext context = Main.loadConfiguration();

        SaradcCodeGenerator saradc = new SaradcCodeGenerator();
		String content = saradc.saradcCode(context);
        String path = "Adc_PBCfg.c";

        try {
            // Java 11 , default StandardCharsets.UTF_8
            Files.writeString(Paths.get(path), content);
 
            // encoding
            // Files.writeString(Paths.get(path), content, StandardCharsets.US_ASCII);
 
            // extra options
            // Files.writeString(Paths.get(path), content, 
			//		StandardOpenOption.CREATE, StandardOpenOption.APPEND);
 
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public static IContext loadConfiguration() {
        IContext context = new IContext("Adc", "0");
        ParamConfigContainerConfig mcuConfigSet = buildMcuGroup();
        context.insertModule("Mcu", mcuConfigSet);
        ParamConfigContainerConfig adcConfigSet = buildAdcGroup(mcuConfigSet);
        Main.test(adcConfigSet);
        context.insertModule("Adc", adcConfigSet);
        return context;
    }
    
    public static void test(ParamConfigContainerConfig configSet) {
        List<ParamConfigContainerConfig> adcHwUnits = configSet.getSubContainers().stream()
            .filter(config -> config.getDef().getName().equals("AdcHwUnit"))
            .map(config -> config.getSubContainers()).flatMap(List::stream)     // children
            .filter(config -> config.getDef().getName().equals("AdcGroup"))
            .filter(config -> config.getParam("AdcNotification") != null 
                    && config.getParam("AdcNotification").getValue() != "")
            .collect(Collectors.toList());

        adcHwUnits.stream().forEach(config -> System.out.println("test: " + config.getName()));
    }

    public static void test2(ParamConfigContainerConfig configSet) {
        /* try unzip all children, by expand */
        List<ParamConfigContainerConfig> adcHwUnits = configSet.getSubContainers();
        adcHwUnits.stream().forEach(config -> System.out.println("test21: " + config.getName()));

        Function<ParamConfigContainerConfig, List<ParamConfigContainerConfig>> expandFunc = configX -> 
            Optional.of(configX).filter(config -> config.getName().equals("")).map(config -> config.getSubContainers()).orElse(List.of(configX));

        adcHwUnits = configSet.getSubContainers().stream()
            .map(expandFunc)
            .flatMap(List::stream)
            .collect(Collectors.toList());
        adcHwUnits.stream().forEach(config -> System.out.println("test22: " + config.getName()));

        adcHwUnits = configSet.getSubContainers().stream()
            .map(x -> {
                if (x.getName().equals(""))
                    return x.getSubContainers();
                else
                    return List.of(x);
            })
            .flatMap(List::stream)
            .collect(Collectors.toList());
        adcHwUnits.stream().forEach(config -> System.out.println("test23: " + config.getName()));

    }

    public static ParamConfigContainerConfig buildAdcGroup(ParamConfigContainerConfig mcuConfig) {
        
        /* ECUC definition */
        ModuleDef  module = new ModuleDef("");
        module.setName("Adc"); 
        ParamConfContainerDef configSet = new ParamConfContainerDef("");
        configSet.setName("AdcConfigSet");
        ParamConfContainerDef adcGeneral = new ParamConfContainerDef("");
        adcGeneral.setName("AdcGeneral");
        ParamConfContainerDef adcHwUnit = new ParamConfContainerDef("");
        adcHwUnit.setName("AdcHwUnit");
        ParamConfContainerDef group = new ParamConfContainerDef("");
        group.setName("AdcGroup");
        ParamConfContainerDef channel = new ParamConfContainerDef("");
        channel.setName("AdcChannel");
        
        channel.setAttribute(new MultiplicityAttr(1,16, false));
        group.setAttribute(new MultiplicityAttr(1,6, false));
        adcHwUnit.setAttribute(new MultiplicityAttr(1,6, false));
        
        ReferenceDef adcHwExtTrigSelect = new ReferenceDef("");
        adcHwExtTrigSelect.setName("AdcHwExtTrigSelect");
        group.putReference(adcHwExtTrigSelect);

        ReferenceDef groupDefinition = new ReferenceDef("");
        groupDefinition.setName("AdcGroupDefinition");
        group.putReference(groupDefinition);

        ParameterDef adcHwUnitId = new ParameterDef("");
        adcHwUnitId.setName("AdcHwUnitId");
        adcHwUnit.putParam(adcHwUnitId);
        ParameterDef adcSyncConvMode = new ParameterDef();
        adcSyncConvMode.setName("AdcSyncConvMode");
        adcSyncConvMode.setAttribute(MultiplicityAttr.OPTIONAL_ONE);
        adcHwUnit.putParam(adcSyncConvMode);

        ParameterDef adcChannelId = new ParameterDef();
        adcChannelId.setName("AdcChannelId");

        ParameterDef adcChannelSyncConvEnable = new ParameterDef();
        adcChannelSyncConvEnable.setName("AdcChannelSyncConvEnable");
        adcChannelSyncConvEnable.setAttribute(MultiplicityAttr.OPTIONAL_ONE);
        ParameterDef adcAnChannelNum = new ParameterDef();
        adcAnChannelNum.setName("AdcAnChannelNum");

        channel.putParam(adcChannelId);
        channel.putParam(adcChannelSyncConvEnable);
        channel.putParam(adcAnChannelNum);

        
        ParameterDef notificationParameter = new ParameterDef();
        notificationParameter.setName("AdcNotification");
        notificationParameter.setAttribute(MultiplicityAttr.OPTIONAL_ONE);
        ParameterDef adcGroupId = new ParameterDef();
        adcGroupId.setName("AdcGroupId");

        ParameterDef adcGroupTriggSrc = new ParameterDef();
        adcGroupTriggSrc.setName("AdcGroupTriggSrc");
        ParameterDef adcHwTrigSignal = new ParameterDef();
        adcHwTrigSignal.setName("AdcHwTrigSignal");
        adcHwTrigSignal.setAttribute(MultiplicityAttr.OPTIONAL_ONE);
        ParameterDef adcGroupRequestSource = new ParameterDef();
        adcGroupRequestSource.setName("AdcGroupRequestSource");
        ParameterDef adcGroupConversionMode = new ParameterDef();
        adcGroupConversionMode.setName("AdcGroupConversionMode");
        ParameterDef adcGroupPriority = new ParameterDef();
        adcGroupPriority.setName("AdcGroupPriority");
        ParameterDef adcStreamingBufferMode = new ParameterDef();
        adcStreamingBufferMode.setName("AdcStreamingBufferMode");
        group.putParam(adcGroupId);
        group.putParam(notificationParameter);
        group.putParam(adcGroupTriggSrc);
        group.putParam(adcHwTrigSignal);
        group.putParam(adcGroupRequestSource);
        group.putParam(adcGroupConversionMode);
        group.putParam(adcGroupPriority);
        group.putParam(adcStreamingBufferMode);

        adcHwUnit.putSubContainer(group);
        adcHwUnit.putSubContainer(channel);

        configSet.putSubContainer(adcHwUnit);
        module.putSubContainer(configSet);
        module.putSubContainer(adcGeneral);

        ParameterDef adcHwTriggerApi = new ParameterDef();
        adcHwTriggerApi.setName("AdcHwTriggerApi");
        ParameterDef adcSyncConvEnable = new ParameterDef();
        adcSyncConvEnable.setName("AdcSyncConvEnable");
        adcSyncConvEnable.setAttribute(MultiplicityAttr.OPTIONAL_ONE);
        ParameterDef adcGrpNotifCapability = new ParameterDef();
        adcGrpNotifCapability.setName("AdcGrpNotifCapability");

        ParameterDef adcPriorityImplementation = new ParameterDef();
        adcPriorityImplementation.setName("AdcPriorityImplementation");
        adcGeneral.putParam(adcHwTriggerApi);
        adcGeneral.putParam(adcSyncConvEnable);
        adcGeneral.putParam(adcGrpNotifCapability);
        adcGeneral.putParam(adcPriorityImplementation);

        /* ECUC configuration */
        ParamConfigContainerConfig module1 = new ParamConfigContainerConfig("Adc", configSet);

        ParamConfigContainerConfig adcGeneral1 = new ParamConfigContainerConfig("AdcGeneral", adcGeneral);

        ParamConfigContainerConfig configSet1 = new ParamConfigContainerConfig("AdcConfigSet", configSet);
        ParamConfigContainerConfig adcHwUnit1 = new ParamConfigContainerConfig("HWTrigDemo", adcHwUnit);
        ParamConfigContainerConfig adcHwUnit2 = new ParamConfigContainerConfig("SWTrigDemo", adcHwUnit);
        ConfigNodeGroup adcHwUnitGroup = new ConfigNodeGroup(adcHwUnit);
        adcHwUnitGroup.put(adcHwUnit1);
        adcHwUnitGroup.put(adcHwUnit2);
        configSet1.put(adcHwUnitGroup);
        module1.put(configSet1);
        module1.put(adcGeneral1);

        
        adcGeneral1.putParam(new ParameterValue("true", adcHwTriggerApi));
        adcGeneral1.putParam(new ParameterValue("true", adcSyncConvEnable));
        adcGeneral1.putParam(new ParameterValue("true", adcGrpNotifCapability));
        adcGeneral1.putParam(new ParameterValue("ADC_PRIORITY_HW_SW", adcPriorityImplementation));
        
        ParameterValue adcChannelId1 = new ParameterValue("1", adcChannelId);
        ParameterValue adcChannelId2 = new ParameterValue("2", adcChannelId);
        ParameterValue adcChannelId3 = new ParameterValue("3", adcChannelId);
        ParameterValue adcChannelId4 = new ParameterValue("4", adcChannelId);
        ParameterValue adcChannelId5 = new ParameterValue("5", adcChannelId);
        ParameterValue adcChannelId6 = new ParameterValue("6", adcChannelId);
        ParameterValue adcChannelId7 = new ParameterValue("7", adcChannelId);

        ParamConfigContainerConfig adcChannel1 = new ParamConfigContainerConfig("AN0", channel);
        ParamConfigContainerConfig adcChannel2 = new ParamConfigContainerConfig("AN1", channel);
        ParamConfigContainerConfig adcChannel3 = new ParamConfigContainerConfig("AN2", channel);
        ParamConfigContainerConfig adcChannel4 = new ParamConfigContainerConfig("AN3", channel);
        ParamConfigContainerConfig adcChannel5 = new ParamConfigContainerConfig("AN4", channel);
        ParamConfigContainerConfig adcChannel6 = new ParamConfigContainerConfig("AN5", channel);
        ParamConfigContainerConfig adcChannel7 = new ParamConfigContainerConfig("AN6", channel);
        adcChannel1.putParam(adcChannelId1);
        adcChannel2.putParam(adcChannelId2);
        adcChannel3.putParam(adcChannelId3);
        adcChannel4.putParam(adcChannelId4);
        adcChannel5.putParam(adcChannelId5);
        adcChannel6.putParam(adcChannelId6);
        adcChannel7.putParam(adcChannelId7);

        adcChannel1.putParam(new ParameterValue("false", adcChannelSyncConvEnable));
        adcChannel2.putParam(new ParameterValue("false", adcChannelSyncConvEnable));
        adcChannel3.putParam(new ParameterValue("false", adcChannelSyncConvEnable));
        adcChannel4.putParam(new ParameterValue("false", adcChannelSyncConvEnable));
        adcChannel5.putParam(new ParameterValue("false", adcChannelSyncConvEnable));
        adcChannel6.putParam(new ParameterValue("false", adcChannelSyncConvEnable));
        adcChannel7.putParam(new ParameterValue("false", adcChannelSyncConvEnable));

        adcChannel1.putParam(new ParameterValue("AN0", adcAnChannelNum));
        adcChannel2.putParam(new ParameterValue("AN1", adcAnChannelNum));
        adcChannel3.putParam(new ParameterValue("AN2", adcAnChannelNum));
        adcChannel4.putParam(new ParameterValue("AN3", adcAnChannelNum));
        adcChannel5.putParam(new ParameterValue("AN4", adcAnChannelNum));
        adcChannel6.putParam(new ParameterValue("AN5", adcAnChannelNum));
        adcChannel7.putParam(new ParameterValue("AN6", adcAnChannelNum));
        
        
        ParamConfigContainerConfig group1 = new ParamConfigContainerConfig("GroupHwTrig", group);
        ParamConfigContainerConfig group2 = new ParamConfigContainerConfig("GroupHwResultAccumulation", group);
        ParamConfigContainerConfig group3 = new ParamConfigContainerConfig("GroupContinuous", group);
        ParamConfigContainerConfig group4 = new ParamConfigContainerConfig("GroupHwTrigStreaming", group);
        ConfigNodeGroup groupNodeList1 = new ConfigNodeGroup(group);
        groupNodeList1.put(group1);
        groupNodeList1.put(group2);
        groupNodeList1.put(group4);

        ConfigNodeGroup groupNodeList2 = new ConfigNodeGroup(group);
        groupNodeList2.put(group3);
        
        adcHwUnit1.put(groupNodeList1);
        ConfigNodeGroup channelNodeList1 = new ConfigNodeGroup(channel);
        channelNodeList1.put(adcChannel1);
        channelNodeList1.put(adcChannel2);
        channelNodeList1.put(adcChannel3);
        channelNodeList1.put(adcChannel4);
        channelNodeList1.put(adcChannel5);
        channelNodeList1.put(adcChannel6);
        channelNodeList1.put(adcChannel7);

        adcHwUnit1.put(channelNodeList1);
        
        adcHwUnit2.put(groupNodeList2);

        ParameterValue adcHwUnitId1 = new ParameterValue("SARADC0", adcHwUnitId);
        ParameterValue adcHwUnitId2 = new ParameterValue("SARADC2", adcHwUnitId);
        ParameterValue adcSyncConvMode1 = new ParameterValue("ADC_STANDALONE", adcSyncConvMode);
        ParameterValue adcSyncConvMode2 = new ParameterValue("ADC_SYNC_CONV_MASTER", adcSyncConvMode);

        adcHwUnit1.putParam(adcHwUnitId1);
        adcHwUnit2.putParam(adcHwUnitId2);
        adcHwUnit1.putParam(adcSyncConvMode1);
        adcHwUnit2.putParam(adcSyncConvMode2);

        ParameterValue notify1 = new ParameterValue("AdcDemo_Adc0HwTrigNotif", notificationParameter);
        ParameterValue notify2 = new ParameterValue("AdcDemo_Adc0HwTrigRsltAccumNotif", notificationParameter);
        ParameterValue notify3 = new ParameterValue("AdcDemo_Adc2ContinuousNotif", notificationParameter);
        ParameterValue notify4 = new ParameterValue("", notificationParameter);

        group1.putParam(notify1);
        group2.putParam(notify2);
        group3.putParam(notify3);
        group4.putParam(notify4);

        group1.putParam(new ParameterValue("ADC_TRIGG_SRC_SW", adcGroupTriggSrc));
        group2.putParam(new ParameterValue("ADC_TRIGG_SRC_HW", adcGroupTriggSrc));
        group3.putParam(new ParameterValue("ADC_TRIGG_SRC_SW", adcGroupTriggSrc));
        group4.putParam(new ParameterValue("ADC_TRIGG_SRC_SW", adcGroupTriggSrc));

        group1.putParam(new ParameterValue("ADC_HW_TRIG_BOTH_EDGES", adcHwTrigSignal));  //"" means not exist.
        group2.putParam(new ParameterValue("ADC_HW_TRIG_RISING_EDGE", adcHwTrigSignal));
        group3.putParam(new ParameterValue("ADC_HW_TRIG_FALLING_EDGE", adcHwTrigSignal));
        group4.putParam(new ParameterValue("ADC_HW_TRIG_FALLING_EDGE", adcHwTrigSignal));

        group1.putParam(new ParameterValue("REQUESTSOURCE_QUEUE0", adcGroupRequestSource));
        group2.putParam(new ParameterValue("REQUESTSOURCE_QUEUE1", adcGroupRequestSource));
        group3.putParam(new ParameterValue("REQUESTSOURCE_QUEUE2", adcGroupRequestSource));
        group4.putParam(new ParameterValue("REQUESTSOURCE_QUEUE0", adcGroupRequestSource));

        group1.putParam(new ParameterValue("ADC_CONV_MODE_ONESHOT", adcGroupConversionMode));
        group2.putParam(new ParameterValue("ADC_CONV_MODE_ONESHOT", adcGroupConversionMode));
        group3.putParam(new ParameterValue("ADC_CONV_MODE_ONESHOT", adcGroupConversionMode));
        group4.putParam(new ParameterValue("ADC_CONV_MODE_ONESHOT", adcGroupConversionMode));
        
        group1.putParam(new ParameterValue("1", adcGroupPriority));
        group2.putParam(new ParameterValue("2", adcGroupPriority));
        group3.putParam(new ParameterValue("3", adcGroupPriority));
        group4.putParam(new ParameterValue("4", adcGroupPriority));

        
        group1.putParam(new ParameterValue("ADC_STREAM_BUFFER_CIRCULAR", adcStreamingBufferMode));
        group2.putParam(new ParameterValue("ADC_STREAM_BUFFER_CIRCULAR", adcStreamingBufferMode));
        group3.putParam(new ParameterValue("ADC_STREAM_BUFFER_CIRCULAR", adcStreamingBufferMode));
        group4.putParam(new ParameterValue("ADC_STREAM_BUFFER_CIRCULAR", adcStreamingBufferMode));

        ReferenceConfig groupDefinition1 = new ReferenceConfig(adcChannel1, groupDefinition);
        ReferenceConfig groupDefinition2 = new ReferenceConfig(adcChannel2, groupDefinition);
        ReferenceConfig groupDefinition3 = new ReferenceConfig(adcChannel3, groupDefinition);
        ReferenceConfig groupDefinition4 = new ReferenceConfig(adcChannel4, groupDefinition);
        ReferenceConfig groupDefinition5 = new ReferenceConfig(adcChannel5, groupDefinition);
        ReferenceConfig groupDefinition6 = new ReferenceConfig(adcChannel6, groupDefinition);
        ReferenceConfig groupDefinition7 = new ReferenceConfig(adcChannel7, groupDefinition);
        group1.put(groupDefinition1);
        group1.put(groupDefinition2);
        group1.put(groupDefinition3);
        group1.put(groupDefinition4);
        group1.put(groupDefinition5);
        group1.put(groupDefinition6);
        group1.put(groupDefinition7);

        group4.put(new ReferenceConfig(adcChannel2, groupDefinition));
        group4.put(new ReferenceConfig(adcChannel4, groupDefinition));
        group4.put(new ReferenceConfig(adcChannel6, groupDefinition));

        group4.putParam(new ParameterValue("1", adcGroupId));
        group3.putParam(new ParameterValue("64", adcGroupId));
        group2.putParam(new ParameterValue("2", adcGroupId));
        group1.putParam(new ParameterValue("0", adcGroupId));

        ParamConfigContainerConfig gtmTriggerChannel0 = mcuConfig.getSingle("GtmConfiguration")
                                                                .getSingle("GtmTrigger")
                                                                .get("GtmTriggerGroup").get(0)
                                                                .get("GtmTriggerChannel").get(0);

        group1.put(new ReferenceConfig(gtmTriggerChannel0, adcHwExtTrigSelect));
        group2.put(new ReferenceConfig(gtmTriggerChannel0, adcHwExtTrigSelect));
        group3.put(new ReferenceConfig(gtmTriggerChannel0, adcHwExtTrigSelect));
        group4.put(new ReferenceConfig(gtmTriggerChannel0, adcHwExtTrigSelect));
        //test 

        return module1;
    }

    public static ParamConfigContainerConfig buildMcuGroup() {
        /* ECUC definition */
        ParamConfContainerDef configSet = new ParamConfContainerDef("");
        configSet.setName("McuConfigSet");
        ParamConfContainerDef gtmConfiguration = new ParamConfContainerDef("");
        gtmConfiguration.setName("GtmConfiguration");
        ParamConfContainerDef gtmTrigger = new ParamConfContainerDef("");
        gtmTrigger.setName("GtmTrigger");
        ParamConfContainerDef gtmTriggerGroup = new ParamConfContainerDef("");
        gtmTriggerGroup.setName("GtmTriggerGroup");
        ParamConfContainerDef gtmTriggerChannel = new ParamConfContainerDef("");
        gtmTriggerChannel.setName("GtmTriggerChannel");

        configSet.putSubContainer(gtmConfiguration);
        gtmConfiguration.putSubContainer(gtmTrigger);
        gtmTrigger.putSubContainer(gtmTriggerGroup);
        gtmTriggerGroup.putSubContainer(gtmTriggerChannel);


        /* ECUC configuration */
        ParamConfigContainerConfig configSet0 = new ParamConfigContainerConfig("Mcu", configSet);
        ParamConfigContainerConfig gtmConfiguration0 = new ParamConfigContainerConfig("GtmConfiguration_0", gtmConfiguration);
        ParamConfigContainerConfig gtmTrigger0 = new ParamConfigContainerConfig("GtmTrigger_0", gtmTrigger);
        ParamConfigContainerConfig gtmTriggerGroup0 = new ParamConfigContainerConfig("GtmTriggerGroup_0", gtmTriggerGroup);
        ParamConfigContainerConfig gtmTriggerChannel0 = new ParamConfigContainerConfig("GtmTriggerChannel_0", gtmTriggerChannel);

        ConfigNodeGroup groupNodeList0 = new ConfigNodeGroup(gtmTriggerGroup);
        groupNodeList0.put(gtmTriggerGroup0);

        ConfigNodeGroup gtmTriggerChannelNodelist0 = new ConfigNodeGroup(gtmTriggerChannel);
        gtmTriggerChannelNodelist0.put(gtmTriggerChannel0);

        configSet0.put(gtmConfiguration0);
        gtmConfiguration0.put(gtmTrigger0);
        gtmTrigger0.put(groupNodeList0);
        gtmTriggerGroup0.put(gtmTriggerChannelNodelist0);

        return configSet0;
    }
}
