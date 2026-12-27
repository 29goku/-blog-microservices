package com.blog.post.client;

import com.blog.post.dto.UserDTO;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "${user-service.url:}", path = "/api/users")
public interface UserServiceClient {

  @GetMapping("/{id}")
  @CircuitBreaker(name = "user-service", fallbackMethod = "getUserByIdFallback")
  @Retry(name = "user-service")
  @Bulkhead(name = "user-service")
  UserDTO getUserById(@PathVariable("id") Long id);

  @GetMapping("/username/{username}")
  @CircuitBreaker(name = "user-service", fallbackMethod = "getUserByUsernameFallback")
  @Retry(name = "user-service")
  @Bulkhead(name = "user-service")
  UserDTO getUserByUsername(@PathVariable("username") String username);

  default UserDTO getUserByIdFallback(Long id, Exception ex) {
    return new UserDTO(id, "Unknown", "fallback@example.com", "Fallback User");
  }

  default UserDTO getUserByUsernameFallback(String username, Exception ex) {
    return new UserDTO(null, username, "fallback@example.com", "Fallback User");
  }
}
