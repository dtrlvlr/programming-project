package kr.popollink.backend.matching.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import kr.popollink.backend.matching.api.MatchModels.AdopterProfile;
import kr.popollink.backend.matching.api.MatchModels.MatchResult;
import kr.popollink.backend.matching.api.MatchModels.PetProfile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

@Component
public class CMatcherClient {
    private final ObjectMapper mapper;
    private final String executable;

    public CMatcherClient(ObjectMapper mapper,
            @Value("${matcher.executable:../native/build/matcher_cli.exe}") String executable) {
        this.mapper = mapper;
        this.executable = executable;
    }

    public MatchResult match(AdopterProfile a, PetProfile p, int direction) {
        List<String> args = new ArrayList<>();
        Collections.addAll(args, executable, Integer.toString(direction), value(a.id()), value(a.name()),
            home(a.homeType()), bit(a.hasYard()), Double.toString(a.dailyAbsenceHours()),
            bit(a.hasOtherPets()), bit(a.otherPetsAreDogs()), activity(a.preferredActivity()),
            Integer.toString(a.experienceLevel()), Double.toString(a.monthlyBudget()),
            value(p.id()), value(p.name()), value(p.breed()), size(p.size()), activity(p.activity()),
            bit(p.requiresYard()), Double.toString(p.maxAloneHours()), bit(p.compatibleWithDogs()),
            bit(p.compatibleWithCats()), bit(p.beginnerFriendly()), Double.toString(p.monthlyCost()),
            value(p.temperament()), value(p.healthNotes()));
        try {
            Process process = new ProcessBuilder(args).start();
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IOException("C 매칭 엔진 응답 시간 초과");
            }
            String stdout = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            if (process.exitValue() != 0) throw new IOException("매칭 엔진 종료 코드 " + process.exitValue() + ": " + stderr);
            return mapper.readValue(stdout, MatchResult.class);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "C 매칭 엔진을 실행할 수 없습니다. matcher.executable 경로를 확인해 주세요.");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "매칭 요청이 중단되었습니다.");
        }
    }

    private static String value(String s) { return s == null ? "" : s; }
    private static String bit(boolean b) { return b ? "1" : "0"; }
    private static String bit(Boolean b) { return b == null ? "-1" : b ? "1" : "0"; }
    private static String home(String s) {
        return switch (upper(s)) { case "HOUSE" -> "1"; case "OTHER" -> "2"; default -> "0"; };
    }
    private static String activity(String s) {
        return switch (upper(s)) { case "LOW" -> "1"; case "HIGH" -> "3"; default -> "2"; };
    }
    private static String size(String s) {
        return switch (upper(s)) { case "SMALL" -> "1"; case "LARGE" -> "3"; default -> "2"; };
    }
    private static String upper(String s) { return s == null ? "" : s.toUpperCase(Locale.ROOT); }
}
