# 네이티브 엔진 인자 규격

Java `CMatcherClient`가 `ProcessBuilder`로 `matcher_cli`를 실행합니다. shell을 거치지 않고 아래 24개 값을 각각 한 인자로 전달합니다. 출력은 UTF-8 JSON 한 줄이며, 진단 메시지는 stderr로 보냅니다.

|순번|값|형식|
|---:|---|---|
|1|direction|0 입양추천 / 1 새가정 후보추천|
|2-3|adopter id, name|문자열|
|4|homeType|0 아파트 / 1 주택 / 2 기타|
|5|hasYard|0/1|
|6|dailyAbsenceHours|실수|
|7-8|hasOtherPets, otherPetsAreDogs|0/1|
|9|preferredActivity|1 낮음 / 2 보통 / 3 높음|
|10|experienceLevel|0 초보 / 1 경험 있음 / 2 숙련|
|11|monthlyBudget|실수|
|12-14|pet id, name, breed|문자열|
|15|size|1 소형 / 2 중형 / 3 대형|
|16|activity|1 낮음 / 2 보통 / 3 높음|
|17|requiredYard|0/1|
|18|maxAloneHours|실수, 0이면 미설정|
|19-21|compatibleWithDogs, compatibleWithCats, beginnerFriendly|0/1|
|22|monthlyCost|실수|
|23-24|temperament, healthNotes|문자열|

Windows에서 CMake로 `matcher_cli.exe`를 생성하고 Java 실행 전에 `MATCHER_EXECUTABLE` 환경 변수 또는 `--matcher.executable` 설정으로 실행 파일의 절대 경로를 지정합니다.
