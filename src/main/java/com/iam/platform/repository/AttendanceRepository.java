package com.iam.platform.repository;
import com.iam.platform.entity.Attendance;
import com.iam.platform.entity.Lesson;
import com.iam.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface AttendanceRepository extends JpaRepository<Attendance,Long> {
 List<Attendance> findByStudentOrderByRecordedAtDesc(User student);
 Optional<Attendance> findByLessonAndStudent(Lesson lesson,User student);
}
