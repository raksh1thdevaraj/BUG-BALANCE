package com.triage.ingestion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GitHubUrlParserTest {

    private GitHubUrlParser parser;

    @BeforeEach
    void setUp() {
        parser = new GitHubUrlParser();
    }

    @Test
    void testParseOwnerAndRepo_FullUrl() {
        String[] result = parser.parseOwnerAndRepo("https://github.com/facebook/react");
        assertEquals("facebook", result[0]);
        assertEquals("react", result[1]);
    }

    @Test
    void testParseOwnerAndRepo_FullUrlWithGitSuffix() {
        String[] result = parser.parseOwnerAndRepo("https://github.com/spring-projects/spring-boot.git");
        assertEquals("spring-projects", result[0]);
        assertEquals("spring-boot", result[1]);
    }

    @Test
    void testParseOwnerAndRepo_RawOwnerRepo() {
        String[] result = parser.parseOwnerAndRepo("apache/commons-lang");
        assertEquals("apache", result[0]);
        assertEquals("commons-lang", result[1]);
    }

    @Test
    void testParseOwnerAndRepo_InvalidFormatThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> parser.parseOwnerAndRepo("invalid-repo-name-without-slash"));
    }
}
