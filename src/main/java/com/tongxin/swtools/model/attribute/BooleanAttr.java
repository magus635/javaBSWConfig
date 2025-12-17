package com.tongxin.swtools.model.attribute;

public class BooleanAttr {

    public static Boolean isMeaningTrue(String text) {
        if(text.equals("true") || text.equals("1") || text.equals("yes")) {
            return true;
        }else {
            return false;
        }
    }

    public static Boolean valueOf(String text) {
        return isMeaningTrue(text);
    }

    public static String displayValueOf(Boolean value,  String template) {
        String displayValue = null;
 
        if(template.equals("true") || template.equals("false")){
            displayValue = value ? "true" : "false";
        }else if(template.equals("1") || template.equals("0")){
            displayValue = value ? "1" : "0";
        }else if(template.equals("yes") || template.equals("no")){
            displayValue = value ? "yes" : "no";
        }else {
            System.out.println("ERROR in trueOf " + template);
        }
        return displayValue;
    }

    public static String trueOf(String text){
        String value = null;
        if(text.equals("true") || text.equals("false")){
            value = "true";
        }else if(text.equals("1") || text.equals("0")){
            value = "1";
        }else if(text.equals("yes") || text.equals("no")){
            value = "yes";
        }else {
            System.out.println("ERROR in trueOf " + text);
        }
        return value;
    }

    public static String falseOf(String text){
        String value = null;
        if(text.equals("true") || text.equals("false")){
            value = "false";
        }else if(text.equals("1") || text.equals("0")){
            value = "0";
        }else if(text.equals("yes") || text.equals("no")){
            value = "no";
        }else {
            System.out.println("ERROR in trueOf " + text);
        }
        return value;
    }


}
