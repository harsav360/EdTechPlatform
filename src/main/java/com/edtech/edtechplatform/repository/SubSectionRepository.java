package com.edtech.edtechplatform.repository;

import com.edtech.edtechplatform.entities.SubSection;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubSectionRepository extends MongoRepository<SubSection, ObjectId> {
}