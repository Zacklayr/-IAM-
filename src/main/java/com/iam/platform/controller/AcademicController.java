package com.iam.platform.controller;

import com.iam.platform.entity.*;
import com.iam.platform.service.AcademicService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AcademicController {
    private final AcademicService academicService;
    public AcademicController(AcademicService academicService){this.academicService=academicService;}

    public record LessonRequest(Long courseId,Long groupId,OffsetDateTime startsAt,OffsetDateTime endsAt,String room){}
    public record SyllabusRequest(Long courseId,Long groupId,String title,String content){}
    public record ReviewRequest(Integer score,String feedback,String status){}
    public record GradeRequest(Long studentId,Long courseId,BigDecimal value,String reason){}
    public record ScanRequest(String token){}

    @PostMapping("/lessons")
    @PreAuthorize("hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> createLesson(@RequestBody LessonRequest request,Authentication authentication){
        Lesson l=academicService.createLesson(authentication.getName(),request.courseId(),request.groupId(),request.startsAt(),request.endsAt(),request.room());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id",l.getId(),"courseTitle",l.getCourse().getName(),"groupName",l.getGroup().getName(),"startsAt",l.getStartsAt(),"endsAt",l.getEndsAt(),"room",l.getRoom()==null?"":l.getRoom(),"status",l.getStatus()));
    }
    @GetMapping("/lessons")
    @PreAuthorize("hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> getLessons(Authentication authentication){
        var result=academicService.getLessons(authentication.getName()).stream().map(l->Map.of("id",l.getId(),"courseTitle",l.getCourse().getName(),"groupName",l.getGroup().getName(),"startsAt",l.getStartsAt(),"endsAt",l.getEndsAt(),"room",l.getRoom()==null?"":l.getRoom(),"status",l.getStatus())).toList();
        return ResponseEntity.ok(result);
    }
    @PostMapping("/lessons/{id}/attendance-qr")
    @PreAuthorize("hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<Map<String,String>> createQr(@PathVariable Long id,Authentication authentication){
        return ResponseEntity.ok(Map.of("token",academicService.createQrToken(id,authentication.getName())));
    }
    @PostMapping("/attendance/scan")
    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    public ResponseEntity<?> scan(@RequestParam Long lessonId,@RequestBody ScanRequest request,Authentication authentication){
        Attendance a=academicService.scanAttendance(lessonId,authentication.getName(),request.token());
        return ResponseEntity.ok(Map.of("id",a.getId(),"status",a.getStatus(),"recordedAt",a.getRecordedAt()));
    }

    @PostMapping("/syllabi")
    @PreAuthorize("hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> createSyllabus(@RequestBody SyllabusRequest request,Authentication authentication){
        Syllabus s=academicService.createSyllabus(authentication.getName(),request.courseId(),request.groupId(),request.title(),request.content());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id",s.getId(),"title",s.getTitle(),"status",s.getStatus(),"version",s.getVersion()));
    }
    @GetMapping("/syllabi")
    public ResponseEntity<?> getSyllabi(Authentication authentication){
        var result=academicService.getSyllabi(authentication.getName()).stream().map(s->Map.of("id",s.getId(),"title",s.getTitle(),"status",s.getStatus(),"version",s.getVersion(),"updatedAt",s.getUpdatedAt())).toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping(value="/assignments",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> createAssignment(@RequestParam String title,@RequestParam(required=false) String description,@RequestParam Long courseId,@RequestParam OffsetDateTime dueAt,@RequestParam Integer maxScore,@RequestParam(required=false) MultipartFile file,Authentication authentication){
        String fileName=validateFile(file);
        Assignment a=academicService.createAssignment(authentication.getName(),courseId,title,description,dueAt,maxScore,fileName);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id",a.getId(),"title",a.getTitle(),"dueAt",a.getDueAt(),"maxScore",a.getMaxScore(),"status",a.getStatus()));
    }
    @GetMapping("/assignments")
    public ResponseEntity<?> getAssignments(){
        var result=academicService.getAssignments().stream().map(a->Map.of("id",a.getId(),"title",a.getTitle(),"description",a.getDescription()==null?"":a.getDescription(),"dueAt",a.getDueAt(),"maxScore",a.getMaxScore(),"status",a.getStatus())).toList();
        return ResponseEntity.ok(result);
    }
    @PostMapping(value="/assignments/{id}/submissions",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    public ResponseEntity<?> submit(@PathVariable Long id,@RequestParam(required=false) String content,@RequestParam(required=false) MultipartFile file,Authentication authentication){
        String fileName=validateFile(file);
        Submission s=academicService.submitAssignment(authentication.getName(),id,content,fileName);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id",s.getId(),"status",s.getStatus(),"submittedAt",s.getSubmittedAt()));
    }
    @GetMapping("/submissions")
    @PreAuthorize("hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> getSubmissions(@RequestParam(required=false) String status,@RequestParam(required=false) Long assignmentId){
        if(assignmentId==null)return ResponseEntity.ok(List.of());
        var result=academicService.getSubmissions(assignmentId).stream().filter(s->status==null||status.equalsIgnoreCase(s.getStatus())).map(s->Map.of("id",s.getId(),"assignmentId",s.getAssignment().getId(),"student",s.getStudent().getUsername(),"status",s.getStatus(),"submittedAt",s.getSubmittedAt())).toList();
        return ResponseEntity.ok(result);
    }
    @PostMapping("/submissions/{id}/reviews")
    @PreAuthorize("hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> review(@PathVariable Long id,@RequestBody ReviewRequest request,Authentication authentication){
        SubmissionReview r=academicService.reviewSubmission(authentication.getName(),id,request.score(),request.feedback(),request.status());
        return ResponseEntity.ok(Map.of("id",r.getId(),"score",r.getScore(),"status",r.getStatus(),"reviewedAt",r.getReviewedAt()));
    }

    @PostMapping("/grades")
    @PreAuthorize("hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> setGrade(@RequestBody GradeRequest request,Authentication authentication){
        Grade g=academicService.setGrade(authentication.getName(),request.studentId(),request.courseId(),request.value(),request.reason());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id",g.getId(),"value",g.getValue(),"reason",g.getReason()==null?"":g.getReason(),"courseId",g.getCourse().getId()));
    }
    @GetMapping("/grades")
    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    public ResponseEntity<?> getGrades(Authentication authentication){
        var result=academicService.getGrades(authentication.getName()).stream().map(g->Map.of("id",g.getId(),"course",g.getCourse().getName(),"value",g.getValue(),"teacher",g.getTeacher().getUsername(),"createdAt",g.getCreatedAt())).toList();
        return ResponseEntity.ok(result);
    }

    private String validateFile(MultipartFile file){
        if(file==null||file.isEmpty())return null;
        if(file.getSize()>10L*1024*1024)throw new IllegalArgumentException("File exceeds 10 MB");
        String original=file.getOriginalFilename()==null?"upload":file.getOriginalFilename();
        String name=original.replaceAll("[^a-zA-Z0-9._-]","_");
        if(name.startsWith("."))throw new IllegalArgumentException("Invalid file name");
        String lower=name.toLowerCase();
        if(!(lower.endsWith(".pdf")||lower.endsWith(".doc")||lower.endsWith(".docx")||lower.endsWith(".txt")||lower.endsWith(".zip")))throw new IllegalArgumentException("File type is not allowed");
        return name;
    }
}
