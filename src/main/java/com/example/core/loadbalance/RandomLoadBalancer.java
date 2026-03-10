package com.example.core.loadbalance;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RandomLoadBalancer implements LoadBalancer {

    @Override
    public InetSocketAddress select(List<InetSocketAddress> addresses, String ServiceName) {
        /** 确保addresses不为空 */
        if(addresses == null || addresses.isEmpty()){
            throw new IllegalArgumentException("无可用机器");
        }

        /** 如果实际机器只有一台，那么就选这个。不要随机了 */
        if(addresses.size() == 1){
            return addresses.get(0);
        }

        /** 从0 ~ addresses.size()-1之间的数挑一个*/
        return addresses.get(ThreadLocalRandom.current().nextInt(addresses.size()));
    }
}
