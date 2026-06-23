package com.TaskManageMentTool_DB.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.TaskManageMentTool_DB.Entity.EmailLog;
import com.TaskManageMentTool_DB.Entity.EmailLog;

@Repository
public interface EmailAuthRepository extends JpaRepository<EmailLog, Long> {

}