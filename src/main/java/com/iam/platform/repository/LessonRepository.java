package com.iam.platform.repository;
import com.iam.platform.entity.Lesson;
import com.iam.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LessonRepository extends JpaRepository<Lesson,Long> { List<Lesson> findByTeacherOrderByStartsAtDesc(User teacher); }
