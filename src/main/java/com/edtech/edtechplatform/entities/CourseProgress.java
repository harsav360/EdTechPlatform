package com.edtech.edtechplatform.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "courseProgress")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseProgress {
    @Id
    private ObjectId id;

    @DBRef
    private Course courseID;

    @DBRef
    private User userId;

    @DBRef
    private List<ObjectId> completedVideos;
}
