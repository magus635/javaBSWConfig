package com.tongxin.swtools.model.parameter;

import com.tongxin.swtools.model.attribute.RangeAttr;

public class NationalNumberDef extends ParameterDef{
     RangeAttr          range;

    public NationalNumberDef(String defName) {
        super(defName);
        super.attributeValue = 1;
    }

    public void setAttribute(RangeAttr range) {
        this.range = range;
    }

    public String getMin() {
        return range.getMin();
    }

    public String getMax() {
        return range.getMax();
    }

    public RangeAttr getRangeAttr() {
        return range;
    }

}
