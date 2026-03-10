package com.example.core.loadbalance;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinLoadBalancer implements LoadBalancer{

    /** AtomicInteger本质上还是整数，只不过可以进行原子自增操作 */
    private static Map<String, AtomicInteger> serviceToCountMap = new HashMap<>();

    @Override
    public InetSocketAddress select(List<InetSocketAddress> addresses, String ServiceName) {

        /** 检验非空 */
        if(addresses == null || addresses.isEmpty()){
            throw new IllegalArgumentException("address为空！");
        }

        /** 如果仅有一个那么就只拿出一个  */
        if(addresses.size() == 1){
            return addresses.get(0);
        }


        /** 查找有无AtomicInteger，没有就新建并绑定 */
        AtomicInteger atomicInteger = serviceToCountMap.computeIfAbsent(ServiceName,k ->new AtomicInteger(0));

        /** 从下标0开始，循环下标 */
        int index = Math.abs(atomicInteger.getAndIncrement()) % addresses.size();
        return addresses.get(index);
    }
}
