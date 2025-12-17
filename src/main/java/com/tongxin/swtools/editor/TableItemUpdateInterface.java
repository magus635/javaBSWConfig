package com.tongxin.swtools.editor;

import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.TableItem;

import com.tongxin.swtools.model.base.AutosarBaseDef;
import com.tongxin.swtools.model.base.AutosarIndexable;

public interface TableItemUpdateInterface {
    public String update(Object  rowData, AutosarBaseDef collumnData);
}
