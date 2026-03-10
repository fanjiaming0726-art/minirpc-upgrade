package com.example.transport.codec;

import com.example.protocol.*;
import com.example.serialization.Serializer;
import com.example.serialization.SerializerFactory;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;

public class RpcDecoder extends LengthFieldBasedFrameDecoder {
    public RpcDecoder(){
        super(
                /** 消息帧（消息头 ＋ 消息体）的最大长度 */
                ProtocolConstants.MAX_BODY_LENGTH + ProtocolConstants.HEADER_LENGTH,

                /** 长度字段偏移量（就是说一个消息帧中到第几个字节后就是长度字段） */
                9,

                /** 长度字段所占的字节（也就是容器值）*/
                4,

                /** 长度调整值（长度字段的内容值 - 长度调整值 = 消息长度值）*/
                0,

                /** 跳过初始多少个字节开始切 */
                0
        );
    }

    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        /** 切出一个完整帧放到容器中  */
        ByteBuf frame = (ByteBuf) super.decode(ctx, in);

        // 以十六进制打印，不影响读写指针
        System.out.println(io.netty.buffer.ByteBufUtil.hexDump(frame));
        if(frame == null){
            return null;
        }
        try{
            return decodeFrame(frame);
        }finally {
            frame.release();
        }



    }

    private Object decodeFrame(ByteBuf frame) {
        /**  解码的顺序和编码的顺序一模一样  */

        /**  1. 解析魔数 */
        short magic = frame.readShort();


        if(magic != ProtocolConstants.MAGIC){
            throw new IllegalArgumentException("不合法魔数");
        }

        /**  2. 解析协议版本号 */
        byte version = frame.readByte();
        if(version != ProtocolConstants.VERSION){
            throw new IllegalArgumentException("协议版本号不一致！");
        }

        /**  3. 解析消息类型，并转为枚举 */
        MessageType messageType = MessageType.fromCode(frame.readByte());

        /**  4. 解析序列化类型，并转为枚举 */
        SerializationType serializationType = SerializationType.getType(frame.readByte());

        /**  5. 解析请求Id */
        int requestId = frame.readInt();


        /**  6. 解析消息体数据长度 */
        int bodyLength = frame.readInt();
        System.out.println("解析出的bodyLength为：" + bodyLength);

        byte[] bodyBytes;
        Object body;

        /**  7. 获取消息体body */
        if(bodyLength > 0){
            bodyBytes = new byte[bodyLength];
            System.out.println("bodyBytes的长度是：" + bodyLength);
            /** 目前只是获取到了字节流，而非Java对象，需要转一下 */
            frame.readBytes(bodyBytes);

            System.out.println("bodyBytes是：" + new String(bodyBytes));

            Serializer serializer = SerializerFactory.getSerializer(serializationType.getCode());
            body = serializer.deserialize(bodyBytes,getTargetClass(messageType));
        }else{
            throw new IllegalArgumentException("未获取到消息体！");
        }


        /**  8. 写入RpcMessage */
        RpcMessage rpcMessage = new RpcMessage();
        rpcMessage.setMessageType(messageType);
        rpcMessage.setSerializationType(serializationType);
        rpcMessage.setRequestId(requestId);
        rpcMessage.setBody(body);


        return rpcMessage;



    }


    /** jackson的反序列化工具ObjectMapper的方法readValue()的参数要求，就是第二个参数必须为 Class<?>对象 */
    private Class<?> getTargetClass(MessageType messageType){
        return switch(messageType){
            case REQUEST -> RpcRequest.class;
            case RESPONSE -> RpcResponse.class;
            case HEARTBEAT_REQUEST,HEARTBEAT_RESPONSE -> String.class;
        };
    }
}
