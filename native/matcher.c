#include "matcher.h"
#include <stdio.h>
#include <string.h>
#include <stdlib.h>

static void copy_text(char *dst, size_t cap, const char *src) {
    if (!src || cap == 0) return;
    snprintf(dst, cap, "%s", src);
}
static void add_reason(PwMatchResult *r, const char *text) {
    if (r->reason_count < PW_MAX_REASONS)
        copy_text(r->reasons[r->reason_count++], PW_REASON, text);
}
static int clamp_int(int x, int lo, int hi) { return x < lo ? lo : (x > hi ? hi : x); }
static int activity_points(PwActivity preferred, PwActivity actual, int weight) {
    int d = abs((int)preferred - (int)actual);
    return d == 0 ? weight : (d == 1 ? (weight * 55) / 100 : (weight * 15) / 100);
}
static int size_points(const PwAdopter *a, const PwPet *p, int weight) {
    if (a->home_type == PW_HOME_HOUSE) return weight;
    if (p->size == PW_SIZE_SMALL) return weight;
    return (weight * 60) / 100;
}
static void make_reports(PwMatchResult *r, const PwAdopter *a, const PwPet *p,
                         PwDirection direction) {
    const char *flow = direction == PW_MATCH_PET_TO_ADOPTER ? "보호자 등록 반려견의 새 가정 후보" : "입양 희망자 조건에 맞는 보호소 개체";
    snprintf(r->adopter_report, sizeof(r->adopter_report),
        "[%s] %s 적합도 %d%%. 활동량 %s, 월 예상 비용 %.0f원. 추천 사유: %s",
        flow, p->name, r->match_percent, p->activity == PW_ACTIVITY_LOW ? "낮음" : p->activity == PW_ACTIVITY_MEDIUM ? "보통" : "높음",
        p->monthly_cost, r->reason_count ? r->reasons[0] : "입력 조건을 종합했습니다.");
    snprintf(r->shelter_report, sizeof(r->shelter_report),
        "[상담 참고] 후보 보호자 %s (주거 %s, 일일 부재 %.1f시간, 월 예산 %.0f원). %s / 성격·건강 정보는 상담에서 확인하세요.",
        a->name, a->home_type == PW_HOME_APARTMENT ? "아파트" : a->home_type == PW_HOME_HOUSE ? "주택" : "기타",
        a->daily_absence_hours, a->monthly_budget, r->match_percent >= 75 ? "우선 상담 권장" : "추가 확인 권장");
}

PwMatchResult pw_match(const PwAdopter *a, const PwPet *p, PwDirection direction, const PwWeights *custom) {
    PwMatchResult r; memset(&r, 0, sizeof(r));
    if (!a || !p) { copy_text(r.rejection_reason, sizeof(r.rejection_reason), "보호자 또는 반려견 정보가 없습니다."); return r; }
    copy_text(r.adopter_id, sizeof(r.adopter_id), a->id);
    copy_text(r.pet_id, sizeof(r.pet_id), p->id);
    PwWeights w = custom ? *custom : (PwWeights){30, 15, 15, 25, 15};
    int total = w.activity_weight + w.home_weight + w.experience_weight + w.budget_weight + w.companionship_weight;
    if (total <= 0) { w = (PwWeights){30,15,15,25,15}; total = 100; }

    /* Hard filters: these requirements cannot be compensated by a high soft score. */
    if (p->requires_yard && !a->has_yard) {
        copy_text(r.rejection_reason, sizeof(r.rejection_reason), "마당이 필요한 개체지만 후보 보호자 주거지에 마당이 없습니다."); return r;
    }
    if (p->max_alone_hours > 0 && a->daily_absence_hours > p->max_alone_hours) {
        snprintf(r.rejection_reason, sizeof(r.rejection_reason), "보호자 부재 %.1f시간이 개체의 권장 최대 부재 %.1f시간을 초과합니다.", a->daily_absence_hours, p->max_alone_hours); return r;
    }
    int compatibility = a->other_pets_are_dogs ? p->compatible_with_dogs : p->compatible_with_cats;
    if (a->has_other_pets && compatibility == 0) {
        copy_text(r.rejection_reason, sizeof(r.rejection_reason), "함께 사는 반려동물과의 합사 조건을 충족하지 않습니다."); return r;
    }
    r.eligible = 1;
    int points = 0;
    int ap = activity_points(a->preferred_activity, p->activity, w.activity_weight); points += ap;
    add_reason(&r, ap >= w.activity_weight * 8 / 10 ? "선호 활동량과 잘 맞습니다." : ap >= w.activity_weight / 2 ? "활동량이 대체로 맞습니다." : "활동량 차이가 있어 산책 계획을 상담해 주세요.");
    int hp = size_points(a, p, w.home_weight); points += hp;
    add_reason(&r, hp == w.home_weight ? "주거 형태가 개체 크기와 잘 맞습니다." : "현재 주거 환경에서 공간과 산책 여건을 확인해 주세요.");
    int ep = (a->experience_level >= 2 || p->beginner_friendly) ? w.experience_weight : (a->experience_level == 1 ? w.experience_weight * 65 / 100 : w.experience_weight * 30 / 100); points += ep;
    add_reason(&r, ep >= w.experience_weight * 8 / 10 ? "보호자 경험 조건에 잘 맞습니다." : "초보 보호자라면 기본 훈련·돌봄 상담이 필요합니다.");
    int bp = a->monthly_budget <= 0 ? w.budget_weight / 2 : (p->monthly_cost <= a->monthly_budget ? w.budget_weight : (p->monthly_cost <= a->monthly_budget * 1.2 ? w.budget_weight / 2 : 0)); points += bp;
    add_reason(&r, bp == w.budget_weight ? "월 예상 비용이 입력한 예산 안에 있습니다." : "월 예상 비용과 추가 의료비를 함께 확인해 주세요.");
    int cp = !a->has_other_pets ? w.companionship_weight :
             (compatibility < 0 ? w.companionship_weight / 2 : w.companionship_weight);
    points += cp;
    if (!a->has_other_pets)
        add_reason(&r, "다른 반려동물 관련 제한이 없습니다.");
    else if (compatibility < 0)
        add_reason(&r, "공공 API에 합사 정보가 없어 보호소 확인이 필요합니다.");
    else
        add_reason(&r, "합사 조건을 통과했습니다. 첫 만남은 단계적으로 진행하세요.");
    r.match_percent = clamp_int((points * 100) / total, 0, 100);
    make_reports(&r, a, p, direction);
    return r;
}

void pw_sort_results(PwMatchResult *r, int count) {
    if (!r || count < 2) return;
    for (int i = 1; i < count; ++i) {
        PwMatchResult key = r[i]; int j = i - 1;
        while (j >= 0 && ((r[j].eligible < key.eligible) ||
               (r[j].eligible == key.eligible && r[j].match_percent < key.match_percent) ||
               (r[j].eligible == key.eligible && r[j].match_percent == key.match_percent && strcmp(r[j].pet_id, key.pet_id) > 0))) {
            r[j + 1] = r[j]; --j;
        }
        r[j + 1] = key;
    }
}
