package com.tongxin.swtools.model.base;

public interface AutosarReferrable {
    public String getName();
    public void setName(String shortName);
    public AutosarReferrable getChild(String shortName);
    public AutosarReferrable getParent();
    public void setParent(AutosarReferrable parentId);
}
