package kr.popollink.backend.animal.domain;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/** 포포링크 내부에서 사용하는 공통 유기견 스키마 */
public record RescueAnimal(
        String source,
        String sourceId,
        String noticeNumber,
        String speciesCode,
        String breed,
        String color,
        String ageText,
        Double weightKg,
        LocalDate rescuedAt,
        String rescuedPlace,
        String sex,
        String neutered,
        String processStatus,
        LocalDate noticeEndsAt,
        String shelterName,
        String shelterAddress,
        String shelterPhone,
        String imageUrl,
        String description,
        ActivityLevel activityLevel,
        List<String> tags,
        boolean active,
        OffsetDateTime syncedAt
) {}
