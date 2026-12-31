package com.blog.user.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

@Repository
public class BookmarkRepository {
    private final DynamoDbClient dynamoDbClient;

    @Value("${app.bookmark.dynamodb-table}")
    private String tableName;


    BookmarkRepository(DynamoDbClient dynamoDbClient) {
        this.dynamoDbClient = dynamoDbClient;
    }

    public void save(long userId, long postId) {
        // Implementation for saving the bookmark to DynamoDB
    }
}
