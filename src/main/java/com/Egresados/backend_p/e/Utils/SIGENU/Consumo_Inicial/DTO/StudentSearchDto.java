package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StudentSearchDto {
    private String identification;
    private String academicSituation;
    private String studentStatus;
    private String name;
    private String middleName;
    private String lastName;
    private String idCareer;
    private String idCourseType;
    private String sex;
    private String country;
}
