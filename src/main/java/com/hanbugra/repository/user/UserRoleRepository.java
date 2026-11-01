package com.hanbugra.repository.user;


import com.hanbugra.entity.concretes.user.UserRole;
import com.hanbugra.entity.enums.RoleType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Integer> {

    Optional<UserRole> findByRoleType(RoleType roleType);


}
