package com.edtech.edtechplatform.controllers;

import com.edtech.edtechplatform.dtos.CourseRequestDto;
import com.edtech.edtechplatform.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/course")
public class CourseController {

    private final CourseService courseService;

    @PostMapping("/create")
    public ResponseEntity<?> createCourse(@RequestPart("data") CourseRequestDto courseRequest,
            @RequestPart("thumbnailImage") MultipartFile thumbnail,
            Principal principal) {
        return courseService.createCourse(courseRequest, thumbnail, principal.getName());
    }

    @PutMapping("/edit")
    public ResponseEntity<?> editCourse(@RequestParam("courseId") String courseId,
            @RequestParam Map<String, String> updates,
            @RequestPart(value = "thumbnail", required = false) MultipartFile thumbnail) {
        return courseService.editCourse(courseId, updates, thumbnail);
    }

    @GetMapping("/details/{courseId}")
    public ResponseEntity<?> getCourseDetails(@PathVariable String courseId) {
        return courseService.getCourseDetails(courseId);
    }

    @GetMapping("/instructor")
    public ResponseEntity<?> getInstructorCourses(Principal principal) {
        return courseService.getInstructorCourses(principal.getName());
    }

    @DeleteMapping("/delete/{courseId}")
    public ResponseEntity<?> deleteCourse(@PathVariable String courseId) {
        return courseService.deleteCourse(courseId);
    }

    @PostMapping("/progress/update")
    public ResponseEntity<?> updateProgress(@RequestBody Map<String, String> request, Principal principal) {
        return courseService.updateCourseProgress(
                request.get("courseId"),
                request.get("subsectionId"),
                principal.getName());
    }

}
