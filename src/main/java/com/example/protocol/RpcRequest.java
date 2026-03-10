package com.example.protocol;

import java.io.Serializable;

public class RpcRequest implements Serializable {


    /** 服务名 */
    private String serviceName;

    /** 方法名（种类）*/
    private String MethodName;

    /** 定位方法的参数数组（具体到哪一个方法）*/
    private Class<?>[] ParametersType;

    /**  对象数组 */
    private Object[] Parameters;

    /** 接口服务的版本号 */
    private String version = "1.0";


    public RpcRequest() {
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getServiceKey(){
        return serviceName + "#" + version;
    }


    public String getMethodName() {
        return MethodName;
    }

    public void setMethodName(String methodName) {
        MethodName = methodName;
    }

    public Class<?>[] getParametersType() {
        return ParametersType;
    }

    public void setParametersType(Class<?>[] parametersType) {
        ParametersType = parametersType;
    }

    public Object[] getParameters() {
        return Parameters;
    }

    public void setParameters(Object[] parameters) {
        Parameters = parameters;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
