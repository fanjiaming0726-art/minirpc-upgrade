package com.example.example.client;

import com.example.core.loadbalance.LoadBalancer;
import com.example.core.loadbalance.RoundRobinLoadBalancer;
import com.example.core.proxy.RpcProxy;
import com.example.core.registry.LocalServiceRegistry;
import com.example.core.registry.ServiceRegistry;
import com.example.example.api.User;
import com.example.example.api.UserService;
import com.example.transport.client.NettyRpcClient;

import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;

public class ClientBootStrap {


    public static void main(String[] args) throws Exception {

        /***
         * 由于是基于本地缓存，所以服务端的进程与客户端的进程不一样，所以需要在客户端也需要注册服务
         */
        ServiceRegistry registry = new LocalServiceRegistry();

        registry.register("com.example.example.api.UserService#1.0",new InetSocketAddress("127.0.0.1",8080));

        LoadBalancer loadBalancer = new RoundRobinLoadBalancer();

        NettyRpcClient rpcClient = new NettyRpcClient();

        UserService userService = RpcProxy.create(UserService.class,"1.0",registry,loadBalancer,rpcClient);

        System.out.println("===========================================");
        System.out.println("    Mini RPC Client Started");
        System.out.println("===========================================");

        // 5. 像调用本地方法一样调用远程服务！

        // 测试1：字符串返回值
        System.out.println("\n--- Test 1: sayHello ---");
        String greeting = userService.sayHello("MiniRPC");
        System.out.println("Result: " + greeting);

        // 测试2：对象返回值
        System.out.println("\n--- Test 2: getUserById ---");
        User user1 = userService.getUserById(1L);
        System.out.println("Result: " + user1);

        User user2 = userService.getUserById(2L);
        System.out.println("Result: " + user2);

        // 测试3：多参数 + 对象返回值
        System.out.println("\n--- Test 3: createUser ---");
        User newUser = userService.createUser("David", 26);
        System.out.println("Result: " + newUser);

        // 测试4：验证创建的用户可以被查询到
        User found = userService.getUserById(newUser.getId());
        System.out.println("Query back: " + found);

        System.out.println("\n===========================================");
        System.out.println("    All RPC calls succeeded!");
        System.out.println("===========================================");

        // 6. 关闭客户端
        rpcClient.shutdown();



    }


}
