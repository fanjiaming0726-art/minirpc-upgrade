package com.example.core.registry;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.cache.PathChildrenCache;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.zookeeper.CreateMode;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ZookeeperServiceRegistry implements ServiceRegistry {



    private final CuratorFramework client;

    private final Map<String,List<InetSocketAddress>> serviceCache = new ConcurrentHashMap<>();

    private final Map<String, PathChildrenCache> watcherMap = new ConcurrentHashMap<>();

    public ZookeeperServiceRegistry(String connectString){

        /** 当使用建造者模式的时候（就是前面有个.builder），就需要使用.build()来收尾。普通的链式调用不需要 */
        client = CuratorFrameworkFactory.builder()

                /** 连接Zookeeper服务器 */
                .connectString(connectString)

                /** 连接成功后客户端底层会持续向服务端发送心跳消息，如果超过60秒没有发心跳消息，那么就删除这个临时子节点 */
                .sessionTimeoutMs(60000)

                /** 15秒没连上就报错 */
                .connectionTimeoutMs(15000)

                /** 失败后重试策略：初始间隔1秒，一共重试三次 */
                .retryPolicy(new ExponentialBackoffRetry(1000,3))

                /** 创建父节点mini-rpc */
                .namespace("mini-rpc")

                /** 组装成一个完整的CuratorFramework对象 */
                .build();

                /** client正式向服务器发起连接 */
        client.start();;

    }


    /***
     * 往父节点下塞进永久节点和临时节点
     * @param address
     * @param serviceName
     * @throws Exception
     */
    @Override
    public void register(String serviceName,InetSocketAddress address) throws Exception {
        String servicePath = "/" + serviceName;

        /** 防止重复创建节点 */
        if(client.checkExists().forPath(servicePath) == null){
            client.create()

                    /** 设置永久性 */
                    .withMode(CreateMode.PERSISTENT)
                    .forPath(servicePath);

        }

        String addressNode = "/" + toAddress(address);

        /** forPath()的这个路径是父节点下的（不包括父节点）的完整路径 */
        if(client.checkExists().forPath(addressNode) == null){
            client.create()
                    /** 设置临时性 */
                    .withMode(CreateMode.EPHEMERAL)
                    .forPath(addressNode);

        }

    }



    @Override
    public void unregister(InetSocketAddress address, String serviceName) throws Exception {
        String servicePath = "/" + serviceName + "/" + toAddress(address);
        if(client.checkExists().forPath(servicePath) != null){
            client.delete().forPath(servicePath);
        }
    }

    /***
     * 1. 先查缓存
     * 2. 查不到再从ZK找（其实就是client的里面的树结构）
     * 3. 查完后放进缓存中
     * @param serviceName
     * @throws Exception
     */
    @Override
    public List<InetSocketAddress> discover(String serviceName) throws Exception {
        // 先从缓存中找
        List<InetSocketAddress> addresses = serviceCache.get(serviceName);

        if(addresses != null && !addresses.isEmpty()){
            return addresses;
        }

        // 找不到再从ZK找，将client返回的字符串列表转换成地址列表
        String servicePath = "/" + serviceName;
        List<String> addressNodeList = client.getChildren().forPath(servicePath);
        List<InetSocketAddress> addressList = new ArrayList<>();
        for(String address : addressNodeList){
            addressList.add(parseAddress(address));
        }

        // 存入缓存
        serviceCache.put(serviceName,addressList);

        // 注册监听
        registerWatcher(serviceName);

        // 返回
        return addressList;

    }

    @Override
    public void destroy() throws Exception {
        /***
         * 如果先关client再关cache，那么在关闭cache的for循环过程中，可能还有人来通过cache来调用回调函数，但是client已经关了，就会报错，因此不采取
         * 如果先关cache再关client，那么在关闭cache的for循环过程中，可能还有人来通过cache来调用回调函数，是可以成功的。
         */

        // 1. 关闭持有外部资源的东西
        for(PathChildrenCache cache : watcherMap.values()){
            cache.close();
        }

        // 2. 关闭client
        if(client != null){
            client.close();
        }
    }

    public void registerWatcher(String serviceName) throws Exception {

        // 防止重复注册（这种预检操作，往往发生在那些需要被反复执行的操作上）
        if(watcherMap.get(serviceName) != null){
            return ;
        }

        String servicePath = "/" + serviceName;

        /** 第三个参数设置为false，代表不将增删后的数据存入本地缓存，因为我们使用的是自己写的serviceCache缓存 */
        PathChildrenCache nodeListener = new PathChildrenCache(client,servicePath,false);

        /**
         * 回调函数说白了就是预案，某个实际按发生后执行一段预先写好的函数罢了
         * addListener就是把执行回调函数的能力赋给nodeListener
         * */

        nodeListener.getListenable().addListener((curatorFramework, event) ->{

            /** 刷新地址列表*/
                List<String> NodeStringList = client.getChildren().forPath(servicePath);
                List<InetSocketAddress> NodeAddressList = new ArrayList<>();
                for(String node : NodeStringList){
                    NodeAddressList.add(parseAddress(node));
                }
            /** 刷新缓存列表*/
                serviceCache.put(serviceName,NodeAddressList);


        });

        /** 先启动再放 */
        nodeListener.start();
        watcherMap.put(serviceName,nodeListener);



    }



    public String toAddress(InetSocketAddress address){
        return address.getHostString() + ":" + address.getPort();
    }


    public InetSocketAddress parseAddress(String address){
        String[] addressList = address.split(":");
        return new InetSocketAddress(addressList[0],Integer.parseInt(addressList[1]));
    }


}
