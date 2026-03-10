package com.example.transport.client;

import com.example.protocol.*;
import com.example.transport.codec.RpcDecoder;
import com.example.transport.codec.RpcEncoder;
import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.IdleStateHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Handler;

public class NettyRpcClient {
    private static final Logger log = LoggerFactory.getLogger(NettyRpcClient.class);
    /**
        * RpcClientHandler任务：
        * 1. 初始化
        * 2. 发消息
        * 3. 建立连接
        * 4. 关闭
      */

     private Map<String,Channel> channelMap = new HashMap<>();

     /** 客户端的线程工作组 */
     private EventLoopGroup eventLoopGroup;

     /** 客户端的配置器 */
     private Bootstrap bootstrap;

     /** 请求自增器 */
     private final AtomicInteger atomicInteger = new AtomicInteger(0);


     /** 设置等待时间 */
     private final int TIME_OUT = 10;

    /**
     * 完成线程工作组的初始化
     */
    public NettyRpcClient(){
        eventLoopGroup = new NioEventLoopGroup();
        bootstrap = new Bootstrap();
        bootstrap
                .group(eventLoopGroup)
                .channel(NioSocketChannel.class)
                .option(ChannelOption.TCP_NODELAY,true)
                .handler(new ChannelInitializer<SocketChannel>() {

                    @Override
                    protected void initChannel(SocketChannel socketChannel) throws Exception {
                        ChannelPipeline pipeline = socketChannel.pipeline();
                        /** 校验时长器 */
                        pipeline.addLast(new IdleStateHandler(0,10,0, TimeUnit.SECONDS));

                        pipeline.addLast(new RpcDecoder());
                        pipeline.addLast(new RpcEncoder());
                        pipeline.addLast(new RpcClientHandler());
                    }
                });

     }

    /** *
     * 发送请求并获取返回结果
     * @param address
     * @return
     * @throws Exception
     */
    public  RpcResponse sendRequest(InetSocketAddress address, RpcRequest request) throws Exception {

        Channel channel = getOrCreateChannel(address);

        /** 请求id从1开始 */
        int requestId = atomicInteger.incrementAndGet();

        /** 每一个请求都绑定一个future容器 */
        CompletableFuture<RpcResponse> future = new CompletableFuture<>();

        PendingRequests.put(requestId,future);

        /** 构建协议 */
        RpcMessage msg = new RpcMessage(
                MessageType.REQUEST,
                SerializationType.JSON,
                requestId,
                request
        );


        /** 发出去 */
        channel.writeAndFlush(msg).addListener((ChannelFutureListener)f->{

            if(!f.isSuccess()){

                future.completeExceptionally(f.cause());

                PendingRequests.remove(requestId);
            }
        });

        /** 等待结果 */
        try{
            return future.get(TIME_OUT,TimeUnit.SECONDS);
        }catch (Exception e){
            PendingRequests.remove(requestId);
            throw new TimeoutException("Rpc call after time:" + TIME_OUT + "s");
        }





}

    public Channel getOrCreateChannel(InetSocketAddress address) throws Exception {

             /** 获取通道key */
             String channelKey = address.getHostName() + ":" + address.getPort();

             Channel channel = channelMap.get(channelKey);

             /** 检测是否有这个通道 */
             if (channel != null && channel.isActive()) {
                 return channel;
             }

         /**
          *
          * 可能运行到这个空隙时，channel在其他的线程被建好了
          */
         synchronized (this) {
                 if (channel != null && channel.isActive()) {
                     return channel;
                 }

                 /** 使用bootstrap建立到服务端的连接 */
                 channel = bootstrap.connect(address).sync().channel();

                 /** 放在缓存中下次可以使用到 */
                 channelMap.put(channelKey,channel);

                 /** 如果closeFuture成功，那么就释放掉future所占的资源 */
                 channel.closeFuture().addListener( f ->{
                     channelMap.remove(channelKey);

                   }

                 );

                 return channel;

             }


     }
     public void shutdown(){

        channelMap.values().forEach(Channel::close);
        channelMap.clear();
        eventLoopGroup.shutdownGracefully();
        log.info("shutdown succeed");

     }
}
