package com.srm;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QuizSystem {
    // 1. UPDATE YOUR REGISTRATION NUMBER HERE
    private static final String REG_NO = "2024CS101"; 
    private static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        
        // This Set keeps track of "RoundID + Participant" to ignore duplicates
        Set<String> seenEvents = new HashSet<>();
        // This Map keeps track of the total score for each participant
        Map<String, Integer> scores = new HashMap<>();

        System.out.println("Starting Quiz Processing for: " + REG_NO);

        // 2. THE POLLING LOOP (10 times)
        for (int i = 0; i <= 9; i++) {
            System.out.println("Step " + (i + 1) + ": Fetching Poll Index " + i + "...");
            
            String url = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + i;
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String jsonResponse = response.body();

            // Simple parsing logic to find events in the JSON string
            parseEvents(jsonResponse, seenEvents, scores);

            // 3. MANDATORY 5-SECOND DELAY
            if (i < 9) {
                System.out.println("Waiting 5 seconds for next poll...");
                Thread.sleep(5000);
            }
        }

        // 4. SORT THE LEADERBOARD
        List<Map.Entry<String, Integer>> leaderboard = new ArrayList<>(scores.entrySet());
        leaderboard.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        // 5. MANUALLY BUILD THE SUBMISSION JSON
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{\"regNo\":\"").append(REG_NO).append("\",\"leaderboard\":[");
        
        for (int i = 0; i < leaderboard.size(); i++) {
            Map.Entry<String, Integer> entry = leaderboard.get(i);
            jsonBuilder.append("{\"participant\":\"").append(entry.getKey()).append("\",");
            jsonBuilder.append("\"totalScore\":").append(entry.getValue()).append("}");
            if (i < leaderboard.size() - 1) jsonBuilder.append(",");
        }
        jsonBuilder.append("]}");

        // 6. FINAL SUBMIT
        System.out.println("\nSubmitting final leaderboard...");
        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/quiz/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBuilder.toString()))
                .build();

        HttpResponse<String> postResponse = client.send(postRequest, HttpResponse.BodyHandlers.ofString());
        System.out.println("FINAL SERVER RESPONSE: " + postResponse.body());
    }

    // Helper method to parse JSON without external libraries
    private static void parseEvents(String json, Set<String> seen, Map<String, Integer> scores) {
        Pattern pattern = Pattern.compile("\\{\"roundId\":\"(.*?)\",\"participant\":\"(.*?)\",\"score\":(\\d+)\\}");
        Matcher matcher = pattern.matcher(json);

        while (matcher.find()) {
            String roundId = matcher.group(1);
            String participant = matcher.group(2);
            int score = Integer.parseInt(matcher.group(3));

            String key = roundId + "_" + participant;

            // Deduplication Logic
            if (!seen.contains(key)) {
                seen.add(key);
                scores.put(participant, scores.getOrDefault(participant, 0) + score);
                System.out.println("  Added: " + participant + " +" + score + " (New Event)");
            } else {
                System.out.println("  Skipped: " + key + " (Duplicate)");
            }
        }
    }
}