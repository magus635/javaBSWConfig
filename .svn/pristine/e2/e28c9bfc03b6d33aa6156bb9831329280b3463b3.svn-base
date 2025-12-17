/*******************************************************************************
 * Copyright (c) 2000, 2017 IBM Corporation and others.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     IBM Corporation - initial API and implementation
 *******************************************************************************/
package com.tongxin.swtools;


import static org.eclipse.swt.events.SelectionListener.widgetSelectedAdapter;

import java.util.List;
import java.util.Map;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.TreeEditor;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.FontData;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Item;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MenuItem;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.Tree;
import org.eclipse.swt.widgets.TreeColumn;
import org.eclipse.swt.widgets.TreeItem;
import org.eclipse.swt.widgets.Widget;

import com.tongxin.swtools.model.ContainerDef;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ModuleBuilderHelper;
import com.tongxin.swtools.model.ModuleDef;
import com.tongxin.swtools.model.ParamConfContainerDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;

class ConfigList {

    Shell shell;
	Display display;

    /* Controlling instance */
	final ShellTab instance;
    ExpandBarGroup expandBarGroup;
	/* Example widgets and groups that contain them */
	Tree tree1;
	TreeItem textNode1, imageNode1;
	Group treeGroup, imageTreeGroup, itemGroup;

	/* Controls and resources added to the "Colors and Fonts" group */
	static final int ITEM_FOREGROUND_COLOR = 3;
	static final int ITEM_BACKGROUND_COLOR = 4;
	static final int ITEM_FONT = 5;
	static final int CELL_FOREGROUND_COLOR = 6;
	static final int CELL_BACKGROUND_COLOR = 7;
	static final int CELL_FONT = 8;
	static final int HEADER_FOREGROUND_COLOR = 9;
	static final int HEADER_BACKGROUND_COLOR = 10;
	Color itemForegroundColor, itemBackgroundColor, cellForegroundColor, cellBackgroundColor, headerForegroundColor, headerBackgroundColor;
	Font itemFont, cellFont;

	static String [] columnTitles	= {ControlExample.getResourceString("TableTitle_0"),
			ControlExample.getResourceString("TableTitle_1"),
			ControlExample.getResourceString("TableTitle_2"),
			ControlExample.getResourceString("TableTitle_3")};

	static String[][] tableData = {
			{ ControlExample.getResourceString("TableLine0_0"),
					ControlExample.getResourceString("TableLine0_1"),
					ControlExample.getResourceString("TableLine0_2"),
					ControlExample.getResourceString("TableLine0_3") },
			{ ControlExample.getResourceString("TableLine1_0"),
					ControlExample.getResourceString("TableLine1_1"),
					ControlExample.getResourceString("TableLine1_2"),
					ControlExample.getResourceString("TableLine1_3") },
			{ ControlExample.getResourceString("TableLine2_0"),
					ControlExample.getResourceString("TableLine2_1"),
					ControlExample.getResourceString("TableLine2_2"),
					ControlExample.getResourceString("TableLine2_3") } };

	Point menuMouseCoords;

	/**
	 * Creates the Tab within a given instance of ControlExample.
	 */
	ConfigList(ShellTab instance) {
		this.instance = instance;
	}

	void makeTreeContentEditable() {
		makeTreeEditable(tree1);

	}

	private void makeTreeEditable(Tree tree) {
		final TreeEditor editor = new TreeEditor(tree);
		editor.horizontalAlignment = SWT.LEFT;
		editor.grabHorizontal = true;

	}


    private void treeDoubleClickListener(Tree tree, Event event) {        
        Point point = new Point(event.x, event.y);
        TreeItem item = tree.getItem(point);
        if (item == null) {
            return;
        }

        switch (item.getData()) {
            case ParamConfigContainerConfig config -> instance.showModule(config.getName(), config);
            case ParamConfContainerDef def -> {}
            default -> {}
        }

    }

    /**
	 * Create the event console popup menu.
	 */
	void createEventConsolePopup (Tree tree) {
		Menu popup = new Menu (shell, SWT.POP_UP);
		tree.setMenu (popup);

		MenuItem cut = new MenuItem (popup, SWT.PUSH);
		cut.setText ("Add");
		cut.addListener (SWT.Selection, event -> processConfigEvent(tree, event, "Add"));
		MenuItem copy = new MenuItem (popup, SWT.PUSH);
		copy.setText ("Delete");
		copy.addListener (SWT.Selection, event -> processConfigEvent(tree, event, "Delete"));

	}

    void addNotifier(ExpandBarGroup expandBarGroup) {
        this.expandBarGroup = expandBarGroup;
    }
    void removeHandler(ParamConfigContainerConfig node ) {
        for (TreeItem item: tree1.getItems()) {
            for (TreeItem childItem: item.getItems()) {
                ParamConfigContainerConfig configToCompare = (ParamConfigContainerConfig)childItem.getData();
                if (configToCompare  == node) {
                    childItem.dispose();
                }
            }
        }
    }

    void addHandler(ParamConfigContainerConfig node ) {
        for (TreeItem item: tree1.getItems()) {
            if(item.getText().equals(node.getDef().getName())) {
                TreeItem instanceItem = new TreeItem (item, SWT.NONE);
                setItemText(instanceItem, 0, node.getName());
                instanceItem.setData(node);
            }
            
        }
    }

    void addConfig(TreeItem item, ParamConfigContainerConfig newConfig, ContainerDef def) {
        TreeItem instanceItem = new TreeItem (item, SWT.NONE);
        setItemText(instanceItem, 0, newConfig.getName());
        instanceItem.setData(newConfig);
    }

    void deleteConfig(TreeItem item, ParamConfigContainerConfig node, ContainerDef def) {
		instance.removeModuleNode(def.getName(), node);
        //node.getGroup().getParent().remove(node);
        item.dispose();
    }

	void addConfig(ParamConfigContainerConfig newConfig){
		TreeItem itemNode = null;
		ContainerDef def = newConfig.getDef();
		for(TreeItem item : tree1.getItems()){
			if(item.getData() == def) {
				itemNode = item;
				break;
			}
		}

		if(itemNode != null) {
			addConfig(itemNode, newConfig, def);
		}
	}

    void processConfigEvent(Tree tree, Event event, String cmd) {
        TreeItem[] items = tree.getSelection();
        TreeItem item = items[0];
        if (item.getData() instanceof ParamConfigContainerConfig) {
            ParamConfigContainerConfig config = (ParamConfigContainerConfig)item.getData();
            if (cmd.equals("Add")) {
                addConfig(item.getParentItem(), config, config.getDef());
            } else if (cmd.equals("Delete")) {
                
                deleteConfig(item, config, config.getDef());
            }

        } else if (item.getData() instanceof ParamConfContainerDef) {
            ParamConfContainerDef def = (ParamConfContainerDef)item.getData();
            if (cmd.equals("Add")) {
                ParamConfigContainerConfig newConfig = instance.createModule(def.getName());
                instance.showModule(def.getName(), newConfig);
                addConfig(item, newConfig, def);
            } else if (cmd.equals("Delete")) {
                deleteConfig(item, null, def);
            }
        }
    }

	/**
	 * Creates the "Example" widgets.
	 */

    void loadConfigNode(Tree tree, IContext autosarContext) {
        /* middle transverse */ 
        for (Map.Entry<String, ModuleDef> entry  : autosarContext.getModuleDefList().entrySet()) {
            TreeItem subItem = new TreeItem (tree, SWT.NONE);
            setItemText(subItem, 0, entry.getKey());
            subItem.setData(entry.getValue());

            ParamConfigContainerConfig config = autosarContext.getModuleList().get(entry.getKey());
            if(config != null) {
                TreeItem instanceItem = new TreeItem (subItem, SWT.NONE);
                setItemText(instanceItem, 0, config.getName());
                instanceItem.setData(config);
            }

        }
    }

	void loadConfigTree (Group configListGroup, IContext autosarContext) {
		/* Cache the shell and display. */
		shell = configListGroup.getShell ();
		display = shell.getDisplay ();

        configListGroup.setText("ECUC");
        /* Compute the widget style */
		int style = SWT.LEFT_TO_RIGHT;

		/* Create the text tree */
		tree1 = new Tree (configListGroup, style);
        tree1.setLayoutData (new GridData (SWT.FILL, SWT.FILL, true, true));
        loadConfigNode(tree1, autosarContext);

        /* Add the listeners */
        tree1.addListener(SWT.MouseDoubleClick, event -> {
            treeDoubleClickListener(tree1, event);
        });

        createEventConsolePopup(tree1);

	}

	void setItemText(TreeItem item, int i, String node) {
		item.setText (node);
	}


	/**
	 * Gets the "Example" widget children's items, if any.
	 *
	 * @return an array containing the example widget children's items
	 */

	Item [] getExampleWidgetItems () {
		/* Note: We do not bother collecting the tree items
		 * because tree items don't have any events. If events
		 * are ever added to TreeItem, then this needs to change.
		 */
		Item [] columns1 = tree1.getColumns();

		Item [] allItems = new Item [columns1.length ];
		System.arraycopy(columns1, 0, allItems, 0, columns1.length);
		return allItems;
	}

	/**
	 * Gets the "Example" widget children.
	 */

	Widget [] getExampleWidgets () {
		return new Widget [] {tree1};
	}

	/**
	 * Returns a list of set/get API method names (without the set/get prefix)
	 * that can be used to set/get values in the example control(s).
	 */

	String[] getMethodNames() {
		return new String[] {"ColumnOrder", "Selection", "ToolTipText", "TopItem"};
	}



	TreeItem findItem(String value, TreeItem[] items) {
		for (TreeItem item : items) {
			if (item.getText().equals(value)) return item;
			item = findItem(value, item.getItems());
			if (item != null) return item;
		}
		return null;
	}

	/**
	 * Gets the text for the tab folder item.
	 */

	String getTabText () {
		return "Tree";
	}

	void packColumns (Tree tree) {
	}


	/**
	 * Sets the moveable columns state of the "Example" widgets.
	 */
	void setColumnsMoveable () {


	}

	/**
	 * Sets the resizable columns state of the "Example" widgets.
	 */
	void setColumnsResizable () {

	}


	/**
	 * Sets the initial sort indicator state and adds a listener
	 * to cycle through sort states and columns.
	 */
	void initializeSortState (final Tree tree) {
		/* Reset to known state: 'down' on column 0. */
		tree.setSortDirection (SWT.DOWN);
		TreeColumn [] columns = tree.getColumns();
		for (int i = 0; i < columns.length; i++) {
			TreeColumn column = columns[i];
			if (i == 0) tree.setSortColumn(column);
			SelectionListener listener = widgetSelectedAdapter(e -> {
				int sortDirection = SWT.DOWN;
				if (e.widget == tree.getSortColumn()) {
					/* If the sort column hasn't changed, cycle down -> up -> none. */
					switch (tree.getSortDirection ()) {
					case SWT.DOWN: sortDirection = SWT.UP; break;
					case SWT.UP: sortDirection = SWT.NONE; break;
					}
				} else {
					tree.setSortColumn((TreeColumn)e.widget);
				}
				tree.setSortDirection (sortDirection);
			});
			column.addSelectionListener(listener);
			column.setData("SortListener", listener);	//$NON-NLS-1$
		}
	}

	void resetSortState (final Tree tree) {
		tree.setSortDirection (SWT.NONE);
		TreeColumn [] columns = tree.getColumns();
		for (TreeColumn column : columns) {
			SelectionListener listener = (SelectionListener)column.getData("SortListener");	//$NON-NLS-1$
			if (listener != null) column.removeSelectionListener(listener);
		}
	}

}
