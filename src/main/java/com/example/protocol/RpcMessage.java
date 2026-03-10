package com.example.protocol;

import java.io.Serializable;

public class RpcMessage implements Serializable {

    /** 消息类型 */
    public MessageType messageType;

    /** 序列化方式 */
    public SerializationType serializationType;

    /** 请求Id */
    public int RequestId;

    /** Request/Response */
    public Object body;

    public RpcMessage() {
    }



    public RpcMessage(MessageType messageType, SerializationType serializationType, int requestId, Object body) {
        this.messageType = messageType;
        this.serializationType = serializationType;
        RequestId = requestId;
        this.body = body;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }

    public SerializationType getSerializationType() {
        return serializationType;
    }

    public void setSerializationType(SerializationType serializationType) {
        this.serializationType = serializationType;
    }

    public int getRequestId() {
        return RequestId;
    }

    public void setRequestId(int requestId) {
        RequestId = requestId;
    }

    public Object getBody() {
        return body;
    }

    public void setBody(Object body) {
        this.body = body;
    }
}
