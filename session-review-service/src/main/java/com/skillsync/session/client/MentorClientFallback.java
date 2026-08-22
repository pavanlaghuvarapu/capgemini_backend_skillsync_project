package com.skillsync.session.client;

import com.skillsync.session.dto.SessionDtos.Response.MentorResponse;
import org.springframework.stereotype.Component;

@Component
public class MentorClientFallback implements MentorClient {
    @Override
    public MentorResponse getApprovedMentor(String email) {
        throw new IllegalStateException("Mentor service is temporarily unavailable");
    }

    @Override
    public void addRating(String email, Double rating) {
        throw new IllegalStateException("Mentor service is temporarily unavailable");
    }
}
