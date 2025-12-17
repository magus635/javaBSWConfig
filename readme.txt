
启动方式：
java -cp .;target\lib\swt.jar;target\lib\dom4j-2.1.4.jar;target\lib\commons-cli-1.10.0.jar;target\classes com.tongxin.swtools.ControlExample 
或者
java -jar target\hsmtool-0.0.1-SNAPSHOT.jar 


支持的命令格式举例： （命令参数支持多参数）
importDefinition  epd                                                             导入指定目录里的arxml配置
importDefinition  Crypto_THA6206_LFBGA292.arxml            导入arxml配置定义文件
createModule Crypto                                                              创建模块的配置实例
importConfiguration epc                                                        导入指定目录里的arxml配置结果
importConfiguration Crypto.arxml                                         导入arxml配置结果文件
outputConfiguration Crypto                                                   导出指定module名的配置结果
generate                                                                                  导出所有的modules配置结果

支持的选项：
-s    --scope=full     (默认mcal)
-l    --level=r19-11   (默认4.2.2)
-f    --filesuffix=.arxml  (默认.arxml)
-o   --outputDir=abc   (默认output)
-k -- strictOutput     (默认非严格)
-c --cli              (默认图形)


举例：
java -jar target\hsmtool-0.0.1-SNAPSHOT.jar importDefinition  test_cases\epd2 importConfiguration test_cases\epc2 --outputDir=test_cases\epc2 --strictOutput
java -jar target\hsmtool-0.0.1-SNAPSHOT.jar --scope=full --level=r19-11 importDefinition  test_cases\epd_all importConfiguration test_cases\epc_all


