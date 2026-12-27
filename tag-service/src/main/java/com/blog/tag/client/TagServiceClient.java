package com.blog.tag.client;

import com.blog.tag.dto.TagDto;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.List;

import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@CircuitBreaker(name = "tag-service")
@FeignClient(name = "tag-service", url = "${tag-service.url:}", path = "/api/tags")
public interface TagServiceClient {

  @GetMapping("/{id}")
  @CircuitBreaker(name = "tag-service", fallbackMethod = "getTagByIdFallback")
  @Retry(name = "tag-service")
  @Bulkhead(name = "tag-service")
  TagDto getTagById(@PathVariable("id") Long id);

  @GetMapping
  @CircuitBreaker(name = "tag-service", fallbackMethod = "getAllTagsFallback")
  @Retry(name = "tag-service")
  @Bulkhead(name = "tag-service")
  List<TagDto> getAllTags();

  default List<TagDto> getAllTagsFallback(Exception ex) {
    return List.of();
  }
}
