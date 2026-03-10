package com.example.core.serviceProvider;


import com.example.core.registry.ServiceRegistry;
import com.example.transport.server.NettyRpcServer;

import java.net.InetSocketAddress;

/***
 * 启动服务端，注册服务
 */
public class serviceProvider {
    private ServiceRegistry registry;
    private NettyRpcServer server;;
    private int port;
    private String host;

    public serviceProvider(ServiceRegistry registry, int port, String host) {
        this.registry = registry;
        this.server = new NettyRpcServer(port);
        this.port = port;
        this.host = host;

    }

    public <T> void publishService(Class<?> interfaceClass,T instance,String version) throws Exception {

        String serviceKey = interfaceClass.getName() + "#" + version;

        /** 将服务名与服务实例绑定在一起 */
        server.register(serviceKey,instance);

        /** 将服务名与地址绑定在一起 */
        InetSocketAddress address = new InetSocketAddress(host,port);
        registry.register(serviceKey,address);


    }

    public void start(){

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {

                    try {
                        server.shutdown();
                        registry.destroy();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
        );
        server.start();
    }

    public void startAsync(){
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {

                    try {
                        server.shutdown();
                        registry.destroy();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
        );
        server.startAsync();
    }
}
