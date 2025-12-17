package com.tongxin.swtools
import java.util.List
import java.util.stream.Collectors
import com.tongxin.swtools.model.ParamConfigContainerConfig
import com.tongxin.swtools.model.AdcUtil
import com.tongxin.swtools.model.IContext

class OsCodeGenerator {
    def String structCopyright(String filename, String peripheral) {
        '''
            /***************************************************************************************************
            *
            ****************************************************************************************************/
            /***************************************************************************************************
            *   FileName             : «filename»
            *
            *   Platform             : AUTOSAR
            *
            *   BSW Module           : «peripheral»
            *
            *   brief                : xxx
            *
            *   Autosar Version      : R23-11
            * 
            *   Build Version        : Cortex-R52/THA6206
            *
            *    Copyright (c) @#
            *   All Rights Reserved.
            *
            ****************************************************************************************************/
        '''
    }

    def String structRevisionControlHistory() {
        '''
            /****************************************************************************************************
            **                          Revision Control History                                               **
            ****************************************************************************************************/
            /*
            *  -------------------------------------------------------------------------------------------------
            *  Version    Date           Author(ID)      SVN_Version         Description
            *  -------------------------------------------------------------------------------------------------
            *  V0.0.1   22-May-2024    zhangtr(30011)                        Initial Version
            *
            ****************************************************************************************************/
        '''
    }

    def static String structExternalFunctionDeclarations(ParamConfigContainerConfig group) {
        val notification = group.getParam("AdcNotification")
        val adcHwUnit = group.getGroup().getParent()
        '''
        /* «adcHwUnit.getName()»/«group.getName()» notification function declaration */
        extern void «notification.getValue()»(void);
        '''
    }

    def static String structGroupDefType(int UnitId, ParamConfigContainerConfig adcHwUnit, ParamConfigContainerConfig group) {
        val adcGroupDefinition = group.get("AdcGroupDefinition")
        val TotalAdcGroupDef = adcGroupDefinition.size()
        '''
        static const Adc_GroupDefType Adc_ChsInHwUnit«UnitId»«group.getName()»[«TotalAdcGroupDef+1»] =
        {
            /* Total number of channels assigned to the group '«group.getName()»' of HwUnit«UnitId» */
            «TotalAdcGroupDef»U,
            
            /* The channels assigned to the group '«group.getName()»' of HwUnit«UnitId» */
            «FOR groupDef : adcGroupDefinition SEPARATOR ','»
            «groupDef.getValueRef().getParam("AdcChannelId").getValue()»U
            «ENDFOR»
        };
        '''
    }

    def static String structGatingTriggerConfig(int UnitId, ParamConfigContainerConfig adcHwUnit, ParamConfigContainerConfig group) {
        val adcGroupDefinition = group.get("AdcGroupDefinition")
        val TotalAdcGroupDef = adcGroupDefinition.size()
        val adcGroupId = group.getParam("AdcGroupId").getValue()
        val adcHwTrigSignal = group.getParam("AdcHwTrigSignal").fallback("ADC_HW_TRIG_RISING_EDGE")
        //[!"node:ref(./AdcHwExtTrigSelect)/../../@index"!]
        val gtmTriggerGroup = group.getSingle("AdcHwExtTrigSelect").getValueRef().getGroup().getParent().getIndex();
        '''
        /* HW trigger configuration parameters for «group.getName()»: channel «adcGroupId» */
        static const Saradc_GatingTriggerConfig Adc_HwUnit«UnitId»Group«adcGroupId»HwTrigConfig = 
        {
            /* Gating source */
            SARADC_GATINGSOURCE_GTM_TRIGGER«gtmTriggerGroup»,
            /* Trigger source */
            SARADC_TRIGGERSOURCE_GTM_TRIGGER«gtmTriggerGroup»,
            /* Start conversion after HW trigger request occurs */
            SARADC_GATINGMODE_ALWAYS,
            /* Trigger signal edge */
            (Saradc_TriggerMode)«adcHwTrigSignal»,
            /* Not used timer trigger */
            {
                FALSE,
                0U,
                SARADC_TIMERMODE_STOP
            }
        };
        '''
    }

    def static String structGroupCfgType(IContext context, ParamConfigContainerConfig adcHwUnit) {

        val UnitId = Integer.parseInt(adcHwUnit.getParam("AdcHwUnitId").getValue().replaceAll("[^0-9]", ""))
        val adcSyncConvEnable = context.getModule("Adc").getSingle("AdcGeneral").checkParameterValue("AdcSyncConvEnable", "true")
        val adcGrpNotifCapability = context.getModule("Adc").getSingle("AdcGeneral").checkParameterValue("AdcGrpNotifCapability", "true")
        val AdcHwTrigApiEnSta = context.getModule("Adc").getSingle("AdcGeneral").checkParameterValue("AdcHwTriggerApi", "true")
        val adcPriorityImplementation = context.getModule("Adc").getSingle("AdcGeneral").getParam("AdcPriorityImplementation").getValue()
        '''
            /* ADC HwUnit«UnitId» Group configuration */
            static const Adc_GroupCfgType Adc_HwUnit«UnitId»GrpCfg[ADC_CFG_GROUPS_HWUNIT_ADC«UnitId»] =
            {
                «FOR group : AdcUtil.filterGroups(adcHwUnit) SEPARATOR ','»
                «val isSyncChExistsFlg = group.get("AdcGroupDefinition").stream().anyMatch([groupDef | groupDef.getValueRef().getParam("AdcChannelSyncConvEnable").getValue() == "true"])»
                /* Group '«group.getName()»' */
                {
                    «IF adcSyncConvEnable == true»
                    «IF isSyncChExistsFlg == true»
                    /* Exists at least a sync channel under this group */
                    TRUE,
                    «ELSE»
                    /* No sync channel enable under this group */
                    FALSE,
                    «ENDIF»
                    «ENDIF»
                    /* Number of ADC values to be acquired in streaming access mode */
                    1U,   //TBD
                    /* Internal channel mask from group definition - derived from the tool */
                    (uint16)0x«Integer.toHexString(AdcUtil.calculateMask(group))»,
                    /* Notification function pointer */
                    «IF adcGrpNotifCapability == true»
                    «group.getParam("AdcNotification").fallback("NULL_PTR")»,
                    «ENDIF»
                    /* Assignment of channels to a channel group */
                    /* First element is the number of configured channels in the group */
                    /* From Second element will give the channel ID */
                    &Adc_ChsInHwUnit«UnitId»«group.getName()»[0U],
                    «IF AdcHwTrigApiEnSta == true»
                    «IF group.getParam("AdcGroupTriggSrc").getValue() == "ADC_TRIGG_SRC_SW"»
                    /* SW trigger */
                    NULL_PTR, 
                    «ELSE»
                    /* Pointer to the HW trigger configuration parameters */
                    &Adc_HwUnit«UnitId»Group«group.getParam("AdcGroupId").getValue()»HwTrigConfig,
                    «ENDIF»
                    «ENDIF»
                    /* Disable result accumulation mode */
                    0U,
                    /* Group trigger source: SW or HW */
                    «group.getParam("AdcGroupTriggSrc").getValue()»,
                    /* Group request queue: RS0 - RS2 */
                    SARADC_«group.getParam("AdcGroupRequestSource").getValue()»,
                    /* Group conversion mode */
                    «group.getParam("AdcGroupConversionMode").getValue()»,
                    /* Buffer mode type - Configure streaming buffer as "linear buffer" or "ring buffer" */
                    «group.getParam("AdcStreamingBufferMode").getValue()»,
                    «IF group.getParam("AdcGroupTriggSrc").getValue() == "ADC_TRIGG_SRC_SW"»
                    «IF adcPriorityImplementation == "ADC_PRIORITY_HW_SW"»
                    /* Priority level of the group */
                    «group.getParam("AdcGroupPriority").getValue()»U
                    «ENDIF»
                    «ELSE»
                    «IF adcPriorityImplementation == "ADC_PRIORITY_HW_SW"»
                    /* Priority level of the group */
                    0U
                    «ENDIF»
                    «ENDIF»
                }
                «ENDFOR»
            };
        '''
    }

    def String structPrivateConstantDefinitions() {
        '''
        '''
    }

    def String structGlobalConstantDefinitions() {
        '''
        '''
    }

    def String osHeader(IContext context) {
        val modelName = "Os"
        val modelNameUpperCase = modelName.toUpperCase()
        val module = context.getModule("Os")
        '''
            «structCopyright("Os_application_Cfg.h", "Os")»

            «structRevisionControlHistory()»
            #ifndef OS_APPLICATION_CFG_H_
            #define OS_APPLICATION_CFG_H_
            /***************************************************************************************************
             *                               Include
            ***************************************************************************************************/

            /****************************************************************************************************
            **                          Global Macro Definitions                                               **
            ****************************************************************************************************/

            /* This brief the object,application,counter ID mask. */
            #define OBJECTID_MASK                        ((uint32)0x0000FFFF)
            #define APPLICATIONID_MASK                   ((uint32)0x00FF0000)
            #define COUNTERID_MASK                       ((uint32)0xFF000000)
            #define COREID_MASK                          ((uint32)0xFF000000)
            /* This brief the os used application modes */
            #define DONOTCARE                   ((AppModeType)0x00000000)
            #define OSDEFAULTAPPMODE            ((AppModeType)0x00000001)
            #define OSALLRUNNINGMODE            ((AppModeType)0xFFFFFFFF)
            #define APPLICATION_COUNTER_INVALID_ID_MASK      ((uint32)0xFF000000)

            «FOR appMode : module.get("OsAppMode")»
            #define «appMode.getName().toUpperCase()»         ((AppModeType)«String.format("0x%08X", 1 << (appMode.getIndex()+1))»)
            «ENDFOR»

            #define OS_APPLICATION_TOTAL_NUM                 ((uint32)«module.get("OsApplication").size()»)
            #define INVALID_OSAPPLICATION                    ((uint32)«module.get("OsApplication").size()»)

            «FOR application : module.get("OsApplication")»
            #define APPLICATION«application.getIndex()»_OBJECT_START_NUMBER         ((uint32)0)
            #define APPLICATION0_OBJECTCOUNT_NUMBER          ((uint32)30)
            #define CORE0_ID_MASK                            ((uint32)0x00000000)
            #define APPLICATION0_ID_MASK                     ((uint32)0x00000000)
            #define APPLICATION0_ALARM_SCHEDULETABLE_NUMBER  ((uint32)6)
            «ENDFOR»

            #endif /* OS_APPLICATION_CFG_H_ */
            /****************************************************************************************************
            **     End of File: Os_application_Cfg.h                                                           **
            ****************************************************************************************************/

        '''
    }

    def String osCode(IContext context) {
        val modelName = "Os"
        val modelNameUpperCase = modelName.toUpperCase()
        val AdcHwTrigApiEnSta = context.getModule("Os").getSingle("AdcGeneral").checkParameterValue("AdcHwTriggerApi", "true")
        '''
            «structCopyright("Os_application_Cfg.h", "OS")»

            «structRevisionControlHistory()»
            /***************************************************************************************************
             *                               Include
            ***************************************************************************************************/
            #include "«modelName».h"

            /****************************************************************************************************
            **                          External Function Declarations                                         **
            ****************************************************************************************************/
            «AdcUtil.filterNotifications(context).stream().map[structExternalFunctionDeclarations].collect(Collectors.joining(""))»

            /****************************************************************************************************
            **                          Private Variable Definitions                                           **
            ****************************************************************************************************/

            /****************************************************************************************************
            **                          Global Variable Definitions                                            **
            ****************************************************************************************************/
            
            /****************************************************************************************************
            **                          Private Constant Definitions                                           **
            ****************************************************************************************************/
            
            «FOR coreIndex : AdcUtil.filterCores(context)»
            /* Configuration informations which mapped to Core«coreIndex» */
            #define «modelNameUpperCase»_START_SEC_CONFIG_DATA_QM_CORE«coreIndex»_UNSPECIFIED
            #include "«modelName»_MemMap.h"

            «FOR adcHwUnit : AdcUtil.filterAdcHwUnit(context, coreIndex)»
            «val UnitId = adcHwUnit.getParam("AdcHwUnitId").getValue().replaceAll("[^0-9]", "")»
            /* ADC«UnitId» Group "«adcHwUnit.getName()»" configuration */
            «AdcUtil.filterGroups(adcHwUnit).stream().map[ x | structGroupDefType(Integer.parseInt(UnitId), x.getGroup().getParent(), x)].collect(Collectors.joining(""))»

            /* ADC Groups are arranged in the order of their trigger type ( HW/SW ) and 
            request sources (RS0 .. RS2) starting from SW trigger RS0 to SW trigger 
            RS2 and then HW trigger RS0 to HW trigger RS2. */
            «IF AdcHwTrigApiEnSta == true»
            «AdcUtil.filterGroups(adcHwUnit).stream()
            .filter[x | x.checkParameterValue("AdcGroupTriggSrc", "ADC_TRIGG_SRC_HW")]
            .map[ x | structGatingTriggerConfig(Integer.parseInt(UnitId), x.getGroup().getParent(), x)]
            .collect(Collectors.joining(""))»
            «ENDIF»
            «structGroupCfgType(context, adcHwUnit)»
            #define «modelNameUpperCase»_STOP_SEC_CONFIG_DATA_QM_CORE«coreIndex»_UNSPECIFIED
            #include "«modelName»_MemMap.h"
            «ENDFOR»
            «ENDFOR»
            /****************************************************************************************************
            **                          Global Constant Definitions                                            **
            ****************************************************************************************************/
            #define «modelNameUpperCase»_START_SEC_CONFIG_DATA_QM_GLOBAL_UNSPECIFIED
            #include "«modelName»_MemMap.h"

            «structGlobalConstantDefinitions()»

            #define «modelNameUpperCase»_STOP_SEC_CONFIG_DATA_QM_GLOBAL_UNSPECIFIED
            #include "«modelName»_MemMap.h"

            /****************************************************************************************************
            **                          End of File                                                            **
            ****************************************************************************************************/
        '''
    }

    def String x() {
        'hello'
    }
    
    def String y() {
        System.out.println(5);
        return "aa"
    }
  
  def String first(List<String> elements) {
    elements.get(0)
  }

}