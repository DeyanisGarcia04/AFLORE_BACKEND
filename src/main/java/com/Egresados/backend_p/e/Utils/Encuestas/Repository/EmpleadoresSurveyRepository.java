package com.Egresados.backend_p.e.Utils.Encuestas.Repository;

import com.Egresados.backend_p.e.Utils.Encuestas.Model.EmpleadoresSurvey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmpleadoresSurveyRepository extends JpaRepository<EmpleadoresSurvey, Long> {
    boolean existsBySurveyIdAndResponseId(String surveyId, String responseId);
}
