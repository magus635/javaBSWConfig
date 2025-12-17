package com.tongxin.swtools;

import java.util.List;

import org.eclipse.swt.widgets.Widget;

import com.tongxin.swtools.model.OptionalValue;
import com.tongxin.swtools.model.ParamConfigContainerConfig;
import com.tongxin.swtools.model.base.AutosarBaseDef;

public interface DisplayParameterValue extends OptionalValue{
    public void updateData(Widget widget);
    public String getValue();
    public void setValue(String value);
    public List<String> getEnumerations();
    public AutosarBaseDef getDef();
    public boolean isOptional();
    public boolean verify(String textValue);

}
