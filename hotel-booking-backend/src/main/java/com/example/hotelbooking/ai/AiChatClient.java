 package com.example.hotelbooking.ai;

/**
 * AI Chat Client interface used by the system to generate responses
 * from any AI provider such as:
 *
 * - Groq
 * - Gemini
 * - OpenAI
 * - Local LLM (Ollama)
 *
 * The implementation class will call the external AI API
 * and return the generated reply.
 */
public interface AiChatClient {

    /**
     * Generates a chat reply from the AI model.
     *
     * @param userMessage The message sent by the user
     * @param context Additional context like booking details, user info, policies
     * @return AI generated reply
     * @throws AiClientException when the AI API fails or returns an error
     */
    String generateChatReply(String userMessage, AiChatContext context) throws AiClientException;
}