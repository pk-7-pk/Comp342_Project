//The relational schema (see Documentation/Iteration-3/diagrams for the System Data Model).
//Dates are stored as ISO text (yyyy-MM-dd, HH:mm, yyyy-MM-ddTHH:mm) so they sort correctly as text.
//The CHECK constraints, partial unique index and trigger mirror the OCL business rules at the database level.
public class Schema {
    public static final String[] STATEMENTS = {
        """
        CREATE TABLE IF NOT EXISTS specialty (
            name        TEXT PRIMARY KEY COLLATE NOCASE,
            description TEXT NOT NULL DEFAULT ''
        )""",
        """
        CREATE TABLE IF NOT EXISTS patient (
            patient_id    TEXT PRIMARY KEY,
            first_name    TEXT NOT NULL,
            last_name     TEXT NOT NULL,
            date_of_birth TEXT,
            phone_number  TEXT,
            ramq_number   TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS professional (
            professional_id TEXT PRIMARY KEY,
            title           TEXT,
            first_name      TEXT NOT NULL,
            last_name       TEXT NOT NULL,
            license_number  TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS professional_specialty (
            professional_id TEXT NOT NULL REFERENCES professional(professional_id) ON DELETE CASCADE,
            specialty_name  TEXT NOT NULL REFERENCES specialty(name),
            PRIMARY KEY (professional_id, specialty_name)
        )""",
        """
        CREATE TABLE IF NOT EXISTS clinic_location (
            clinic_id    TEXT PRIMARY KEY,
            name         TEXT NOT NULL,
            address      TEXT,
            phone_number TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS service (
            service_code             TEXT PRIMARY KEY,
            name                     TEXT NOT NULL,
            requires_referral        INTEGER NOT NULL CHECK (requires_referral IN (0, 1)),
            default_duration_minutes INTEGER NOT NULL CHECK (default_duration_minutes > 0)
        )""",
        """
        CREATE TABLE IF NOT EXISTS availability (
            availability_id     TEXT PRIMARY KEY,
            professional_id     TEXT NOT NULL REFERENCES professional(professional_id),
            clinic_id           TEXT NOT NULL REFERENCES clinic_location(clinic_id),
            start_date          TEXT NOT NULL,
            end_date            TEXT NOT NULL,
            start_time          TEXT NOT NULL,
            end_time            TEXT NOT NULL,
            slot_length_minutes INTEGER NOT NULL CHECK (slot_length_minutes > 0),
            frequency           TEXT NOT NULL CHECK (frequency IN ('ONCE', 'DAILY', 'WEEKLY', 'MONTHLY')),
            days_of_week        TEXT NOT NULL DEFAULT '',
            day_of_month        INTEGER NOT NULL DEFAULT 0,
            CHECK (start_date <= end_date),
            CHECK (start_time < end_time)
        )""",
        """
        CREATE TABLE IF NOT EXISTS time_slot (
            slot_id         TEXT PRIMARY KEY,
            availability_id TEXT REFERENCES availability(availability_id),
            professional_id TEXT NOT NULL REFERENCES professional(professional_id),
            clinic_id       TEXT NOT NULL REFERENCES clinic_location(clinic_id),
            slot_date       TEXT NOT NULL,
            start_time      TEXT NOT NULL,
            end_time        TEXT NOT NULL,
            status          TEXT NOT NULL CHECK (status IN ('AVAILABLE', 'BOOKED')),
            CHECK (start_time < end_time)
        )""",
        """
        CREATE TABLE IF NOT EXISTS referral (
            referral_id                TEXT PRIMARY KEY,
            type                       TEXT NOT NULL CHECK (type IN ('SPECIALIST', 'FOLLOW_UP')),
            clinical_reason            TEXT,
            priority                   INTEGER NOT NULL,
            date_issued                TEXT NOT NULL,
            status                     TEXT NOT NULL CHECK (status IN ('ACTIVE', 'USED', 'EXPIRED')),
            patient_id                 TEXT NOT NULL REFERENCES patient(patient_id),
            issuer_id                  TEXT NOT NULL REFERENCES professional(professional_id),
            requested_specialty        TEXT REFERENCES specialty(name),
            requested_professional_id  TEXT REFERENCES professional(professional_id),
            CHECK (requested_specialty IS NOT NULL OR requested_professional_id IS NOT NULL)
        )""",
        """
        CREATE TABLE IF NOT EXISTS appointment (
            appointment_id   TEXT PRIMARY KEY,
            patient_id       TEXT NOT NULL REFERENCES patient(patient_id),
            professional_id  TEXT NOT NULL REFERENCES professional(professional_id),
            clinic_id        TEXT NOT NULL REFERENCES clinic_location(clinic_id),
            service_code     TEXT REFERENCES service(service_code),
            slot_id          TEXT NOT NULL REFERENCES time_slot(slot_id),
            referral_id      TEXT REFERENCES referral(referral_id),
            start_time       TEXT NOT NULL,
            end_time         TEXT NOT NULL,
            reason           TEXT,
            status           TEXT NOT NULL CHECK (status IN ('CONFIRMED', 'ARRIVED', 'CANCELLED', 'COMPLETED')),
            booking_channel  TEXT CHECK (booking_channel IN ('WALK_IN', 'PHONE')),
            arrival_time     TEXT,
            additional_notes TEXT,
            CHECK (start_time < end_time)
        )""",
        //one live appointment per slot (a cancelled appointment frees its slot)
        """
        CREATE UNIQUE INDEX IF NOT EXISTS ux_appointment_live_slot
            ON appointment(slot_id) WHERE status <> 'CANCELLED'""",
        //a professional may not be double booked: no two live appointments overlap (touching ends are fine)
        """
        CREATE TRIGGER IF NOT EXISTS trg_no_professional_double_booking
        BEFORE INSERT ON appointment
        WHEN NEW.status <> 'CANCELLED' AND EXISTS (
            SELECT 1 FROM appointment a
            WHERE a.professional_id = NEW.professional_id
              AND a.status <> 'CANCELLED'
              AND a.start_time < NEW.end_time
              AND NEW.start_time < a.end_time)
        BEGIN
            SELECT RAISE(ABORT, 'professional is already booked for an overlapping time');
        END"""
    };
}
