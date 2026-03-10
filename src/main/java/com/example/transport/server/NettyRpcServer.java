package com.example.transport.server;

import com.example.transport.codec.RpcDecoder;
import com.example.transport.codec.RpcEncoder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.timeout.IdleStateHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class NettyRpcServer {

    /**
     * 服务端两功能
     * 1. 注册服务
     * 2. 开启运行（等待客户端调用）
     */

    private EventLoopGroup internetGroup;
    private EventLoopGroup workerGroup;
    private int port;

    /** 不仅是服务注册表，日后更需要从服务注册表中提取出实例来进行实际操作，因此这里面应该放入实例而不是类型信息 */
    private static Map<String,Object> serviceMap = new HashMap<>();

    /** 注册服务 */
    public void register(String serviceKey, Object instance){
        serviceMap.put(serviceKey,instance);

    }
    public NettyRpcServer(int port){
        this.port = port;
    }

    /** 开启运行 */
    public void start(){
        try {
            /** 明确表示是几个线程来处理连接 */
            internetGroup = new NioEventLoopGroup(1);

            /** 默认按照 CPU核心数*2 个线程（不同电脑的CPU核心不同） */
            workerGroup = new NioEventLoopGroup();

            ServerBootstrap serverBootstrap = new ServerBootstrap();

            /** serverBootstrap就是一个配置器，配置器里面放了线程组，需要通过配置器来配置什么线程组用来接收连接，什么线程组用来处理数据 */

            serverBootstrap
                    .group(internetGroup, workerGroup)

                    .channel(NioServerSocketChannel.class)

                    .option(ChannelOption.SO_BACKLOG, 256)

                    .childOption(ChannelOption.SO_KEEPALIVE, true)

                    .childOption(ChannelOption.TCP_NODELAY, true)

                    .childHandler(new ChannelInitializer<SocketChannel>() {

                        @Override
                        protected void initChannel(SocketChannel socketChannel) throws Exception {

                            ChannelPipeline pipeline = socketChannel.pipeline();

                            pipeline.addLast(new IdleStateHandler(30, 0, 0, TimeUnit.SECONDS));

                            pipeline.addLast(new RpcDecoder());

                            pipeline.addLast(new RpcEncoder());

                            pipeline.addLast(new RpcServerHandler(serviceMap));

                        }
                    });

            /** channelFuture代表未来的某个操作的结果，执行操作的既可能是bootstrap，也可能是channel。他们执行完某个操作返回的结果都叫channelFuture */
            ChannelFuture channelFuture = serverBootstrap.bind(port).sync();

            /** 如果closeFuture这个操作执行成功，那么（sync）就停止wait()，通过notifyAll()唤醒此线程，进一步执行finally代码块 */
            channelFuture.channel().closeFuture().sync();

        }catch (Exception e){

        }finally {
            shutdown();
        }
    }

    /** 开启异步运行 */
    public void startAsync(){
        new Thread(this::start,"Async startServer").start();
    }

    /** 防止异步时关闭资源抛出NullPointerException */
    public void shutdown(){
        if(internetGroup != null){
            internetGroup.shutdownGracefully();
        }
        if(workerGroup != null){
            workerGroup.shutdownGracefully();
        }

    }





}
