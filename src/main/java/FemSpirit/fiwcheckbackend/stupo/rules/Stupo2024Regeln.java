package FemSpirit.fiwcheckbackend.stupo.rules;

/**
 * Definiert die besonderen Belegungsvoraussetzungen
 * der Studien- und Prüfungsordnung 2024.
 */
public final class Stupo2024Regeln
{
  public static final int STUPO_JAHR = 2024;

  public static final int FACHPRAKTIKUM_MIN_ECTS = 60;
  public static final int BACHELORARBEIT_MIN_ECTS = 151;
  public static final int BACHELORSEMINAR_MIN_ECTS = 177;

  public static final int BACHELORARBEIT_VON_SEMESTER = 1;
  public static final int BACHELORARBEIT_BIS_SEMESTER = 3;

  public static final String FACHPRAKTIKUM_MODULNUMMER = "B43";
  public static final String BACHELORARBEIT_MODULNUMMER = "B66";
  public static final String BACHELORSEMINAR_MODULNUMMER = "B65";

  private Stupo2024Regeln()
  {
  }
}
