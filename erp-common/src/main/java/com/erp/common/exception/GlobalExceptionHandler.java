package com.erp.common.exception;

import com.erp.common.log.context.TraceIdContext;
import com.erp.common.result.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.dao.DataAccessException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理系统中各类异常，返回标准化的错误响应
 * <p>
 * 主要功能：
 * - 集成日志体系，异常日志自动携带traceId
 * - 处理参数校验异常（MethodArgumentNotValidException、BindException）
 * - 处理业务异常（BusinessException）
 * - 处理接口不存在异常（NoHandlerFoundException）
 * - 处理系统未知异常（Exception）
 * - 支持忽略特定路径的异常日志记录
 *
 * @author ERP Team
 */
@Slf4j
@RestControllerAdvice
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class GlobalExceptionHandler {

    /**
     * 需要忽略异常日志的路径模式
     */
    private static final List<String> IGNORE_PATH_PATTERNS = List.of(
            "/actuator/health"
            // TODO: 调试完成后恢复 /api/auth 的忽略配置
            // "/api/auth"  // 临时注释掉，以便查看认证中心的异常日志
    );

    /**
     * 需要跳过异常处理的静态资源路径（Knife4j文档等）
     */
    private static final List<String> STATIC_RESOURCE_PATTERNS = List.of(
            "/doc.html",
            "/swagger-ui.html",
            "/swagger-ui/",
            "/v3/api-docs",
            "/webjars/"
    );

    /**
     * 处理方法参数校验异常
     *
     * @param e       方法参数校验异常
     * @param request HTTP请求对象
     * @return 统一响应结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<?> handleValidationException(MethodArgumentNotValidException e, HttpServletRequest request) {
        if (shouldIgnoreException(request)) {
            return R.failed(400, e.getMessage());
        }
        log.warn("[参数校验异常] TraceId={}, Message={}", TraceIdContext.getTraceId(), e.getMessage());
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String errorMessage = fieldErrors.stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return R.failed(400, errorMessage);
    }

    /**
     * 处理参数绑定异常
     *
     * @param e       参数绑定异常
     * @param request HTTP请求对象
     * @return 统一响应结果
     */
    @ExceptionHandler(BindException.class)
    public R<?> handleBindException(BindException e, HttpServletRequest request) {
        if (shouldIgnoreException(request)) {
            return R.failed(400, e.getMessage());
        }
        log.warn("[参数绑定异常] TraceId={}, Message={}", TraceIdContext.getTraceId(), e.getMessage());
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String errorMessage = fieldErrors.stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return R.failed(400, errorMessage);
    }

    /**
     * 处理业务异常
     *
     * @param e       业务异常
     * @param request HTTP请求对象
     * @return 统一响应结果
     */
    @ExceptionHandler(BusinessException.class)
    public R<?> handleBusinessException(BusinessException e, HttpServletRequest request) {
        if (shouldIgnoreException(request)) {
            return R.failed(e.getCode(), e.getMsg());
        }
        log.warn("[业务异常] TraceId={}, Code={}, Msg={}", TraceIdContext.getTraceId(), e.getCode(), e.getMsg());
        return R.failed(e.getCode(), e.getMsg());
    }

    /**
     * 处理接口不存在异常
     *
     * @param e       接口不存在异常
     * @param request HTTP请求对象
     * @return 统一响应结果
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public R<?> handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) throws NoHandlerFoundException {
        // 静态资源路径不处理，交由Spring MVC默认处理
        if (isStaticResource(request)) {
            throw e;
        }
        if (shouldIgnoreException(request)) {
            return R.failed(404, "接口不存在");
        }
        log.warn("[接口不存在] TraceId={}, Message={}", TraceIdContext.getTraceId(), e.getMessage());
        return R.failed(404, "接口不存在");
    }

    /**
     * 处理方法参数类型不匹配异常
     * <p>当访问 /resource/list 但路由匹配到 /resource/{id} 时，"list" 无法转换为 Long</p>
     *
     * @param e       参数类型不匹配异常
     * @param request HTTP请求对象
     * @return 统一响应结果
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public R<?> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) throws MethodArgumentTypeMismatchException {
        // 静态资源路径不处理，交由Spring MVC默认处理
        if (isStaticResource(request)) {
            throw e;
        }
        if (shouldIgnoreException(request)) {
            return R.failed(404, "接口不存在");
        }

        // 判断是否是路径变量导致的类型转换失败
        String parameterName = e.getName();
        Object value = e.getValue();

        // 如果是路径变量且值是字符串，大概率是路由匹配错误（如 list、detail 等被当作 id）
        boolean isPathVariable = parameterName != null &&
                (parameterName.endsWith("Id") || parameterName.equals("id"));

        if (isPathVariable && value instanceof String) {
            log.warn("[接口不存在] TraceId={}, URI={}, 疑似路径匹配错误: {}={}",
                    TraceIdContext.getTraceId(), request.getRequestURI(), parameterName, value);
            return R.failed(404, "接口不存在");
        }

        // 其他类型转换错误返回400
        log.warn("[参数类型错误] TraceId={}, Parameter={}, Value={}, RequiredType={}",
                TraceIdContext.getTraceId(), parameterName, value, e.getRequiredType());
        return R.failed(400, "参数类型错误: " + parameterName);
    }

    /**
     * 处理数据库访问异常
     *
     * @param e       数据库访问异常
     * @param request HTTP请求对象
     * @return 统一响应结果
     */
    @ExceptionHandler(DataAccessException.class)
    public R<?> handleDataAccessException(DataAccessException e, HttpServletRequest request) {
        if (shouldIgnoreException(request)) {
            return R.failed(ErrorCodeEnum.SYSTEM_ERROR.getCode(), "数据库操作失败");
        }
        // 记录详细异常信息用于排查问题
        log.error("[数据库异常] TraceId={}, URI={}, Error={}",
                TraceIdContext.getTraceId(), request.getRequestURI(), e.getMessage(), e);
        // 返回通用错误消息,不暴露数据库细节
        return R.failed(ErrorCodeEnum.SYSTEM_ERROR.getCode(), "数据操作失败,请联系管理员");
    }

    /**
     * 处理系统未知异常
     *
     * @param e       系统异常
     * @param request HTTP请求对象
     * @return 统一响应结果
     */
    @ExceptionHandler(Exception.class)
    public R<?> handleGlobalException(Exception e, HttpServletRequest request) {
        if (shouldIgnoreException(request)) {
            return R.failed(ErrorCodeEnum.SYSTEM_ERROR.getCode(), ErrorCodeEnum.SYSTEM_ERROR.getMessage());
        }
        // 异常日志携带traceId,方便定位问题
        log.error("[系统异常] TraceId={}, URI={}, Error={}",
                TraceIdContext.getTraceId(), request.getRequestURI(), e.getMessage(), e);
        return R.failed(ErrorCodeEnum.SYSTEM_ERROR.getCode(), ErrorCodeEnum.SYSTEM_ERROR.getMessage());
    }

    /**
     * 判断是否应该忽略异常日志记录
     *
     * @param request HTTP请求对象
     * @return true-忽略，false-不忽略
     */
    private boolean shouldIgnoreException(HttpServletRequest request) {
        String requestPath = request.getRequestURI();
        return IGNORE_PATH_PATTERNS.stream()
                .anyMatch(path -> requestPath.startsWith(path));
    }

    /**
     * 判断是否是静态资源路径（Knife4j文档等）
     *
     * @param request HTTP请求对象
     * @return true-静态资源，false-API请求
     */
    private boolean isStaticResource(HttpServletRequest request) {
        String requestPath = request.getRequestURI();
        return STATIC_RESOURCE_PATTERNS.stream()
                .anyMatch(path -> requestPath.contains(path));
    }
}
