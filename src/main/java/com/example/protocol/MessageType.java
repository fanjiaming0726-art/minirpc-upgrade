package com.example.protocol;

public enum MessageType {

    /**  请求类型 */
    REQUEST((byte) 1),

    /**  响应类型 */
    RESPONSE((byte) 2),

    /**  心跳请求类型 */
    HEARTBEAT_REQUEST((byte) 3),

    /**  心跳响应类型 */
    HEARTBEAT_RESPONSE((byte) 4);


    private final byte code;

    MessageType(byte code){
        this.code = code;
    }

    /**
     * 在写入网络层时获取消息类型
     * @return
     */
    public byte getCode(){
        return this.code;
    }

    /**
     * 根据枚举数字反查枚举
     *
     */
    public static MessageType fromCode(byte code){
        for(MessageType type : values()){
            if(type.getCode() == code){
                return type;
            }
        }
        throw new IllegalArgumentException("非法/找不到枚举：" + code + "!");
    }


}
