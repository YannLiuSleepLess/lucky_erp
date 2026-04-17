package com.erp.common.tenant;

import com.alibaba.ttl.TtlCallable;
import com.alibaba.ttl.TtlRunnable;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.concurrent.Callable;

/**
 * 异步方法租户上下文切面
 * 确保@Async注解的异步方法能正确传递租户上下文
 * <p>
 * 主要功能：
 * - 拦截所有@Async注解的方法
 * - 使用TTL（TransmittableThreadLocal）包装Runnable和Callable
 * - 确保异步线程中能获取到主线程的租户ID
 *
 * @author ERP Team
 */
@Aspect
@Component
public class TenantAsyncAspect {

    /**
     * 定义切点 - 拦截所有@Async注解的方法
     */
    @Pointcut("@annotation(org.springframework.scheduling.annotation.Async)")
    public void asyncPointcut() {
    }

    /**
     * 环绕通知 - 包装异步任务参数
     * 将Runnable和Callable包装为TTL版本，确保上下文传递
     *
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("asyncPointcut()")
    public Object aroundAsync(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof Runnable) {
                args[i] = TtlRunnable.get((Runnable) args[i]);
            } else if (args[i] instanceof Callable) {
                args[i] = TtlCallable.get((Callable<?>) args[i]);
            }
        }
        return joinPoint.proceed(args);
    }
}
