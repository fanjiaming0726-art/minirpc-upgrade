package com.example.core.loadbalance;

import java.net.InetSocketAddress;
import java.util.List;

public interface LoadBalancer {
    public InetSocketAddress select(List<InetSocketAddress> addresses , String ServiceName);
}
