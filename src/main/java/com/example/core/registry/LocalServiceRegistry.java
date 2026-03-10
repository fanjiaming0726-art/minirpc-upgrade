package com.example.core.registry;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocalServiceRegistry implements ServiceRegistry{

    private Map<String,List<InetSocketAddress>> serviceMap = new HashMap<>();



    @Override
    public void register(String serviceName,InetSocketAddress address) throws Exception {
        serviceMap.computeIfAbsent(serviceName,k->new ArrayList<>()).add(address);

    }

    @Override
    public void unregister(InetSocketAddress address, String serviceName) throws Exception {
        List<InetSocketAddress> list = serviceMap.get(serviceName);
        if(list != null){
            list.remove(address);
        }
    }

    @Override
    public List<InetSocketAddress> discover(String serviceName) throws Exception {

        /** 空指针异常/空列表：选择返回空列表，这样可以直接定位问题，而空指针异常的原因可能有很多个，不好排查 */
        List<InetSocketAddress> addresses = serviceMap.getOrDefault(serviceName,new ArrayList<>());
        return addresses;

    }

    @Override
    public void destroy() throws Exception {

        serviceMap.clear();

    }
}
