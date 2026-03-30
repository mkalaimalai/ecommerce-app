package com.ecommerce.common.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * AOP aspect that logs controller and service execution with basic argument sanitization.
 */
@Aspect
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);
    private static final String[] SENSITIVE_PARAM_PATTERNS = {
            "password", "secret", "token", "credential", "authorization", "apikey"
    };

    @Pointcut("within(@org.springframework.stereotype.Service *)")
    public void servicePointcut() {
        // Pointcut for @Service classes
    }

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllerPointcut() {
        // Pointcut for @RestController classes
    }

    @Around("servicePointcut() || controllerPointcut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String sanitizedArgs = sanitizeArguments(joinPoint.getArgs());

        if (log.isDebugEnabled()) {
            log.debug("Entering {}.{}() with arguments: [{}]",
                    className, methodName, sanitizedArgs);
        }

        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;

            if (log.isDebugEnabled()) {
                log.debug("Exiting {}.{}() with result: {} | Execution time: {}ms",
                        className, methodName, result, executionTime);
            } else {
                log.info("{}.{}() executed in {}ms", className, methodName, executionTime);
            }

            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("Exception in {}.{}() after {}ms | Exception: {} | Message: {} | Arguments: {}",
                    className, methodName, executionTime,
                    e.getClass().getSimpleName(), e.getMessage(),
                    sanitizedArgs);
            throw e;
        }
    }

    private String sanitizeArguments(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }

        return Arrays.stream(args)
                .map(this::sanitizeArgument)
                .collect(Collectors.joining(", "));
    }

    private String sanitizeArgument(Object arg) {
        if (arg == null) {
            return "null";
        }

        String argString = arg.toString();
        String lowercase = argString.toLowerCase();
        for (String pattern : SENSITIVE_PARAM_PATTERNS) {
            if (lowercase.contains(pattern)) {
                return "[SANITIZED]";
            }
        }

        if (argString.length() > 500) {
            return argString.substring(0, 500) + "...[truncated]";
        }

        return argString;
    }
}
