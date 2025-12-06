package com.edtech.edtechplatform.repository;

import com.edtech.edtechplatform.entities.CourseProgress;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseProgressRepository extends MongoRepository<CourseProgress, ObjectId> {
    CourseProgress findByCourseIDAndUserId(ObjectId courseID, ObjectId userId);
}
