package com.edtech.edtechplatform.repository;

import com.edtech.edtechplatform.entities.Section;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectionRepository extends MongoRepository<Section, ObjectId> {
}