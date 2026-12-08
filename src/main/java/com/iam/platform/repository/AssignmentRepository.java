package com.iam.platform.repository;
import com.iam.platform.entity.Assignment;
import com.iam.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AssignmentRepository extends JpaRepository<Assignment,Long> { List<Assignment> findByTeacherOrderByCreatedAtDesc(User teacher); List<Assignment> findAllByOrderByCreatedAtDesc(); }
