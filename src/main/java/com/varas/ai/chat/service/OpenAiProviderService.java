package com.varas.ai.chat.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import com.varas.ai.auth.dto.DocumentSearchResult;
import com.varas.ai.chat.Provider;
import com.varas.ai.chat.Role;
import com.varas.ai.chat.dto.ChatMessageDto;
import com.varas.ai.chat.dto.ChatResponse;

@Service
public class OpenAiProviderService implements AiProviderService {
	
	private static final Logger log = LoggerFactory.getLogger(OpenAiProviderService.class);

	private final ChatClient chatClient;

	public OpenAiProviderService(ChatClient.Builder chatClientBuilder) {
		super();
		this.chatClient = chatClientBuilder.build();
	}

	@Override
	public Provider getProvider() {
		return Provider.OPENAI;
	}

	@Override
	public ChatResponse chat(String question, List<ChatMessageDto> conversationHistory,
			List<DocumentSearchResult> searchResult, String model) {

		String historyText = buildHistory(conversationHistory);
		String contextText = buildContext(searchResult);

		String systemPrompt = """
				You are a helpful AI assistant.

				Use the provided conversation history and document
				context to answer the user's question.

				Rules:
				- Use the document context as the primary source.
				- Use conversation history to understand the conversation.
				- Do not invent information.
				- If the answer is not available in the document context,
				  clearly state that you do not have enough information.
				""";

		String userPrompt = """
				Conversation History:
				%s

				Document Context:
				%s

				Current Question:
				%s
				""".formatted(historyText, contextText, question);
		
		log.info("User Prompt: " + userPrompt);

		OpenAiChatOptions chatOptions = new OpenAiChatOptions();
		chatOptions.setModel(model);
		chatOptions.setTemperature(1.0);

		Prompt prompt = new Prompt(List.of(new SystemMessage(systemPrompt), new UserMessage(userPrompt)), chatOptions);

		String response = chatClient.prompt(prompt).call().chatResponse().getResult().getOutput().getText();
		log.info("OpenAI response: " + response);
		ChatResponse chatResponse = new ChatResponse();
		chatResponse.setContent(response);
		chatResponse.setRole(Role.ASSISTANT);
		chatResponse.setModel(model);
		chatResponse.setProvider(Provider.OPENAI);
		return chatResponse;
	}

	private String buildHistory(List<ChatMessageDto> history) {
		return history.stream().map(message -> message.getRole() + ": " + message.getContent())
				.collect(Collectors.joining("\n"));
	}

	private String buildContext(List<DocumentSearchResult> searchResults) {

		return searchResults.stream().map(result -> """
				Document: %s
				Page: %d
				Content:
				%s
				""".formatted(result.fileName(), result.pageNumber(), result.content()))
				.collect(Collectors.joining("\n\n"));
	}

	@Override
	public String rewrite(List<ChatMessageDto> history, String question) {

		String historyText = history.stream().map(message -> message.getRole() + ": " + message.getContent())
				.collect(Collectors.joining("\n"));

		String context = """
				Rewrite the user's latest question into a standalone
				search query that can be used for semantic document retrieval.

				Rules:
				- Use the conversation history to resolve references such as
				  "it", "this", "that", "they", etc.
				- Preserve the user's actual information need.
				- Do not answer the question.
				- Do not add information that is not present in the conversation.
				- Return only the standalone search query.

				Conversation history:
				%s

				Current question:
				%s
				""".formatted(historyText, question);
		
		OpenAiChatOptions chatOptions = new OpenAiChatOptions();
		chatOptions.setModel("gpt-5.6-luna");
		chatOptions.setTemperature(1.0);
		
		Prompt prompt = new Prompt(context, chatOptions);

		return chatClient.prompt(prompt).call().chatResponse().getResult().getOutput().getText();
	}

}
