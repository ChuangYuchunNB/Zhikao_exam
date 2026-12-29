package com.zhikao.util;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JSON 工具：AJAX 接口统一通过这里输出 JSON。
 */
public class JsonUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonUtil() {
    }

    public static ObjectMapper mapper() {
        return MAPPER;
    }

    /** 向响应写出 JSON 字符串 */
    public static void write(HttpServletResponse resp, Object data) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        MAPPER.writeValue(resp.getWriter(), data);
    }

    /** 构造统一格式的结果：{code, msg, data} */
    public static Map<String, Object> result(int code, String msg, Object data) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("code", code);
        map.put("msg", msg);
        map.put("data", data);
        return map;
    }

    public static Map<String, Object> ok(String msg) {
        return result(0, msg, null);
    }

    public static Map<String, Object> ok(String msg, Object data) {
        return result(0, msg, data);
    }

    public static Map<String, Object> fail(int code, String msg) {
        return result(code, msg, null);
    }
}
