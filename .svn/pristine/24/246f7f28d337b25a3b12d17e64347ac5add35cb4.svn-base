/*******************************************************************************
 * Copyright (c) 2000, 2022 IBM Corporation and others.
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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabFolder2Listener;
import org.eclipse.swt.custom.CTabFolderEvent;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.FormAttachment;
import org.eclipse.swt.layout.FormData;
import org.eclipse.swt.layout.FormLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Shell;

import org.eclipse.swt.widgets.Widget;

import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ModuleBuilderHelper;
import com.tongxin.swtools.model.ModuleDef;
import com.tongxin.swtools.model.ParamConfContainerDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;


class ShellTab extends Tab {

	/* Style widgets added to the "Style" groups, and "Other" group */
	Button noParentButton, parentButton;
	Button noTrimButton, closeButton, titleButton, minButton, maxButton, borderButton, resizeButton, onTopButton, toolButton, sheetButton, shellTrimButton, dialogTrimButton, noMoveButton;
	Button createButton, closeAllButton;
	Button modelessButton, primaryModalButton, applicationModalButton, systemModalButton;
	Button imageButton;
	Group parentStyleGroup, modalStyleGroup;
    ModuleItem currentModuleItem;

	Composite mainFrameComposite;
    Composite contentComposite;
    ConfigList configTree;
	CTabFolder tabFolder;
	//List<ExpandBarGroup> moduleList = new ArrayList<ExpandBarGroup>();
	Map<String, ModuleItem> moduleMap = new LinkedHashMap<>();


	/* Variables used to track the open shells */
	int shellCount = 0;
	Shell [] shells = new Shell [4];

    //IContext autosarContext = Main.loadConfiguration(); Dom4JSample
    IContext autosarContext ;
	CommandParser commandParser;

	class ModuleItem {
		String moduleName;
		ExpandBarGroup expandBarGroup;
		CTabItem  tabItem;
		ParamConfigContainerConfig module;
		Composite contentComposite;
	}
	/**
	 * Creates the Tab within a given instance of ControlExample.
	 */
	ShellTab(ControlExample instance) {
		super(instance);
	}

	Composite createMainFrame (Composite shell) {

		/* Create a two column page. */
		mainFrameComposite = new Composite (shell, SWT.NONE);
		//mainFrameComposite.setBackground( shell.getDisplay().getSystemColor( SWT.COLOR_WHITE ) );
		//mainFrameComposite.setBackgroundMode(SWT.INHERIT_DEFAULT);

		//tabFolderPage = new Composite (shell, SWT.NONE);
		FormLayout layout = new FormLayout();
		//mainFrameComposite.setLayout (new GridLayout (3, false));
		mainFrameComposite.setLayout(layout);
		/* Create the "Example" and "Control" groups. */

        createConfigListGroup();
		createExampleGroup ();
		createControlGroup ();

		return mainFrameComposite;
	}
	/**
	 * Close all t
	 * he example shells.
	 */
	void closeAllShells() {
		for (int i = 0; i<shellCount; i++) {
			if (shells [i] != null & !shells [i].isDisposed ()) {
				shells [i].dispose();
				shells [i] = null;
			}
		}
		shellCount = 0;
	}

	/**
	 * Handle the Create button selection event.
	 *
	 * @param event org.eclipse.swt.events.SelectionEvent
	 */
	public void createButtonSelected(SelectionEvent event) {

		/*
		 * Remember the example shells so they
		 * can be disposed by the user.
		 */
		if (shellCount >= shells.length) {
			Shell [] newShells = new Shell [shells.length + 4];
			System.arraycopy (shells, 0, newShells, 0, shells.length);
			shells = newShells;
		}

		/* Compute the shell style */
		int style = SWT.NONE;
		if (noTrimButton.getSelection()) style |= SWT.NO_TRIM;
		if (noMoveButton.getSelection()) style |= SWT.NO_MOVE;
		if (closeButton.getSelection()) style |= SWT.CLOSE;
		if (titleButton.getSelection()) style |= SWT.TITLE;
		if (minButton.getSelection()) style |= SWT.MIN;
		if (maxButton.getSelection()) style |= SWT.MAX;
		if (borderButton.getSelection()) style |= SWT.BORDER;
		if (resizeButton.getSelection()) style |= SWT.RESIZE;
		if (onTopButton.getSelection()) style |= SWT.ON_TOP;
		if (toolButton.getSelection()) style |= SWT.TOOL;
		if (sheetButton.getSelection()) style |= SWT.SHEET;
		if (modelessButton.getSelection()) style |= SWT.MODELESS;
		if (primaryModalButton.getSelection()) style |= SWT.PRIMARY_MODAL;
		if (applicationModalButton.getSelection()) style |= SWT.APPLICATION_MODAL;
		if (systemModalButton.getSelection()) style |= SWT.SYSTEM_MODAL;

		/* Create the shell with or without a parent */
		if (noParentButton.getSelection ()) {
			shells [shellCount] = new Shell (style);
		} else {
			shells [shellCount] = new Shell (shell, style);
		}
		final Shell currentShell = shells [shellCount];
		currentShell.setBackgroundMode(SWT.INHERIT_DEFAULT);
		final Button button = new Button(currentShell, SWT.CHECK);
		button.setBounds(20, 20, 120, 30);
		button.setText(ControlExample.getResourceString("FullScreen"));
		button.addSelectionListener(widgetSelectedAdapter(e -> currentShell.setFullScreen(button.getSelection())));
		Button close = new Button(currentShell, SWT.PUSH);
		close.setBounds(160, 20, 120, 30);
		close.setText(ControlExample.getResourceString("Close"));
		close.addListener(SWT.Selection, event1 -> {currentShell.dispose(); shellCount--;});

		/* Set the size, title, and image, and open the shell */
		currentShell.setSize (300, 100);
		currentShell.setText (ControlExample.getResourceString("Title") + shellCount);
		if (imageButton.getSelection()) currentShell.setImage(instance.images[ControlExample.ciTarget]);
		if (backgroundImageButton.getSelection()) currentShell.setBackgroundImage(instance.images[ControlExample.ciBackground]);
		hookListeners (currentShell);
		currentShell.open ();
		shellCount++;
	}


    	/**
	 * Creates the "Example" group.
	 */
	@Override
	void createExampleGroup () {
		super.createExampleGroup ();

        tabFolder = new CTabFolder (mainFrameComposite, SWT.NONE);
        tabFolder.setLayout(new GridLayout ());
        //tabFolder.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, true));
		FormData fd2 = new FormData();
		fd2.left = new FormAttachment(17);
		fd2.right = new FormAttachment(90);
		fd2.top = new FormAttachment(0);
		fd2.bottom = new FormAttachment(100);
		tabFolder.setLayoutData(fd2);
		
		tabFolder.addListener(SWT.Selection, event -> {
			CTabItem item = tabFolder.getSelection();
			updateModuleSelection((ModuleItem)item.getData());
		});
		
		CTabFolder2Listener listner = new CTabFolder2Listener() {
			@Override
			public void close(CTabFolderEvent arg0) {
				CTabItem item = (CTabItem)arg0.item;
				removeModuleSelection((ModuleItem)item.getData());
			}

			@Override
			public void maximize(CTabFolderEvent arg0) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void minimize(CTabFolderEvent arg0) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void restore(CTabFolderEvent arg0) {
				// TODO Auto-generated method stub
				System.out.println("===outer tabFolder restore event");
				
			}

			@Override
			public void showList(CTabFolderEvent arg0) {
				// TODO Auto-generated method stub
				System.out.println("===outer tabFolder showlist event");
			}
			
		};
		tabFolder.addCTabFolder2Listener(listner);

	}

    void refresh (ParamConfigContainerConfig config) {
		if(currentModuleItem != null) {
			refresh(currentModuleItem, config);
		}
	}
	
    void refresh (ModuleItem moduleItem, ParamConfigContainerConfig config) {
		ExpandBarGroup expandBarGroup = moduleItem.expandBarGroup;
		Composite contentComposite = moduleItem.contentComposite;
		if(expandBarGroup != null)
		{
			expandBarGroup.disposeAll();
		}
        
        for (Control control : contentComposite.getChildren()) {
            control.dispose();
        }

        expandBarGroup = new ExpandBarGroup(instance, this, configTree);
		if(config.getDef() instanceof ModuleDef) {
			ModuleDef moduleDef = (ModuleDef)config.getDef();
			expandBarGroup.loadModule(moduleDef, config, contentComposite);
		}else {
			ParamConfContainerDef paramConfCOntainerDef = (ParamConfContainerDef)config.getDef();
			expandBarGroup.loadParmConfigContainerConfig(paramConfCOntainerDef, config, contentComposite);
		}
        
		configTree.addNotifier(expandBarGroup);
        
        //contentComposite.computeSize(SWT.DEFAULT, SWT.DEFAULT);
        //contentComposite.pack();
		contentComposite.requestLayout();
        //instance.refresh();

		moduleItem.expandBarGroup = expandBarGroup;

    }

    /**
	 * Creates the "Example" widgets.
	 */
	@Override
	void createExampleWidgets () {
 
	}

    ParamConfigContainerConfig createModule(String moduleName) {
        ParamConfigContainerConfig moduleConfig = ModuleBuilderHelper.createModuleDefConfig(autosarContext, moduleName);
        return moduleConfig;
    }

	void loadConfigList() {
        configTree = new ConfigList(this);
		configTree.loadConfigTree(configListGroup, autosarContext);

	}

	ModuleItem createModuleItem(String moduleName, ParamConfigContainerConfig configSet) {
		ModuleDef moduleDef = (ModuleDef)configSet.getDef();
		ExpandBarGroup expandBarGroup = new ExpandBarGroup(instance, this, configTree);

        // content layout.
		contentComposite = new Composite (tabFolder, SWT.NONE);
		contentComposite.setLayout(new GridLayout ());
        contentComposite.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, true));
        /* let expand bar as white as possible */
		contentComposite.setBackground(tabFolder.getDisplay().getSystemColor( SWT.COLOR_WHITE ));
        contentComposite.setBackgroundMode (SWT.INHERIT_FORCE);

		CTabItem item = new CTabItem (tabFolder, SWT.NONE | SWT.CLOSE);
        item.setText (moduleName);
        item.setControl (contentComposite);

		expandBarGroup.loadModule(moduleDef, configSet, contentComposite);
		ModuleItem moduleItem = new ModuleItem();
		moduleItem.moduleName = moduleName;
		moduleItem.expandBarGroup = expandBarGroup;
		moduleItem.tabItem = item;
		moduleItem.module = configSet;
		moduleItem.contentComposite = contentComposite;
		moduleMap.put(moduleName, moduleItem);

		item.setData(moduleItem);
		return moduleItem;

	}

	void showFirstModule() {
		for (Map.Entry<String, ModuleItem> entry : moduleMap.entrySet()) {
			showModule(entry.getKey(), entry.getValue().module);
			break;
		}
	}

	void showModule(String moduleName, ParamConfigContainerConfig configSet) {
		ModuleItem moduleItem = moduleMap.get(moduleName);
		if(moduleItem == null) {
			moduleItem = createModuleItem(moduleName, configSet);
		}
		
		if(currentModuleItem == null) {
			currentModuleItem = moduleItem;
		}

		tabFolder.setSelection(moduleItem.tabItem);
	}

	void updateModuleSelection(ModuleItem moduleItem) {
		currentModuleItem = moduleItem;
	}

	void removeModuleSelection(ModuleItem moduleItem) {
		moduleMap.remove(moduleItem.moduleName);
	}

	void removeModuleNode(String moduleName, ParamConfigContainerConfig configSet) {
		ModuleItem moduleItem = moduleMap.get(moduleName);
		if(moduleItem != null) {
			ExpandBarGroup expandBarGroup = moduleItem.expandBarGroup; 
			if(expandBarGroup != null)
			{
				expandBarGroup.removeHandler(configSet);
				expandBarGroup.disposeAll();
			}
			moduleItem.tabItem.dispose();
			moduleMap.remove(moduleName);

			for (Control control : moduleItem.contentComposite.getChildren()) {
				control.dispose();
			}
	
			moduleItem.contentComposite.requestLayout();
			ModuleBuilderHelper.removeModuleConfig(autosarContext, configSet);
		}
		
	}

    void codeGenerate () {
        testcode();
        OsCodeGenerator os = new OsCodeGenerator();
		String content = os.osHeader(autosarContext);
        String path = "Os_application_Cfg.h";

        try {
            // Java 11 , default StandardCharsets.UTF_8
            Files.writeString(Paths.get(path), content);
 
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void arxmlGenerate () {
		commandParser.outputConfigurationAll(autosarContext);
    }

	void createConfigListGroup () {
		configListGroup = new Group (mainFrameComposite, SWT.NONE);

		FormData fd1 = new FormData();
		fd1.left = new FormAttachment(0);
		fd1.right = new FormAttachment(17);
		fd1.top = new FormAttachment(0);
		fd1.bottom = new FormAttachment(100);
		configListGroup.setLayoutData(fd1);
		configListGroup.setLayout (new GridLayout ());
		//configListGroup.setLayoutData (new GridData (SWT.FILL, SWT.FILL, true, true));
		configListGroup.setText ("Tree");
		configListGroup.setBackground(configListGroup.getDisplay().getSystemColor( SWT.COLOR_WHITE ));
	}

	/**
	 * Creates the "Control" group.
	 */
	@Override
	void createControlGroup () {
		/*
		 * Create the "Control" group.  This is the group on the
		 * right half of each example tab.  It consists of the
		 * style group, the 'other' group and the size group.
		 */
		controlGroup = new Group (mainFrameComposite, SWT.NONE);
		controlGroup.setLayout (new GridLayout (2, true));
		//controlGroup.setLayoutData (new GridData (GridData.HORIZONTAL_ALIGN_FILL | GridData.VERTICAL_ALIGN_FILL));
		FormData fd3 = new FormData();
		fd3.left = new FormAttachment(90);
		fd3.right = new FormAttachment(100);
		fd3.top = new FormAttachment(0);
		fd3.bottom = new FormAttachment(100);
		controlGroup.setLayoutData(fd3);

		controlGroup.setText (ControlExample.getResourceString("Output"));
		controlGroup.setBackground(controlGroup.getDisplay().getSystemColor( SWT.COLOR_WHITE ));

        int style = SWT.LEFT_TO_RIGHT;
        Button generateButton = new Button(controlGroup, style);
        generateButton.setText("Generate");
        generateButton.addSelectionListener(widgetSelectedAdapter(event -> {
            //codeGenerate();
			arxmlGenerate();
        }));
	}

	/**
	 * Gets the text for the tab folder item.
	 */
	@Override
	String getTabText () {
		return "Shell";
	}

	@Override
	String[] getMethodNames() {
		return new String[] {"Alpha", "Bounds", "MinimumSize", "MaximumSize", "Modified", "Text"};
	}

	@Override
	Widget[] getExampleWidgets() {
		return shellCount == 0 ? new Widget[0] : shells;
	}

    void testcode() {
        IContext context = autosarContext;
        var module = context.getModule("Os");
        for(ParamConfigContainerConfig appMode : module.get("OsAppMode")) {
            String name = appMode.getName().toUpperCase();
            String value = String.format("0x%08X", appMode.getIndex());
            System.out.println("appMode " + name + ", " + value);

        }
    }

}
