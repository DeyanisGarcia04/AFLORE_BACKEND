package com.Egresados.backend_p.e.Utils.Encuestas.Model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "egresados_survey",
        uniqueConstraints = @UniqueConstraint(columnNames = {"surveyId", "responseId"}))
public class EgresadosSurvey {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String responseData;

    private LocalDateTime importDate;
    private String surveyId;
    private String responseId;

    // Constructores
    public EgresadosSurvey() {}

    public EgresadosSurvey(String responseData, String surveyId, String responseId) {
        this.responseData = responseData;
        this.surveyId = surveyId;
        this.responseId = responseId;
        this.importDate = LocalDateTime.now();
    }
}
