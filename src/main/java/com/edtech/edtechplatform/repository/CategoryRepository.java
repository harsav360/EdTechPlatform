package com.edtech.edtechplatform.repository;

import com.edtech.edtechplatform.entities.Category;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends MongoRepository<Category, ObjectId> {
    List<Category> findByIdNot(ObjectId id);
}
