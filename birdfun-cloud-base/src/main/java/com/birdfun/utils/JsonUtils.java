package com.birdfun.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * @author Afish
 * @date 2025/3/26 20:04
 */
public class JsonUtils {
    private static final Logger logger = LoggerFactory.getLogger(JsonUtils.class);
    public static String convertObject2Json(Object obj) {return JSON.toJSONString(obj);}
    public static <T> T convertJson2Object(String json, Class<T> clazz) {return JSON.parseObject(json, clazz);}
    public static <T> List<T> convertJsonArray2List(String json, Class<T> clazz) {return JSONArray.parseArray(json, clazz);}
    public static void main(String[] args) {

    }
}
