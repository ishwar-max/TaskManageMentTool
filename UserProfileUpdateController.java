package com.TaskmanageMent_DB.Controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import TaskManageMentTool_DB.DTO.UserProfileUpdateDTO;
import com.TaskManageMentTool_DB.Service.UserProfileUpdateService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user_profiles")
@RequiredArgsConstructor
public class UserProfileUpdateController {

    private final UserProfileUpdateService userProfileService = new UserProfileUpdateService();

    @PutMapping("/update/{officialEmail}")
    public ResponseEntity<UserProfileUpdateDTO> updateProfile(
            @PathVariable String officialEmail,
            @RequestBody UserProfileUpdateDTO userProfileUpdate) {
        return ResponseEntity.ok(userProfileService.updateProfile(userProfileUpdate));
    }

    @GetMapping("/profile/all")
    public ResponseEntity<List<UserProfileUpdateDTO>> getAllProfile() {
        return ResponseEntity.ok(userProfileService.getAllProfile());
    }

    @GetMapping("/by-official-email/{email}")
    public ResponseEntity<UserProfileUpdateDTO> getProfileByOfficialEmail(
            @PathVariable("email") String email) {
        return ResponseEntity.ok(userProfileService.getProfileByuserOfficialEmail(email));
    }

    @GetMapping("/by-personal-email/{email}")
    public ResponseEntity<UserProfileUpdateDTO> getProfileByPersonalEmail(
            @PathVariable("email") String email) {
        return ResponseEntity.ok(userProfileService.getProfileByPersonalEmail(email));
    }
}