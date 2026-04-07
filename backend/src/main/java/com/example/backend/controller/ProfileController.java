package com.example.backend.controller;


import com.example.backend.dto.ProfileDTO;
import com.example.backend.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ProfileController {

    private  final ProfileService profileService;

    @PostMapping("/register" )
    public ResponseEntity<?> registerProfile(@RequestBody ProfileDTO profileDTO){
        ProfileDTO saveProfile = profileService.createProfile(profileDTO);
        return  ResponseEntity.status(HttpStatus.CREATED).body(saveProfile);
    }
}
