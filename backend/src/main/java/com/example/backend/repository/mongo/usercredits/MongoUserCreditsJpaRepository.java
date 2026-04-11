package com.example.backend.repository.mongo.usercredits;

import com.example.backend.document.UserCreditsDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MongoUserCreditsJpaRepository  extends MongoRepository<UserCreditsDocument,String> {


}
