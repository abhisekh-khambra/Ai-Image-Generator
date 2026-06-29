package com.avi.aiimagegenerator.repository;

import com.avi.aiimagegenerator.domain.GeneratedImage;
import com.avi.aiimagegenerator.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GeneratedImageRepository extends JpaRepository<GeneratedImage, Long> {
    List<GeneratedImage> findByUserOrderByCreatedAtDesc(User user);

    Optional<GeneratedImage> findByIdAndUser(Long id, User user);

    long countByUser(User user);
}
