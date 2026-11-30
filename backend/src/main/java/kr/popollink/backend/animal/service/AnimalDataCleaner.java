package kr.popollink.backend.animal.service;

import com.fasterxml.jackson.databind.JsonNode;
import kr.popollink.backend.animal.domain.ActivityLevel;
import kr.popollink.backend.animal.domain.RescueAnimal;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 공공 API 원본 필드명을 내부 공통 스키마로 바꾸고 빈 값/형식을 정리합니다. */
@Component
public class AnimalDataCleaner {
    private static final Pattern NUMBER = Pattern.compile("(\\d+(?:\\.\\d+)?)");
    private static final DateTimeFormatter API_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    private final ActivityTagMapper activityTagMapper;

    public AnimalDataCleaner(ActivityTagMapper activityTagMapper) {
        this.activityTagMapper = activityTagMapper;
    }

    public RescueAnimal clean(JsonNode raw) {
        // kindNm is the readable breed name; kindCd is usually its numeric code.
        String breed = firstNonBlank(value(raw, "kindNm"), value(raw, "kindCd"));
        String processStatus = value(raw, "processState");
        LocalDate noticeEndsAt = parseDate(value(raw, "noticeEdt"));
        ActivityLevel level = activityTagMapper.estimate(breed);
        return new RescueAnimal(
                "NATIONAL_ANIMAL_PROTECTION",
                value(raw, "desertionNo"),
                value(raw, "noticeNo"),
                value(raw, "upKindCd"),
                breed,
                value(raw, "colorCd"),
                value(raw, "age"),
                parseWeight(value(raw, "weight")),
                parseDate(value(raw, "happenDt")),
                value(raw, "happenPlace"),
                normalizeSex(value(raw, "sexCd")),
                normalizeNeutered(value(raw, "neuterYn")),
                processStatus,
                noticeEndsAt,
                value(raw, "careNm"),
                value(raw, "careAddr"),
                value(raw, "careTel"),
                firstNonBlank(
                        value(raw, "popfile1"), value(raw, "popfile2"),
                        value(raw, "popfile"), value(raw, "filename"),
                        value(raw, "Image1"), value(raw, "Image2"), value(raw, "Image3"), value(raw, "Image4"),
                        value(raw, "Image5"), value(raw, "Image6"), value(raw, "Image7"), value(raw, "Image8"),
                        value(raw, "image1"), value(raw, "image2"), value(raw, "image3"), value(raw, "image4"),
                        value(raw, "image5"), value(raw, "image6"), value(raw, "image7"), value(raw, "image8")),
                value(raw, "specialMark"),
                level,
                activityTagMapper.tags(level),
                isActiveStatus(processStatus, noticeEndsAt),
                OffsetDateTime.now()
        );
    }

    /** 입양/반환/종료된 공고와 공고기간이 지난 개체는 추천 후보에서 제외합니다. */
    public boolean isActive(RescueAnimal animal) {
        return animal.active();
    }

    private static boolean isActiveStatus(String status, LocalDate noticeEndsAt) {
        if (status != null) {
            String normalized = status.replace(" ", "").toLowerCase(Locale.ROOT);
            if (normalized.contains("입양") || normalized.contains("반환") || normalized.contains("종료")
                    || normalized.contains("만료") || normalized.contains("안락사") || normalized.contains("자연사")) {
                return false;
            }
        }
        return noticeEndsAt == null || !noticeEndsAt.isBefore(LocalDate.now());
    }

    private static String value(JsonNode raw, String field) {
        String text = raw.path(field).asText("").trim();
        return text.isBlank() || "null".equalsIgnoreCase(text) ? null : text;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value;
        }
        return null;
    }

    private static Double parseWeight(String text) {
        if (text == null) return null;
        Matcher matcher = NUMBER.matcher(text.replace(",", ""));
        if (!matcher.find()) return null;
        try {
            return Double.parseDouble(matcher.group(1));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static LocalDate parseDate(String text) {
        if (text == null) return null;
        try {
            return LocalDate.parse(text, API_DATE);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDate.parse(text, ISO_DATE);
            } catch (DateTimeParseException ignoredAgain) {
                return null;
            }
        }
    }

    private static String normalizeSex(String value) {
        if (value == null) return null;
        return switch (value.toUpperCase(Locale.ROOT)) {
            case "M" -> "수컷";
            case "F" -> "암컷";
            case "Q" -> "미상";
            default -> value;
        };
    }

    private static String normalizeNeutered(String value) {
        if (value == null) return null;
        return switch (value.toUpperCase(Locale.ROOT)) {
            case "Y" -> "예";
            case "N" -> "아니오";
            case "U" -> "미상";
            default -> value;
        };
    }
}
