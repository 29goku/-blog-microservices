package com.blog.likedislike.event;

public class LikeDislikeChangedEvent {
  private Long postId;
  private Integer likeCount;
  private Integer dislikeCount;

  public LikeDislikeChangedEvent() {}

  public LikeDislikeChangedEvent(Long postId, Integer likeCount, Integer dislikeCount) {
    this.postId = postId;
    this.likeCount = likeCount;
    this.dislikeCount = dislikeCount;
  }

  public Long getPostId() {
    return postId;
  }

  public void setPostId(Long postId) {
    this.postId = postId;
  }

  public Integer getLikeCount() {
    return likeCount;
  }

  public void setLikeCount(Integer likeCount) {
    this.likeCount = likeCount;
  }

  public Integer getDislikeCount() {
    return dislikeCount;
  }

  public void setDislikeCount(Integer dislikeCount) {
    this.dislikeCount = dislikeCount;
  }
}
