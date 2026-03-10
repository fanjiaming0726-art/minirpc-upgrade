package com.example.protocol;

public enum SerializationType {
    JSON((byte) 1),
    PROTOBUF((byte) 2),
    HESSIAN((byte) 3);

    private byte code;

    SerializationType(byte code){
        this.code = code;
    }

    public byte  getCode(){
        return this.code;
    }

    public static SerializationType getType(byte code){
        for(SerializationType type : values()){
            if(type.code == code){
                return type;
            }

        }
        throw  new IllegalArgumentException("非法/找不到消息类型：" + code + "!");
    }

}
