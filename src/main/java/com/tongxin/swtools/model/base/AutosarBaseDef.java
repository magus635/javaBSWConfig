package com.tongxin.swtools.model.base;

import com.tongxin.swtools.model.attribute.MultiplicityAttr;

public class AutosarBaseDef implements AutosarIdentifiable, Comparable<AutosarBaseDef>{
    String shortName;
    String uuid;
    private AutosarReferrable parent;
    String desc;
    MultiplicityAttr   multiplicity;
    VendorAdminData     adminData;   

    public AutosarBaseDef() {
    }

    public String getName() {
        return this.shortName;
    }

    public VendorAdminData getAdminData() {
        return this.adminData;
    }

    public void setAdminData(VendorAdminData adminData) {
         this.adminData = adminData;
    }

    public void setName(String shortName){
        this.shortName = shortName;
    }

    public void setDesc(String desc){
        this.desc = desc;
    }

    public void setAttribute(MultiplicityAttr multiplicity) {
        this.multiplicity = multiplicity;
    }

    public MultiplicityAttr getMultiplicityAttr() {
        return this.multiplicity;
    }

    public Boolean isOptional() {
        //return Optional.ofNullable(multiplicity).map(MultiplicityAttr::isOptional).orElse(true);
        if (multiplicity != null) {
            return multiplicity.isOptional();
        }
        return true;
    }

    public Boolean isMultiple() {
        if (multiplicity != null && (multiplicity.isInfinite() || multiplicity.getUpper() > 1)) {
            return true;
        }
        return false;
    }

    public int getMaxCount() {
        if (isMultiple()){
            return multiplicity.getUpper();
        }else {
            return 1;
        }
    }

    @Override
    public AutosarReferrable getParent() {
        return parent;
    }

    @Override
    public AutosarReferrable getChild(String shortName) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getChild'");
    }

    @Override
    public void setParent(AutosarReferrable parentId) {
        this.parent = parentId;
    }

    @Override
    public int compareTo(AutosarBaseDef o) {
        return this.shortName.compareTo(o.shortName);
    }

    @Override
    public String getUUID() {
        return uuid;
    }

    @Override
    public void setUUID(String uuid) {
        this.uuid = uuid;
    }
}
