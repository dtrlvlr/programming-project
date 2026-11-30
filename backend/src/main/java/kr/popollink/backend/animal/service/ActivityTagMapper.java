package kr.popollink.backend.animal.service;

import kr.popollink.backend.animal.domain.ActivityLevel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/** 품종명으로 초기 활동량 태그를 붙이는 단순 규칙. 실제 성격 진단은 보호소 확인이 필요합니다. */
@Component
public class ActivityTagMapper {
    private static final List<String> HIGH_ACTIVITY_BREEDS = List.of(
            "보더콜리", "시베리안허스키", "허스키", "진돗개", "셰퍼드", "저먼셰퍼드",
            "리트리버", "래브라도", "골든", "비글", "잭러셀"
    );
    private static final List<String> LOWER_ACTIVITY_BREEDS = List.of(
            "시추", "시츄", "퍼그", "불독", "프렌치불독", "페키니즈", "말티즈", "몰티즈"
    );

    public ActivityLevel estimate(String breed) {
        if (breed == null || breed.isBlank()) return ActivityLevel.UNKNOWN;
        String normalized = breed.toLowerCase(Locale.ROOT).replace(" ", "");
        if (HIGH_ACTIVITY_BREEDS.stream().anyMatch(normalized::contains)) return ActivityLevel.HIGH;
        if (LOWER_ACTIVITY_BREEDS.stream().anyMatch(normalized::contains)) return ActivityLevel.LOW;
        return ActivityLevel.MEDIUM;
    }

    public List<String> tags(ActivityLevel level) {
        return switch (level) {
            case HIGH -> List.of("활동량-높음");
            case MEDIUM -> List.of("활동량-보통", "활동량-품종기준");
            case LOW -> List.of("활동량-낮음", "활동량-품종기준");
            case UNKNOWN -> List.of("활동량-확인필요");
        };
    }
}
