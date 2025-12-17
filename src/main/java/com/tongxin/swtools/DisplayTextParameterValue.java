package com.tongxin.swtools;

import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.Widget;

public interface DisplayTextParameterValue extends DisplayParameterValue{
    default public void updateData(Widget widget) {
        String newValue = "";
        if(widget instanceof Text) {
            Text text = (Text)widget;
            newValue = text.getText();
        }else if(widget instanceof Combo) {
            Combo combo = (Combo)widget;
            newValue = combo.getText();
        }
        if(verify(newValue)) {
            setValue(newValue);
        }
        
    }

}
