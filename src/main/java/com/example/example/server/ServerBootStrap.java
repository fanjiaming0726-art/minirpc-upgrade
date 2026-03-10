package com.example.example.server;

import com.example.core.registry.LocalServiceRegistry;
import com.example.core.registry.ServiceRegistry;
import com.example.core.serviceProvider.serviceProvider;
import com.example.example.api.UserService;

/***
 * 1. 创建注册中心
 * 2. 创建服务提供者
 * 3. 启动服务
 */
public class ServerBootStrap {

    public static void main(String[] args) throws Exception {

        /** 创建注册中心 */
        ServiceRegistry registry = new LocalServiceRegistry();

        /** 创建服务提供者 */
        serviceProvider provider = new serviceProvider(registry,8080,"127.0.0.1");

        /** 启动服务 */
        provider.publishService(UserService.class,new UserServiceImpl(),"1.0");


        // 4. 启动
        System.out.println("===========================================");
        System.out.println("    Mini RPC Server Starting...");
        System.out.println("    Port: 8080");
        System.out.println("    Service: UserService v1.0");
        System.out.println("===========================================");

        provider.start();
    }

}
