package com.tongxin.swtools.editor;

import static org.eclipse.swt.events.SelectionListener.widgetSelectedAdapter;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.TableItem;

public class FloatingTableCheckBoxEditor {

    DisplayingBooleanInterface displayer;
    UpdatorBooleanInterface updator;
    public FloatingTableCheckBoxEditor(DisplayingBooleanInterface displayer, UpdatorBooleanInterface updator) {
        this.displayer = displayer;
        this.updator = updator;
    }

    private void handler(TableItem item, int column, Button checkBox) {
        Boolean newChecked = checkBox.getSelection ();
        // WARNING:  move to the outside item.setText(column, newValue);
        updator.setValue(newChecked);
    }

    public void initEditor(TableItem item, int column, Button checkBox) {
        Boolean checked = displayer.getValue();
        checkBox.setSelection(checked);

        SelectionListener valueCheckBoxListener = widgetSelectedAdapter(event -> {
            Button button = (Button) event.widget;
            handler(item, column, button);
        });

        checkBox.addSelectionListener (valueCheckBoxListener);
        checkBox.addListener(SWT.FocusOut, e -> {
            handler(item, column, checkBox);
            checkBox.dispose();
        });

        checkBox.addListener(SWT.KeyDown, e -> {
            if (e.keyCode == SWT.CR || e.keyCode == SWT.KEYPAD_CR) {
                handler(item, column, checkBox);
                checkBox.dispose();
            }
        });

    }

}
