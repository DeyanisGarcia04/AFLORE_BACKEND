package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StudentAllDataDto {
    private PersonalData personalData;
    private DocentData docentData;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PersonalData {
        private String identification;
        private String name;
        private String middleName;
        private String lastName;
        private String sex;
        private String skinColor;
        private String address;
        private String email;
        private String nativeOf;
        private String country;
        private String town;
        private String province;
        private String politicOrganization;
        private String birthDate;
        private String phone;
        private Integer sonCount;
        private String orphanKind;
        private String maritalStatus;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DocentData {
        private String studentStatus;
        private String faculty;
        private String courseType;
        private String career;
        private String year;
        private String group;
        private String schoolasticOrigin;
        private String studentType;
        private String academicSituation;
        private String higherEducationInDate;
        private String universityInDate;
        private String registerDate;
        private Double academicIndex;
        private Double scale;
        private String entrySource;
        private Integer optionCareer;
        private Boolean reoffer;
        private Integer consecutive;
        private String studyRegimen;
    }
}