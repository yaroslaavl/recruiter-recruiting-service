package org.yaroslaavl.recruitingservice.dto.response.list;

public record TopCompanyVacancyDto(
        VacancyShortDto vacancy,
        long applicationCount
) { }
