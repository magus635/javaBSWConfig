package com.tongxin.swtools;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.apache.commons.cli.*;

import com.tongxin.swtools.model.ARPackage;
import com.tongxin.swtools.model.AutosarPathProcessor;
import com.tongxin.swtools.model.IContext;
import com.tongxin.swtools.model.ModuleBuilderHelper;
import com.tongxin.swtools.model.ModuleDef;
import com.tongxin.swtools.model.ParamConfigContainerConfig;
import com.tongxin.swtools.model.parameter.ParameterDef;

public class CommandParser {
    CommandLine commandLine;
    String outputDir = "output";

    IContext autosarContext = new IContext("CLI", "0");

    String[]  definitionSuffixs = {".epd", ".arxml"};
    String[]  configurationSuffixs = {".epc", ".arxml"};

    /* 
     * 1. command with zero arg (ZeroHander)
     * 2. command with most one arg  (MostOneHander)
     * 3. command with one arg, but can repeat, (RepeatHander)
     * 4. command with serveral arg mandatory  (VariableHander)
     */
    public interface CommandHandler {
        void handle(CommandResult cmd);
        int  getArgLimit();
    }

    public interface VariableArguable {
        void process(String... args);
    }

    public interface OneArguable {
        void process(String arg);
    }

    public interface ZeroArguable {
        void process();
    }

    public class RepeatHander implements CommandHandler{
        int argLimit;
        OneArguable handler;
        public RepeatHander(OneArguable handler) {
            argLimit = -1;
            this.handler =handler;
        }
        public void handle(CommandResult cmd) {
            for(String arg : cmd.args){
                handler.process(arg);
            }
        }
        @Override
        public int getArgLimit() {
            return argLimit;
        }
    } 

    public class MostOneHander implements CommandHandler{
        int argLimit;
        OneArguable handler;
        public MostOneHander(String defaultValue, OneArguable handler) {
            argLimit = 1;
            this.handler =handler;
        }
        public void handle(CommandResult cmd) {
            for(String arg : cmd.args){
                handler.process(arg);
            }
        }
        @Override
        public int getArgLimit() {
            return argLimit;
        }
    } 

    public class ZeroHander implements CommandHandler{
        int argLimit;
        ZeroArguable handler;
        public ZeroHander(ZeroArguable handler) {
            argLimit = 0;
            this.handler =handler;
        }
        
        public void handle(CommandResult cmd) {
            handler.process();
        }

        @Override
        public int getArgLimit() {
            return argLimit;
        }
    } 

    public class VariableHander implements CommandHandler{
        int argLimit;
        VariableArguable handler;
        public VariableHander(int argLimit, VariableArguable handler) {
            this.argLimit = argLimit;
            this.handler =handler;
        }
        public void handle(CommandResult cmd) {
            for(String arg : cmd.args){
                handler.process(cmd.args.toArray(new String[0]));
            }
        }
        @Override
        public int getArgLimit() {
            return argLimit;
        }
    } 

    public class CommandResult {
        String cmd;
        List<String> args = new ArrayList<>();
        CommandHandler handler;
    }

    Map<String, CommandHandler> cmdMap = new LinkedHashMap<>();

    public class TokenProcessor {
        List<CommandResult> commands = new ArrayList<>();
        String[] inputCommands;
        int cursor=0;

        public TokenProcessor(String[] inputCommands) {
            this.inputCommands = inputCommands;
        }

        public String nextToken() {
            String token = null;
            if(cursor < inputCommands.length) {
                token = inputCommands[cursor];
                cursor++;
            }
            return token;
        }

        public String peekNextToken() {
            String token = null;
            if(cursor < inputCommands.length) {
                token = inputCommands[cursor];
            }
            return token;
        }

        public boolean parse() {
            boolean result = true;
            String token = nextToken();
            
            while(token != null && cmdMap.containsKey(token)){
                int arg_number = cmdMap.get(token).getArgLimit();
                String peekToken = null;
                CommandResult cmd = new CommandResult();
                cmd.handler = cmdMap.get(token);

                cmd.cmd = token;
                if(arg_number > 0){
                    while(arg_number > 0){
                        token = nextToken();
                        if(token != null && !cmdMap.containsKey(token)){
                            cmd.args.add(token);
                            arg_number--;
                        }else {
                            result = false;
                            break;
                        }
                    }
                }else if(arg_number < 0){
                    token = nextToken();
                    while(token != null && !cmdMap.containsKey(token)) {
                        arg_number = 0; // at least one is OK.
                        cmd.args.add(token);
                        if(peekToken != null){
                            peekToken = nextToken();  /* consume one used. */
                        }
                        peekToken = peekNextToken();
                        token = peekToken;
                    }
                }
                
                if(arg_number == 0){
                    commands.add(cmd);
                }else {
                    result = false;
                    break;
                }
                token = nextToken();
            }
            if(token != null){
                result = false;
            }
            return result;

        }

    }
    public void parse(String[] args) {
        // 定义命令行参数
        Options options = new Options();

        Option cliOption = new Option("c", "cli", false, "only in cli mode");
        cliOption.setRequired(false); 
        options.addOption(cliOption);

        Option autosarVersionOption = new Option("s", "scope", true, "specify mcal or full, it also affect xml standalone attribute");
        autosarVersionOption.setRequired(false); 
        options.addOption(autosarVersionOption);

        Option levelOption = new Option("l", "level", true, "specify autosar version");
        levelOption.setRequired(false); 
        options.addOption(levelOption);

        Option fileOption = new Option("f", "filesuffix", true, "specify file suffix");
        fileOption.setRequired(false); 
        options.addOption(fileOption);

        Option outputDirOption = new Option("o", "outputDir", true, "specify output dir with generate command");
        fileOption.setRequired(false); 
        options.addOption(outputDirOption);

        Option strictOutputOption = new Option("k", "strictOutput", false, "specify file suffix");
        strictOutputOption.setRequired(false); 
        options.addOption(strictOutputOption);

        // 解析命令行参数
        CommandLineParser parser = new DefaultParser();
        try {
            commandLine = parser.parse(options, args);
        } catch (ParseException e) {
            System.out.println(e.getMessage());

            System.exit(1);
        }
    }

    void importDefinitions(IContext iContext, String importFile) {
        List<File> fileList = findFileListWithExtension(importFile, definitionSuffixs);
        for(File file : fileList) {
            importDefinition(iContext, file);
        }


    }

    void importDefinition(IContext iContext, File importFile) {
        IContext importContext = ArPackageParser.loadDefinition(importFile);


        Map<String, ARPackage> packages = importContext.getARPackageList();
        for (Map.Entry<String, ARPackage> entry : packages.entrySet()) {
            iContext.insertARPackage(entry.getKey(), entry.getValue());
        }

        Map<String, ModuleDef> modules = importContext.getModuleDefList();
        for (Map.Entry<String, ModuleDef> entry : modules.entrySet()) {
            iContext.insertModuleDef(entry.getKey(), entry.getValue());
        }


    }

    void mergeConfiguration(IContext iContext, IContext importContext) {

        if(iContext == null) {
            iContext = importContext;
        }else {
            Map<String, ARPackage> packages = importContext.getARPackageList();
            for (Map.Entry<String, ARPackage> entry : packages.entrySet()) {
                iContext.insertARPackage(entry.getKey(), entry.getValue());
            }
    
            Map<String, ParamConfigContainerConfig> modules = importContext.getModuleList();
            for (Map.Entry<String, ParamConfigContainerConfig> entry : modules.entrySet()) {
                String moduleName = entry.getKey();
                iContext.insertModule(moduleName, entry.getValue());
                iContext.putModuleFileName(moduleName, importContext.getModuleFileName(moduleName));
            }

        }

    }

    void importConfigurations(IContext iContext, String importFile) {
        List<File> fileList = findFileListWithExtension(importFile, configurationSuffixs);
        for(File file : fileList) {
            IContext builderContex = new IContext("ecuc", "0");
            ArPackageParser.loadConfiguration(iContext, file, builderContex);
            mergeConfiguration(iContext, builderContex);
        }
    }

    void outputConfiguration(IContext iContext, String importFile) {
        ParamConfigContainerConfig moduleConfig = iContext.getModule(importFile);
        String moduleName = moduleConfig.getDef().getName();  //or from key
        String autosarPath = AutosarPathProcessor.getAutosarPath(moduleConfig);
        String[] autosarPathArray = AutosarPathProcessor.splitAbsolutePath(autosarPath);
        
        String defaultFileSuffix = iContext.getAutosarVersionManager().getArxmlSuffix();
        String fileName = iContext.getModuleFileName(moduleName);
        if(fileName != null){
            fileName = this.outputDir + "\\" + fileName;
        }else {
            fileName = this.outputDir + "\\" + moduleName + defaultFileSuffix;
        }

        ArPackageGenerator.outputConfiguration(iContext, autosarPathArray, fileName);
    }

    public void outputConfigurationAll(IContext iContext) {
        for (Map.Entry<String, ParamConfigContainerConfig> entry : iContext.getModuleList().entrySet()) {
            ParamConfigContainerConfig moduleConfig = entry.getValue();
            String moduleName = moduleConfig.getDef().getName();  //or from key
            String autosarPath = AutosarPathProcessor.getAutosarPath(moduleConfig);
			String[] autosarPathArray = AutosarPathProcessor.splitAbsolutePath(autosarPath);
            
            String fileName = iContext.getModuleFileName(moduleName);
            if(fileName != null){
                fileName = this.outputDir + "\\" + fileName;
            }else {
                fileName = this.outputDir + "\\" + moduleName + ".epc";
            }
			//suppose module is same as arpackage name
			ArPackageGenerator.outputConfiguration(iContext, autosarPathArray, fileName);
		}
    }

    void createModule(IContext iContext, String moduleName) {
        ModuleBuilderHelper.createModuleDefConfig(iContext, moduleName);
    }

    public static List<File> findFileListWithExtension(String filePath, final String[] extensions) {
        File file = new File(filePath);
        List<File> resultList = new ArrayList<>();

        FilenameFilter filter = (dir, name) -> Stream.of(extensions).anyMatch(suffix -> name.endsWith(suffix));

        if (file.isDirectory()) {
            File[] files = file.listFiles(filter);
            if (files != null) {
                for (File childFile : files) {
                    resultList.add(childFile);
                }
            }

        }else {
            resultList.add(file);
        }
        
        return resultList;
    }

    public IContext process() {

        if(commandLine.hasOption("scope")) {
			autosarContext.getAutosarVersionManager().setScope(commandLine.getOptionValue("scope"));
		}
        if(commandLine.hasOption("level")) {
			autosarContext.getAutosarVersionManager().setLevel(commandLine.getOptionValue("level"));
		}
        if(commandLine.hasOption("filesuffix")) {
			autosarContext.getAutosarVersionManager().setArxmlSuffix(commandLine.getOptionValue("filesuffix"));
		}

        if(commandLine.hasOption("strictOutput")) {
			autosarContext.getAutosarVersionManager().setStrictOutput(true);
		}

        if(commandLine.hasOption("outputDir")) {
			this.outputDir = commandLine.getOptionValue("outputDir");
		}

        //File ecucTemplateFile = new File("AUTOSAR_CP_MOD_ECUConfigurationParameters_2311.arxml");
        File ecucTemplateFile = new File("AUTOSAR_MOD_ECUConfigurationParameters.arxml");
        //autosarContext = ArPackageParser.loadDefinition(ecucTemplateFile);
        //autosarContext = ArPackageParser.loadConfiguration("Crypto.epc");
        //autosarContext = ArPackageParser.loadConfiguration("AUTOSAR_MOD_BSWServiceInterfaces.arxml");
        //autosarContext = ArPackageParser.loadConfiguration("EcuExtract.arxml");
        //autosarContext = ArPackageParser.loadConfiguration("AUTOSAR_MOD_BSWServiceInterfaces.arxml");

        
        cmdMap.put("importDefinition", new RepeatHander(  y -> importDefinitions(autosarContext, y)));
        cmdMap.put("importConfiguration", new RepeatHander( y -> importConfigurations(autosarContext, y)));
        cmdMap.put("createModule", new RepeatHander( y -> createModule(autosarContext, y)));
        cmdMap.put("outputConfiguration", new RepeatHander( y -> outputConfiguration(autosarContext, y)));
        cmdMap.put("generate", new ZeroHander( () -> outputConfigurationAll(autosarContext)));
      
        /* proccess user command */
        String [] inputCommands = commandLine.getArgs();
        TokenProcessor processor = new TokenProcessor(inputCommands);

        if(!processor.parse()) {
            System.out.println("command error");
            System.exit(1);
        }

        for(CommandResult cmd : processor.commands) {
            cmd.handler.handle(cmd);
        }
        
        return autosarContext;

    }


}
