#ifndef PAWPAW_MATCHER_H
#define PAWPAW_MATCHER_H

#ifdef __cplusplus
extern "C" {
#endif

#define PW_TEXT 80
#define PW_REASON 240
#define PW_MAX_REASONS 6

typedef enum { PW_MATCH_ADOPTER_TO_PET = 0, PW_MATCH_PET_TO_ADOPTER = 1 } PwDirection;
typedef enum { PW_HOME_APARTMENT = 0, PW_HOME_HOUSE = 1, PW_HOME_OTHER = 2 } PwHomeType;
typedef enum { PW_ACTIVITY_LOW = 1, PW_ACTIVITY_MEDIUM = 2, PW_ACTIVITY_HIGH = 3 } PwActivity;
typedef enum { PW_SIZE_SMALL = 1, PW_SIZE_MEDIUM = 2, PW_SIZE_LARGE = 3 } PwSize;

typedef struct {
    char id[PW_TEXT];
    char name[PW_TEXT];
    PwHomeType home_type;
    int has_yard;
    double daily_absence_hours;
    int has_other_pets;
    int other_pets_are_dogs;
    PwActivity preferred_activity;
    int experience_level; /* 0: first-time, 1: some experience, 2: experienced */
    double monthly_budget;
} PwAdopter;

typedef struct {
    char id[PW_TEXT];
    char name[PW_TEXT];
    char breed[PW_TEXT];
    PwSize size;
    PwActivity activity;
    int requires_yard;
    double max_alone_hours;
    int compatible_with_dogs; /* -1: unknown, 0: incompatible, 1: compatible */
    int compatible_with_cats; /* -1: unknown, 0: incompatible, 1: compatible */
    int beginner_friendly;
    double monthly_cost;
    char temperament[PW_TEXT];
    char health_notes[PW_TEXT];
} PwPet;

typedef struct {
    int activity_weight;       /* default 30 */
    int home_weight;           /* default 15 */
    int experience_weight;     /* default 15 */
    int budget_weight;         /* default 25 */
    int companionship_weight;  /* default 15 */
} PwWeights;

typedef struct {
    char adopter_id[PW_TEXT];
    char pet_id[PW_TEXT];
    int eligible;
    int match_percent; /* 0..100; only comparable among eligible candidates */
    char rejection_reason[PW_REASON];
    char reasons[PW_MAX_REASONS][PW_REASON];
    int reason_count;
    char adopter_report[512];
    char shelter_report[512];
} PwMatchResult;

/* `direction` describes the request source. The score is always pairwise and symmetric;
   callers sort results by eligible first, then match_percent descending. */
PwMatchResult pw_match(const PwAdopter *adopter, const PwPet *pet,
                       PwDirection direction, const PwWeights *weights);

/* Sort an array in place: eligible candidates first, then score descending, then ID. */
void pw_sort_results(PwMatchResult *results, int count);

#ifdef __cplusplus
}
#endif
#endif
