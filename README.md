# AUTOSAR Configuration & Code Generation Tool

这是一个基于 Java 开发的 AUTOSAR 配置和代码生成工具。它旨在解析、编辑和生成 AUTOSAR ARXML 配置文件的工具，支持图形用户界面 (GUI) 和命令行界面 (CLI) 操作。

## 功能特性

*   **ARXML 解析与导入**: 支持导入 AUTOSAR 模块定义 (.epd, .arxml) 和配置文件 (.epc, .arxml)。
*   **多版本支持**: 支持配置 AUTOSAR 版本和 Scope (MCAL/Full)。
*   **配置编辑**:
    *   **GUI 模式**: 提供基于 SWT 的图形界面，以树形结构展示和编辑配置参数 (Parameters) 和引用 (References)。
    *   **CLI 模式**: 支持通过命令行指令进行批量导入、模块创建和配置生成。
*   **代码/配置生成**:
    *   支持导出修改后的配置为 ARXML/EPC 文件。
    *   包含特定模块的代码生成器 (如 `SaradcCodeGenerator`, `OsCodeGenerator`)。
*   **扩展性**: 基于 Eclipse SWT 构建界面，核心逻辑模块化 (Parsers, Generators, Model)。

## 构建与运行

### 依赖环境
*   Java Development Kit (JDK) 11 或更高版本
*   Maven

### 构建项目
在项目根目录下运行 Maven 构建命令：
```bash
mvn clean package
```

### 运行方式

#### 1. 图形界面 (GUI) 模式
直接运行生成的 jar 包或主类：
```bash
java -cp .;target\lib\*;target\classes com.tongxin.swtools.ControlExample
# 或者
java -jar target\hsmtool-0.0.1-SNAPSHOT.jar
```

#### 2. 命令行 (CLI) 模式
工具支持丰富的命令行参数进行自动化操作。

**基本语法**:
```bash
java -jar target\hsmtool-0.0.1-SNAPSHOT.jar [Options] [Commands]
```

**常用选项 (Options)**:
*   `-c, --cli`: 仅在 CLI 模式下运行 (不启动 GUI)。
*   `-s, --scope <arg>`: 指定作用域 (mcal 或 full，默认为 mcal)。
*   `-l, --level <arg>`: 指定 AUTOSAR 版本。
*   `-f, --filesuffix <arg>`: 指定输出文件后缀 (如 .arxml)。
*   `-o, --outputDir <arg>`: 指定生成文件的输出目录 (默认为 `output`)。
*   `-k, --strictOutput`: 开启严格输出模式。

**支持的命令 (Commands)**:
*   `importDefinition <file>`: 导入模块定义文件 (支持通配符)。可重复使用。
*   `importConfiguration <file>`: 导入模块配置文件。可重复使用。
*   `createModule <moduleName>`: 创建新模块。
*   `outputConfiguration <moduleName>`: 导出指定模块的配置。
*   `generate`: 导出所有模块的配置。

**示例**:
```bash
# 导入所有定义，加载特定配置，并导出所有配置
java -jar target\hsmtool-0.0.1-SNAPSHOT.jar --cli --outputDir=./gen \
    importDefinition all_defs\*.arxml \
    importConfiguration test_cases\epc_all_cases\*.epc \
    generate
```

## 项目结构主要目录说明

*   `src/main/java/com/tongxin/swtools`: 核心源码
    *   `model`: AUTOSAR 数据模型 (ARPackage, ModuleDef, ParameterDef 等)。
    *   `editor`: GUI 编辑器相关组件 (TableEditor, Interfaces)。
    *   `Main.java`: 测试入口。
    *   `ControlExample.java`: GUI 入口。
    *   `CommandParser.java`: 命令行解析逻辑。
*   `src/main/generated-sources/xtend`: Xtend 生成的代码 (如具体模块的 Code Generators)。
*   `test_cases`: 测试用例和示例配置文件。

## 许可证
(此处添加许可证信息，如未指定)
