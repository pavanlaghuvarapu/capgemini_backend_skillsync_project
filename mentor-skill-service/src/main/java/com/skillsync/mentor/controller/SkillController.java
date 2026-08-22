package com.skillsync.mentor.controller;
import com.skillsync.mentor.dto.MentorDtos.Request.SkillRequest; import com.skillsync.mentor.dto.MentorDtos.Response.SkillResponse; import com.skillsync.mentor.service.SkillService; import io.swagger.v3.oas.annotations.Operation; import io.swagger.v3.oas.annotations.tags.Tag; import jakarta.validation.Valid; import org.springframework.data.domain.*; import org.springframework.http.ResponseEntity; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/skills") @Tag(name="Skills",description="Skill catalog")
public class SkillController { private final SkillService service; public SkillController(SkillService service){this.service=service;}
 @Operation(summary="Browse skills",description="Returns the available skills for mentor discovery and mentor applications.") @GetMapping @PreAuthorize("isAuthenticated()") public ResponseEntity<Page<SkillResponse>> getAll(Pageable pageable){return ResponseEntity.ok(service.getAll(pageable));}
 @Operation(summary="Create skill",description="Administrator adds a new skill to the shared skill catalog.") @PostMapping @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<SkillResponse> create(@Valid @RequestBody SkillRequest request){return ResponseEntity.ok(service.create(request));}
}
