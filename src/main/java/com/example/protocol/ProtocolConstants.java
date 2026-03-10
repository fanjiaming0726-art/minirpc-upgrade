package com.example.protocol;

public class ProtocolConstants {

    /**魔数 */
    public static  final short MAGIC = (short) 0xCAFE;

    /** 协议版本号 */
    public static final byte VERSION = 1;

    /** 消息头最大长度 */
    public static final int HEADER_LENGTH = 13;

    /** 消息体最大长度 */
    public static final int MAX_BODY_LENGTH = 8 * 1024 * 1024;
}
