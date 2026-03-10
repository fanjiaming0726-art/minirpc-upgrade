package com.example.protocol;

public class RpcResponse {

    /** 状态码  */
    private int code;

    /** 状态消息  */
    private String message;

    /** 返回的数据  */
    private Object data;

    /** 返回消息的类型  */
    private Class<?> dataType;

    public RpcResponse(){

    }

    public static RpcResponse success(Object data){
        RpcResponse response = new RpcResponse();
        response.setCode(200);
        response.setMessage(MessageConstants.SUCCESS);
        response.setData(data);
        if(data != null){
            response.setDataType(data.getClass());
        }
        return response;
    }

    public static RpcResponse fail(String message){
        RpcResponse response = new RpcResponse();
        response.setCode(500);
        response.setMessage(MessageConstants.FAIL + "\n" + message);
        return response;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Class<?> getDataType() {
        return dataType;
    }

    public void setDataType(Class<?> dataType) {
        this.dataType = dataType;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
