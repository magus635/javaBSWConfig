package com.tongxin.swtools.editor;

import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.TableItem;

public interface TableItemEditInterface {
    public Control handle(TableItem tableItem, int column);
}
