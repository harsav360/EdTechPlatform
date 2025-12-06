package com.edtech.edtechplatform.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ratingAndReview")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RatingAndReview {
    @Id
    private ObjectId id;

    @DBRef
    private User user;

    private Double rating;
    private String review;

    @DBRef
    private Course course;
}
