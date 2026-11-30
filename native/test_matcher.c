#include "matcher.h"
#include <assert.h>
#include <stdio.h>
#include <string.h>

static PwAdopter adopter(void) {
    PwAdopter a = {0};
    strcpy(a.id, "A-1"); strcpy(a.name, "테스트 보호자");
    a.home_type = PW_HOME_APARTMENT; a.daily_absence_hours = 4;
    a.preferred_activity = PW_ACTIVITY_MEDIUM; a.experience_level = 1;
    a.monthly_budget = 300000;
    return a;
}
static PwPet pet(void) {
    PwPet p = {0};
    strcpy(p.id, "P-1"); strcpy(p.name, "초롱이"); strcpy(p.breed, "믹스견");
    p.size = PW_SIZE_SMALL; p.activity = PW_ACTIVITY_MEDIUM;
    p.max_alone_hours = 6; p.beginner_friendly = 1; p.monthly_cost = 180000;
    p.compatible_with_dogs = 1; p.compatible_with_cats = 1;
    return p;
}
int main(void) {
    PwAdopter a = adopter(); PwPet p = pet();
    PwMatchResult r = pw_match(&a, &p, PW_MATCH_ADOPTER_TO_PET, NULL);
    assert(r.eligible && r.match_percent == 100);
    assert(r.reason_count > 0 && strstr(r.adopter_report, "초롱이"));
    assert(strstr(r.shelter_report, "상담 참고"));

    p.requires_yard = 1;
    r = pw_match(&a, &p, PW_MATCH_PET_TO_ADOPTER, NULL);
    assert(!r.eligible && strstr(r.rejection_reason, "마당"));
    p.requires_yard = 0; p.max_alone_hours = 3;
    r = pw_match(&a, &p, PW_MATCH_ADOPTER_TO_PET, NULL);
    assert(!r.eligible && strstr(r.rejection_reason, "부재"));
    p.max_alone_hours = 6; a.has_other_pets = 1; a.other_pets_are_dogs = 1;
    p.compatible_with_dogs = 0;
    r = pw_match(&a, &p, PW_MATCH_ADOPTER_TO_PET, NULL);
    assert(!r.eligible && strstr(r.rejection_reason, "합사"));

    a.has_other_pets = 0; a.daily_absence_hours = 4; p.compatible_with_dogs = 1;
    p.monthly_cost = 500000;
    r = pw_match(&a, &p, PW_MATCH_PET_TO_ADOPTER, NULL);
    assert(r.eligible && r.match_percent < 100);
    assert(strstr(r.adopter_report, "새 가정 후보"));
    puts("matcher cases passed");
    return 0;
}
