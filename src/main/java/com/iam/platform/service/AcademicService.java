package com.iam.platform.service;

import com.iam.platform.entity.*;
import com.iam.platform.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AcademicService {
    private final LessonRepository lessonRepository;
    private final AttendanceRepository attendanceRepository;
    private final SyllabusRepository syllabusRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final SubmissionReviewRepository reviewRepository;
    private final GradeRepository gradeRepository;
    private final GradeHistoryRepository gradeHistoryRepository;
    private final CourseRepository courseRepository;
    private final StudentGroupRepository groupRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public AcademicService(LessonRepository lessonRepository, AttendanceRepository attendanceRepository,
                           SyllabusRepository syllabusRepository, AssignmentRepository assignmentRepository,
                           SubmissionRepository submissionRepository, SubmissionReviewRepository reviewRepository,
                           GradeRepository gradeRepository, GradeHistoryRepository gradeHistoryRepository,
                           CourseRepository courseRepository, StudentGroupRepository groupRepository,
                           UserRepository userRepository, AuditService auditService) {
        this.lessonRepository=lessonRepository; this.attendanceRepository=attendanceRepository;
        this.syllabusRepository=syllabusRepository; this.assignmentRepository=assignmentRepository;
        this.submissionRepository=submissionRepository; this.reviewRepository=reviewRepository;
        this.gradeRepository=gradeRepository; this.gradeHistoryRepository=gradeHistoryRepository;
        this.courseRepository=courseRepository; this.groupRepository=groupRepository;
        this.userRepository=userRepository; this.auditService=auditService;
    }

    public Lesson createLesson(String username, Long courseId, Long groupId, OffsetDateTime startsAt, OffsetDateTime endsAt, String room) {
        if(!endsAt.isAfter(startsAt)) throw new IllegalArgumentException("Lesson end must be after start");
        User teacher=userRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Teacher not found"));
        Course course=courseRepository.findById(courseId).orElseThrow(() -> new IllegalArgumentException("Course not found"));
        StudentGroup group=groupRepository.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Group not found"));
        Lesson lesson=new Lesson(); lesson.setTeacher(teacher); lesson.setCourse(course); lesson.setGroup(group); lesson.setStartsAt(startsAt); lesson.setEndsAt(endsAt); lesson.setRoom(room);
        Lesson saved=lessonRepository.save(lesson);
        auditService.logAction(username,"CREATE_LESSON","LESSON",saved.getId().toString(),"Created lesson",null);
        return saved;
    }
    @Transactional(readOnly=true) public List<Lesson> getLessons(String username){User user=userRepository.findByUsername(username).orElseThrow();return lessonRepository.findByTeacherOrderByStartsAtDesc(user);}
    public String createQrToken(Long lessonId,String username){
        Lesson lesson=lessonRepository.findById(lessonId).orElseThrow(() -> new IllegalArgumentException("Lesson not found"));
        if(!lesson.getTeacher().getUsername().equals(username)) throw new IllegalArgumentException("Only lesson teacher may create QR");
        if(OffsetDateTime.now().isAfter(lesson.getEndsAt())) throw new IllegalArgumentException("Lesson has ended");
        return lessonId+"."+UUID.randomUUID();
    }
    public Attendance scanAttendance(Long lessonId,String username,String token){
        Lesson lesson=lessonRepository.findById(lessonId).orElseThrow(() -> new IllegalArgumentException("Lesson not found"));
        if(token==null||!token.startsWith(lessonId+"."))throw new IllegalArgumentException("Invalid QR token");
        if(OffsetDateTime.now().isAfter(lesson.getEndsAt()))throw new IllegalArgumentException("QR expired");
        User student=userRepository.findByUsername(username).orElseThrow();
        if(attendanceRepository.findByLessonAndStudent(lesson,student).isPresent())throw new IllegalArgumentException("Attendance already recorded");
        Attendance attendance=new Attendance();attendance.setLesson(lesson);attendance.setStudent(student);attendance.setStatus("PRESENT");attendance.setQrToken(token);
        Attendance saved=attendanceRepository.save(attendance);
        auditService.logAction(username,"ATTENDANCE_RECORDED","LESSON",lessonId.toString(),"Attendance recorded",null);
        return saved;
    }

    public Syllabus createSyllabus(String username,Long courseId,Long groupId,String title,String content){
        User teacher=userRepository.findByUsername(username).orElseThrow();
        Course course=courseRepository.findById(courseId).orElseThrow(() -> new IllegalArgumentException("Course not found"));
        StudentGroup group=groupRepository.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Group not found"));
        Syllabus s=new Syllabus();s.setTeacher(teacher);s.setCourse(course);s.setGroup(group);s.setTitle(title);s.setContent(content);s.setStatus("PUBLISHED");
        return syllabusRepository.save(s);
    }
    @Transactional(readOnly=true) public List<Syllabus> getSyllabi(String username){User u=userRepository.findByUsername(username).orElseThrow();return syllabusRepository.findByTeacherOrderByUpdatedAtDesc(u);}

    public Assignment createAssignment(String username,Long courseId,String title,String description,OffsetDateTime dueAt,Integer maxScore,String fileName){
        if(dueAt.isBefore(OffsetDateTime.now()))throw new IllegalArgumentException("Deadline cannot be in the past");
        if(maxScore==null||maxScore<=0||maxScore>100)throw new IllegalArgumentException("Max score must be from 1 to 100");
        User teacher=userRepository.findByUsername(username).orElseThrow();
        Course course=courseRepository.findById(courseId).orElseThrow(() -> new IllegalArgumentException("Course not found"));
        Assignment a=new Assignment();a.setTeacher(teacher);a.setCourse(course);a.setTitle(title);a.setDescription(description);a.setDueAt(dueAt);a.setMaxScore(maxScore);a.setFileName(fileName);
        Assignment saved=assignmentRepository.save(a);
        auditService.logAction(username,"CREATE_ASSIGNMENT","ASSIGNMENT",saved.getId().toString(),"Created assignment",null);
        return saved;
    }
    @Transactional(readOnly=true) public List<Assignment> getAssignments(){return assignmentRepository.findAllByOrderByCreatedAtDesc();}

    public Submission submitAssignment(String username,Long assignmentId,String content,String fileName){
        Assignment a=assignmentRepository.findById(assignmentId).orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
        if(OffsetDateTime.now().isAfter(a.getDueAt()))throw new IllegalArgumentException("Submission deadline has passed");
        User student=userRepository.findByUsername(username).orElseThrow();
        if(submissionRepository.findByAssignmentAndStudent(a,student).isPresent())throw new IllegalArgumentException("Duplicate submission");
        Submission s=new Submission();s.setAssignment(a);s.setStudent(student);s.setContent(content);s.setFileName(fileName);
        Submission saved=submissionRepository.save(s);
        auditService.logAction(username,"SUBMIT_ASSIGNMENT","ASSIGNMENT",assignmentId.toString(),"Submitted work",null);
        return saved;
    }
    @Transactional(readOnly=true) public List<Submission> getSubmissions(Long assignmentId){Assignment a=assignmentRepository.findById(assignmentId).orElseThrow();return submissionRepository.findByAssignment(a);}

    public SubmissionReview reviewSubmission(String username,Long submissionId,Integer score,String feedback,String status){
        Submission s=submissionRepository.findById(submissionId).orElseThrow(() -> new IllegalArgumentException("Submission not found"));
        Assignment a=s.getAssignment();
        if(!a.getTeacher().getUsername().equals(username))throw new IllegalArgumentException("Only assignment owner may review");
        if(score==null||score<0||score>a.getMaxScore())throw new IllegalArgumentException("Score out of range");
        if("RETURNED".equals(status)&&(feedback==null||feedback.isBlank()))throw new IllegalArgumentException("Feedback is required for revision");
        User teacher=userRepository.findByUsername(username).orElseThrow();
        SubmissionReview r=new SubmissionReview();r.setSubmission(s);r.setReviewer(teacher);r.setScore(score);r.setFeedback(feedback);r.setStatus(status);
        s.setStatus(status);SubmissionReview saved=reviewRepository.save(r);
        auditService.logAction(username,"REVIEW_SUBMISSION","SUBMISSION",submissionId.toString(),"Reviewed submission",null);
        return saved;
    }

    public Grade setGrade(String username,Long studentId,Long courseId,BigDecimal value,String reason){
        if(value==null||value.signum()<0||value.compareTo(BigDecimal.valueOf(100))>0)throw new IllegalArgumentException("Grade must be from 0 to 100");
        if(reason==null||reason.isBlank())throw new IllegalArgumentException("Reason is required");
        User teacher=userRepository.findByUsername(username).orElseThrow();
        User student=userRepository.findById(studentId).orElseThrow(() -> new IllegalArgumentException("Student not found"));
        Course course=courseRepository.findById(courseId).orElseThrow(() -> new IllegalArgumentException("Course not found"));
        Grade grade=new Grade();grade.setTeacher(teacher);grade.setStudent(student);grade.setCourse(course);grade.setValue(value);grade.setReason(reason);
        Grade saved=gradeRepository.save(grade);
        GradeHistory h=new GradeHistory();h.setGrade(saved);h.setOldValue(null);h.setNewValue(value);h.setReason(reason);h.setChangedBy(teacher);gradeHistoryRepository.save(h);
        auditService.logAction(username,"SET_GRADE","GRADE",saved.getId().toString(),"Set grade "+value,null);
        return saved;
    }
    @Transactional(readOnly=true) public List<Grade> getGrades(String username){User student=userRepository.findByUsername(username).orElseThrow();return gradeRepository.findByStudentOrderByCreatedAtDesc(student);}
}
