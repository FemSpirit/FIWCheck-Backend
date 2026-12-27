-- Migration #462: Belegungsstatus vereinheitlichen
-- Einmalige Migration für die gemeinsame FIWCheck-Ocean-Datenbank.
-- Die 28 ausgewählten Belegungen werden bewusst auf vorgemerkt gesetzt.
-- Belegung 162 bleibt unverändert.
-- Nicht erneut ausführen.

BEGIN;
-- Gleichzeitige Schreibzugriffe während der Migration verhindern
LOCK TABLE public.belegung IN SHARE ROW EXCLUSIVE MODE;

-- Erwartete Anzahl der Migrationskandidaten überprüfen
DO $$
BEGIN
    IF (
        SELECT COUNT(*)
        FROM public.belegung
        WHERE status = 'belegt'
          AND belegung_id IN (
            20, 21, 27,
            45, 46, 47, 48, 49, 50,
            51, 52, 53, 54, 55, 56, 57, 58, 59,
            112, 113, 114, 115,
            143, 144, 145, 146, 147, 148
          )
    ) <> 28 THEN
        RAISE EXCEPTION 'Migration abgebrochen: Unerwarteter Datenbestand';
    END IF;
END $$;

-- Alte Belegungsstatus migrieren
UPDATE public.belegung
SET status = 'vorgemerkt'
WHERE status = 'belegt'
  AND belegung_id IN (
    20, 21, 27,
    45, 46, 47, 48, 49, 50,
    51, 52, 53, 54, 55, 56, 57, 58, 59,
    112, 113, 114, 115,
    143, 144, 145, 146, 147, 148
  );

-- Alten Status für nicht bestandene Belegungen ersetzen
UPDATE public.belegung
SET status = 'nicht_bestanden'
WHERE status = 'durchgefallen';

-- Ergebnis kontrollieren
SELECT status, COUNT(*) AS anzahl
FROM public.belegung
GROUP BY status
ORDER BY status;

SELECT COUNT(*) AS gesamtanzahl
FROM public.belegung;

-- Migration dauerhaft speichern
COMMIT;
