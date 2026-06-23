package com.TaskManageMentTool_DB.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.TaskManageMentTool_DB.Entity.UserProfileUpadate;

@Repository
public interface UserProfileUpdateRepository extends JpaRepository<UserProfileUpadate, Long> {

    Optional<UserProfileUpadate> findByUserOfficialEmail(String userOfficialEmail);
    Optional<UserProfileUpadate> findByPersonalEmail(String personalEmail);
}