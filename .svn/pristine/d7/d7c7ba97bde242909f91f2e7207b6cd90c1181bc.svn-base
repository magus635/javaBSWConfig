package com.tongxin.swtools;

import com.tongxin.swtools.model.AdcUtil;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ParamConfigContainerConfig;
import com.tongxin.swtools.model.ParameterValue;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.eclipse.xtend2.lib.StringConcatenation;

@SuppressWarnings("all")
public class OsCodeGenerator {
  public String structCopyright(final String filename, final String peripheral) {
    StringConcatenation _builder = new StringConcatenation();
    _builder.append("/***************************************************************************************************");
    _builder.newLine();
    _builder.append("*");
    _builder.newLine();
    _builder.append("****************************************************************************************************/");
    _builder.newLine();
    _builder.append("/***************************************************************************************************");
    _builder.newLine();
    _builder.append("*   FileName             : ");
    _builder.append(filename);
    _builder.newLineIfNotEmpty();
    _builder.append("*");
    _builder.newLine();
    _builder.append("*   Platform             : AUTOSAR");
    _builder.newLine();
    _builder.append("*");
    _builder.newLine();
    _builder.append("*   BSW Module           : ");
    _builder.append(peripheral);
    _builder.newLineIfNotEmpty();
    _builder.append("*");
    _builder.newLine();
    _builder.append("*   brief                : xxx");
    _builder.newLine();
    _builder.append("*");
    _builder.newLine();
    _builder.append("*   Autosar Version      : R23-11");
    _builder.newLine();
    _builder.append("* ");
    _builder.newLine();
    _builder.append("*   Build Version        : Cortex-R52/THA6206");
    _builder.newLine();
    _builder.append("*");
    _builder.newLine();
    _builder.append("*    Copyright (c) @#");
    _builder.newLine();
    _builder.append("*   All Rights Reserved.");
    _builder.newLine();
    _builder.append("*");
    _builder.newLine();
    _builder.append("****************************************************************************************************/");
    _builder.newLine();
    return _builder.toString();
  }

  public String structRevisionControlHistory() {
    StringConcatenation _builder = new StringConcatenation();
    _builder.append("/****************************************************************************************************");
    _builder.newLine();
    _builder.append("**                          Revision Control History                                               **");
    _builder.newLine();
    _builder.append("****************************************************************************************************/");
    _builder.newLine();
    _builder.append("/*");
    _builder.newLine();
    _builder.append("*  -------------------------------------------------------------------------------------------------");
    _builder.newLine();
    _builder.append("*  Version    Date           Author(ID)      SVN_Version         Description");
    _builder.newLine();
    _builder.append("*  -------------------------------------------------------------------------------------------------");
    _builder.newLine();
    _builder.append("*  V0.0.1   22-May-2024    zhangtr(30011)                        Initial Version");
    _builder.newLine();
    _builder.append("*");
    _builder.newLine();
    _builder.append("****************************************************************************************************/");
    _builder.newLine();
    return _builder.toString();
  }

  public static String structExternalFunctionDeclarations(final ParamConfigContainerConfig group) {
    String _xblockexpression = null;
    {
      final ParameterValue notification = group.getParam("AdcNotification");
      final ParamConfigContainerConfig adcHwUnit = group.getGroup().getParent();
      StringConcatenation _builder = new StringConcatenation();
      _builder.append("/* ");
      String _name = adcHwUnit.getName();
      _builder.append(_name);
      _builder.append("/");
      String _name_1 = group.getName();
      _builder.append(_name_1);
      _builder.append(" notification function declaration */");
      _builder.newLineIfNotEmpty();
      _builder.append("extern void ");
      String _value = notification.getValue();
      _builder.append(_value);
      _builder.append("(void);");
      _builder.newLineIfNotEmpty();
      _xblockexpression = _builder.toString();
    }
    return _xblockexpression;
  }

  public static String structGroupDefType(final int UnitId, final ParamConfigContainerConfig adcHwUnit, final ParamConfigContainerConfig group) {
    String _xblockexpression = null;
    {
      final List<ParamConfigContainerConfig> adcGroupDefinition = group.get("AdcGroupDefinition");
      final int TotalAdcGroupDef = adcGroupDefinition.size();
      StringConcatenation _builder = new StringConcatenation();
      _builder.append("static const Adc_GroupDefType Adc_ChsInHwUnit");
      _builder.append(UnitId);
      String _name = group.getName();
      _builder.append(_name);
      _builder.append("[");
      _builder.append((TotalAdcGroupDef + 1));
      _builder.append("] =");
      _builder.newLineIfNotEmpty();
      _builder.append("{");
      _builder.newLine();
      _builder.append("    ");
      _builder.append("/* Total number of channels assigned to the group \'");
      String _name_1 = group.getName();
      _builder.append(_name_1, "    ");
      _builder.append("\' of HwUnit");
      _builder.append(UnitId, "    ");
      _builder.append(" */");
      _builder.newLineIfNotEmpty();
      _builder.append("    ");
      _builder.append(TotalAdcGroupDef, "    ");
      _builder.append("U,");
      _builder.newLineIfNotEmpty();
      _builder.append("    ");
      _builder.newLine();
      _builder.append("    ");
      _builder.append("/* The channels assigned to the group \'");
      String _name_2 = group.getName();
      _builder.append(_name_2, "    ");
      _builder.append("\' of HwUnit");
      _builder.append(UnitId, "    ");
      _builder.append(" */");
      _builder.newLineIfNotEmpty();
      {
        boolean _hasElements = false;
        for(final ParamConfigContainerConfig groupDef : adcGroupDefinition) {
          if (!_hasElements) {
            _hasElements = true;
          } else {
            _builder.appendImmediate(",", "    ");
          }
          _builder.append("    ");
          String _value = groupDef.getValueRef().getParam("AdcChannelId").getValue();
          _builder.append(_value, "    ");
          _builder.append("U");
          _builder.newLineIfNotEmpty();
        }
      }
      _builder.append("};");
      _builder.newLine();
      _xblockexpression = _builder.toString();
    }
    return _xblockexpression;
  }

  public static String structGatingTriggerConfig(final int UnitId, final ParamConfigContainerConfig adcHwUnit, final ParamConfigContainerConfig group) {
    String _xblockexpression = null;
    {
      final List<ParamConfigContainerConfig> adcGroupDefinition = group.get("AdcGroupDefinition");
      final int TotalAdcGroupDef = adcGroupDefinition.size();
      final String adcGroupId = group.getParam("AdcGroupId").getValue();
      final String adcHwTrigSignal = group.getParam("AdcHwTrigSignal").fallback("ADC_HW_TRIG_RISING_EDGE");
      final int gtmTriggerGroup = group.getSingle("AdcHwExtTrigSelect").getValueRef().getGroup().getParent().getIndex();
      StringConcatenation _builder = new StringConcatenation();
      _builder.append("/* HW trigger configuration parameters for ");
      String _name = group.getName();
      _builder.append(_name);
      _builder.append(": channel ");
      _builder.append(adcGroupId);
      _builder.append(" */");
      _builder.newLineIfNotEmpty();
      _builder.append("static const Saradc_GatingTriggerConfig Adc_HwUnit");
      _builder.append(UnitId);
      _builder.append("Group");
      _builder.append(adcGroupId);
      _builder.append("HwTrigConfig = ");
      _builder.newLineIfNotEmpty();
      _builder.append("{");
      _builder.newLine();
      _builder.append("    ");
      _builder.append("/* Gating source */");
      _builder.newLine();
      _builder.append("    ");
      _builder.append("SARADC_GATINGSOURCE_GTM_TRIGGER");
      _builder.append(gtmTriggerGroup, "    ");
      _builder.append(",");
      _builder.newLineIfNotEmpty();
      _builder.append("    ");
      _builder.append("/* Trigger source */");
      _builder.newLine();
      _builder.append("    ");
      _builder.append("SARADC_TRIGGERSOURCE_GTM_TRIGGER");
      _builder.append(gtmTriggerGroup, "    ");
      _builder.append(",");
      _builder.newLineIfNotEmpty();
      _builder.append("    ");
      _builder.append("/* Start conversion after HW trigger request occurs */");
      _builder.newLine();
      _builder.append("    ");
      _builder.append("SARADC_GATINGMODE_ALWAYS,");
      _builder.newLine();
      _builder.append("    ");
      _builder.append("/* Trigger signal edge */");
      _builder.newLine();
      _builder.append("    ");
      _builder.append("(Saradc_TriggerMode)");
      _builder.append(adcHwTrigSignal, "    ");
      _builder.append(",");
      _builder.newLineIfNotEmpty();
      _builder.append("    ");
      _builder.append("/* Not used timer trigger */");
      _builder.newLine();
      _builder.append("    ");
      _builder.append("{");
      _builder.newLine();
      _builder.append("        ");
      _builder.append("FALSE,");
      _builder.newLine();
      _builder.append("        ");
      _builder.append("0U,");
      _builder.newLine();
      _builder.append("        ");
      _builder.append("SARADC_TIMERMODE_STOP");
      _builder.newLine();
      _builder.append("    ");
      _builder.append("}");
      _builder.newLine();
      _builder.append("};");
      _builder.newLine();
      _xblockexpression = _builder.toString();
    }
    return _xblockexpression;
  }

  public static String structGroupCfgType(final IContext context, final ParamConfigContainerConfig adcHwUnit) {
    String _xblockexpression = null;
    {
      final int UnitId = Integer.parseInt(adcHwUnit.getParam("AdcHwUnitId").getValue().replaceAll("[^0-9]", ""));
      final boolean adcSyncConvEnable = context.getModule("Adc").getSingle("AdcGeneral").checkParameterValue("AdcSyncConvEnable", "true");
      final boolean adcGrpNotifCapability = context.getModule("Adc").getSingle("AdcGeneral").checkParameterValue("AdcGrpNotifCapability", "true");
      final boolean AdcHwTrigApiEnSta = context.getModule("Adc").getSingle("AdcGeneral").checkParameterValue("AdcHwTriggerApi", "true");
      final String adcPriorityImplementation = context.getModule("Adc").getSingle("AdcGeneral").getParam("AdcPriorityImplementation").getValue();
      StringConcatenation _builder = new StringConcatenation();
      _builder.append("/* ADC HwUnit");
      _builder.append(UnitId);
      _builder.append(" Group configuration */");
      _builder.newLineIfNotEmpty();
      _builder.append("static const Adc_GroupCfgType Adc_HwUnit");
      _builder.append(UnitId);
      _builder.append("GrpCfg[ADC_CFG_GROUPS_HWUNIT_ADC");
      _builder.append(UnitId);
      _builder.append("] =");
      _builder.newLineIfNotEmpty();
      _builder.append("{");
      _builder.newLine();
      {
        List<ParamConfigContainerConfig> _filterGroups = AdcUtil.filterGroups(adcHwUnit);
        boolean _hasElements = false;
        for(final ParamConfigContainerConfig group : _filterGroups) {
          if (!_hasElements) {
            _hasElements = true;
          } else {
            _builder.appendImmediate(",", "    ");
          }
          _builder.append("    ");
          final Predicate<ParamConfigContainerConfig> _function = (ParamConfigContainerConfig groupDef) -> {
            String _value = groupDef.getValueRef().getParam("AdcChannelSyncConvEnable").getValue();
            return Objects.equals(_value, "true");
          };
          final boolean isSyncChExistsFlg = group.get("AdcGroupDefinition").stream().anyMatch(_function);
          _builder.newLineIfNotEmpty();
          _builder.append("    ");
          _builder.append("/* Group \'");
          String _name = group.getName();
          _builder.append(_name, "    ");
          _builder.append("\' */");
          _builder.newLineIfNotEmpty();
          _builder.append("    ");
          _builder.append("{");
          _builder.newLine();
          {
            if ((adcSyncConvEnable == true)) {
              {
                if ((isSyncChExistsFlg == true)) {
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("/* Exists at least a sync channel under this group */");
                  _builder.newLine();
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("TRUE,");
                  _builder.newLine();
                } else {
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("/* No sync channel enable under this group */");
                  _builder.newLine();
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("FALSE,");
                  _builder.newLine();
                }
              }
            }
          }
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* Number of ADC values to be acquired in streaming access mode */");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("1U,   //TBD");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* Internal channel mask from group definition - derived from the tool */");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("(uint16)0x");
          String _hexString = Integer.toHexString(AdcUtil.calculateMask(group));
          _builder.append(_hexString, "        ");
          _builder.append(",");
          _builder.newLineIfNotEmpty();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* Notification function pointer */");
          _builder.newLine();
          {
            if ((adcGrpNotifCapability == true)) {
              _builder.append("    ");
              _builder.append("    ");
              String _fallback = group.getParam("AdcNotification").fallback("NULL_PTR");
              _builder.append(_fallback, "        ");
              _builder.append(",");
              _builder.newLineIfNotEmpty();
            }
          }
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* Assignment of channels to a channel group */");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* First element is the number of configured channels in the group */");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* From Second element will give the channel ID */");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("&Adc_ChsInHwUnit");
          _builder.append(UnitId, "        ");
          String _name_1 = group.getName();
          _builder.append(_name_1, "        ");
          _builder.append("[0U],");
          _builder.newLineIfNotEmpty();
          {
            if ((AdcHwTrigApiEnSta == true)) {
              {
                String _value = group.getParam("AdcGroupTriggSrc").getValue();
                boolean _equals = Objects.equals(_value, "ADC_TRIGG_SRC_SW");
                if (_equals) {
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("/* SW trigger */");
                  _builder.newLine();
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("NULL_PTR, ");
                  _builder.newLine();
                } else {
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("/* Pointer to the HW trigger configuration parameters */");
                  _builder.newLine();
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("&Adc_HwUnit");
                  _builder.append(UnitId, "        ");
                  _builder.append("Group");
                  String _value_1 = group.getParam("AdcGroupId").getValue();
                  _builder.append(_value_1, "        ");
                  _builder.append("HwTrigConfig,");
                  _builder.newLineIfNotEmpty();
                }
              }
            }
          }
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* Disable result accumulation mode */");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("0U,");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* Group trigger source: SW or HW */");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          String _value_2 = group.getParam("AdcGroupTriggSrc").getValue();
          _builder.append(_value_2, "        ");
          _builder.append(",");
          _builder.newLineIfNotEmpty();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* Group request queue: RS0 - RS2 */");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("SARADC_");
          String _value_3 = group.getParam("AdcGroupRequestSource").getValue();
          _builder.append(_value_3, "        ");
          _builder.append(",");
          _builder.newLineIfNotEmpty();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* Group conversion mode */");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          String _value_4 = group.getParam("AdcGroupConversionMode").getValue();
          _builder.append(_value_4, "        ");
          _builder.append(",");
          _builder.newLineIfNotEmpty();
          _builder.append("    ");
          _builder.append("    ");
          _builder.append("/* Buffer mode type - Configure streaming buffer as \"linear buffer\" or \"ring buffer\" */");
          _builder.newLine();
          _builder.append("    ");
          _builder.append("    ");
          String _value_5 = group.getParam("AdcStreamingBufferMode").getValue();
          _builder.append(_value_5, "        ");
          _builder.append(",");
          _builder.newLineIfNotEmpty();
          {
            String _value_6 = group.getParam("AdcGroupTriggSrc").getValue();
            boolean _equals_1 = Objects.equals(_value_6, "ADC_TRIGG_SRC_SW");
            if (_equals_1) {
              {
                boolean _equals_2 = Objects.equals(adcPriorityImplementation, "ADC_PRIORITY_HW_SW");
                if (_equals_2) {
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("/* Priority level of the group */");
                  _builder.newLine();
                  _builder.append("    ");
                  _builder.append("    ");
                  String _value_7 = group.getParam("AdcGroupPriority").getValue();
                  _builder.append(_value_7, "        ");
                  _builder.append("U");
                  _builder.newLineIfNotEmpty();
                }
              }
            } else {
              {
                boolean _equals_3 = Objects.equals(adcPriorityImplementation, "ADC_PRIORITY_HW_SW");
                if (_equals_3) {
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("/* Priority level of the group */");
                  _builder.newLine();
                  _builder.append("    ");
                  _builder.append("    ");
                  _builder.append("0U");
                  _builder.newLine();
                }
              }
            }
          }
          _builder.append("    ");
          _builder.append("}");
          _builder.newLine();
        }
      }
      _builder.append("};");
      _builder.newLine();
      _xblockexpression = _builder.toString();
    }
    return _xblockexpression;
  }

  public String structPrivateConstantDefinitions() {
    StringConcatenation _builder = new StringConcatenation();
    return _builder.toString();
  }

  public String structGlobalConstantDefinitions() {
    StringConcatenation _builder = new StringConcatenation();
    return _builder.toString();
  }

  public String osHeader(final IContext context) {
    String _xblockexpression = null;
    {
      final String modelName = "Os";
      final String modelNameUpperCase = modelName.toUpperCase();
      final ParamConfigContainerConfig module = context.getModule("Os");
      StringConcatenation _builder = new StringConcatenation();
      String _structCopyright = this.structCopyright("Os_application_Cfg.h", "Os");
      _builder.append(_structCopyright);
      _builder.newLineIfNotEmpty();
      _builder.newLine();
      String _structRevisionControlHistory = this.structRevisionControlHistory();
      _builder.append(_structRevisionControlHistory);
      _builder.newLineIfNotEmpty();
      _builder.append("#ifndef OS_APPLICATION_CFG_H_");
      _builder.newLine();
      _builder.append("#define OS_APPLICATION_CFG_H_");
      _builder.newLine();
      _builder.append("/***************************************************************************************************");
      _builder.newLine();
      _builder.append(" ");
      _builder.append("*                               Include");
      _builder.newLine();
      _builder.append("***************************************************************************************************/");
      _builder.newLine();
      _builder.newLine();
      _builder.append("/****************************************************************************************************");
      _builder.newLine();
      _builder.append("**                          Global Macro Definitions                                               **");
      _builder.newLine();
      _builder.append("****************************************************************************************************/");
      _builder.newLine();
      _builder.newLine();
      _builder.append("/* This brief the object,application,counter ID mask. */");
      _builder.newLine();
      _builder.append("#define OBJECTID_MASK                        ((uint32)0x0000FFFF)");
      _builder.newLine();
      _builder.append("#define APPLICATIONID_MASK                   ((uint32)0x00FF0000)");
      _builder.newLine();
      _builder.append("#define COUNTERID_MASK                       ((uint32)0xFF000000)");
      _builder.newLine();
      _builder.append("#define COREID_MASK                          ((uint32)0xFF000000)");
      _builder.newLine();
      _builder.append("/* This brief the os used application modes */");
      _builder.newLine();
      _builder.append("#define DONOTCARE                   ((AppModeType)0x00000000)");
      _builder.newLine();
      _builder.append("#define OSDEFAULTAPPMODE            ((AppModeType)0x00000001)");
      _builder.newLine();
      _builder.append("#define OSALLRUNNINGMODE            ((AppModeType)0xFFFFFFFF)");
      _builder.newLine();
      _builder.append("#define APPLICATION_COUNTER_INVALID_ID_MASK      ((uint32)0xFF000000)");
      _builder.newLine();
      _builder.newLine();
      {
        List<ParamConfigContainerConfig> _get = module.get("OsAppMode");
        for(final ParamConfigContainerConfig appMode : _get) {
          _builder.append("#define ");
          String _upperCase = appMode.getName().toUpperCase();
          _builder.append(_upperCase);
          _builder.append("         ((AppModeType)");
          int _index = appMode.getIndex();
          int _plus = (_index + 1);
          int _doubleLessThan = (1 << _plus);
          String _format = String.format("0x%08X", Integer.valueOf(_doubleLessThan));
          _builder.append(_format);
          _builder.append(")");
          _builder.newLineIfNotEmpty();
        }
      }
      _builder.newLine();
      _builder.append("#define OS_APPLICATION_TOTAL_NUM                 ((uint32)");
      int _size = module.get("OsApplication").size();
      _builder.append(_size);
      _builder.append(")");
      _builder.newLineIfNotEmpty();
      _builder.append("#define INVALID_OSAPPLICATION                    ((uint32)");
      int _size_1 = module.get("OsApplication").size();
      _builder.append(_size_1);
      _builder.append(")");
      _builder.newLineIfNotEmpty();
      _builder.newLine();
      {
        List<ParamConfigContainerConfig> _get_1 = module.get("OsApplication");
        for(final ParamConfigContainerConfig application : _get_1) {
          _builder.append("#define APPLICATION");
          int _index_1 = application.getIndex();
          _builder.append(_index_1);
          _builder.append("_OBJECT_START_NUMBER         ((uint32)0)");
          _builder.newLineIfNotEmpty();
          _builder.append("#define APPLICATION0_OBJECTCOUNT_NUMBER          ((uint32)30)");
          _builder.newLine();
          _builder.append("#define CORE0_ID_MASK                            ((uint32)0x00000000)");
          _builder.newLine();
          _builder.append("#define APPLICATION0_ID_MASK                     ((uint32)0x00000000)");
          _builder.newLine();
          _builder.append("#define APPLICATION0_ALARM_SCHEDULETABLE_NUMBER  ((uint32)6)");
          _builder.newLine();
        }
      }
      _builder.newLine();
      _builder.append("#endif /* OS_APPLICATION_CFG_H_ */");
      _builder.newLine();
      _builder.append("/****************************************************************************************************");
      _builder.newLine();
      _builder.append("**     End of File: Os_application_Cfg.h                                                           **");
      _builder.newLine();
      _builder.append("****************************************************************************************************/");
      _builder.newLine();
      _builder.newLine();
      _xblockexpression = _builder.toString();
    }
    return _xblockexpression;
  }

  public String osCode(final IContext context) {
    String _xblockexpression = null;
    {
      final String modelName = "Os";
      final String modelNameUpperCase = modelName.toUpperCase();
      final boolean AdcHwTrigApiEnSta = context.getModule("Os").getSingle("AdcGeneral").checkParameterValue("AdcHwTriggerApi", "true");
      StringConcatenation _builder = new StringConcatenation();
      String _structCopyright = this.structCopyright("Os_application_Cfg.h", "OS");
      _builder.append(_structCopyright);
      _builder.newLineIfNotEmpty();
      _builder.newLine();
      String _structRevisionControlHistory = this.structRevisionControlHistory();
      _builder.append(_structRevisionControlHistory);
      _builder.newLineIfNotEmpty();
      _builder.append("/***************************************************************************************************");
      _builder.newLine();
      _builder.append(" ");
      _builder.append("*                               Include");
      _builder.newLine();
      _builder.append("***************************************************************************************************/");
      _builder.newLine();
      _builder.append("#include \"");
      _builder.append(modelName);
      _builder.append(".h\"");
      _builder.newLineIfNotEmpty();
      _builder.newLine();
      _builder.append("/****************************************************************************************************");
      _builder.newLine();
      _builder.append("**                          External Function Declarations                                         **");
      _builder.newLine();
      _builder.append("****************************************************************************************************/");
      _builder.newLine();
      final Function<ParamConfigContainerConfig, String> _function = (ParamConfigContainerConfig it) -> {
        return OsCodeGenerator.structExternalFunctionDeclarations(it);
      };
      String _collect = AdcUtil.filterNotifications(context).stream().<String>map(_function).collect(Collectors.joining(""));
      _builder.append(_collect);
      _builder.newLineIfNotEmpty();
      _builder.newLine();
      _builder.append("/****************************************************************************************************");
      _builder.newLine();
      _builder.append("**                          Private Variable Definitions                                           **");
      _builder.newLine();
      _builder.append("****************************************************************************************************/");
      _builder.newLine();
      _builder.newLine();
      _builder.append("/****************************************************************************************************");
      _builder.newLine();
      _builder.append("**                          Global Variable Definitions                                            **");
      _builder.newLine();
      _builder.append("****************************************************************************************************/");
      _builder.newLine();
      _builder.newLine();
      _builder.append("/****************************************************************************************************");
      _builder.newLine();
      _builder.append("**                          Private Constant Definitions                                           **");
      _builder.newLine();
      _builder.append("****************************************************************************************************/");
      _builder.newLine();
      _builder.newLine();
      {
        List<Integer> _filterCores = AdcUtil.filterCores(context);
        for(final Integer coreIndex : _filterCores) {
          _builder.append("/* Configuration informations which mapped to Core");
          _builder.append(coreIndex);
          _builder.append(" */");
          _builder.newLineIfNotEmpty();
          _builder.append("#define ");
          _builder.append(modelNameUpperCase);
          _builder.append("_START_SEC_CONFIG_DATA_QM_CORE");
          _builder.append(coreIndex);
          _builder.append("_UNSPECIFIED");
          _builder.newLineIfNotEmpty();
          _builder.append("#include \"");
          _builder.append(modelName);
          _builder.append("_MemMap.h\"");
          _builder.newLineIfNotEmpty();
          _builder.newLine();
          {
            List<ParamConfigContainerConfig> _filterAdcHwUnit = AdcUtil.filterAdcHwUnit(context, (coreIndex).intValue());
            for(final ParamConfigContainerConfig adcHwUnit : _filterAdcHwUnit) {
              final String UnitId = adcHwUnit.getParam("AdcHwUnitId").getValue().replaceAll("[^0-9]", "");
              _builder.newLineIfNotEmpty();
              _builder.append("/* ADC");
              _builder.append(UnitId);
              _builder.append(" Group \"");
              String _name = adcHwUnit.getName();
              _builder.append(_name);
              _builder.append("\" configuration */");
              _builder.newLineIfNotEmpty();
              final Function<ParamConfigContainerConfig, String> _function_1 = (ParamConfigContainerConfig x) -> {
                return OsCodeGenerator.structGroupDefType(Integer.parseInt(UnitId), x.getGroup().getParent(), x);
              };
              String _collect_1 = AdcUtil.filterGroups(adcHwUnit).stream().<String>map(_function_1).collect(Collectors.joining(""));
              _builder.append(_collect_1);
              _builder.newLineIfNotEmpty();
              _builder.newLine();
              _builder.append("/* ADC Groups are arranged in the order of their trigger type ( HW/SW ) and ");
              _builder.newLine();
              _builder.append("request sources (RS0 .. RS2) starting from SW trigger RS0 to SW trigger ");
              _builder.newLine();
              _builder.append("RS2 and then HW trigger RS0 to HW trigger RS2. */");
              _builder.newLine();
              {
                if ((AdcHwTrigApiEnSta == true)) {
                  final Predicate<ParamConfigContainerConfig> _function_2 = (ParamConfigContainerConfig x) -> {
                    return x.checkParameterValue("AdcGroupTriggSrc", "ADC_TRIGG_SRC_HW");
                  };
                  final Function<ParamConfigContainerConfig, String> _function_3 = (ParamConfigContainerConfig x) -> {
                    return OsCodeGenerator.structGatingTriggerConfig(Integer.parseInt(UnitId), x.getGroup().getParent(), x);
                  };
                  String _collect_2 = AdcUtil.filterGroups(adcHwUnit).stream().filter(_function_2).<String>map(_function_3).collect(Collectors.joining(""));
                  _builder.append(_collect_2);
                  _builder.newLineIfNotEmpty();
                }
              }
              String _structGroupCfgType = OsCodeGenerator.structGroupCfgType(context, adcHwUnit);
              _builder.append(_structGroupCfgType);
              _builder.newLineIfNotEmpty();
              _builder.append("#define ");
              _builder.append(modelNameUpperCase);
              _builder.append("_STOP_SEC_CONFIG_DATA_QM_CORE");
              _builder.append(coreIndex);
              _builder.append("_UNSPECIFIED");
              _builder.newLineIfNotEmpty();
              _builder.append("#include \"");
              _builder.append(modelName);
              _builder.append("_MemMap.h\"");
              _builder.newLineIfNotEmpty();
            }
          }
        }
      }
      _builder.append("/****************************************************************************************************");
      _builder.newLine();
      _builder.append("**                          Global Constant Definitions                                            **");
      _builder.newLine();
      _builder.append("****************************************************************************************************/");
      _builder.newLine();
      _builder.append("#define ");
      _builder.append(modelNameUpperCase);
      _builder.append("_START_SEC_CONFIG_DATA_QM_GLOBAL_UNSPECIFIED");
      _builder.newLineIfNotEmpty();
      _builder.append("#include \"");
      _builder.append(modelName);
      _builder.append("_MemMap.h\"");
      _builder.newLineIfNotEmpty();
      _builder.newLine();
      String _structGlobalConstantDefinitions = this.structGlobalConstantDefinitions();
      _builder.append(_structGlobalConstantDefinitions);
      _builder.newLineIfNotEmpty();
      _builder.newLine();
      _builder.append("#define ");
      _builder.append(modelNameUpperCase);
      _builder.append("_STOP_SEC_CONFIG_DATA_QM_GLOBAL_UNSPECIFIED");
      _builder.newLineIfNotEmpty();
      _builder.append("#include \"");
      _builder.append(modelName);
      _builder.append("_MemMap.h\"");
      _builder.newLineIfNotEmpty();
      _builder.newLine();
      _builder.append("/****************************************************************************************************");
      _builder.newLine();
      _builder.append("**                          End of File                                                            **");
      _builder.newLine();
      _builder.append("****************************************************************************************************/");
      _builder.newLine();
      _xblockexpression = _builder.toString();
    }
    return _xblockexpression;
  }

  public String x() {
    return "hello";
  }

  public String y() {
    System.out.println(5);
    return "aa";
  }

  public String first(final List<String> elements) {
    return elements.get(0);
  }
}
