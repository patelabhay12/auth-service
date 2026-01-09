package com.abhay.AuthService.repository;

import com.abhay.AuthService.model.UserInfo;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends CrudRepository<UserInfo, Long> {

    public UserInfo findByUsername(String username);

    boolean existsByUsername(String username);
}
