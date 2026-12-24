package com.projects.GithubRepositoryIntelligenceBackend.util;


import java.util.ArrayList;
import java.util.List;

public final class CodeSplitter {

    private CodeSplitter() {
    }

    public static List<ChunkData> split(
            String content,
            int chunkSize,
            int overlap
    ) {

        if (chunkSize <= 0) {
            throw new IllegalArgumentException(
                    "Chunk size must be greater than zero"
            );
        }

        if (overlap < 0 || overlap >= chunkSize) {
            throw new IllegalArgumentException(
                    "Overlap must be between 0 and chunkSize - 1"
            );
        }

        List<ChunkData> chunks = new ArrayList<>();

        if (content == null || content.isBlank()) {
            return chunks;
        }

        // Convert source code into individual lines
        List<String> lines = content.lines().toList();

        int totalLines = lines.size();

        int start = 0;

        int chunkIndex = 0;

        while (start < totalLines) {

            int end = Math.min(
                    start + chunkSize,
                    totalLines
            );

            // Extract source code for current chunk
            String chunkContent = String.join(
                    "\n",
                    lines.subList(start, end)
            );

            if (!chunkContent.isBlank()) {

                ChunkData chunk = new ChunkData(
                        chunkIndex,
                        chunkContent,
                        start + 1,
                        end
                );

                chunks.add(chunk);

                chunkIndex++;
            }

            // Stop after processing the last line
            if (end == totalLines) {
                break;
            }

            // Move forward while preserving overlap
            start = end - overlap;
        }

        return chunks;
    }

    public record ChunkData(

            int chunkIndex,

            String content,

            int startLine,

            int endLine

    ) {}
}