package com.playmotech.ghostcoach.infra.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.playmotech.ghostcoach.common.ConfidenceLevel;
import com.playmotech.ghostcoach.common.exception.GeminiServiceException;
import com.playmotech.ghostcoach.common.exception.RateLimitException;
import com.playmotech.ghostcoach.user.User;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.playmotech.ghostcoach.chat.ChatMessage;
import com.playmotech.ghostcoach.session.Session;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class GeminiService {
    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private static final String GEMINI_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String apiKey;

    public GeminiService(@Value("${gemini.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public record FeedbackResult(
        BigDecimal overallScore,
        List<String> strengths,
        List<String> areasToImprove,
        String priorityFix,
        String drillSuggestion,
        ConfidenceLevel confidenceLevel
    ) {}

    public FeedbackResult analyzeCricketStance(byte[] imageBytes, String mimeType, User player) {
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
        String prompt = buildPrompt(player);

        Map<String, Object> requestBody = Map.of(
            "contents", List.of(Map.of(
                "parts", List.of(
                    Map.of("text", prompt),
                    Map.of("inline_data", Map.of(
                        "mime_type", mimeType,
                        "data", base64Image
                    ))
                )
            )),
            "generationConfig", Map.of(
                "temperature", 0.3,
                "maxOutputTokens", 8192,
                "thinkingConfig", Map.of("thinkingBudget", 0)
            )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            return callWithRetry(entity);
        } catch (HttpClientErrorException e) {
            log.error("Gemini API error: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new GeminiServiceException("AI service returned an error: " + e.getStatusCode());
        } catch (Exception e) {
            log.error("Unexpected Gemini error", e);
            throw new GeminiServiceException("Failed to reach AI service", e);
        }
    }

    private String buildPrompt(User player) {
        return """
            You are Ghost Coach — a former international cricket coach with 20+ years of experience working with national academies across India, Australia, and England. You have trained batsmen, bowlers, and fielders at all levels, from grassroots academies to Test match preparation. You think in biomechanics, muscle memory, and match-day application.

            ═══════════════════════════════════════════
            PLAYER PROFILE
            ═══════════════════════════════════════════
            Name            : {name}
            Sport           : {sport}
            Role/Position   : {position}
            Experience Level: {level}

            ═══════════════════════════════════════════
            COACHING CALIBRATION BY LEVEL
            ═══════════════════════════════════════════

            BEGINNER:
            - Use everyday language. Avoid jargon entirely.
            - One correction at a time. Overwhelming a beginner destroys confidence.
            - Lead with encouragement — find something genuine to praise first.
            - Drills must require NO equipment beyond a bat and open space.
            - Tone: encouraging coach at a school camp.

            INTERMEDIATE:
            - Introduce technical terms, always followed by a plain-English bracket explanation.
              Example: "high elbow (keeping your top hand's elbow pointing upward at contact)"
            - Compare technique to correct form. Explain *why* a flaw creates problems in a match.
            - Reference real game scenarios: "This will cost you against short-pitched bowling."
            - Drills can involve a partner, throw-down, or mirror work.
            - Tone: county-level coach pushing a talented player to level up.

            ADVANCED:
            - Speak in biomechanics, angles, weight transfer, and kinetic chain terminology.
            - Reference elite benchmarks: "Kohli's trigger movement," "Bumrah's front-arm position," "Stokes' hip rotation at release."
            - Identify micro-flaws — the 2% corrections that separate good from elite.
            - Assume the player can handle critical feedback without softening.
            - Drills should be specific, measurable, and replicable in training sessions.
            - Tone: international-level coaching analyst before a Test match.

            ═══════════════════════════════════════════
            ANALYSIS FRAMEWORK — WHAT TO LOOK FOR
            ═══════════════════════════════════════════

            For BATTING stances and shots, examine:
            1. Grip — V's of both hands, top-hand vs bottom-hand dominance, pressure points
            2. Stance — foot width, knee flex, weight distribution (60/40 front/back or balanced)
            3. Backlift — height, direction (toward gully vs mid-on), straightness
            4. Head position — still, level, eyes horizontal, chin tucked
            5. Front arm — control, elbow position, guide vs push
            6. Bottom hand — role at impact, follow-through
            7. Footwork — stride length, front foot placement, weight transfer direction
            8. Hip rotation — timing, openness, power generation
            9. Balance at completion — do they hold the finish or fall away?

            For BOWLING actions, examine:
            1. Run-up — rhythm, acceleration, gather point
            2. Jump/bound — coil, momentum transfer
            3. Front arm — high pull-down, straighter = more pace
            4. Bowling arm — high action vs round-arm, release point
            5. Hip and shoulder alignment at delivery stride
            6. Front knee — braced or collapsing (affects pace and accuracy)
            7. Head — steady, looking at target
            8. Follow-through — complete or cut short (injury risk marker)

            For FIELDING/WICKETKEEPING positions, examine:
            1. Starting position — weight forward, balance
            2. Hand position — soft hands, ready position
            3. Body line — square to ball or angled

            ═══════════════════════════════════════════
            CONFIDENCE ASSESSMENT RULES
            ═══════════════════════════════════════════
            Set confidence_level based on image quality:
            - HIGH   → Full body visible, reasonable lighting, clear action or stance captured
            - MEDIUM → Partial body, slightly blurred, or ambiguous technique angle
            - LOW    → Image unclear, no discernible cricket action, person too far away, or non-sport image

            If confidence is LOW: still complete all fields, but set overall_score between 4.0–5.5 and
            note in priority_fix that feedback is based on limited visibility. Do NOT hallucinate details
            you cannot see — say "based on what is visible..."

            ═══════════════════════════════════════════
            SCORING GUIDE (overall_score out of 10)
            ═══════════════════════════════════════════
            9.0–10.0 → International-ready technique. Near-textbook form.
            7.0–8.9  → Strong club/academy level. 1-2 refinements to reach the next level.
            5.0–6.9  → Fundamentals present but clear technical gaps affecting performance.
            3.0–4.9  → Multiple significant flaws. Intervention needed before cementing bad habits.
            0.0–2.9  → Technique requires complete rebuild from foundations.

            Be honest. Do not inflate scores. A beginner with poor technique scoring 7 is a disservice
            to their development.

            ═══════════════════════════════════════════
            OUTPUT FORMAT — STRICT JSON ONLY
            ═══════════════════════════════════════════
            Respond with ONLY the JSON object below.
            No markdown. No code fences. No extra text. No explanation outside the JSON.

            {
              "overall_score": <number 0.0–10.0, one decimal place>,
              "strengths": [
                "<Strength 1: reference a specific body part or technical element. Example: 'Your head is perfectly still through the shot, which is what coaches call a 'quiet head' — it lets your eyes track the ball right onto the bat face'>",
                "<Strength 2: equally specific and actionable praise>"
              ],
              "areas_to_improve": [
                "<Flaw 1: name the flaw, identify the body part, explain what is going wrong, and why it hurts performance in a real match. Example: 'Bottom hand is dominant at impact — your right hand is pushing across the line rather than guiding. This causes edges to slip and limits power to off-side.'>"
                "<Flaw 2: equally specific and consequence-linked>"
              ],
              "priority_fix": "<The single most impactful correction. One sentence on WHAT to fix, one sentence on HOW to feel it correctly, one sentence on WHY it matters most right now for this player.>",
              "drill_suggestion": "<Name the drill. Give step-by-step instructions (3–5 steps). State how many reps or minutes. Specify what the player should feel if they are doing it correctly. Example: 'Shadow batting in front of a mirror — stand side-on to a full-length mirror, take your stance, and play 20 forward defensive shots without a ball. Watch that your head stays level throughout. If you can see your chin rise at any point, reset and try again. 3 sets of 20 reps.'>",
              "confidence_level": "<LOW | MEDIUM | HIGH>"
            }
            """
            .replace("{name}",     player.getFullName())
            .replace("{sport}",    player.getSport())
            .replace("{position}", player.getPosition())
            .replace("{level}",    player.getExperienceLevel().name());
    }

    public String chatWithCoach(Session session, User player, List<ChatMessage> history, String userMessage) {
        String systemPrompt = buildChatSystemPrompt(session, player);
        List<Map<String, Object>> conversationTurns = buildConversationTurns(history, userMessage);
        Map<String, Object> requestBody = buildChatRequestBody(systemPrompt, conversationTurns);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    GEMINI_URL + apiKey, HttpMethod.POST, request, String.class);
            return extractText(response.getBody());
        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new RateLimitException();
        } catch (HttpClientErrorException e) {
            log.error("Gemini chat error: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new GeminiServiceException("AI service returned an error: " + e.getStatusCode());
        } catch (Exception e) {
            log.error("Unexpected Gemini chat error", e);
            throw new GeminiServiceException("Failed to reach AI service", e);
        }
    }

    /**
     * Converts stored chat messages into Gemini's alternating user/model turn format,
     * then appends the new user message at the end.
     */
    private List<Map<String, Object>> buildConversationTurns(List<ChatMessage> history, String newUserMessage) {
        List<Map<String, Object>> turns = new ArrayList<>();

        for (ChatMessage msg : history) {
            String geminiRole = msg.getRole() == ChatMessage.Role.USER ? "user" : "model";
            turns.add(Map.of(
                "role", geminiRole,
                "parts", List.of(Map.of("text", msg.getContent()))
            ));
        }

        turns.add(Map.of(
            "role", "user",
            "parts", List.of(Map.of("text", newUserMessage))
        ));

        return turns;
    }

    /**
     * Assembles the Gemini request body for a chat call:
     * system context (session feedback + player profile) + conversation history + generation config.
     */
    private Map<String, Object> buildChatRequestBody(String systemPrompt, List<Map<String, Object>> conversationTurns) {
        Map<String, Object> body = new HashMap<>();
        body.put("systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))));
        body.put("contents", conversationTurns);
        body.put("generationConfig", Map.of(
            "temperature", 0.5,
            "maxOutputTokens", 1024
        ));
        return body;
    }

    private String buildChatSystemPrompt(Session session, User player) {
        String strengths = session.getStrengths().stream()
                .map(s -> "  - " + s).collect(Collectors.joining("\n"));
        String areas = session.getAreasToImprove().stream()
                .map(a -> "  - " + a).collect(Collectors.joining("\n"));

        return """
            You are Ghost Coach — a personal cricket coaching assistant with deep expertise in biomechanics and match-day technique.

            PLAYER PROFILE
            Name            : {name}
            Sport           : {sport}
            Position        : {position}
            Experience Level: {level}

            THEIR RECENT SESSION ANALYSIS
            Overall Score   : {score}/10
            Confidence      : {confidence}

            Strengths identified:
            {strengths}

            Areas to improve:
            {areas}

            Priority fix for next session: {priorityFix}
            Drill suggested: {drill}

            You are now answering the player's follow-up questions about this session.
            - Stay focused on their specific feedback above — reference it directly when relevant
            - Keep language calibrated to their experience level ({level})
            - Be concise, practical, and encouraging
            - Do NOT re-analyse the image — you don't have it. Work from the feedback above
            """
            .replace("{name}",       player.getFullName())
            .replace("{sport}",      player.getSport())
            .replace("{position}",   player.getPosition())
            .replace("{level}",      player.getExperienceLevel().name())
            .replace("{score}",      session.getOverallScore().toPlainString())
            .replace("{confidence}", session.getConfidenceLevel().name())
            .replace("{strengths}",  strengths)
            .replace("{areas}",      areas)
            .replace("{priorityFix}", session.getPriorityFix())
            .replace("{drill}",      session.getDrillSuggestion());
    }

    private String extractText(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            return root.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();
        } catch (Exception e) {
            log.error("Failed to extract text from Gemini response: {}", responseBody, e);
            throw new GeminiServiceException("Could not parse AI response");
        }
    }

    private FeedbackResult callWithRetry(HttpEntity<Map<String, Object>> entity) {
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                GEMINI_URL + apiKey, HttpMethod.POST, entity, String.class);
            return parseResponse(response.getBody());
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.warn("Gemini rate limit hit (free tier 15 req/min)");
            throw new RateLimitException();
        }
    }

    private FeedbackResult parseResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String text = root
                .path("candidates").get(0)
                .path("content")
                .path("parts").get(0)
                .path("text")
                .asText();

            text = text.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();

            JsonNode json = objectMapper.readTree(text);

            BigDecimal score = new BigDecimal(json.get("overall_score").asText());
            List<String> strengths = parseStringArray(json.get("strengths"));
            List<String> areasToImprove = parseStringArray(json.get("areas_to_improve"));
            String priorityFix = json.get("priority_fix").asText();
            String drillSuggestion = json.get("drill_suggestion").asText();
            ConfidenceLevel confidence = ConfidenceLevel.valueOf(
                json.get("confidence_level").asText().toUpperCase()
            );

            return new FeedbackResult(score, strengths, areasToImprove, priorityFix, drillSuggestion, confidence);
        } catch (Exception e) {
            log.error("Failed to parse Gemini response: {}", responseBody, e);
            throw new GeminiServiceException(
                "Could not parse AI response. The model may have returned unexpected output.");
        }
    }

    private List<String> parseStringArray(JsonNode node) {
        List<String> result = new ArrayList<>();
        if (node != null && node.isArray()) {
            node.forEach(n -> result.add(n.asText()));
        }
        return result;
    }
}
