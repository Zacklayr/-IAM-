package com.iam.platform.repository;
import com.iam.platform.entity.Assignment;
import com.iam.platform.entity.Submission;
import com.iam.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface SubmissionRepository extends JpaRepository<Submission,Long> {
 List<Submission> findByStudentOrderBySubmittedAtDesc(User student);
 Optional<Submission> findByAssignmentAndStudent(Assignment assignment,User student);
 List<Submission> findByAssignment(Assignment assignment);
}
