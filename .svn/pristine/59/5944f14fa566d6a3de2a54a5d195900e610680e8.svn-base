/*******************************************************************************
 * Copyright (c) 2000, 2013 IBM Corporation and others.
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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CCombo;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.custom.TableEditor;
import org.eclipse.swt.events.ControlAdapter;
import org.eclipse.swt.events.ControlEvent;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.ExpandBar;
import org.eclipse.swt.widgets.ExpandItem;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.TabFolder;
import org.eclipse.swt.widgets.TabItem;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.Widget;

import com.tongxin.swtools.ShellTab.ModuleItem;
import com.tongxin.swtools.editor.FloatingTableCheckBoxEditor;
import com.tongxin.swtools.editor.FloatingTableComboEditor;
import com.tongxin.swtools.editor.FloatingTableItemEditor;
import com.tongxin.swtools.editor.FloatingTableTextEditor;
import com.tongxin.swtools.editor.TableItemEditInterface;
import com.tongxin.swtools.editor.FloatingTableTextEditor;
import com.tongxin.swtools.editor.TextEditable;
import com.tongxin.swtools.model.ChoiceContainerConfig;
import com.tongxin.swtools.model.ChoiceContainerDef;
import com.tongxin.swtools.model.ContainerDef;
import com.tongxin.swtools.model.ModuleBuilderHelper;
import com.tongxin.swtools.model.ModuleDef;
import com.tongxin.swtools.model.ModuleBuilderHelper;
import com.tongxin.swtools.model.ParamConfContainerDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;
import com.tongxin.swtools.model.parameter.BooleanParamDef;
import com.tongxin.swtools.model.parameter.EnumerationParamDef;
import com.tongxin.swtools.model.parameter.ParameterDef;
import com.tongxin.swtools.model.ParameterValue;
import com.tongxin.swtools.model.ParameterValueConfigGroup;
import com.tongxin.swtools.model.ReferenceDef;
import com.tongxin.swtools.model.attribute.BooleanAttr;
import com.tongxin.swtools.model.attribute.MultiplicityAttr;
import com.tongxin.swtools.model.base.AutosarBaseDef;
import com.tongxin.swtools.model.base.AutosarIndexable;
import com.tongxin.swtools.model.ReferenceConfig;

class ExpandBarGroup {
    Shell shell;
	Display display;

    Color foregroundColor = new Color(new RGB(0, 128, 192));
    Color inactiveColor = new Color(new RGB(128, 128, 128));
    Color backgroundColor = new Color(new RGB(255, 255, 255));

    /* Controlling instance */
	final ControlExample instance;
    final ConfigList configTree;
    final ShellTab ownerTab;
    private boolean inLayout = false;
    Composite currentContentPage;
    Listener  resizeListner;
    List<Table> contentTableList = new ArrayList<Table>();

	/* Example widgets and groups that contain them */
    Composite parent;
    List<ExpandItemTuple> tupleList = new ArrayList<ExpandItemTuple>();
    
	/* Style widgets added to the "Style" group */
	Button verticalButton;

    class OptionalParameterTuple {
        final Button manager;
        final Text label;
        final Control valueControl;
        OptionalParameterTuple (Button manager, Text label, Control valueControl) {
            this.manager = manager;
            this.label = label;
            this.valueControl = valueControl;
        }
    }

    class ExpandItemTuple {
        final ExpandItem item;
        final Composite composite;
        final Composite exampleGroup;
        final Composite nameArea;
        ExpandItemTuple (ExpandItem item, Composite composite, Composite nameArea, Composite exampleGroup) {
            this.item = item;
            this.composite = composite;
            this.nameArea = nameArea;
            this.exampleGroup = exampleGroup;
        }
    }
	/**
	 *
     *  Creates the Tab within a given instance of ControlExample.
	 */
	ExpandBarGroup(ControlExample instance, ShellTab ownerTab, ConfigList configTree) {
		this.instance = instance;
        this.configTree = configTree;
        this.ownerTab = ownerTab;
	}

    void removeHandler(ParamConfigContainerConfig node) {
        for (Table table : contentTableList) {
            for(TableItem item : table.getItems()) {
                if( item.getData() == node) {
                    table.remove(table.indexOf(item));
                }
            }
        }
        
    }
    void loadModule(ModuleDef moduleDef, ParamConfigContainerConfig configSet, Composite parent) {
        this.parent = parent;
        shell = parent.getShell ();
		display = shell.getDisplay ();
        createParameterUI(moduleDef, configSet, parent, true);
    }

    void loadParmConfigContainerConfig(ParamConfContainerDef paramConfContainerDef, ParamConfigContainerConfig configSet, Composite parent) {
        this.parent = parent;
        shell = parent.getShell ();
		display = shell.getDisplay ();
        createParameterUI(paramConfContainerDef, configSet, parent, false);
    }

    Composite createNamArea(ParamConfigContainerConfig configSet, Composite parent, Boolean headerArea) {
        Composite composite = new Composite (parent, SWT.NONE);
		composite.setLayout(new GridLayout (4, false));

        int style = SWT.LEFT_TO_RIGHT;
        Text label = new Text (composite, style);
        label.setText("Name");
        label.setForeground(foregroundColor);
        label.setBackground(backgroundColor);
        label.setEditable(false);
        setParameterValueSize(label);

        Text text = new Text (composite, style|SWT.BORDER);
        text.setText(configSet.getName());
        setParameterValueSize(text);
        text.addModifyListener(event -> configSet.setName(text.getText()));

        if (headerArea) {
            Button homeButton = new Button(composite, style);
            homeButton.setText("Home");

            homeButton.addSelectionListener(widgetSelectedAdapter(event -> {
                /* find the root ancestor */
                ParamConfigContainerConfig config = ModuleBuilderHelper.getModuleConfig(configSet);
                ownerTab.refresh(config);
            }));

            Button upwordButton = new Button(composite, style);
            upwordButton.setText("Upword");
    
            upwordButton.addSelectionListener(widgetSelectedAdapter(event -> {
                /* find the root ancestor */
                ParamConfigContainerConfig parentConfig = ModuleBuilderHelper.getParentConfigWithinModule(configSet);
                if(parentConfig != null) {
                    ContainerDef parentDef = parentConfig.getDef();
                    if(parentDef instanceof ChoiceContainerDef) {
                        ownerTab.refresh((ParamConfigContainerConfig)parentConfig.getParent()); 
                    }else if(parentDef.isMultiple() || parentDef.isOptional()) {
                        ownerTab.refresh(parentConfig);
                    }else {
                        ownerTab.refresh((ParamConfigContainerConfig)parentConfig.getParent()); //TBD
                    }
                }
                    
            }));
        }

        return composite;
    }

    Composite createTableHeaderArea(AutosarBaseDef def, Composite parent) {
        Composite composite = new Composite (parent, SWT.NONE);
		composite.setLayout(new GridLayout (5, false));
        composite.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, false));

        int style = SWT.LEFT_TO_RIGHT;
        Text label = new Text (composite, style);
        label.setText(def.getName());
        label.setForeground(foregroundColor);
        label.setBackground(backgroundColor);
        label.setEditable(false);
        setParameterValueSize(label);

        return composite;
    }

    public Map<String, Integer> getDumplicateMap(ParamConfContainerDef paramConfContainerDef) {
        Map<String, Integer> dumplicateMap = new LinkedHashMap<>();
        for(ContainerDef childDef : paramConfContainerDef.getSubContainers()) {
            if(dumplicateMap.containsKey(childDef.getName())){
                dumplicateMap.put(childDef.getName(), 2);
            }else {
                dumplicateMap.put(childDef.getName(), 1);
            }
        }

        for(ReferenceDef childDef : paramConfContainerDef.getReferences()) {
            if(dumplicateMap.containsKey(childDef.getName())){
                dumplicateMap.put(childDef.getName(), 2);
            }else {
                dumplicateMap.put(childDef.getName(), 1);
            }
        }

        for(ContainerDef childDef : paramConfContainerDef.getSubContainers().stream().filter(x -> x instanceof ParamConfContainerDef).toList()) {
            for (ContainerDef grandsondDef : ((ParamConfContainerDef)childDef).getSubContainers()) {
                if(dumplicateMap.containsKey(grandsondDef.getName())){
                    dumplicateMap.put(childDef.getName(), 2);  /* make child dumplicate flag, not grandson. */
                    /* make origional one also dumplicate by check the dumplicate of grandson's name, scan from head until current child, and found one is enough */
                    for(ContainerDef childDef2 : paramConfContainerDef.getSubContainers().stream().filter(x -> x instanceof ParamConfContainerDef).toList()) {
                        if(childDef2.getName().equals(childDef.getName())){
                            break;
                        }
                        for (ContainerDef grandsondDef2 : ((ParamConfContainerDef)childDef2).getSubContainers()) {
                            if(dumplicateMap.containsKey(grandsondDef2.getName())){
                                dumplicateMap.put(childDef2.getName(), 2);  /* make child dumplicate flag, not grandson. */
                                break;
                            }
                        }
                    }

                }else {
                    dumplicateMap.put(grandsondDef.getName(), 1);
                }
            }

            for (ReferenceDef grandsondDef : ((ParamConfContainerDef)childDef).getReferences()) {
                if(dumplicateMap.containsKey(grandsondDef.getName())){
                    dumplicateMap.put(childDef.getName(), 2);   /* make child dumplicate flag, not grandson. */
                    /* make origional one also dumplicate by check the dumplicate of grandson's name, scan from head until current child, and found one is enough */
                    for(ContainerDef childDef2 : paramConfContainerDef.getSubContainers().stream().filter(x -> x instanceof ParamConfContainerDef).toList()) {
                        if(childDef2.getName().equals(childDef.getName())){
                            break;
                        }
                        for (ContainerDef grandsondDef2 : ((ParamConfContainerDef)childDef2).getSubContainers()) {
                            if(dumplicateMap.containsKey(grandsondDef2.getName())){
                                dumplicateMap.put(childDef2.getName(), 2);  /* make child dumplicate flag, not grandson. */
                                break;
                            }
                        }
                    }
                }else {
                    dumplicateMap.put(grandsondDef.getName(), 1);
                }
            }
        }

        return dumplicateMap;
    }
    /*
    * 1. single parameters and single reference are put in first page of tab folder, editting as form format;
    * 2.  multiple instance parameters and multiple instance reference are put in the successive pages of tab folder
    * 3. multiple instance sub-containers are put in the successive pages of tab folder,  editting as table format.
    * 4. optional sub-container , choice sub-container are  are also treated as table format editing;
    * 5. to simplify nevigation, for single instance sub-container instance, put it together in current layout, that means, puts its parameter and single 
    *    reference to the form, and all multiple instance references in the table.
    * 6. to simplify UI program, put choice container type's item in table, where selecting the specific target.  
    */
    void createParameterUI(ParamConfContainerDef paramConfContainerDef, ParamConfigContainerConfig configSet, Composite parent, boolean isModule) {
        createNamArea(configSet, parent, true);
        /* tab folder and items */
        TabFolder tabFolder = createParameterTable(configSet, parent);
        ScrolledComposite scrolledComposite = new ScrolledComposite (tabFolder, SWT.V_SCROLL | SWT.H_SCROLL);
        
        Composite currentGeneralPage = createConfigGeneralscrolledPage(configSet, tabFolder, scrolledComposite);
        /* pure parameter group for main config*/
        Composite parameterGroup = createParameterGroup(currentGeneralPage);
        loadParameter(configSet, parameterGroup);
        ExpandBar expandBar = createExpandBar(currentGeneralPage);

        Map<String, Integer> dumplicateMap = getDumplicateMap(paramConfContainerDef);

        for(ParameterDef childDef : paramConfContainerDef.getParameters()) {
            if(childDef.isMultiple()) {
                EcucTableViewer viewer = createParameterValueConfigViewer(configSet, childDef);
                buildTableItemUI(viewer, tabFolder);
            }
        }

        for(ReferenceDef childRef : paramConfContainerDef.getReferences()) {
            if(childRef.isMultiple()) {
                EcucTableViewer viewer = createReferenceConfigViewer(configSet, childRef);
                buildTableItemUI(viewer, tabFolder);
            }
        }

        for(ContainerDef childDef : paramConfContainerDef.getSubContainers()) {
            if(configSet.isNodeExist(childDef.getName())) {
                if(childDef instanceof ChoiceContainerDef) {
                    EcucTableViewer viewer = createChoiceContainerConfigViewer(configSet, (ChoiceContainerDef)childDef);
                    buildTableItemUI(viewer, tabFolder);
                }else if(childDef.isMultiple() || childDef.isOptional() || (dumplicateMap.get(childDef.getName()) > 1) ) {
                    EcucTableViewer viewer = createParamConfigContainerConfigViewer(configSet, (ParamConfContainerDef)childDef);
                    buildTableItemUI(viewer, tabFolder);
                } else {
                    ParamConfigContainerConfig childConfig = configSet.getSingle(childDef.getName());
                    ExpandItemTuple itemTuple = createOne(childConfig, expandBar);
                    Composite exampleGroup = itemTuple.exampleGroup;
                    loadParameter(childConfig, exampleGroup);

                    /* handle single instance container's container */
                    if(childDef instanceof ParamConfContainerDef) {
                        ParamConfContainerDef def2 = (ParamConfContainerDef)childDef;

                        for(ParameterDef grandsonDef : def2.getParameters()) {
                            if(grandsonDef.isMultiple()) {
                                EcucTableViewer viewer = createParameterValueConfigViewer(childConfig, grandsonDef);
                                buildTableItemUI(viewer, tabFolder);
                            }
                        }
                        for(ReferenceDef grandsonRef : def2.getReferences()) {
                            if(grandsonRef.isMultiple()) {
                                EcucTableViewer viewer = createReferenceConfigViewer(childConfig, grandsonRef);
                                buildTableItemUI(viewer, tabFolder);
                            }
                        }
                        for(ContainerDef grandsonDef: def2.getSubContainers()) {
                            if(grandsonDef instanceof ChoiceContainerDef) {
                                EcucTableViewer viewer = createChoiceContainerConfigViewer(childConfig, (ChoiceContainerDef)grandsonDef);
                                buildTableItemUI(viewer, tabFolder);
                            } else {
                                EcucTableViewer viewer = createParamConfigContainerConfigViewer(childConfig, (ParamConfContainerDef)grandsonDef);
                                buildTableItemUI(viewer, tabFolder);
                            }
                        }
                    }else {
                        System.out.println("WARING: createParameterUI not process " + childDef.getName());
                    }
                }
            }
        }
        

 
        computeCotentSize();
        Point point = currentGeneralPage.computeSize(SWT.DEFAULT, SWT.DEFAULT);
        scrolledComposite.setMinSize(point);
        parent.layout();
    }

    void updatePageLayout(TabFolder tabFolder, Composite tabFolderPage){
        if(currentContentPage != null){
            currentContentPage.removeListener(SWT.Resize, resizeListner);
        }

        resizeListner = e-> {
            /* detect tabFolder sub composite layout abnormal, when restore from screen lock. 
             * check content composite height is in similar size with folder's client area.
             * reforce tabFolder redraw by adjust a small size different.
             * must avoid recursive resize event.
            */
            System.out.println("xxxx");
            if((tabFolderPage.getSize().y >= tabFolder.getClientArea().height - 20) || inLayout == true) {
                return;
            }

            inLayout = true;
            
            tabFolder.setRedraw(false);
            tabFolder.setSize(tabFolder.getSize().x, tabFolder.getSize().y + 1);
            tabFolder.setRedraw(true);
            inLayout = false;
        };

        tabFolderPage.addListener(SWT.Resize, resizeListner);
        currentContentPage = tabFolderPage;

    }

    Composite createConfigGeneralPage(ParamConfigContainerConfig configSet, TabFolder tabFolder) {
        TabItem item = new TabItem (tabFolder, SWT.NONE);
        Composite tabFolderPage = new Composite (tabFolder, SWT.NONE);
        tabFolderPage.setLayout(new GridLayout ());
        tabFolderPage.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, true));

        item.setText ("General");
        item.setControl (tabFolderPage);
        item.setData (configSet);
        return tabFolderPage;
    }

    Composite createConfigGeneralscrolledPage(ParamConfigContainerConfig configSet, TabFolder tabFolder, ScrolledComposite scrolledComposite) {
        TabItem item = new TabItem (tabFolder, SWT.NONE);

        Composite tabFolderPage = new Composite (scrolledComposite, SWT.NONE);
        scrolledComposite.setContent(tabFolderPage);
        scrolledComposite.setExpandHorizontal(true);
        scrolledComposite.setExpandVertical(true);
        scrolledComposite.setLayout(new GridLayout ());
        scrolledComposite.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, true));

        tabFolderPage.setLayout(new GridLayout ());
        tabFolderPage.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, true));

        item.setText ("General");
        item.setControl (scrolledComposite);
        item.setData (configSet);
        return tabFolderPage;
    }

    Composite createContainerDefItem(AutosarBaseDef def, TabFolder tabFolder) {
        TabItem item = new TabItem (tabFolder, SWT.NONE);
        Composite tabFolderPage = new Composite (tabFolder, SWT.NONE);
        tabFolderPage.setLayout(new GridLayout ());
        tabFolderPage.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, true));
        
        item.setText (def.getName());
        item.setControl (tabFolderPage);
        item.setData (def);
        return tabFolderPage;
    }

    List<ParamConfigContainerConfig> getSingleDefinitionConfigList(ParamConfigContainerConfig configSet) {
        List<ParamConfigContainerConfig> list = configSet.getSubContainers().stream().filter(config -> 
            !((ParamConfContainerDef)config.getDef()).isMultiple()).collect(Collectors.toList());
        return list;
    }

    void updateTableViewer(EcucTableViewer viewer) {
        if(viewer.rowSource.getRows().size() >= viewer.maxCount) {
            viewer.addButton.setEnabled(false);
        }else {
            viewer.addButton.setEnabled(true);
        }
    }


    EcucTableViewer createParamConfigContainerConfigViewer(ParamConfigContainerConfig fatherConfig, ParamConfContainerDef def) {
        EcucTableViewer viewer = new EcucTableViewer(fatherConfig, def);

        viewer.registerDoubleClickHandler( x -> {
            ownerTab.refresh((ParamConfigContainerConfig)x);
        });

        viewer.registerRowSource( () -> fatherConfig.getSubContainers().stream().filter(config -> 
            config.getDef() == def).map(x -> (Object)x).toList()
        );

        viewer.registerGetIndexable( x -> (AutosarIndexable)x );

        viewer.registerRowUpdator((rowData, collumnData ) -> ((ParamConfigContainerConfig)rowData).getParam(collumnData.getName()).getDisplayValue()
            );
        
        viewer.registerRowAdd(() -> ModuleBuilderHelper.createParamConfigContainerConfig(fatherConfig, (ParamConfContainerDef)def)
        );

        viewer.registerRowRemove((rowData) -> fatherConfig.remove((ParamConfigContainerConfig)rowData)
        );

        viewer.registerEditiable((table) -> makeTableContentEditable(viewer.table));       

        viewer.enableNameCollumn(); /* it means the second collumn is "Name" */
        viewer.setMaxCount(def.getMaxCount());

        List<AutosarBaseDef> collumns = def.getParameters().stream().filter( parameterDef -> !parameterDef.isOptional() && !parameterDef.isMultiple())
                            .map(x -> (AutosarBaseDef)x).toList();
        viewer.initParameterCollumns(collumns);

        return viewer;
    }

    EcucTableViewer createChoiceContainerConfigViewer(ParamConfigContainerConfig fatherConfig, ChoiceContainerDef def) {
        EcucTableViewer viewer = new EcucTableViewer(fatherConfig, def);

        viewer.registerDoubleClickHandler( x -> {
            ownerTab.refresh(((ChoiceContainerConfigEditor)x).config.getValueRef());
        });

        viewer.registerRowSource( () -> fatherConfig.getSubContainers().stream().filter(config -> 
            config.getDef() == def).map(x -> (Object)(new ChoiceContainerConfigEditor(ownerTab.autosarContext, (ChoiceContainerConfig)x))).toList()
        );

        viewer.registerGetIndexable( x -> ((ChoiceContainerConfigEditor)x).config  );

        viewer.registerRowUpdator((rowData, collumnData ) -> ((DisplayParameterValue)rowData).getValue()
            );
        
        viewer.registerRowAdd(() -> {
            ChoiceContainerConfig config = ModuleBuilderHelper.createChoiceContainerConfig(fatherConfig, def);
            DisplayParameterValue newValue = new ChoiceContainerConfigEditor(ownerTab.autosarContext, config);
            return newValue;
        }
        );

        viewer.registerRowRemove((rowData) -> fatherConfig.remove((ChoiceContainerConfig)rowData)
        );

        viewer.registerEditiable((table) -> makeChoiceContainerTableContentEditable(viewer.table));

        viewer.enableNameCollumn(); /* it means the second collumn is "Name" */
        viewer.setMaxCount(def.getMaxCount());

        List<AutosarBaseDef> collumns = new ArrayList<>();
        collumns.add(def);
        viewer.initParameterCollumns(collumns);

        return viewer;
    }
    
    EcucTableViewer createReferenceConfigViewer(ParamConfigContainerConfig fatherConfig, ReferenceDef def) {
        EcucTableViewer viewer = new EcucTableViewer(fatherConfig, def);

        viewer.registerRowSource( () -> fatherConfig.getReferences().stream().filter(config -> 
            config.getDef() == def).map(x -> (Object)(new ReferenceConfigEditor(ownerTab.autosarContext, x))).toList()
        );

        viewer.registerGetIndexable( x -> ((ReferenceConfigEditor)x).config );

        viewer.registerRowUpdator((rowData, collumnData ) -> ((DisplayParameterValue)rowData).getValue()
            );
        
        viewer.registerRowAdd(() -> {
            ReferenceConfig config = ModuleBuilderHelper.createReferenceConfig(fatherConfig, (ReferenceDef)def);
            DisplayParameterValue newValue = new ReferenceConfigEditor(ownerTab.autosarContext, config);
            return newValue;
        }
        );

        viewer.registerRowRemove((rowData) -> fatherConfig.remove((ParamConfigContainerConfig)rowData)
        );

        viewer.registerEditiable((table) -> makeReferenceTableContentEditable(viewer.table));

        viewer.setMaxCount(def.getMaxCount());

        List<AutosarBaseDef> collumns = new ArrayList<>();
        collumns.add(def);
        viewer.initParameterCollumns(collumns);

        return viewer;
    }

    EcucTableViewer createParameterValueConfigViewer(ParamConfigContainerConfig fatherConfig, ParameterDef def) {
        EcucTableViewer viewer = new EcucTableViewer(fatherConfig, def);

        viewer.registerRowSource( () -> fatherConfig.getGroupParameters().get(def.getName()).getConfigurations().stream()
            .map(x -> (Object)(new CommonConfigEditor(ownerTab.autosarContext, x))).toList()
        );

        viewer.registerGetIndexable( x -> ((CommonConfigEditor)x).config );

        viewer.registerRowUpdator((rowData, collumnData ) -> ((DisplayParameterValue)rowData).getValue()
            );
        
        viewer.registerRowAdd(() -> {
            ParameterValue config = ModuleBuilderHelper.createParameterValue(fatherConfig, (ParameterDef)def);
            DisplayParameterValue newValue = new CommonConfigEditor(ownerTab.autosarContext, config);
            return newValue;
        }
        );

        viewer.registerRowRemove((rowData) -> fatherConfig.remove((ParameterValue)rowData)
        );

        viewer.registerEditiable((table) -> makeParameterValueTableContentEditable(viewer.table));

        viewer.setMaxCount(def.getMaxCount());

        List<AutosarBaseDef> collumns = new ArrayList<>();
        collumns.add(def);
        viewer.initParameterCollumns(collumns);

        return viewer;
    }
    
    void createTableCotent(EcucTableViewer viewer, Composite headerComposite, Composite page) {

        viewer.initUI(headerComposite, page);
        viewer.initCollumsUI();
        viewer.initTableUI();
        
        updateTableViewer(viewer);

        viewer.addButton.addSelectionListener(widgetSelectedAdapter(event -> {
            Object editContext = viewer.rowAdd.add();
            AutosarIndexable newConfig = viewer.getIndexable.getIndexable(editContext);
            viewer.addTable(viewer.table, editContext, newConfig);
            
            updateTableViewer(viewer);
        }));

        viewer.removeButton.addSelectionListener(widgetSelectedAdapter(event -> {
            int[] indexes = viewer.table.getSelectionIndices();
            for(Integer index : indexes) {
                AutosarIndexable config = viewer.getIndexable.getIndexable(viewer.table.getItem(index).getData());
                viewer.rowRemove.remove(config);
            }
            viewer.table.remove(indexes);
            for(int i=0; i< viewer.table.getItemCount(); i++) {
                viewer.table.getItem(i).setText(0, String.valueOf(i));
            }
            updateTableViewer(viewer);
        }));

        viewer.upButton.addSelectionListener(widgetSelectedAdapter(event -> {
            adjustTablePosition(viewer.table, true, viewer);
        }));

        viewer.downButton.addSelectionListener(widgetSelectedAdapter(event -> {
            adjustTablePosition(viewer.table, false, viewer);
        }));

        viewer.table.addListener(SWT.MouseDoubleClick, event -> {
			Point point = new Point(event.x, event.y);
			final TableItem item = viewer.table.getItem(point);
			if (item == null) {
				return;
			}
            if(viewer.doubleClickHandler != null) {
                viewer.doubleClickHandler.handle(item.getData());
            }
        });

        viewer.editableInterface.registerEditiable(viewer.table);

        packColumns(viewer.table);
        Control [] controls = {viewer.table};
        page.layout(controls);
        viewer.table.pack();
        page.pack();

    }


    void adjustTablePosition(Table table, boolean upDirection, EcucTableViewer viewer) {
        if (table.getSelectionCount() > 1) {
            return;
        }

        int index = table.getSelectionIndex();
        if((index == 0 && upDirection) || (index == (table.getItemCount()-1) && !upDirection)) {
            return;
        }

        AutosarIndexable indexData = viewer.getIndexable.getIndexable(table.getItem(index).getData());
        
        if(upDirection) {
            indexData.moveUp();
        }else {
            indexData.moveDown();
        }

        int firstIndexToMove;
        int newIndex;
        if(upDirection) {
            firstIndexToMove = index - 1;
            newIndex = index - 1;
        }else {
            firstIndexToMove = index;
            newIndex = index + 1;
        }

        for(int i=table.getItemCount()-1; i>=firstIndexToMove; i--) {
            table.remove(i);
        }

        List<Object> rows = viewer.rowSource.getRows();
        for(int i=firstIndexToMove; i< rows.size(); i++){
            viewer.addTable(table, rows.get(i), viewer.getIndexable.getIndexable(rows.get(i)));
        }
        
        table.layout();
        table.select(newIndex);
        System.out.println("adjustTablePosition " + index + " " + upDirection);
    }


    Control buildNameEditControl(Table table, TableItem item, int column, ParamConfigContainerConfig config) {
        Control valueController;
        int style = SWT.LEFT_TO_RIGHT;
    
        Text text = new Text (table, style|SWT.BORDER);
        TextEditable textDataEditor = new TextEditable() {

            @Override
            public String getValue() {
                return config.getName();
            }

            @Override
            public void setValue(String cotent) {
                config.setName(cotent);
            }

        };

        FloatingTableTextEditor editor = new FloatingTableTextEditor(textDataEditor);

        editor.initEditor(item, column, text);
        setParameterValueSize(text);
        
        valueController = text;
        return valueController;
    }

    Control buildChoiceContainerEditControl(Table table, TableItem item, int column) {
        Control valueController;
        final Combo combo=new Combo(table,SWT.None);
        ChoiceContainerConfigEditor configDataEditor = (ChoiceContainerConfigEditor)item.getData();
        FloatingTableComboEditor comboEditor = new FloatingTableComboEditor(configDataEditor);
        comboEditor.initEditor(item, column, combo);

        valueController = combo;
        return valueController;
    }

    Control buildParameterValueEditControl(Table table, TableItem item, int column, ParameterValue autosarParameterValue) {
        Control valueController;
        Button checkBox;
        Combo combo;
        int style = SWT.LEFT_TO_RIGHT;
        String value = autosarParameterValue.getValue();

        CommonConfigEditor parameterValue = new CommonConfigEditor(ownerTab.autosarContext, autosarParameterValue);
        AutosarBaseDef parameterDef = autosarParameterValue.getDef();
        if(parameterDef instanceof BooleanParamDef) {
            checkBox = new Button(table, SWT.CHECK);
            FloatingTableCheckBoxEditor checkBoxEditor = new FloatingTableCheckBoxEditor(() -> BooleanAttr.valueOf(value), cotent -> {
                String newValue = BooleanAttr.displayValueOf(cotent, value);
                parameterValue.setValue(newValue); 
                item.setText(column, newValue);
            });
            checkBoxEditor.initEditor(item, column, checkBox);
            
            valueController = checkBox;

        } else if(parameterDef instanceof EnumerationParamDef) {
            combo = new Combo (table, style | SWT.DROP_DOWN);
            EnumerationParamConfigEditor newDataEditor = new EnumerationParamConfigEditor(ownerTab.autosarContext, autosarParameterValue);
            FloatingTableComboEditor comboEditor = new FloatingTableComboEditor(newDataEditor);
            comboEditor.initEditor(item, column, combo);
            setParameterValueSize(combo);
            
            valueController = combo;
        } else if(parameterDef instanceof ReferenceDef) {
            combo = new Combo (table, style | SWT.DROP_DOWN);
            FloatingTableComboEditor comboEditor = new FloatingTableComboEditor(parameterValue);
            comboEditor.initEditor(item, column, combo);
            valueController = combo;
        } else {
            Text text = new Text (table, style|SWT.BORDER);
            FloatingTableTextEditor textDataEditor = new FloatingTableTextEditor(parameterValue);
            textDataEditor.initEditor(item, column, text);
            setParameterValueSize(text);

            valueController = text;
            
        }

        
        valueController.setData(parameterValue);
        return valueController;
    }

    void makeTableContentEditable(final Table table1) {
		// Create a Text editor
		final TableEditor editor = new TableEditor(table1);
		editor.horizontalAlignment = SWT.LEFT;
		editor.grabHorizontal = true;
        TableItemEditInterface tableItemDataEditor = new TableItemEditInterface() {
            @Override
            public Control handle(TableItem item, int column) {
                Control control = null;
                ParamConfigContainerConfig config = (ParamConfigContainerConfig)item.getData();
                if (column == 1) {
                    control = buildNameEditControl(table1, item, column, config);
                }else if (column > 1) {
                    String defName = table1.getColumn(column).getText();
                    ParameterValue autosarParameterValue = config.getSingleParameters().get(defName); /* only singles on this table editting */
                    control = buildParameterValueEditControl(table1, item, column, autosarParameterValue);
                }
                return control;
            }
        };
        
        FloatingTableItemEditor itemEditor = new FloatingTableItemEditor(tableItemDataEditor);
        itemEditor.initEditor(table1, editor);

	}

    void makeParameterValueTableContentEditable(final Table table1) {
		// Create a Text editor
		final TableEditor editor = new TableEditor(table1);
		editor.horizontalAlignment = SWT.LEFT;
		editor.grabHorizontal = true;
        TableItemEditInterface tableItemDataEditor = new TableItemEditInterface() {
            @Override
            public Control handle(TableItem item, int column) {
                Control control = null;
                CommonConfigEditor valueEditor = (CommonConfigEditor)item.getData();
                if (column == 1) {
                    control = buildParameterValueEditControl(table1, item, column, valueEditor.config);
                }
                return control;
            }
        };
        
        FloatingTableItemEditor itemEditor = new FloatingTableItemEditor(tableItemDataEditor);
        itemEditor.initEditor(table1, editor);

	}

    void makeReferenceTableContentEditable(final Table table1) {
		// Create a Text editor
		final TableEditor editor = new TableEditor(table1);
		editor.horizontalAlignment = SWT.LEFT;
		editor.grabHorizontal = true;
		// Listener to activate editor
        TableItemEditInterface tableItemDataEditor = new TableItemEditInterface() {
            @Override
            public Control handle(TableItem item, int column) {
                Control control = null;
                if (column > 0) {
                    final Combo combo=new Combo(table1,SWT.None);
                    ReferenceConfigEditor configEditor = (ReferenceConfigEditor)item.getData();
                    FloatingTableComboEditor comboEditor = new FloatingTableComboEditor(configEditor);
                    comboEditor.initEditor(item, column, combo);
                    control = combo;
                }
                return control;
            }
        };
        
        FloatingTableItemEditor itemEditor = new FloatingTableItemEditor(tableItemDataEditor);
        itemEditor.initEditor(table1, editor);

	}

    void makeChoiceContainerTableContentEditable(final Table table1) {
		// Create a Text editor
		final TableEditor editor =  new TableEditor(table1);
		editor.horizontalAlignment = SWT.LEFT;
		editor.grabHorizontal = true;
		// Listener to activate editor
        TableItemEditInterface tableItemDataEditor = new TableItemEditInterface() {
            @Override
            public Control handle(TableItem item, int column) {
                Control control = null;
                if (column == 1) {
                    ChoiceContainerConfigEditor configEditor = (ChoiceContainerConfigEditor)item.getData();
                    ParamConfigContainerConfig config = configEditor.config;
                    control = buildNameEditControl(table1, item, column, config);
                }else if (column > 1) {
                    control = buildChoiceContainerEditControl(table1, item, column);
                }
                return control;
            }
        };
        
        FloatingTableItemEditor itemEditor = new FloatingTableItemEditor(tableItemDataEditor);
        itemEditor.initEditor(table1, editor);

	}

	void packColumns (Table table) {
		int columnCount = table.getColumnCount();
		for (int i = 0; i < columnCount; i++) {
			TableColumn tableColumn = table.getColumn(i);
			tableColumn.pack();
		}
	}
    void buildTableItemUI(EcucTableViewer viewer,  TabFolder tabFolder) {
        Composite itemPage = createContainerDefItem(viewer.def, tabFolder);
        Composite headerComposite = createTableHeaderArea(viewer.def, itemPage);
        createTableCotent(viewer, headerComposite, itemPage);
        contentTableList.add(viewer.table);   /* for handling notifier from outside */

        /* update GUI layout */
        GridData gd = (GridData)headerComposite.getLayoutData();
        gd.heightHint = headerComposite.computeSize(SWT.DEFAULT, SWT.DEFAULT).y;

        gd = (GridData)itemPage.getLayoutData();
        gd.heightHint = itemPage.computeSize(SWT.DEFAULT, SWT.DEFAULT).y;

        headerComposite.layout();
        itemPage.layout();
    }

    void loadConfigTable(ParamConfigContainerConfig fatherConfig, AutosarBaseDef def, Composite headerComposite, Composite page) {

        GridData gd = (GridData)headerComposite.getLayoutData();
        gd.heightHint = headerComposite.computeSize(SWT.DEFAULT, SWT.DEFAULT).y;

        gd = (GridData)page.getLayoutData();
        gd.heightHint = page.computeSize(SWT.DEFAULT, SWT.DEFAULT).y;

        headerComposite.layout();
        page.layout();
        
    }

    TabFolder createParameterTable(ParamConfigContainerConfig configSet, Composite parent) {
        TabFolder tabFolder = new TabFolder (parent, SWT.NONE);
        tabFolder.setLayout(new GridLayout ());
        tabFolder.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, true));

        tabFolder.addListener(SWT.Selection, event -> {
			TabItem targetItem = tabFolder.getItem(tabFolder.getSelectionIndex());
            Composite composite = (Composite)targetItem.getControl();
            if (composite != null && !composite.isDisposed()) {
                updatePageLayout(tabFolder, composite);
            }

		});

        return tabFolder;
    }

    Composite createParameterGroup(Composite parent) {
        Composite composite = new Composite (parent, SWT.NONE);
		composite.setLayout(new GridLayout ());
        composite.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, false));

        Composite parameterGroup = new Composite (composite, SWT.NONE);
		parameterGroup.setLayout (new GridLayout (3, false));
		parameterGroup.setLayoutData (new GridData (SWT.FILL, SWT.FILL, true, false));
        return parameterGroup;
    }

    ExpandBar  createExpandBar (Composite parent) {

		/* Compute the widget style */
		int style = SWT.LEFT_TO_RIGHT;

		/* Create the example widgets */
		ExpandBar expandBar1 = new ExpandBar (parent, style);
        GridData gridDataExpandBar = new GridData(SWT.FILL, SWT.FILL, true, true);
        gridDataExpandBar.widthHint = 600;
        expandBar1.setLayoutData(gridDataExpandBar);
        expandBar1.setBackground(display.getSystemColor(SWT.COLOR_WHITE));
		return expandBar1;
	}

	/**
	 * Creates the "Example" widgets.
	 */

     ExpandItemTuple createOne (ParamConfigContainerConfig config, ExpandBar expandBar) {
		// First item
		Composite composite = new Composite (expandBar, SWT.NONE);
		composite.setLayout(new GridLayout ());
        composite.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, true));
        
		ExpandItem item = new ExpandItem (expandBar, SWT.NONE);
		item.setText(config.getDef().getName());

		item.setControl(composite);
		//item.setImage(instance.images[ControlExample.ciClosedFolder]);
        item.setExpanded(true);

        Composite nameArea = createNamArea(config, composite, false);
        Label label = new Label(composite, SWT.SEPARATOR | SWT.HORIZONTAL|SWT.SHADOW_OUT);
        label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

        Composite exampleGroup = new Composite (composite, SWT.NONE);
		exampleGroup.setLayout (new GridLayout (3, false));
		exampleGroup.setLayoutData (new GridData (SWT.FILL, SWT.FILL, true, true));

        ExpandItemTuple tuple = new ExpandItemTuple(item, composite, nameArea, exampleGroup);
        tupleList.add(tuple);
        return tuple;
	}

    void loadParameter (ParamConfigContainerConfig config, Composite exampleGroup) {
        /* Compute the widget style */

		int style = SWT.LEFT_TO_RIGHT;

        GridData gridData = new GridData();
        gridData.horizontalAlignment = GridData.FILL;
        gridData.horizontalSpan = 2;

        SelectionListener selectionListener = widgetSelectedAdapter(event -> {
            Button button = (Button) event.widget;
            Boolean checked = button.getSelection ();
            System.out.println("button checked " + checked);
            OptionalParameterTuple optionalTuple = (OptionalParameterTuple)button.getData();
            DisplayParameterValue parameterValue = (DisplayParameterValue)optionalTuple.valueControl.getData();
            if (checked) {
                parameterValue.enable();
                optionalTuple.label.setForeground(foregroundColor);
                optionalTuple.valueControl.setEnabled(checked);
            }else {
                parameterValue.disable();
                optionalTuple.label.setForeground(inactiveColor);
                optionalTuple.valueControl.setEnabled(checked);
            }
        });

        SelectionListener valueCheckBoxListener = widgetSelectedAdapter(event -> {
            Button button = (Button) event.widget;
            DisplayParameterValue parameterValue = (DisplayParameterValue)button.getData();
            Boolean newChecked = button.getSelection ();
            System.out.println("value checked " + newChecked);
            parameterValue.setValue(BooleanAttr.displayValueOf(newChecked, parameterValue.getValue()));
        });

        ModifyListener modifyListener = event -> {
            Widget valueControl = (Widget) event.widget;
            DisplayParameterValue parameterValue = (DisplayParameterValue)valueControl.getData();
            parameterValue.updateData(valueControl);
        };
        
        for (Map.Entry<String, DisplayParameterValue> entry : DisplayHelper.getDisplayParameter(ownerTab.autosarContext, config, (ParamConfContainerDef)config.getDef()).entrySet()) {
            /* layout as  optionalBox,  label,   checkBox/combo/text
             * optionalBox visible :  def-> isOptional,  
             *             checked:    
            */
            DisplayParameterValue parameterValue = entry.getValue();
            AutosarBaseDef parameterDef = parameterValue.getDef();
            Boolean optionalItem = parameterDef.isOptional();
            Boolean optionalValue = parameterValue.isEnabled();
            String value = parameterValue.getValue();

            Button checkBox;
            Combo combo;
            Control valueController;

            Button optionalBox = new Button(exampleGroup, SWT.CHECK);
            Text label = new Text (exampleGroup, style);
            if(parameterDef instanceof BooleanParamDef) {
                checkBox = new Button(exampleGroup, SWT.CHECK);
                Boolean checked = BooleanAttr.isMeaningTrue(value);
                checkBox.setSelection(checked);
                valueController = checkBox;

                checkBox.addSelectionListener (valueCheckBoxListener);
            } else if(parameterDef instanceof EnumerationParamDef) {
                combo = new Combo (exampleGroup, style | SWT.DROP_DOWN);
                List<String> items = ((EnumerationParamDef)parameterDef).getEnumerations();
                String[] items2 = items.toArray(new String[items.size()]); /* better way? */
                combo.setItems(items2);
                combo.setText(value);
                setParameterValueSize(combo);
                combo.addModifyListener(modifyListener);

                valueController = combo;
            } else if(parameterDef instanceof ReferenceDef) {
                combo = new Combo (exampleGroup, style | SWT.DROP_DOWN);
                List<String> items = parameterValue.getEnumerations();
                String[] items2 = items.toArray(new String[items.size()]); /* better way? */
                combo.setItems(items2);
                combo.setText(value);
                setReferenceValueSize(combo);
                combo.addModifyListener(modifyListener);

                valueController = combo;
            } else {
                Text text = new Text (exampleGroup, style|SWT.BORDER);
                text.setText(value);
                setParameterValueSize(text);
                text.addModifyListener(modifyListener);

                valueController = text;
            }
            valueController.setData(parameterValue);
 
		    label.setText(entry.getKey());
            label.setForeground(foregroundColor);
            label.setBackground(backgroundColor);
            label.setEditable(false);
            setParameterValueSize(label);
            
            if(optionalItem == false) {
                optionalBox.setVisible(false);
            }else {
                if(optionalValue)
                    label.setForeground(foregroundColor);
                else
                    label.setForeground(inactiveColor);
                optionalBox.setSelection(optionalValue);
                valueController.setEnabled(optionalValue);
            }

            // Text text = new Text (exampleGroup, style|SWT.BORDER);
            // text.setText(entry.getValue().getValue());
            // text.setLayoutData(gridData2);

            OptionalParameterTuple tuple = new OptionalParameterTuple(optionalBox, label, valueController);
            optionalBox.setData(tuple);
            optionalBox.addSelectionListener (selectionListener);
        }
        
    }

    void setParameterValueSize (Control control) {
        GridData gridData = new GridData();
        gridData.widthHint = 350;
        gridData.heightHint = SWT.DEFAULT;
        gridData.grabExcessHorizontalSpace = false;
        gridData.grabExcessVerticalSpace = false;
        gridData.horizontalAlignment =  SWT.LEFT;
        gridData.verticalAlignment = SWT.CENTER;
        
        control.setLayoutData (gridData);
	}

    void setReferenceValueSize (Control control) {
        GridData gridData = new GridData();
        gridData.widthHint = 600;
        gridData.heightHint = SWT.DEFAULT;
        gridData.grabExcessHorizontalSpace = false;
        gridData.grabExcessVerticalSpace = false;
        gridData.horizontalAlignment =  SWT.LEFT;
        gridData.verticalAlignment = SWT.CENTER;
        control.setLayoutData (gridData);
	}

    void setNameLableSize (Control control) {
        GridData gridData = new GridData();
        gridData.widthHint = 50;
        gridData.heightHint = SWT.DEFAULT;

        gridData.grabExcessHorizontalSpace = false;
        gridData.grabExcessVerticalSpace = false;
        gridData.horizontalAlignment =  SWT.LEFT;
        gridData.verticalAlignment = SWT.CENTER;
        control.setLayoutData (gridData);
	}

    void computeCotentSize() {
        int minX=0;
        for (ExpandItemTuple tuple : tupleList) {
            Point point = tuple.composite.computeSize(SWT.DEFAULT, SWT.DEFAULT);
            if (minX < point.x) {
                minX = point.x;
            }
            tuple.item.setHeight(point.y);
        }
    }

    void disposeAll() {
        if(parent != null) {
            for (Control control : parent.getChildren()) {
                control.dispose();
            }

            tupleList.clear();
        }
    }

}
