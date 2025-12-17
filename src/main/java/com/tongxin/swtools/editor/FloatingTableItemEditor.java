package com.tongxin.swtools.editor;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.TableEditor;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;

import com.tongxin.swtools.model.ParamConfigContainerConfig;

public class FloatingTableItemEditor {

    TableItemEditInterface handler;

    public FloatingTableItemEditor(TableItemEditInterface handler) {
        this.handler = handler;
    }

    private static int findColumnContainingPoint(TableItem item, Point point) {
		for (int i = 0; i < item.getParent().getColumnCount(); i++) {
			Rectangle rect = item.getBounds(i);
			if (rect.contains(point)) {
				return i;
			}
		}
		return -1;
	}

    public void initEditor(final Table table1, final TableEditor editor) {
		// Listener to activate editor
		table1.addListener(SWT.MouseDown, event -> {
			Control oldEditor = editor.getEditor();
			if (oldEditor != null) {
				oldEditor.dispose();
			}

			Point point = new Point(event.x, event.y);
			final TableItem item = table1.getItem(point);
			if (item == null) {
				return;
			}

			final int column = findColumnContainingPoint(item, point);

            Control newEditor = handler.handle(item, column);

            if(newEditor != null) {
                //final Text newEditor = new Text(table1, SWT.NONE);
			    newEditor.setFocus();
			    editor.setEditor(newEditor, item, column);
            }

		});
    }

}
