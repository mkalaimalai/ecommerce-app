package com.ecommerce.common.logging;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration that registers the correlation ID filter and logging aspect.
 */
@AutoConfiguration
@ConditionalOnClass(LoggingAspect.class)
public class LoggingAutoConfiguration {

    @Bean
    public LoggingAspect loggingAspect() {
        return new LoggingAspect();
    }

    /**
     * Servlet-specific configuration isolated in a nested class so that the parent
     * auto-configuration can load even in a reactive (non-servlet) application.
     */
    @Configuration
    @ConditionalOnClass(name = "jakarta.servlet.Filter")
    static class ServletFilterConfiguration {

        @Bean
        public CorrelationIdFilter correlationIdFilter() {
            return new CorrelationIdFilter();
        }

        @Bean
        public org.springframework.boot.web.servlet.FilterRegistrationBean<CorrelationIdFilter> correlationIdFilterRegistration(
                CorrelationIdFilter correlationIdFilter) {
            var registration = new org.springframework.boot.web.servlet.FilterRegistrationBean<CorrelationIdFilter>();
            registration.setFilter(correlationIdFilter);
            registration.setOrder(org.springframework.core.Ordered.HIGHEST_PRECEDENCE);
            registration.addUrlPatterns("/*");
            return registration;
        }
    }
}
