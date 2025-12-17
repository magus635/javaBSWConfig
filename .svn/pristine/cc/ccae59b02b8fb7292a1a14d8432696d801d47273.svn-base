package com.tongxin.swtools.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AdcUtil {

    public static List<Integer> filterCores(IContext context) {
        ParamConfigContainerConfig configSet = context.getModule("Adc");

        List<Integer> list = new ArrayList<>();
        list.add(0);
        list.add(1);
    
        return list;
    }

    //[!IF "$AdcGrpNotifEnSta = 'true'"!]
    //  [!LOOP "AdcConfigSet/AdcHwUnit/*/AdcGroup/*"!]
    //    [!IF "node:exists(./AdcNotification)"!]
    public static List<ParamConfigContainerConfig> filterNotifications(IContext context) {
        ParamConfigContainerConfig configSet = context.getModule("Adc").getSingle("AdcConfigSet");

        /* stream API to filter like xpath */
        List<ParamConfigContainerConfig> adcGroups = configSet.getSubContainers().stream()   //children
            .filter(config -> config.getDef().getName().equals("AdcHwUnit"))
            .map(config -> config.getSubContainers()).flatMap(List::stream)     // children
            .filter(config -> config.getDef().getName().equals("AdcGroup"))
            .filter(config -> config.getParam("AdcNotification") != null 
                    && config.getParam("AdcNotification").getValue() != "")
            .collect(Collectors.toList());
        
        adcGroups.stream().forEach(config -> System.out.println("filterNotifications: " + config.getName()));

        return adcGroups;
    }

    public static List<ParamConfigContainerConfig> filterAdcHwUnit(IContext context, int coreIndex) {
        ParamConfigContainerConfig configSet = context.getModule("Adc").getSingle("AdcConfigSet");
        List<String> core0 =  Arrays.asList("HWTrigDemo");
        List<String> core1 =  Arrays.asList("SWTrigDemo");
        List<List<String>> adcs = Arrays.asList(core0, core1);

        /* stream API to filter like xpath */
        List<ParamConfigContainerConfig> adcHwUnits = configSet.getSubContainers().stream()   //children
            .filter(config -> config.getDef().getName().equals("AdcHwUnit"))
            .filter(config -> adcs.get(coreIndex).contains(config.getName()))
            .collect(Collectors.toList());
        
        adcHwUnits.stream().forEach(config -> System.out.println("filterAdcHwUnit: " + config.getName()));

        return adcHwUnits;
    }

    public static List<ParamConfigContainerConfig> filterGroups(ParamConfigContainerConfig adcHwUnit) {
        Comparator<ParamConfigContainerConfig> comparator = (x, y) -> {
            var o1 = Integer.parseInt(x.getParam("AdcGroupId").getValue());
            var o2 = Integer.parseInt(y.getParam("AdcGroupId").getValue());
            return o1-o2;
        };

        /* stream API to filter like xpath */
        List<ParamConfigContainerConfig> adcGroups = adcHwUnit.getSubContainers().stream()   //children
            .filter(config -> config.getDef().getName().equals("AdcGroup"))
            .sorted(comparator)
            .collect(Collectors.toList());
        
            adcGroups.stream().forEach(config -> System.out.println("filterGroups: " + config.getName()));

        return adcGroups;
    }

    public static int calculateMask(ParamConfigContainerConfig group) {
        int mask = 0;
        String[] adc0 =  new String[]{"AN0","AN1","AN2","AN3","AN4","AN5","AN6","AN7","AN43"};
        List<String> adc0List = Arrays.asList(adc0);
        for(ParamConfigContainerConfig groupDef : group.get("AdcGroupDefinition")) {
            String refChannelName = groupDef.getValueRef().getParam("AdcAnChannelNum").getValue();
            int index = adc0List.indexOf(refChannelName);
            mask |= (1 << index);
        }

        return mask;
    }
}
