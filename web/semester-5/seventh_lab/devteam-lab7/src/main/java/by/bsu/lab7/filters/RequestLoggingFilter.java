package by.bsu.lab7.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@Order(1)
public class RequestLoggingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest httpRequest) {
            String query = httpRequest.getQueryString();
            String fullUrl = query == null
                    ? httpRequest.getRequestURI()
                    : httpRequest.getRequestURI() + "?" + query;
            log.info("Incoming request: [{}] {}", httpRequest.getMethod(), fullUrl);
        }
        chain.doFilter(request, response);
    }
}
