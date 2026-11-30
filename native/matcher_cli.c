#include "matcher.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

static void text_copy(char *dst, size_t n, const char *src) { snprintf(dst, n, "%s", src ? src : ""); }
static int number(const char *s) { return (int)strtol(s, NULL, 10); }
static double decimal(const char *s) { return strtod(s, NULL); }
static void json_string(const char *s) {
    putchar('"');
    for (const unsigned char *p = (const unsigned char *)(s ? s : ""); *p; ++p) {
        switch (*p) {
            case '"': fputs("\\\"", stdout); break;
            case '\\': fputs("\\\\", stdout); break;
            case '\n': fputs("\\n", stdout); break;
            case '\r': fputs("\\r", stdout); break;
            case '\t': fputs("\\t", stdout); break;
            default: if (*p < 0x20) printf("\\u%04x", *p); else putchar(*p);
        }
    }
    putchar('"');
}
static void usage(void) { fputs("matcher_cli expects 24 positional values; see contracts/engine-argv.md\n", stderr); }
int main(int argc, char **v) {
    if (argc != 25) { usage(); return 2; }
    PwAdopter a = {0}; PwPet p = {0};
    int direction = number(v[1]);
    if (direction != 0 && direction != 1) { fputs("invalid direction\n", stderr); return 2; }
    text_copy(a.id, sizeof(a.id), v[2]); text_copy(a.name, sizeof(a.name), v[3]);
    a.home_type = (PwHomeType)number(v[4]); a.has_yard = number(v[5]);
    a.daily_absence_hours = decimal(v[6]); a.has_other_pets = number(v[7]);
    a.other_pets_are_dogs = number(v[8]); a.preferred_activity = (PwActivity)number(v[9]);
    a.experience_level = number(v[10]); a.monthly_budget = decimal(v[11]);
    text_copy(p.id, sizeof(p.id), v[12]); text_copy(p.name, sizeof(p.name), v[13]);
    text_copy(p.breed, sizeof(p.breed), v[14]); p.size = (PwSize)number(v[15]);
    p.activity = (PwActivity)number(v[16]); p.requires_yard = number(v[17]);
    p.max_alone_hours = decimal(v[18]); p.compatible_with_dogs = number(v[19]);
    p.compatible_with_cats = number(v[20]); p.beginner_friendly = number(v[21]);
    p.monthly_cost = decimal(v[22]); text_copy(p.temperament, sizeof(p.temperament), v[23]);
    text_copy(p.health_notes, sizeof(p.health_notes), v[24]);
    PwMatchResult r = pw_match(&a, &p, (PwDirection)direction, NULL);
    fputs("{\"adopterId\":", stdout); json_string(r.adopter_id);
    fputs(",\"petId\":", stdout); json_string(r.pet_id);
    printf(",\"eligible\":%s,\"matchPercent\":%d,\"rejectionReason\":", r.eligible ? "true" : "false", r.match_percent);
    json_string(r.rejection_reason);
    fputs(",\"reasons\":[", stdout);
    for (int i = 0; i < r.reason_count; ++i) { if (i) putchar(','); json_string(r.reasons[i]); }
    fputs("],\"adopterReport\":", stdout); json_string(r.adopter_report);
    fputs(",\"shelterReport\":", stdout); json_string(r.shelter_report);
    fputs("}\n", stdout);
    return 0;
}
