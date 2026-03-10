package com.example.transport.codec;

import com.example.protocol.ProtocolConstants;
import com.example.protocol.RpcMessage;
import com.example.serialization.Serializer;
import com.example.serialization.SerializerFactory;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

public class RpcEncoder extends MessageToByteEncoder<RpcMessage> {
    @Override
    protected void encode(ChannelHandlerContext channelHandlerContext, RpcMessage rpcMessage, ByteBuf byteBuf) throws Exception {

        /** 写入魔数 */
        byteBuf.writeShort(ProtocolConstants.MAGIC);

        /** 写入协议版本号 */
        byteBuf.writeByte(ProtocolConstants.VERSION);

        /** 写入消息类型 */
        byteBuf.writeByte(rpcMessage.getMessageType().getCode());

        /** 写入序列化类型  */
        byteBuf.writeByte(rpcMessage.getSerializationType().getCode());

        /** 写入消息的请求id，用于定位请求 */
        byteBuf.writeInt(rpcMessage.getRequestId());


        byte[] bodyBytes;
        if(rpcMessage.getBody() != null){

            /** 确定序列化方式*/
            Serializer serializer = SerializerFactory.getSerializer(rpcMessage.getSerializationType().getCode());
            bodyBytes = serializer.serialize(rpcMessage.getBody());
            int bodyLength = bodyBytes.length;

            /** 写入数据长度 */
            byteBuf.writeInt(bodyLength);

            /**  写入消息体 */
            byteBuf.writeBytes(bodyBytes);

        }else{
            throw new NullPointerException("请求体内容缺失！");
        }




    }
}
