package com.skillsync.session.controller;
import com.skillsync.session.dto.SessionDtos.Request.ReviewRequest; import com.skillsync.session.dto.SessionDtos.Response.ReviewResponse; import com.skillsync.session.service.ReviewService; import io.swagger.v3.oas.annotations.Operation; import io.swagger.v3.oas.annotations.tags.Tag; import jakarta.validation.Valid; import org.springframework.http.ResponseEntity; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/reviews") @Tag(name="Reviews",description="Learner reviews of completed mentoring sessions")
public class ReviewController { private final ReviewService service; public ReviewController(ReviewService service){this.service=service;}
 @Operation(summary="Review a completed session",description="The learner who owns the completed session submits one rating. Reviewer email is taken from JWT.") @PostMapping @PreAuthorize("hasRole('LEARNER')") public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewRequest request){return ResponseEntity.ok(service.create(request));}
}
