package com.iam.platform.repository;
import com.iam.platform.entity.Syllabus;
import com.iam.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SyllabusRepository extends JpaRepository<Syllabus,Long> { List<Syllabus> findByTeacherOrderByUpdatedAtDesc(User teacher); }
