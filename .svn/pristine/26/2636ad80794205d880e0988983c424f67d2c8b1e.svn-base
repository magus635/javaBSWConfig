package com.tongxin.swtools;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;

import com.tongxin.swtools.editor.TableDataInterface;
import com.tongxin.swtools.editor.TableDoubleClickInterface;
import com.tongxin.swtools.editor.TableEditiableInterface;
import com.tongxin.swtools.editor.TableItemAddInterface;
import com.tongxin.swtools.editor.TableItemContextInterface;
import com.tongxin.swtools.editor.TableItemAddInterface;
import com.tongxin.swtools.editor.TableItemRemoveInterface;
import com.tongxin.swtools.editor.TableItemUpdateInterface;
import com.tongxin.swtools.editor.TextEditable;
import com.tongxin.swtools.model.ChoiceContainerDef;
import com.tongxin.swtools.model.ContainerDef;
import com.tongxin.swtools.model.ParamConfContainerDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;
import com.tongxin.swtools.model.ParameterValue;
import com.tongxin.swtools.model.ReferenceDef;
import com.tongxin.swtools.model.base.AutosarBaseDef;
import com.tongxin.swtools.model.base.AutosarIndexable;
import com.tongxin.swtools.model.parameter.ParameterDef;

public class EcucTableViewer {
    boolean nameCollumnFlag = false;
    int columnStartIndex = 1;
    int maxCount = 1;
    
    Button addButton;
    Button removeButton;
    Button upButton;
    Button downButton;
    Table table;
    TableDoubleClickInterface doubleClickHandler;
    TableDataInterface rowSource;           /* retrive rows  */
    TableItemUpdateInterface  rowUpdator;  /* update row cotent by user, */
    TableItemAddInterface  rowAdd;
    TableItemRemoveInterface rowRemove;
    TableItemContextInterface  getIndexable;
    TableEditiableInterface   editableInterface;

    AutosarBaseDef def;
    ParamConfigContainerConfig fatherConfig;
    List<ParameterDef>  displayParameterList = new ArrayList<>();
    List<AutosarBaseDef>  displayParameterList2 = new ArrayList<>();
    EcucTableViewer(ParamConfigContainerConfig fatherConfig, AutosarBaseDef def) {
        this.fatherConfig = fatherConfig;
        this.def = def;
        extractDisplayParameters();
    }

    EcucTableViewer(ParamConfigContainerConfig fatherConfig, ReferenceDef def) {
        this.fatherConfig = fatherConfig;
        this.def = def;
    }

    EcucTableViewer(ParamConfigContainerConfig fatherConfig, ChoiceContainerDef def) {
        this.fatherConfig = fatherConfig;
        this.def = def;
    }

    EcucTableViewer(ParamConfigContainerConfig fatherConfig, ParameterDef def) {
        this.fatherConfig = fatherConfig;
        this.def = def;
    }

    void registerDoubleClickHandler(TableDoubleClickInterface handler) {
        this.doubleClickHandler = handler;
    }

    void registerRowSource(TableDataInterface rowSource) {
        this.rowSource = rowSource;
    }

    void registerGetIndexable(TableItemContextInterface  getIndexable) {
        this.getIndexable = getIndexable;
    }

    void registerRowUpdator(TableItemUpdateInterface rowUpdator) {
        this.rowUpdator = rowUpdator;
    }

    void registerRowAdd(TableItemAddInterface rowAdd) {
        this.rowAdd = rowAdd;
    }

    void registerRowRemove(TableItemRemoveInterface rowRemove) {
        this.rowRemove = rowRemove;
    }

    void registerEditiable(TableEditiableInterface   editableInterface) {
        this.editableInterface = editableInterface;
    }
    
    void setMaxCount(int maxCount) {
        this.maxCount = maxCount;
    }

    void enableNameCollumn() {
        nameCollumnFlag = true;
        columnStartIndex = 2;
    }

    void initParameterCollumns(List<AutosarBaseDef> displayParameterLis2) {
        this.displayParameterList2 = displayParameterLis2;
    }

    void initUI(Composite headerComposite, Composite page){
        int style = SWT.LEFT_TO_RIGHT;

        Button addButton = new Button (headerComposite, style);
        addButton.setText("Add");
        Button removeButton = new Button (headerComposite, style);
        removeButton.setText("Remove");
        Button upButton = new Button (headerComposite, style);
        upButton.setText("Up");
        Button downButton = new Button (headerComposite, style);
        downButton.setText("Down");

        Table table = new Table (page, style|SWT.BORDER | SWT.FULL_SELECTION);
        table.setLayout(new GridLayout ());
        table.setLayoutData (new GridData(SWT.FILL, SWT.FILL, true, true));
        table.setHeaderVisible(true);
		table.setLinesVisible(true);

        this.addButton = addButton;
        this.removeButton = removeButton;
        this.upButton = upButton;
        this.downButton = downButton;
        this.table = table;
    }

    void initCollumsUI() {
        /* 1st collumn is Index, 2nd collumn is Name */
        TableColumn indexColumn = new TableColumn(table, SWT.NONE);
		indexColumn.setText("Index");
        if(nameCollumnFlag) {
            TableColumn nameColumn = new TableColumn(table, SWT.NONE);
            nameColumn.setText("Name");
        }
        
        for(AutosarBaseDef parameterDef: displayParameterList2) {
            TableColumn tableColumn = new TableColumn(table, SWT.NONE);
			tableColumn.setText(parameterDef.getName());
        }
    }

    void initTableUI() {
        List<Object> rows = rowSource.getRows();
        for(Object rowData : rows) {
            addTable(table, rowData, getIndexable.getIndexable(rowData));
        }
    }

    void addTable (Table table, Object rowData, AutosarIndexable indexableObj) {
        TableItem item = new TableItem (table, SWT.NONE);
        item.setText(0, String.valueOf(indexableObj.getIndex()));
        int columnIndex = columnStartIndex;

        if(nameCollumnFlag){
            /* only config container has name  */
            AutosarIndexable indexable = (ParamConfigContainerConfig)getIndexable.getIndexable(rowData);
            ParamConfigContainerConfig config = (ParamConfigContainerConfig)indexable;
            item.setText(1, config.getName());
        }
        
        for(AutosarBaseDef def: displayParameterList2) {
            String text = rowUpdator.update(rowData, def);
            item.setText(columnIndex, text);
            columnIndex++;
        }
        item.setData(rowData);

    }

    private void extractDisplayParameters() {
        for(ParameterDef parameterDef: ((ParamConfContainerDef)def).getParameters()) {
            if(!parameterDef.isOptional() && !parameterDef.isMultiple()) {
                displayParameterList.add(parameterDef);
            }
        }
    }

    public List<ParameterDef> getDisplayParameters() {
        return displayParameterList;
    }

}
