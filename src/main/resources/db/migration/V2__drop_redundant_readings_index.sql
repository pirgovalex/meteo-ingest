-- uq_station_recorded_at already indexes (station_id, recorded_at), and Postgres scans it
-- backwards for latest-first queries, so this index only added write cost.
DROP INDEX idx_readings_station_recorded_desc;
