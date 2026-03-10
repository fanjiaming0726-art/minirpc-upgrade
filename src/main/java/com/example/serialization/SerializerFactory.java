package com.example.serialization;

import com.example.protocol.SerializationType;

import java.util.HashMap;
import java.util.Map;

public class SerializerFactory {
    /**  使用final，保证序列化器工厂不被修改值 */
    private static final Map<Byte,Serializer> SERIALIZER_MAP = new HashMap<>();
    static{

        /**  加载序列化器 */
        SERIALIZER_MAP.put(SerializationType.JSON.getCode(),new JsonSerializer());

    }



    public static Serializer getSerializer(byte typeCode){
        Serializer serializer = SERIALIZER_MAP.get(typeCode);
        if(serializer == null){
            throw new IllegalArgumentException("未知序列化器" + serializer + "!");

        }
        return serializer;

    }

    public static void register(byte typeCode, Serializer serializer){
        SERIALIZER_MAP.put(typeCode,serializer);


    }
}
