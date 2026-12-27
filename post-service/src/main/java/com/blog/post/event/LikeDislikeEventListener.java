package com.blog.post.event;

import com.blog.post.config.PostCacheInvalidationPublisher;
import com.blog.post.repository.PostRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LikeDislikeEventListener {

  private final PostRepository postRepository;
  private final PostCacheInvalidationPublisher postCacheInvalidationPublisher;

  public LikeDislikeEventListener(
      PostRepository postRepository, PostCacheInvalidationPublisher postCacheInvalidationPublisher) {
    this.postRepository = postRepository;
    this.postCacheInvalidationPublisher = postCacheInvalidationPublisher;
  }

  @KafkaListener(
      topics = "like-dislike-changed",
      groupId = "post-service-group",
      containerFactory = "likeDislikeKafkaListenerContainerFactory")
  public void handleLikeDislikeChangedEvent(LikeDislikeChangedEvent event) {
    System.out.println("Like/dislike changed event received: " + event);
    postRepository.findById(event.getPostId()).ifPresent(post -> {
      post.setLikeCount(event.getLikeCount());
      post.setDislikeCount(event.getDislikeCount());
      postRepository.save(post);
      postCacheInvalidationPublisher.publishPostCacheInvalidation(post.getId());
      System.out.println(
          "Updated like/dislike counts for postId " + post.getId()
              + ": likes=" + post.getLikeCount() + ", dislikes=" + post.getDislikeCount());
    });
  }
}
