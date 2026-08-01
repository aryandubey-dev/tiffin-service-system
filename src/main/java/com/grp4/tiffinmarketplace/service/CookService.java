package com.grp4.tiffinmarketplace.service;

import com.grp4.tiffinmarketplace.dto.CookDTO;
import com.grp4.tiffinmarketplace.entity.Cook;
import com.grp4.tiffinmarketplace.exception.BusinessRuleException;
import com.grp4.tiffinmarketplace.exception.ResourceNotFoundException;
import com.grp4.tiffinmarketplace.repository.CookRepository;
import com.grp4.tiffinmarketplace.security.JwtUtil;
import com.grp4.tiffinmarketplace.util.DistanceUtil;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CookService {

    private final CookRepository cookRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final ModelMapper modelMapper;

    @Transactional
    public CookDTO.Response register(CookDTO.RegisterRequest request) {
        if (cookRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("An account with this email already exists");
        }

        Cook cook = Cook.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .deliveryRadiusKm(request.getDeliveryRadiusKm())
                .build();

        return toResponse(cookRepository.save(cook));
    }

    public Map<String, Object> login(CookDTO.LoginRequest request) {
        Cook cook = cookRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessRuleException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), cook.getPassword())) {
            throw new BusinessRuleException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(cook.getEmail(), "COOK", cook.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("cook", toResponse(cook));
        return result;
    }

    public CookDTO.Response getById(Long id) {
        return toResponse(findCookOrThrow(id));
    }

    public Cook findCookOrThrow(Long id) {
        return cookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cook", "id", id));
    }

    /**
     * Anita opens the app and only sees cooks who deliver to her location -
     * i.e. cooks whose delivery radius covers her lat/lng, sorted by rating
     * so the best cooks surface first.
     */
    public List<CookDTO.Response> findNearbyCooks(double customerLat, double customerLng) {
        return cookRepository.findByActiveTrue().stream()
                .filter(cook -> DistanceUtil.isWithinRadius(
                        cook.getLatitude(), cook.getLongitude(),
                        customerLat, customerLng,
                        cook.getDeliveryRadiusKm()))
                .sorted(Comparator.comparing(Cook::getAverageRating).reversed())
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Called by OrderService after a customer submits a rating. Recomputes
     * the cook's running average so tomorrow's search results reflect it.
     */
    @Transactional
    public void applyNewRating(Long cookId, int newRating) {
        Cook cook = findCookOrThrow(cookId);

        int totalRatings = cook.getTotalRatings() == null ? 0 : cook.getTotalRatings();
        double currentAverage = cook.getAverageRating() == null ? 0.0 : cook.getAverageRating();

        double newAverage = ((currentAverage * totalRatings) + newRating) / (totalRatings + 1);

        cook.setAverageRating(Math.round(newAverage * 100.0) / 100.0);
        cook.setTotalRatings(totalRatings + 1);

        cookRepository.save(cook);
    }

    private CookDTO.Response toResponse(Cook cook) {
        return modelMapper.map(cook, CookDTO.Response.class);
    }
}
