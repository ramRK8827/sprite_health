package com.example.datamigration.repository;

import com.example.datamigration.model.UserCopy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCopyRepository extends JpaRepository<UserCopy, Long> {
}
