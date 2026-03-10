package com.example.serialization;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;

import java.io.IOException;

public class JsonSerializer implements Serializer{

    public static final ObjectMapper objectMapper = new ObjectMapper();

    static{
        /** 1. 兼容  */
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);

        /** 2. 能获取字段 */
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);

        /** 3. 能获取类型(序列化时把类型信息写写入json)  */
        objectMapper.activateDefaultTyping(objectMapper.getPolymorphicTypeValidator() , ObjectMapper.DefaultTyping.NON_FINAL  );

    }

    @Override
    public byte[] serialize(Object object) {
        try {
            return objectMapper.writeValueAsBytes(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("json serialize failed" + object.getClass().getName() , e);
        }
    }

    @Override
    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
        try {
            System.out.println("clazz是：" + clazz);
            return objectMapper.readValue(bytes,clazz);
        } catch (IOException e) {
            throw new RuntimeException("json deserialize failed" + bytes.getClass().getName() , e);
        }
    }
}
