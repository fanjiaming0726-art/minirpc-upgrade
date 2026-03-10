package com.example.core.proxy;

import com.example.core.loadbalance.LoadBalancer;
import com.example.core.registry.ServiceRegistry;
import com.example.protocol.RpcRequest;
import com.example.protocol.RpcResponse;
import com.example.transport.client.NettyRpcClient;
import com.example.transport.client.RpcClientHandler;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.util.List;

/***
 * 这个代理是各个接口的代理
 */
public class RpcProxy {

    /**
     * B类依附A类：
     * 1. 如果B类是非静态类，A类的静态方法无法使用B类的实例
     * 2. 如果B类是静态类，A类的静态方法可以使用B的实例
     * */

        @SuppressWarnings("unchecked")
        public static <T> T  create(Class<?> interfaceclass, String version, ServiceRegistry serviceRegistry, LoadBalancer loadBalancer, NettyRpcClient client){
            return (T) Proxy.newProxyInstance(interfaceclass.getClassLoader(),new Class<?>[]{interfaceclass},new RpcInvocationHandler(interfaceclass,version,serviceRegistry,loadBalancer,client));
        }




        private static class RpcInvocationHandler implements InvocationHandler{
            Class<?> interfaceclass;
            String version;
            ServiceRegistry serviceRegistry;
            LoadBalancer loadBalancer;
            NettyRpcClient client;

            RpcInvocationHandler(Class<?> interfaceclass, String version, ServiceRegistry serviceRegistry, LoadBalancer loadBalancer, NettyRpcClient client){
                this.interfaceclass = interfaceclass;
                this.version = version;
                this.serviceRegistry = serviceRegistry;
                this.loadBalancer = loadBalancer;
                this.client = client;
            }

            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                /** 看看这个方法是不是Object自带的方法 */
                if(method.getDeclaringClass() == Object.class){
                   return  method.invoke(this,args);
                }

                /***
                 * 构建请求协议
                 */
                RpcRequest request = new RpcRequest();
                request.setMethodName(method.getName());
                request.setParameters(args);
                request.setVersion(version);
                request.setParametersType(method.getParameterTypes());
                request.setServiceName(interfaceclass.getName());


                String serviceKey = request.getServiceKey();

                /** 从本地/ZK获取地址 */
                List<InetSocketAddress> addresses = serviceRegistry.discover(serviceKey);

                /**  选择一种负载均衡策略 */
                InetSocketAddress address = loadBalancer.select(addresses,serviceKey);


                /** 获取结果 */
                RpcResponse response = client.sendRequest(address,request);


                if(response.getCode() != 200){
                    throw  new Exception("RPC Call failed");
                }

                return response.getData();
            }
        }

}
