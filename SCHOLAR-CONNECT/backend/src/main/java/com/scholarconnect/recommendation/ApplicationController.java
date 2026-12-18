package com.scholarconnect.recommendation;

import com.scholarconnect.common.ResourceNotFoundException;
import com.scholarconnect.user.User;
import com.scholarconnect.user.UserRepository;
import com.scholarconnect.user.UserRole;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserRepository userRepository;

    public ApplicationController(ApplicationService applicationService, UserRepository userRepository) {
        this.applicationService = applicationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<ApplicationService.ApplicationDetailView> listMine(@AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        return applicationService.listForStudent(user.getId());
    }

    @GetMapping("/{id}")
    public ApplicationService.ApplicationDetailView getOne(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        return applicationService.getForStudentOrAdmin(id, user.getId(), user.getRole() == UserRole.ADMIN);
    }

    @PostMapping("/draft/{scholarshipId}")
    public ApplicationService.ApplicationDetailView createOrGetDraft(
            @PathVariable Long scholarshipId,
            @AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        return applicationService.createOrGetDraft(user.getId(), scholarshipId);
    }

    @PostMapping(value = "/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApplicationService.ApplicationDocumentView uploadDocument(
            @PathVariable Long id,
            @RequestParam("documentType") String documentType,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        return applicationService.uploadDocument(id, user.getId(), user.getRole() == UserRole.ADMIN, documentType, file);
    }

    @GetMapping("/{id}/documents")
    public List<ApplicationService.ApplicationDocumentView> listDocuments(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        return applicationService.listDocuments(id, user.getId(), user.getRole() == UserRole.ADMIN);
    }

    @DeleteMapping("/{id}/documents/{docId}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long id,
            @PathVariable Long docId,
            @AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        applicationService.deleteDocument(id, docId, user.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/documents/{docId}/file")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long docId,
            @AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        ApplicationService.DocumentDownloadPayload payload = applicationService.loadDocumentFile(
                docId, user.getId(), user.getRole() == UserRole.ADMIN);
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        try {
            if (payload.contentType() != null) mediaType = MediaType.parseMediaType(payload.contentType());
        } catch (Exception ignored) {}

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + payload.filename().replace("\"", "") + "\"")
                .body(payload.resource());
    }

    @PostMapping("/{id}/submit")
    public ApplicationService.ApplicationDetailView submit(
            @PathVariable Long id,
            @RequestBody(required = false) SubmitNotesRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        return applicationService.submitApplication(id, user.getId(), request != null ? request.notes() : null);
    }

    @PostMapping("/{id}/withdraw")
    public ApplicationService.ApplicationDetailView withdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        User user = findUser(principal);
        return applicationService.withdrawApplication(id, user.getId());
    }

    private User findUser(UserDetails principal) {
        return userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public record SubmitNotesRequest(String notes) {}
}
