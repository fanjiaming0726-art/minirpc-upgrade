package com.example.transport.client;

import com.example.protocol.RpcResponse;
import io.netty.util.concurrent.CompleteFuture;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 负责绑定请求与响应结果，采用future作为接收响应结果的容器
 * 设立的目的就是为了实现：在TCP连接复用下，当同一条连接中同时有不同对象的请求，并正确返回给相应对象的响应结果
 */
public class PendingRequests {

    /** 请求绑定结果容器 */
    private static Map<Integer, CompletableFuture<RpcResponse>> responseMap = new HashMap<>();

    public static void put(int requestId, CompletableFuture<RpcResponse> future){
        responseMap.put(requestId,future);
    }

    public static CompletableFuture<RpcResponse> remove(int requestId){
        return responseMap.remove(requestId);
    }

    public int getSize(){
        return responseMap.size();
    }




}
