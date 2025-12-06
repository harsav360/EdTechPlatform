package com.edtech.edtechplatform.repository;

import com.edtech.edtechplatform.entities.OTP;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OTPRepository extends MongoRepository<OTP, ObjectId> {

    Optional<OTP> findByOtp(String otp);

    Optional<OTP> findTopByEmailOrderByCreatedAtDesc(String email);
}
