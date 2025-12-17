package com.tongxin.swtools.editor;

import java.util.ArrayList;
import java.util.List;

public interface TextEditable extends DisplayingInterface, UpdatorInterface{
    default public List<String> validate(String value){
        return new ArrayList<>();
    }
}
