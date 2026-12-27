package com.blog.likedislike.client;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "post-service", url = "${post-service.url:}", path = "/api/posts")
public interface PostServiceClient {

  @CircuitBreaker(name = "post-service", fallbackMethod = "getPostByIdFallback")
  @GetMapping("/{id}")
  @Retry(name = "post-service")
  @Bulkhead(name = "post-service")
  Object getPostById(@PathVariable("id") Long id);

  default Object getPostByIdFallback(Long id, Exception ex) {
    return null;
  }
}
