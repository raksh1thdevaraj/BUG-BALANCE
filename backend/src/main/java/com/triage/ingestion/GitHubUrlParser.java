package com.triage.ingestion;

import org.springframework.stereotype.Component;

@Component
public class GitHubUrlParser {

    /**
     * Parses and normalizes any valid GitHub repository URL or owner/repo string.
     * Supported formats:
     * - https://github.com/owner/repo.git
     * - https://github.com/owner/repo
     * - http://github.com/owner/repo/
     * - www.github.com/owner/repo
     * - github.com/owner/repo
     * - owner/repo
     * - owner/repo.git
     *
     * Returns a 2-element String array: [owner, repo]
     */
    public String[] parseOwnerAndRepo(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Repository input string cannot be empty.");
        }

        String cleaned = input.trim();

        // 1. Remove scheme protocol
        if (cleaned.toLowerCase().startsWith("https://")) {
            cleaned = cleaned.substring(8);
        } else if (cleaned.toLowerCase().startsWith("http://")) {
            cleaned = cleaned.substring(7);
        }

        // 2. Remove www. prefix
        if (cleaned.toLowerCase().startsWith("www.")) {
            cleaned = cleaned.substring(4);
        }

        // 3. Remove github.com/ domain prefix
        if (cleaned.toLowerCase().startsWith("github.com/")) {
            cleaned = cleaned.substring(11);
        }

        // 4. Remove query parameters or URL anchors
        int queryIdx = cleaned.indexOf('?');
        if (queryIdx != -1) cleaned = cleaned.substring(0, queryIdx);
        int hashIdx = cleaned.indexOf('#');
        if (hashIdx != -1) cleaned = cleaned.substring(0, hashIdx);

        // 5. Trim trailing slashes
        while (cleaned.endsWith("/")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1);
        }

        // 6. Strip trailing .git extension
        if (cleaned.toLowerCase().endsWith(".git")) {
            cleaned = cleaned.substring(0, cleaned.length() - 4);
        }

        // 7. Trim trailing slashes again after .git removal
        while (cleaned.endsWith("/")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1);
        }

        // 8. Split into owner and repository name
        String[] parts = cleaned.split("/");
        if (parts.length < 2 || parts[0].isBlank() || parts[1].isBlank()) {
            throw new IllegalArgumentException(String.format(
                    "Invalid GitHub repository URL or path: '%s'. Expected format: 'owner/repository' (e.g. 'raksh1thdevaraj/fraud-analysis' or 'https://github.com/owner/repo').", input
            ));
        }

        String owner = parts[0].trim();
        String repo = parts[1].trim();

        return new String[]{owner, repo};
    }

    public String formatNormalizedUrl(String input) {
        String[] ownerRepo = parseOwnerAndRepo(input);
        return "https://github.com/" + ownerRepo[0] + "/" + ownerRepo[1];
    }
}
