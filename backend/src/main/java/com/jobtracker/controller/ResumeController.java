package com.jobtracker.controller;

import com.jobtracker.model.Resume;
import com.jobtracker.model.User;
import com.jobtracker.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @AuthenticationPrincipal User user,
            @RequestParam("file") MultipartFile file,
            @RequestParam("resumeName") String resumeName,
            @RequestParam(value = "overleafLink", required = false) String overleafLink) {
        try {
            Resume resume = resumeService.uploadResume(file, resumeName, overleafLink, user);
            return ResponseEntity.ok(resume);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Resume>> getResumes(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.getUserResumes(user.getId()));
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadResume(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        try {
            Resume resume = resumeService.getResumeById(id);
            
            // Security check
            if (!resume.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            Path filePath = Paths.get(resume.getFilePath()).normalize();
            Resource resource = new FileSystemResource(filePath.toFile());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            String filename = resume.getResumeName() != null ? resume.getResumeName().replace("\"", "") : "resume";
            
            // Append original extension if not present in the name
            String pathStr = filePath.toString();
            int lastDotIndex = pathStr.lastIndexOf('.');
            if (lastDotIndex > 0) {
                String ext = pathStr.substring(lastDotIndex);
                if (!filename.toLowerCase().endsWith(ext.toLowerCase())) {
                    filename += ext;
                }
            } else if (!filename.toLowerCase().endsWith(".pdf")) {
                filename += ".pdf";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteResume(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        try {
            resumeService.deleteResume(id, user.getId());
            return ResponseEntity.ok(Map.of("message", "Resume deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
