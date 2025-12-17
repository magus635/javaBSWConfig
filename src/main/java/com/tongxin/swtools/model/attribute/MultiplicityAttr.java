package com.tongxin.swtools.model.attribute;

public class MultiplicityAttr {
    public final static int infinite_value = 2147483647;

    /* 1..1 */
    public static MultiplicityAttr EXACT_ONE = new MultiplicityAttr(1,1, false);
    /* 0..1 */
    public static MultiplicityAttr OPTIONAL_ONE = new MultiplicityAttr(0,1, false);

    /* ECUC definition is paired */
    int lower;
    int upper;
    Boolean infiniteFlag =false;


    public MultiplicityAttr(int lower, int upper, Boolean infiniteFlag){
        this.lower = lower;
        this.upper = upper;
        this.infiniteFlag = infiniteFlag;
    }

    public int getLower() {
        return lower;
    }

    public int getUpper() {
        return upper;
    }

    public Boolean isOptional() {
        return lower == 0;
    }

    public Boolean isInfinite() {
        return infiniteFlag;
    }

    public Boolean isExist() {
        return lower == 0 && upper == 0;
    }

    public Boolean isMultiple() {
        return infiniteFlag == true || upper > 1;
    }

    public static MultiplicityAttr build(String lower, String upper, String infinite) {
        /* pointer assumption :  (lower, upper), or (lower, infiniteflag) */
        int lowerValue;
        int upperValue ;
        Boolean infiniteFlagValue = false;

        lowerValue = Integer.valueOf(lower);

        if(infinite != null && BooleanAttr.isMeaningTrue(infinite)) {
            upperValue = infinite_value;
            infiniteFlagValue = true;
        } else {
            if(upper == null) {
                System.out.println("Error Format!!! " + infinite);
                while(true) {}
            }else if(upper.equals("*")) {
                upperValue = infinite_value;
            }else {
                upperValue = Integer.valueOf(upper);
            }
            
        }

        if(lowerValue == 1 && upperValue == 1){
            return EXACT_ONE;
        }else if(lowerValue == 1 && upperValue == 1){
            return OPTIONAL_ONE;

        }
        return new MultiplicityAttr(lowerValue, upperValue, infiniteFlagValue);

    }

}
