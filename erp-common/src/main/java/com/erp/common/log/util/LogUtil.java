package com.erp.common.log.util;

import com.erp.common.log.constant.LogConstant;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 日志工具类
 */
@Slf4j
public class LogUtil {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /**
     * 敏感字段匹配模式
     */
    private static final Map<String, Pattern> SENSITIVE_PATTERNS = new HashMap<>();

    static {
        for (String field : LogConstant.SENSITIVE_FIELDS) {
            // 匹配 "field":"value" 或 'field':'value' 或 field=value
            String pattern = "\"" + field + "\"\\s*:\\s*\"([^\"]*)\"|"
                    + "'" + field + "'\\s*:\\s*'([^']*)'|"
                    + "\"" + field + "\"\\s*:\\s*([^,\\}\\]]*)|"
                    + field + "=([^&\\s]*)";
            SENSITIVE_PATTERNS.put(field, Pattern.compile(pattern, Pattern.CASE_INSENSITIVE));
        }
    }

    /**
     * 对象转JSON字符串，并脱敏
     */
    public static String toJson(Object obj) {
        if (obj == null) {
            return "";
        }
        try {
            String json = OBJECT_MAPPER.writeValueAsString(obj);
            return maskSensitiveData(json);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }

    /**
     * 脱敏处理
     */
    public static String maskSensitiveData(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }

        String result = content;
        for (Map.Entry<String, Pattern> entry : SENSITIVE_PATTERNS.entrySet()) {
            Pattern pattern = entry.getValue();
            Matcher matcher = pattern.matcher(result);

            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                String replacement = matcher.group(0).replaceAll(
                        matcher.group(1) != null ? matcher.group(1) :
                                matcher.group(2) != null ? matcher.group(2) :
                                        matcher.group(3) != null ? matcher.group(3) :
                                                matcher.group(4) != null ? matcher.group(4) : "",
                        LogConstant.SENSITIVE_MASK
                );
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
            }
            matcher.appendTail(sb);
            result = sb.toString();
        }

        // 截断过长的日志
        if (result.length() > LogConstant.LOG_MAX_LENGTH) {
            result = result.substring(0, LogConstant.LOG_MAX_LENGTH) + "...(truncated)";
        }

        return result;
    }

    /**
     * 截断字符串
     */
    public static String truncate(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "...(truncated)";
    }
}
