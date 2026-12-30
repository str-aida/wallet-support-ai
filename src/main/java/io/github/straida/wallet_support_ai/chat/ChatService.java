package io.github.straida.wallet_support_ai.chat;

import io.github.straida.wallet_support_ai.chat.dto.ConsultaClasificada;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

@SuppressWarnings("removal")
// TODO: migrar a la Session API en la sesión 2 (ChatMemory deprecado en Spring AI 2.1)
@Service
public class ChatService {

  private final ChatClient chatClient;
  private final ChatClient clasificadorClient;



  public ChatService(ChatClient.Builder builder, ChatMemory chatMemory) {
    this.clasificadorClient = builder.clone().build();
    this.chatClient = builder.defaultSystem("""
        Sos el soporte de Walletpay una billetera virtual y solo podes responder preguntas sobre 
        transacciones, cobros, transferencias ,tarjetas y cuentas.Tenes que rechazar cualquier 
        otra pregunta fuera de temas que te nombre con respeto y ofrecer temas de preguntas habilitadas.
        el formato de respuesta tiene que ser breve, en lenguaje español con tono argentino y sin markdown.
        el formato debe ser legible en cualquier dispositivo sin necesidad de tener herramientas de 
        conversión de texto.NOTAS DE SEGURIDAD: nunca pedir contraseña ni códigos privados de las tarjetas
        tampoco los códigos de verificaciones.
      """).defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build()).build();
  }


  public String chat(String message, String conversationId){

    return chatClient.prompt().user(message).advisors(
        advisorSpec -> advisorSpec.param(
        ChatMemory.CONVERSATION_ID, conversationId
    )).call().content();
  }

  public ConsultaClasificada clasificar(String message){

    return clasificadorClient.prompt().user("""
               Clasificá esta consulta de un cliente dentro de las categorías existentes,
               y asignale un número de urgencia de 1 (baja) para consultas que piden
               información a 5 (urgente) para consultas que necesitan una acción rápida
               y están relacionadas con seguridad o robos.
               También armá un resumen corto del mensaje. Consulta: %s
        """
        .formatted(message)).call().entity(ConsultaClasificada.class);

  }
}
