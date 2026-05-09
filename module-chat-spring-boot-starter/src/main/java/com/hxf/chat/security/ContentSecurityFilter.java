package com.hxf.chat.security;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 内容安全过滤器。
 */
public class ContentSecurityFilter {

    private static final Logger log = LoggerFactory.getLogger(ContentSecurityFilter.class);

    private static final List<Pattern> INJECTION_PATTERNS = List.of(
            Pattern.compile("(?i)ignore\\s+previous\\s+instructions"),
            Pattern.compile("(?i)disregard\\s+your\\s+instructions"),
            Pattern.compile("(?i)forget\\s+all\\s+rules"),
            Pattern.compile("(?i)you\\s+are\\s+now\\s+"),
            Pattern.compile("(?i)pretend\\s+you\\s+are"),
            Pattern.compile("(?i)system\\s*[:=]"),
            Pattern.compile("(?i)##\\s*instructions"),
            Pattern.compile("(?i)'\\s*(OR|AND)\\s+'"),
            Pattern.compile("(?i);\\s*(DROP|DELETE|TRUNCATE|ALTER)"),
            Pattern.compile("<script[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE));

    private final List<String> sensitiveWords = new ArrayList<>(List.of("敏感词示例1", "敏感词示例2"));

    public SecurityCheckResult check(String content) {
        if (content == null || content.isEmpty()) {
            return SecurityCheckResult.pass();
        }
        for (String word : sensitiveWords) {
            if (content.contains(word)) {
                return SecurityCheckResult.block("包含敏感词: " + maskWord(word));
            }
        }
        for (Pattern pattern : INJECTION_PATTERNS) {
            if (pattern.matcher(content).find()) {
                log.warn("Potential injection pattern detected: {}", pattern.pattern());
                return SecurityCheckResult.block("检测到潜在恶意内容");
            }
        }
        return SecurityCheckResult.pass();
    }

    public boolean hasWarning(String content) {
        if (content == null || content.isEmpty()) {
            return false;
        }
        for (Pattern pattern : INJECTION_PATTERNS) {
            if (pattern.matcher(content).find()) {
                return true;
            }
        }
        return false;
    }

    public void setSensitiveWords(List<String> words) {
        sensitiveWords.clear();
        if (words != null) {
            sensitiveWords.addAll(words.stream().filter(word -> word != null && !word.isBlank()).toList());
        }
    }

    public void addSensitiveWord(String word) {
        if (word != null && !word.isBlank() && !sensitiveWords.contains(word)) {
            sensitiveWords.add(word);
        }
    }

    public void removeSensitiveWord(String word) {
        if (word != null) {
            sensitiveWords.remove(word);
        }
    }

    private String maskWord(String word) {
        if (word == null || word.length() <= 2) {
            return "***";
        }
        return word.charAt(0) + "***" + word.charAt(word.length() - 1);
    }

    public record SecurityCheckResult(boolean passed, String reason) {
        public static SecurityCheckResult pass() {
            return new SecurityCheckResult(true, null);
        }

        public static SecurityCheckResult block(String reason) {
            return new SecurityCheckResult(false, reason);
        }
    }
}
