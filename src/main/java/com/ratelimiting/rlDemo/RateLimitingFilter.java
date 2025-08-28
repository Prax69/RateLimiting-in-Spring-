package com.ratelimiting.rlDemo;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import java.time.Instant;

class RequestInfo {
    AtomicInteger count = new AtomicInteger(0);
    long windowStart = Instant.now().getEpochSecond();
}


@Component
public class RateLimitingFilter implements Filter {

    private final Map<String, RequestInfo> requestCountsPerIpAddress = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS_PER_MINUTE = 3;
    private static final int WINDOW_SIZE = 60; // seconds

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        HttpServletResponse httpServletResponse = (HttpServletResponse) response;

        String clientIpAddress = httpServletRequest.getRemoteAddr();

        requestCountsPerIpAddress.putIfAbsent(clientIpAddress, new RequestInfo());
        RequestInfo info = requestCountsPerIpAddress.get(clientIpAddress);

        long now = Instant.now().getEpochSecond();

        synchronized (info) {
            // if window expired → reset
            if (now - info.windowStart >= WINDOW_SIZE) {
                info.count.set(0);
                info.windowStart = now;
            }

            int requests = info.count.incrementAndGet();

            if (requests > MAX_REQUESTS_PER_MINUTE) {
                httpServletResponse.setStatus(429);
                String toWrite = "Too many requests. Please try again later. Retry after "
                        + (WINDOW_SIZE - (now - info.windowStart)) + " seconds.";

                httpServletResponse.getWriter().write(toWrite);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void destroy() {
    }
}