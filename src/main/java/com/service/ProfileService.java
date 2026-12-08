package com.iam.platform.service;

import com.iam.platform.domain.entity.Profile;
import com.iam.platform.domain.entity.User;
import com.iam.platform.repository.ProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProfileService {

    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional(readOnly = true)
    public List<Profile> getAllProfiles() {
        return profileRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Profile> getProfileById(Long id) {
        return profileRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Profile> getProfileByUserId(Long userId) {
        return profileRepository.findByUserId(userId);
    }

    public Profile createProfile(Profile profile) {

        if (profile.getUser() == null
                || profile.getUser().getId() == null) {
            throw new IllegalArgumentException(
                    "Пользователь должен существовать"
            );
        }

        if (profileRepository.existsByUserId(
                profile.getUser().getId())) {
            throw new IllegalArgumentException(
                    "У пользователя уже есть профиль"
            );
        }

        return profileRepository.save(profile);
    }

    public Profile updateProfile(Long id, Profile updatedProfile) {

        Profile profile = profileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Профиль не найден: " + id
                ));

        profile.setPhone(updatedProfile.getPhone());
        profile.setBio(updatedProfile.getBio());
        profile.setAvatarUrl(updatedProfile.getAvatarUrl());

        return profileRepository.save(profile);
    }

    public void deleteProfile(Long id) {

        if (!profileRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Профиль не найден: " + id
            );
        }

        profileRepository.deleteById(id);
    }
}