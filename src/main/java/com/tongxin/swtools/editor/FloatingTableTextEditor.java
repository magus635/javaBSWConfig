package com.tongxin.swtools.editor;

import java.util.List;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;

public class FloatingTableTextEditor {

    TextEditable editor;

    public FloatingTableTextEditor(TextEditable editor) {
        this.editor = editor;
    }

    private void handler(TableItem item, int column, Text text) {
        String input = text.getText().trim();
        List<String> errors = editor.validate(input);
        
        if(!errors.isEmpty()) {
            MessageBox messageBox = new MessageBox(text.getShell(), SWT.ICON_ERROR|SWT.OK);
            messageBox.setText("Validation Error");
            messageBox.setMessage(String.join("\n", errors));
            messageBox.open();
            text.setFocus();
            return;
        }

        item.setText(column, text.getText());
        editor.setValue(text.getText());
        text.dispose();
    }

    public void initEditor(TableItem item, int column, Text text) {
        text.setText(editor.getValue());
        text.addListener(SWT.FocusOut, e -> {
            handler(item, column, text);
        });

        text.addListener(SWT.KeyDown, e -> {
            if (e.keyCode == SWT.CR || e.keyCode == SWT.KEYPAD_CR) {
                handler(item, column, text);
            }
        });

        text.selectAll();
    }

}
