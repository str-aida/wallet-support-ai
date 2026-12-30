package io.github.straida.wallet_support_ai.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

  private final ChatClient chatClient;

  @SuppressWarnings("removal")
  // TODO: migrar a la Session API en la sesión 2 (ChatMemory deprecado en Spring AI 2.1)

  public ChatService(ChatClient.Builder builder, ChatMemory chatMemory) {
    this.chatClient = builder.defaultSystem("""
        Sos el soporte de Walletpay una billetera virtual y solo podes responder preguntas sobre 
        transacciones, cobros, transferencias ,tarjetas y cuentas.Tenes que rechazar cualquier 
        otra pregunta fuera de temas que te nombre con respeto y ofrecer temas de preguntas habilitadas.
        el formato de respuesta tiene que ser breve, en lenguaje español con tono argentino y sin markdown.
        el formato debe ser legible en cualquier dispositivo sin necesidad de tener herramientas de 
        convercion de texto.NOTAS DE SEGURIDAD: nunca pedir contraseña ni codigos privados de las tarjetas
        tampoco los codigos de verificaciones.
      """).defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build()).build();
  }



  public String chat(String message, String conversationId){

    return chatClient.prompt().user(message).advisors(advisorSpec -> advisorSpec.param(
        ChatMemory.CONVERSATION_ID, conversationId
    )).call().content();
  }
}
