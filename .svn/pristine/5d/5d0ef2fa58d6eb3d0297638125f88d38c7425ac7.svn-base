package com.tongxin.swtools.model;

public class AutosarVersionManager {
    String scope = "mcal";
    String level = "4.2.2";
    String arxmlSuffix = ".arxml";
    boolean strictOutput = false;
    public AutosarVersionManager() {
        
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public String getArxmlSuffix() {
        return arxmlSuffix;
    }

    public void setArxmlSuffix(String arxmlSuffix) {
        this.arxmlSuffix = arxmlSuffix;
    }

    public String getLevel() {
        return level;
    }
    
    public void setLevel(String level) {
        this.level = level;
    }

    public boolean isStrictOutput() {
        return strictOutput;
    }

    public void setStrictOutput(boolean strictOutput) {
        this.strictOutput = strictOutput;
    }

    public String getArxmlSchemaLocation(String level) {
        String uri = "http://autosar.org/schema/r4.0" + " " + getArxmlXsd(level);

        return uri;
    }

    public String getArxmlXsd(String level) {
        String xsd = "AUTOSAR_4-2-2.xsd";
        switch(level) {
            case "r24-11":
            case "4.10.0":
                xsd = "AUTOSAR_00053.xsd";
                break;
            case "r23-11":
            case "4.9.0":
                xsd = "AUTOSAR_00052.xsd";
                break;
            case "r22-11":
            case "4.8.0":
                xsd = "AUTOSAR_00051.xsd";
                break;
            case "r21-11":
            case "4.7.0":
                xsd = "AUTOSAR_00050.xsd";
                break;
            case "r20-11":
            case "4.6.0":
                xsd = "AUTOSAR_00049.xsd";
                break;
            case "r19-11":
            case "4.5.0":
                xsd = "AUTOSAR_00048.xsd";
                break;
            case "r19-03":
            case "4.4.0":
                xsd = "AUTOSAR_00047.xsd";
                break;
            case "r18-10":
            //case "4.4.0":    //TBD
                xsd = "AUTOSAR_00046.xsd";
                break;
            case "r18-03":
            case "4.3.1":
                xsd = "AUTOSAR_00045.xsd";
                break;
            case "r17-10":
            //case "4.3.1":
                xsd = "AUTOSAR_00044.xsd";
                break;
            case "4.3.0":
                xsd = "AUTOSAR_4-3-0.xsd";
                break;
            case "4.2.2":
                xsd = "AUTOSAR_4-2-2.xsd";
                break;
            default:
            xsd = "AUTOSAR_4-2-2.xsd";
                break;
        }

        return xsd;
    }

}
