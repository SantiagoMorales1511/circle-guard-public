package com.circleguard.form.service;

import com.circleguard.form.model.HealthSurvey;
import com.circleguard.form.model.Question;
import com.circleguard.form.model.QuestionType;
import com.circleguard.form.model.Questionnaire;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SymptomMapperUnitTest {

    private final SymptomMapper symptomMapper = new SymptomMapper();

    @Test
    @Tag("unit")
    void hasSymptoms_ShouldReturnTrueForYesNoFeverQuestion() {
        UUID questionId = UUID.randomUUID();
        Question feverQuestion = Question.builder()
                .id(questionId)
                .text("Do you have fever today?")
                .type(QuestionType.YES_NO)
                .orderIndex(1)
                .build();
        Questionnaire questionnaire = Questionnaire.builder()
                .questions(List.of(feverQuestion))
                .build();
        HealthSurvey survey = HealthSurvey.builder()
                .responses(Map.of(questionId.toString(), "YES"))
                .build();

        boolean result = symptomMapper.hasSymptoms(survey, questionnaire);

        assertTrue(result);
    }

    @Test
    @Tag("unit")
    void hasSymptoms_ShouldReturnFalseWhenNoSymptomQuestionIsPositive() {
        UUID questionId = UUID.randomUUID();
        Question question = Question.builder()
                .id(questionId)
                .text("Do you agree with policy updates?")
                .type(QuestionType.YES_NO)
                .orderIndex(1)
                .build();
        Questionnaire questionnaire = Questionnaire.builder()
                .questions(List.of(question))
                .build();
        HealthSurvey survey = HealthSurvey.builder()
                .responses(Map.of(questionId.toString(), "YES"))
                .build();

        boolean result = symptomMapper.hasSymptoms(survey, questionnaire);

        assertFalse(result);
    }
}
