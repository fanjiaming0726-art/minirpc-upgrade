package com.example.transport.server;

import com.example.protocol.*;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class RpcServerHandler extends SimpleChannelInboundHandler<RpcMessage> {

    private static Map<String,Object> serviceMap = new HashMap<>();

    public RpcServerHandler(Map<String,Object> serviceMap){
        this.serviceMap = serviceMap;

    }


    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessage msg) throws Exception {
        switch (msg.getMessageType()){
            case HEARTBEAT_REQUEST -> handlerRpcPing(ctx,msg);
            case REQUEST -> handlerRpcRequest(ctx,msg);
            default -> throw new IllegalArgumentException("未知请求类型!");
        }
    }

    public void handlerRpcPing(ChannelHandlerContext ctx, RpcMessage msg){

        RpcMessage rpcMessage = new RpcMessage(
                MessageType.HEARTBEAT_RESPONSE,
                msg.getSerializationType(),
                msg.getRequestId(),
                "PONG");
        /** writeAndFlush的括号内的参数类型是Object */
        ctx.writeAndFlush(rpcMessage);
    }
    public void handlerRpcRequest(ChannelHandlerContext ctx, RpcMessage msg){
        RpcRequest request = (RpcRequest) msg.getBody();
        RpcResponse response;

        String serviceKey = request.getServiceKey();

        String methodName = request.getMethodName();
        Object serviceInstance = serviceMap.get(serviceKey);
        if(serviceInstance == null){
            throw  new IllegalArgumentException("调用服务不存在！");
        }else{
            try {
                Method method = serviceInstance.getClass().getMethod(
                        methodName,
                        request.getParametersType()
                );
                Object result = method.invoke(serviceInstance,request.getParameters());

                if(result != null){
                    response = RpcResponse.success(result);
                }else{
                    response = RpcResponse.fail(MessageConstants.FAIL);
                }
                RpcMessage rpcMessage = new RpcMessage(
                        MessageType.RESPONSE,
                        msg.getSerializationType(),
                        msg.getRequestId(),
                        response
                );
                ctx.writeAndFlush(rpcMessage);



            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

    }
}
