package com.skillsync.mentor.service;

import com.skillsync.mentor.dto.MentorDtos.Request.SkillRequest;
import com.skillsync.mentor.dto.MentorDtos.Response.SkillResponse;


import com.skillsync.mentor.entity.Skill;
import com.skillsync.mentor.exception.BadRequestException;
import com.skillsync.mentor.repository.SkillRepository;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final ModelMapper modelMapper;

    public SkillService(SkillRepository skillRepository, ModelMapper modelMapper) {
        this.skillRepository = skillRepository;
        this.modelMapper = modelMapper;
    }

    public Page<SkillResponse> getAll(Pageable pageable) {
        return skillRepository.findAll(pageable).map(skill -> modelMapper.map(skill, SkillResponse.class));
    }

    public SkillResponse create(SkillRequest request) {
        if (skillRepository.existsByName(request.getName())) {
            throw new BadRequestException("Skill already exists: " + request.getName());
        }

        Skill skill = modelMapper.map(request, Skill.class);
        Skill saved = skillRepository.save(skill);
        return modelMapper.map(saved, SkillResponse.class);
    }
}
