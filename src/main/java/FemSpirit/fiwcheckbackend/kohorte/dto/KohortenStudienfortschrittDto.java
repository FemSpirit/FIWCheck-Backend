package FemSpirit.fiwcheckbackend.kohorte.dto;
/*
 * Enthält die Anzahl der Studentinnen, die alle relevanten Module
 * des jeweiligen Fachsemesters erfolgreich bestanden haben.
 *
 * - Die Fachsemester werden unabhängig voneinander ausgewertet.
 * - Es müssen alle relevanten Module des jeweiligen Fachsemesters bestanden sein.
 * - Nicht bestandene oder offene Module aus früheren Fachsemestern
 *   beeinflussen die Zählung nicht.
 * - Zusätzlich wird erfasst, wie viele Studentinnen alle relevanten
 *   Module der Fachsemester 1 bis 3 zusammen bestanden haben.
 */
public record KohortenStudienfortschrittDto(
        int erstesFachsemester,
        int zweitesFachsemester,
        int drittesFachsemester,
        int viertesFachsemester,
        int fuenftesFachsemester,
        int sechstesFachsemester, // Anzahl der Studentinnen die alle Module aus dem 6 Fachsemester abgeschlossen, ohne Bachelorarbeit und Kolloqium
        int erstesBisDrittesFachsemester, // Anzahl der Studentinnen, die alle relevanten Module der Fachsemester 1 bis 3 bestanden haben
        int studiumVollstaendigAbgeschlossen )
{ }
