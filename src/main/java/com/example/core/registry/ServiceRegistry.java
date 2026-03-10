package com.example.core.registry;

import java.net.InetSocketAddress;
import java.util.List;

public interface ServiceRegistry {

    /** 注册服务——其实就是服务和地址绑定 */
    void register(String serviceName,InetSocketAddress address) throws Exception;

    /** 下架服务 */
    void unregister(InetSocketAddress address,String serviceName) throws Exception;

    /** 获取服务所在的地址 */
    List<InetSocketAddress> discover(String serviceKey) throws Exception;

    /** 清空服务 */
    void destroy() throws Exception;
}
