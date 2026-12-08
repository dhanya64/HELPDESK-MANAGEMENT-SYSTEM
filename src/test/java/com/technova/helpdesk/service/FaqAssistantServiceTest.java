package com.technova.helpdesk.service;

import com.technova.helpdesk.model.FAQ;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FaqAssistantServiceTest {

    @Test
    void answersTicketCreationQuestionFromEnglishFaq() {
        FAQService faqService = mock(FAQService.class);
        FAQ ticketCreationFaq = new FAQ(
                "How do I submit a new support ticket?",
                "Open Create Ticket and submit the issue details.",
                "Support",
                "en");
        when(faqService.getFAQsByLanguage("en")).thenReturn(List.of(ticketCreationFaq));

        String answer = new FaqAssistantService(faqService).getAnswer("How do I create a ticket?");

        assertEquals("Open Create Ticket and submit the issue details.", answer);
        org.mockito.Mockito.verify(faqService).getFAQsByLanguage("en");
    }

    @Test
    void suggestedQuestionsReceiveHelpfulAnswersWithoutFaqEntries() {
        FAQService faqService = mock(FAQService.class);
        when(faqService.getFAQsByLanguage("en")).thenReturn(List.of());
        FaqAssistantService assistant = new FaqAssistantService(faqService);

        assertEquals(5, assistant.getSuggestedQuestions().size());
        List<String> answers = assistant.getSuggestedQuestions().stream()
                .map(assistant::getAnswer)
                .toList();
        assertEquals(5, answers.stream().filter(answer -> answer != null && !answer.isBlank()).count());
        assertEquals(
                "How do I create a ticket?",
                assistant.getSuggestedQuestions().get(0));
        org.junit.jupiter.api.Assertions.assertTrue(answers.get(0).contains("Create Ticket"));
        org.junit.jupiter.api.Assertions.assertTrue(answers.get(1).contains("IN_PROGRESS"));
        org.junit.jupiter.api.Assertions.assertTrue(answers.get(2).contains("Critical incidents"));
        org.junit.jupiter.api.Assertions.assertTrue(answers.get(3).contains("assigned support engineer"));
        org.junit.jupiter.api.Assertions.assertTrue(answers.get(4).contains("does not currently offer"));
    }

    @Test
    void answersTicketStatusQuestionFromEnglishFaq() {
        FAQService faqService = mock(FAQService.class);
        FAQ ticketStatusFaq = new FAQ(
                "How can I track the progress of my ticket?",
                "Review the latest ticket status in My Tickets.",
                "Tickets",
                "en");
        when(faqService.getFAQsByLanguage("en")).thenReturn(List.of(ticketStatusFaq));

        String answer = new FaqAssistantService(faqService).getAnswer("How can I check my ticket status?");

        assertEquals("Review the latest ticket status in My Tickets.", answer);
    }

    @Test
    void rejectsBlankAndOverlongQuestions() {
        FaqAssistantService assistant = new FaqAssistantService(mock(FAQService.class));

        assertThrows(IllegalArgumentException.class, () -> assistant.getAnswer("  "));
        assertThrows(IllegalArgumentException.class, () -> assistant.getAnswer("q".repeat(501)));
    }

    @Test
    void answersTamilQuestionsFromTamilFaqEntries() {
        FAQService faqService = mock(FAQService.class);
        FAQ tamilFaq = new FAQ(
                "எனது டிக்கெட் நிலையை எவ்வாறு பார்ப்பது?",
                "எனது டிக்கெட்டுகள் பக்கத்தில் சமீபத்திய நிலையைப் பார்க்கலாம்.",
                "ஆதரவு",
                "ta");
        when(faqService.getFAQsByLanguage("ta")).thenReturn(List.of(tamilFaq));

        String answer = new FaqAssistantService(faqService)
                .getAnswer("டிக்கெட் நிலையை எவ்வாறு பார்ப்பது?", "ta");

        assertEquals("எனது டிக்கெட்டுகள் பக்கத்தில் சமீபத்திய நிலையைப் பார்க்கலாம்.", answer);
    }

    @Test
    void tamilSuggestedQuestionsAndFallbackAnswersAreLocalized() {
        FAQService faqService = mock(FAQService.class);
        when(faqService.getFAQsByLanguage("ta")).thenReturn(List.of());
        FaqAssistantService assistant = new FaqAssistantService(faqService);

        assertEquals("புதிய டிக்கெட்டை எவ்வாறு உருவாக்குவது?", assistant.getSuggestedQuestions("ta").get(0));
        assertEquals(
                "ஊழியர் முகப்புப் பலகையில் டிக்கெட்டை உருவாக்கு என்பதைத் தேர்ந்தெடுத்து, வகை மற்றும் முன்னுரிமையைத் தெரிவுசெய்து, சிக்கலை விவரித்து சமர்ப்பிக்கவும்.",
                assistant.getAnswer("டிக்கெட்டை உருவாக்கு", "ta"));
    }
}
