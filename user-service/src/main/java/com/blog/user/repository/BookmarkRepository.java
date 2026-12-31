package com.blog.user.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;

@Repository
public class BookmarkRepository {
    private final DynamoDbClient dynamoDbClient;

    @Value("${app.bookmark.dynamodb-table}")
    private String tableName;


    BookmarkRepository(DynamoDbClient dynamoDbClient) {
        this.dynamoDbClient = dynamoDbClient;
    }

    public void save(long userId, long postId) {
        dynamoDbClient.updateItem(builder -> builder.tableName(tableName)
                .key(Map.of(
                        "userId", AttributeValue.builder().s(String.valueOf(userId)).build())).updateExpression("ADD postIds :postId")
                .expressionAttributeValues(Map.of(
                        ":postId", AttributeValue.builder().ns(String.valueOf(postId)).build()))
        );
    }
}
