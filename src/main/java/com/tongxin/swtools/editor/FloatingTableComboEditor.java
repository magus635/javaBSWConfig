package com.tongxin.swtools.editor;

import java.util.List;

import org.eclipse.swt.SWT;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;

public class FloatingTableComboEditor {

    EnumerationEditable dataEditor;

    public FloatingTableComboEditor(EnumerationEditable dataEditor) {
        this.dataEditor = dataEditor;
    }

    private void handler(TableItem item, int column, Combo combo) {
        String input = combo.getText().trim();
        List<String> errors = dataEditor.validate(input);

        if(!errors.isEmpty()) {
            MessageBox messageBox = new MessageBox(combo.getShell(), SWT.ICON_ERROR|SWT.OK);
            messageBox.setText("Validation Error");
            messageBox.setMessage(String.join("\n", errors));
            messageBox.open();
            combo.setFocus();
            return;
        }

        item.setText(column, combo.getText());
        dataEditor.setValue(combo.getText());
        combo.dispose();
    }

    public void initEditor(TableItem item, int column, Combo combo) {
        List<String> items = dataEditor.getEnumerations();
        String[] items2 = items.toArray(new String[items.size()]);
        combo.setItems(items2);
        combo.setText(dataEditor.getValue());
        combo.addListener(SWT.FocusOut, e -> {
            handler(item, column, combo);
        });

        combo.addListener(SWT.KeyDown, e -> {
            if (e.keyCode == SWT.CR || e.keyCode == SWT.KEYPAD_CR) {
                handler(item, column, combo);
            }
        });

        combo.setFocus();
    }

}
