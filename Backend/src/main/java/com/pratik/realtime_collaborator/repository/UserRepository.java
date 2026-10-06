package com.pratik.realtime_collaborator.repository;

import com.pratik.realtime_collaborator.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

public interface UserRepository extends MongoRepository< User, Integer> {

     User save(User user);

     User findByEmail(String email);

     User findByEmailAndPassword(String email, String password);


}
