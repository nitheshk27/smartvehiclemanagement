package com.vehicle.dto;

import java.util.List;
import java.util.Map;

public class OopDemoResponse {
    private List<String> constructorExecutionOrder;
    private List<Map<String, Object>> dynamicMethodDispatch;
    private List<String> interfacePolymorphism;
    private Map<String, Object> finalKeywordDemo;
    private Map<String, Object> staticUtilityDemo;
    private String consoleTranscript;

    public List<String> getConstructorExecutionOrder() { return constructorExecutionOrder; }
    public void setConstructorExecutionOrder(List<String> constructorExecutionOrder) { this.constructorExecutionOrder = constructorExecutionOrder; }
    public List<Map<String, Object>> getDynamicMethodDispatch() { return dynamicMethodDispatch; }
    public void setDynamicMethodDispatch(List<Map<String, Object>> dynamicMethodDispatch) { this.dynamicMethodDispatch = dynamicMethodDispatch; }
    public List<String> getInterfacePolymorphism() { return interfacePolymorphism; }
    public void setInterfacePolymorphism(List<String> interfacePolymorphism) { this.interfacePolymorphism = interfacePolymorphism; }
    public Map<String, Object> getFinalKeywordDemo() { return finalKeywordDemo; }
    public void setFinalKeywordDemo(Map<String, Object> finalKeywordDemo) { this.finalKeywordDemo = finalKeywordDemo; }
    public Map<String, Object> getStaticUtilityDemo() { return staticUtilityDemo; }
    public void setStaticUtilityDemo(Map<String, Object> staticUtilityDemo) { this.staticUtilityDemo = staticUtilityDemo; }
    public String getConsoleTranscript() { return consoleTranscript; }
    public void setConsoleTranscript(String consoleTranscript) { this.consoleTranscript = consoleTranscript; }
}
