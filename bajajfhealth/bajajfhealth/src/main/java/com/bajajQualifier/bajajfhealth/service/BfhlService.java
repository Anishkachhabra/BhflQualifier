package com.bajajQualifier.bajajfhealth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class BfhlService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    public Object process(Map<String, Object> body) {

        if (body == null || body.size() != 1)
            throw new IllegalArgumentException("Only one key allowed");

        String key = body.keySet().iterator().next();
        Object value = body.get(key);

        return switch (key) {

            case "fibonacci" -> fibonacci(value);

            case "prime" -> parseIntList(value)
                    .stream()
                    .filter(this::isPrime)
                    .toList();

            case "lcm" -> lcm(parseIntList(value));

            case "hcf" -> hcf(parseIntList(value));

            case "AI" -> callGemini(String.valueOf(value));

            default -> throw new IllegalArgumentException("Invalid key");
        };
    }

    // ---------- HELPERS ----------

    private List<Integer> fibonacci(Object value) {
        int n = ((Number) value).intValue();
        if (n < 0)
            throw new IllegalArgumentException("Negative input");

        List<Integer> res = new ArrayList<>();
        int a = 0, b = 1;

        for (int i = 0; i < n; i++) {
            res.add(a);
            int c = a + b;
            a = b;
            b = c;
        }
        return res;
    }

    private List<Integer> parseIntList(Object value) {
        if (!(value instanceof List<?> raw))
            throw new IllegalArgumentException("Expected array input");

        List<Integer> res = new ArrayList<>();
        for (Object o : raw) {
            res.add(((Number) o).intValue());
        }
        return res;
    }

    private boolean isPrime(int n) {
        if (n < 2)
            return false;
        for (int i = 2; i * i <= n; i++)
            if (n % i == 0)
                return false;
        return true;
    }

    private int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    private int hcf(List<Integer> arr) {
        return arr.stream().reduce(this::gcd).orElse(0);
    }

    private int lcm(List<Integer> arr) {
        return arr.stream().reduce((a, b) -> a * b / gcd(a, b)).orElse(0);
    }

    private String callGemini(String question) {

        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            throw new RuntimeException("Gemini API key missing");
        }

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "role", "user",
                                "parts", List.of(
                                        Map.of("text", "Only give one word answers to the given question below: \n" + question)))));

        Map response = restTemplate.postForObject(
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent?key="
                        + geminiApiKey,
                requestBody,
                Map.class);

        if (response == null || !response.containsKey("candidates")) {
            throw new RuntimeException("Invalid Gemini response");
        }

        System.out.println("Gemini response: " + response);

        List candidates = (List) response.get("candidates");
        Map content = (Map) ((Map) candidates.get(0)).get("content");
        List parts = (List) content.get("parts");

        Map partMap = (Map) parts.get(0);
        String text = partMap.get("text").toString();

        // single-word response as per problem statement
        return text.replaceAll("[^A-Za-z ]", "")
                .trim()
                .split(" ")[0];
    }

}
