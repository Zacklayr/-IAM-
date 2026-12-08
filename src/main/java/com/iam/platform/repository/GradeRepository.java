package com.iam.platform.repository;
import com.iam.platform.entity.Grade;
import com.iam.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface GradeRepository extends JpaRepository<Grade,Long> { List<Grade> findByStudentOrderByCreatedAtDesc(User student); }
