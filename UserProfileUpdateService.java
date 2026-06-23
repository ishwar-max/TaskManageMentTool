package com.TaskManageMentTool_DB.Service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import TaskManageMentTool_DB.DTO.UserProfileUpdateDTO;
import com.TaskManageMentTool_DB.Entity.UserProfileUpadate;
import com.TaskManageMentTool_DB.Repository.UserProfileUpdateRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserProfileUpdateService {

    private final UserProfileUpdateRepository userProfileRepo = null;

    public UserProfileUpdateDTO updateProfile(UserProfileUpdateDTO userProfileUpdate) {

        UserProfileUpadate user = userProfileRepo.findByUserOfficialEmail(userProfileUpdate.userOfficialEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setUserName(userProfileUpdate.getUserName());
        user.setUserOfficialEmail(userProfileUpdate.getUserOfficialEmail());
        user.setPersonalEmail(userProfileUpdate.getPersonalEmail());
        user.setDepartment(userProfileUpdate.getDepartment());
        user.setDesignation(userProfileUpdate.getDesignation());
        user.setOrganizationName(userProfileUpdate.getOrganizatinName());
        user.setActive(userProfileUpdate.isActive());

        userProfileRepo.save(user);
        return toDTO(user);
    }

    public List<UserProfileUpdateDTO> getAllProfile() {
        return userProfileRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public UserProfileUpdateDTO getProfileByuserOfficialEmail(String userOfficialEmail) {
        UserProfileUpadate profile = userProfileRepo.findByUserOfficialEmail(userOfficialEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toDTO(profile);
    }

    public UserProfileUpdateDTO getProfileByPersonalEmail(String personalEmail) {
        UserProfileUpadate profile = userProfileRepo.findByPersonalEmail(personalEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toDTO(profile);
    }

    private UserProfileUpdateDTO toDTO(UserProfileUpadate userProfile) {
        UserProfileUpdateDTO dto = new UserProfileUpdateDTO();
        dto.setUserName(userProfile.getUserName());
        dto.setUserOfficialEmail(userProfile.getUserOfficialEmail());
        dto.setPersonalEmail(userProfile.getPersonalEmail());
        dto.setDepartment(userProfile.getDepartment());
        dto.setDesignation(userProfile.getDesignation());
        dto.setOrganizatinName(userProfile.getorganizationName());
        dto.setActive(userProfile.isActive());
        return dto;
    }
}