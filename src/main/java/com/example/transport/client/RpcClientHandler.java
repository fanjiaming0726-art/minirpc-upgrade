package com.example.transport.client;

import com.example.protocol.MessageType;
import com.example.protocol.RpcMessage;
import com.example.protocol.RpcResponse;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.CompleteFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.desktop.PrintFilesEvent;
import java.util.concurrent.CompletableFuture;

public class RpcClientHandler extends SimpleChannelInboundHandler<RpcMessage> {

    private final Logger log = LoggerFactory.getLogger(RpcClientHandler.class);

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessage msg) throws Exception {


        /**
         * RpcClientHandler 和 RpcServerHandler 都是 客户端/服务端 承担核心任务的类
         */

        /**
         * 若是服务端返回的响应结果，就吧结果从msg解析出来放future中，这样另一个NettyRpcClient就能接收到
         */
        if(msg.getMessageType() == MessageType.RESPONSE){

            int requestId = msg.getRequestId();

            CompletableFuture<RpcResponse> future = PendingRequests.remove(requestId);

            if(future != null){

                RpcResponse response = (RpcResponse) msg.getBody();

                future.complete(response);
            }else{
                throw new IllegalArgumentException("future is null !");
            }


        }

        /**
         * 若是心跳响应就给个日志完事了
         */
        if(msg.getMessageType() == MessageType.HEARTBEAT_RESPONSE){
            log.info("HEART_BEAT PONG SUCCESS");
        }
    }
}
